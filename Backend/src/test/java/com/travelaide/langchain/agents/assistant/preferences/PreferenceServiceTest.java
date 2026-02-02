package com.travelaide.langchain.agents.assistant.preferences;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.travelaide.langchain.preferences.*;
import com.travelaide.user.CurrentUserService;
import com.travelaide.user.User;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PreferenceServiceTest {

  @Mock private PreferenceRepository preferenceRepository;

  @Mock private CurrentUserService currentUserService;

  @InjectMocks private PreferenceService preferenceService;

  @Captor private ArgumentCaptor<Preferences> preferencesCaptor;

  private User testUser;
  private String userId;

  @BeforeEach
  void setUp() {
    userId = "user123";
    testUser = new User();
    testUser.setId(userId);

    when(currentUserService.getId()).thenReturn(userId);
    lenient().when(currentUserService.getUser()).thenReturn(testUser);
  }

  @Test
  void shouldStoreNewPreferences() {
    // Given
    PreferenceDTO preferenceDTO =
        createPreferenceDTO(
            List.of(new PreferenceDTO.SinglePreference("theme", "dark", Importance.VERY_LIKED)));
    Preferences savedPreferences =
        createPreferences("1", List.of(new Preference("theme", "dark", (short) 5500, 1)));

    when(preferenceRepository.findFirstByUserIdAndType(userId, PreferenceType.GENERAL))
        .thenReturn(null);
    when(preferenceRepository.save(any(Preferences.class))).thenReturn(savedPreferences);

    // When
    List<Preference> result = preferenceService.updatePreferences(preferenceDTO);

    // Then
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals("theme", result.getFirst().getKey());
    assertEquals("dark", result.getFirst().getValue());

    verify(preferenceRepository).save(preferencesCaptor.capture());

    Preferences captured = preferencesCaptor.getValue();
    assertEquals(testUser, captured.getUser());
    assertEquals(PreferenceType.GENERAL, captured.getType());
    assertNull(captured.getId());
  }

  @Test
  void shouldUpdateExistingPreferences() {
    // Given
    String existingId = "42";
    Preferences existingPreferences =
        createPreferences(existingId, List.of(new Preference("theme", "light", (short) 5500, 1)));

    PreferenceDTO preferenceDTO =
        createPreferenceDTO(
            List.of(
                new PreferenceDTO.SinglePreference("theme", "dark", Importance.VERY_LIKED),
                new PreferenceDTO.SinglePreference("language", "en", Importance.VERY_LIKED)));

    Preferences savedPreferences =
        createPreferences(
            existingId,
            List.of(
                new Preference("theme", "dark", (short) 6500, 2),
                new Preference("language", "en", (short) 5500, 1)));

    when(preferenceRepository.findFirstByUserIdAndType(userId, PreferenceType.GENERAL))
        .thenReturn(existingPreferences);
    when(preferenceRepository.save(any(Preferences.class))).thenReturn(savedPreferences);

    // When
    List<Preference> result = preferenceService.updatePreferences(preferenceDTO);

    // Then
    assertNotNull(result);
    assertEquals(2, result.size());

    verify(preferenceRepository).save(preferencesCaptor.capture());

    Preferences captured = preferencesCaptor.getValue();
    assertEquals(existingId, captured.getId());
    assertEquals(testUser, captured.getUser());
    assertEquals(PreferenceType.GENERAL, captured.getType());
  }

  @Test
  void shouldReturnNullWhenSaveFailsWithoutId() {
    // Given
    PreferenceDTO preferenceDTO =
        createPreferenceDTO(
            List.of(new PreferenceDTO.SinglePreference("theme", "dark", Importance.VERY_LIKED)));
    Preferences savedPreferences =
        createPreferences(null, List.of(new Preference("theme", "dark", (short) 5500, 1)));

    when(preferenceRepository.findFirstByUserIdAndType(userId, PreferenceType.GENERAL))
        .thenReturn(null);
    when(preferenceRepository.save(any(Preferences.class))).thenReturn(savedPreferences);

    // When
    List<Preference> result = preferenceService.updatePreferences(preferenceDTO);

    // Then
    assertNull(result);
  }

  @Test
  void shouldAlwaysSetTypeToGeneral() {
    // Given
    PreferenceDTO preferenceDTO =
        createPreferenceDTO(
            List.of(new PreferenceDTO.SinglePreference("key", "value", Importance.VERY_LIKED)));
    Preferences savedPreferences =
        createPreferences("1", List.of(new Preference("key", "value", (short) 5500, 1)));

    when(preferenceRepository.findFirstByUserIdAndType(userId, PreferenceType.GENERAL))
        .thenReturn(null);
    when(preferenceRepository.save(any(Preferences.class))).thenReturn(savedPreferences);

    // When
    preferenceService.updatePreferences(preferenceDTO);

    // Then
    verify(preferenceRepository).save(preferencesCaptor.capture());
    assertEquals(PreferenceType.GENERAL, preferencesCaptor.getValue().getType());
  }

  @Test
  void shouldAlwaysSetCurrentUser() {
    // Given
    PreferenceDTO preferenceDTO =
        createPreferenceDTO(
            List.of(new PreferenceDTO.SinglePreference("key", "value", Importance.VERY_LIKED)));
    Preferences savedPreferences =
        createPreferences("1", List.of(new Preference("key", "value", (short) 5500, 1)));

    when(preferenceRepository.findFirstByUserIdAndType(userId, PreferenceType.GENERAL))
        .thenReturn(null);
    when(preferenceRepository.save(any(Preferences.class))).thenReturn(savedPreferences);

    // When
    preferenceService.updatePreferences(preferenceDTO);

    // Then
    verify(preferenceRepository).save(preferencesCaptor.capture());
    assertEquals(testUser, preferencesCaptor.getValue().getUser());
  }

  @Test
  void shouldGetPreferencesForExistingUser() {
    // Given
    List<Preference> expectedPreferences =
        List.of(
            new Preference("theme", "dark", (short) 0, 0),
            new Preference("language", "en", (short) 0, 0),
            new Preference("notifications", "true", (short) 0, 0));
    Preferences storedPreferences = createPreferences("1", expectedPreferences);

    when(preferenceRepository.findFirstByUserIdAndType(userId, PreferenceType.GENERAL))
        .thenReturn(storedPreferences);

    // When
    List<Preference> result = preferenceService.getPreferences();

    // Then
    assertNotNull(result);
    assertEquals(expectedPreferences, result);
    verify(preferenceRepository).findFirstByUserIdAndType(userId, PreferenceType.GENERAL);
  }

  @Test
  void shouldReturnNullWhenNoPreferencesExist() {
    // Given
    when(preferenceRepository.findFirstByUserIdAndType(userId, PreferenceType.GENERAL))
        .thenReturn(null);

    // When
    List<Preference> result = preferenceService.getPreferences();

    // Then
    assertNull(result);
    verify(preferenceRepository).findFirstByUserIdAndType(userId, PreferenceType.GENERAL);
  }

  @Test
  void shouldGetPreferencesOnlyForCurrentUser() {
    // Given
    String differentUserId = "user456";
    List<Preference> expectedPreferences = List.of(new Preference("theme", "dark", (short) 0, 0));
    Preferences storedPreferences = createPreferences("1", expectedPreferences);

    when(preferenceRepository.findFirstByUserIdAndType(userId, PreferenceType.GENERAL))
        .thenReturn(storedPreferences);
    lenient()
        .when(
            preferenceRepository.findFirstByUserIdAndType(differentUserId, PreferenceType.GENERAL))
        .thenReturn(null);

    // When
    List<Preference> result = preferenceService.getPreferences();

    // Then
    assertNotNull(result);
    assertEquals(expectedPreferences, result);
    verify(preferenceRepository).findFirstByUserIdAndType(userId, PreferenceType.GENERAL);
    verify(preferenceRepository, never())
        .findFirstByUserIdAndType(differentUserId, PreferenceType.GENERAL);
  }

  @Test
  void shouldStoreEmptyPreferencesMap() {
    // Given
    PreferenceDTO emptyPreferenceDTO = createPreferenceDTO(List.of());
    Preferences savedPreferences = createPreferences("1", List.of());

    when(preferenceRepository.findFirstByUserIdAndType(userId, PreferenceType.GENERAL))
        .thenReturn(null);
    when(preferenceRepository.save(any(Preferences.class))).thenReturn(savedPreferences);

    // When
    List<Preference> result = preferenceService.updatePreferences(emptyPreferenceDTO);

    // Then
    assertNotNull(result);
    assertTrue(result.isEmpty());
    verify(preferenceRepository).save(any(Preferences.class));
  }

  @Test
  void shouldHandleRepositoryException() {
    // Given
    PreferenceDTO preferenceDTO =
        createPreferenceDTO(
            List.of(new PreferenceDTO.SinglePreference("key", "value", Importance.VERY_LIKED)));

    when(preferenceRepository.findFirstByUserIdAndType(userId, PreferenceType.GENERAL))
        .thenThrow(new RuntimeException("Database connection failed"));

    // When & Then
    assertThrows(RuntimeException.class, () -> preferenceService.updatePreferences(preferenceDTO));
  }

  @Test
  void shouldPreserveExistingIdWhenUpdating() {
    // Given
    String existingId = "99";
    Preferences existingPreferences =
        createPreferences(existingId, List.of(new Preference("old", "value", (short) 0, 0)));
    PreferenceDTO preferenceDTO =
        createPreferenceDTO(
            List.of(new PreferenceDTO.SinglePreference("new", "value", Importance.VERY_LIKED)));
    Preferences savedPreferences =
        createPreferences(existingId, List.of(new Preference("new", "value", (short) 5500, 1)));

    when(preferenceRepository.findFirstByUserIdAndType(userId, PreferenceType.GENERAL))
        .thenReturn(existingPreferences);
    when(preferenceRepository.save(any(Preferences.class))).thenReturn(savedPreferences);

    // When
    preferenceService.updatePreferences(preferenceDTO);

    // Then
    verify(preferenceRepository).save(preferencesCaptor.capture());
    assertEquals(
        existingId,
        preferencesCaptor.getValue().getId(),
        "Should use existing ID from database, not the ID from input preferences");
  }

  // Helper method to create Preferences objects
  private Preferences createPreferences(String id, List<Preference> preferencesList) {
    Preferences preferences = new Preferences();
    preferences.setId(id);
    preferences.setUser(testUser);
    preferences.setType(PreferenceType.GENERAL);
    preferences.setPreferences(new ArrayList<>(preferencesList));
    return preferences;
  }

  // Helper method to create PreferenceDTO objects
  private PreferenceDTO createPreferenceDTO(List<PreferenceDTO.SinglePreference> preferences) {
    PreferenceDTO dto = new PreferenceDTO();
    dto.setPreferences(preferences);
    return dto;
  }
}
