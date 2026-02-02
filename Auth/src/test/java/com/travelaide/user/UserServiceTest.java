package com.travelaide.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.travelaide.activation.token.ActivationEmailSender;
import com.travelaide.activation.token.ActivationTokenService;
import com.travelaide.auditlog.AuditLogFacade;
import com.travelaide.user.role.Role;
import com.travelaide.user.role.RoleService;
import com.travelaide.utils.dataVerification.DataVerification;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

  @Mock private UserRepository userRepository;
  @Mock private RoleService roleService;
  @Mock private ActivationTokenService activationTokenService;
  @Mock private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
  @Mock private ActivationEmailSender activationEmailSender;
  @Mock private Clock clock;
  @Mock private DataVerification dataVerification;
  @Mock private AuditLogFacade auditLogFacade;

  @InjectMocks private UserService userService;

  @BeforeEach
  void setupClock() {
    Instant fixed = Instant.parse("2025-01-01T00:00:00Z");
    when(clock.instant()).thenReturn(fixed);
    when(clock.getZone()).thenReturn(ZoneId.of("UTC"));
  }

  @AfterEach
  void tearDown() {
    reset(
        userRepository,
        roleService,
        activationTokenService,
        passwordEncoder,
        activationEmailSender,
        clock,
        dataVerification,
        auditLogFacade);
  }

  @Test
  void createUser_success_shouldSaveAndSendActivation() throws Exception {
    HttpServletRequest request = mock(HttpServletRequest.class);

    UserDto dto =
        new UserDto(
            "test@example.com",
            "Password123",
            "Alice",
            LocalDate.of(1990, 1, 1),
            "Poland",
            "en",
            Status.ACTIVE,
            Set.of());

    Role defaultRole = Role.builder().roleId(1L).name("USER").build();
    when(roleService.getDefaultRole()).thenReturn(defaultRole);

    when(dataVerification.verifyUser(any())).thenReturn(true);
    when(userRepository.existsByEmailAndStatusNot(dto.email(), Status.DELETED)).thenReturn(false);

    when(passwordEncoder.encode(any())).thenReturn("encoded-password");

    User saved =
        User.builder()
            .userId("id-1")
            .email(dto.email())
            .password("encoded-password")
            .firstName(dto.firstName())
            .birthDate(dto.birthDate())
            .language(java.util.Locale.of(dto.language()))
            .roles(Set.of(defaultRole))
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .status(Status.PENDING_VERIFICATION)
            .build();

    when(userRepository.save(any())).thenReturn(saved);
    when(activationTokenService.generateToken(eq(dto.email()), eq(request)))
        .thenReturn("act-token");
    when(activationTokenService.generateLink(anyString())).thenReturn("http://activate/act-token");

    User result = userService.createUser(dto, request);

    assertThat(result).isNotNull();
    assertThat(result.getEmail()).isEqualTo(dto.email());

    verify(userRepository, times(1)).save(any());
    verify(activationTokenService, times(1)).generateToken(eq(dto.email()), eq(request));

    verify(auditLogFacade, times(1))
        .logSuccessfulRegistration(eq(dto.email()), eq(request), anyString());
  }

  @Test
  void createUser_duplicateEmail_shouldThrowAndLog() {
    HttpServletRequest request = mock(HttpServletRequest.class);

    UserDto dto =
        new UserDto(
            "dup@example.com",
            "pwd",
            "Bob",
            LocalDate.of(1991, 2, 2),
            "PL",
            "pl",
            Status.ACTIVE,
            Set.of());

    when(roleService.getDefaultRole()).thenReturn(Role.builder().roleId(1L).name("USER").build());
    when(dataVerification.verifyUser(any())).thenReturn(true);
    when(userRepository.existsByEmailAndStatusNot(dto.email(), Status.DELETED)).thenReturn(true);

    assertThatThrownBy(() -> userService.createUser(dto, request))
        .isInstanceOf(com.travelaide.exceptions.exceptions.AuthenticationException.class);

    verify(auditLogFacade, times(1))
        .logFailedRegistration(eq(dto.email()), eq(request), anyString());
  }

  @Test
  void createUser_dataVerificationFails_shouldThrowAndLog() {
    HttpServletRequest request = mock(HttpServletRequest.class);

    UserDto dto =
        new UserDto(
            "bad@example.com",
            "pwd",
            "Carol",
            LocalDate.of(1992, 3, 3),
            "PL",
            "pl",
            Status.ACTIVE,
            Set.of());

    when(roleService.getDefaultRole()).thenReturn(Role.builder().roleId(1L).name("USER").build());
    when(dataVerification.verifyUser(any())).thenReturn(false);

    assertThatThrownBy(() -> userService.createUser(dto, request))
        .isInstanceOf(com.travelaide.exceptions.exceptions.AuthenticationException.class);

    verify(auditLogFacade, times(1))
        .logFailedRegistration(eq(dto.email()), eq(request), anyString());
  }

  @Test
  void getUser_existingActive_shouldReturnUser() throws Exception {
    User user = User.builder().email("u1@example.com").status(Status.ACTIVE).build();
    when(userRepository.findByEmail("u1@example.com")).thenReturn(Optional.of(user));

    User res = userService.getUser("u1@example.com");

    assertThat(res).isEqualTo(user);
  }

  @Test
  void getUser_notFound_shouldThrow() {
    when(userRepository.findByEmail("nope@example.com")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> userService.getUser("nope@example.com"))
        .isInstanceOf(com.travelaide.exceptions.exceptions.AuthenticationException.class);
  }

  @Test
  void getUser_deletedOrDisabled_shouldThrow() {
    User deleted = User.builder().email("del@example.com").status(Status.DELETED).build();
    when(userRepository.findByEmail("del@example.com")).thenReturn(Optional.of(deleted));

    assertThatThrownBy(() -> userService.getUser("del@example.com"))
        .isInstanceOf(com.travelaide.exceptions.exceptions.AuthenticationException.class);

    User disabled = User.builder().email("dis@example.com").status(Status.DISABLED).build();
    when(userRepository.findByEmail("dis@example.com")).thenReturn(Optional.of(disabled));

    assertThatThrownBy(() -> userService.getUser("dis@example.com"))
        .isInstanceOf(com.travelaide.exceptions.exceptions.AuthenticationException.class);
  }

  @Test
  void updateLastLogin_shouldSetLastLoginAndSave() {
    User user = User.builder().email("login@example.com").build();

    Instant now = Instant.parse("2025-01-01T10:00:00Z");
    when(clock.instant()).thenReturn(now);
    when(clock.getZone()).thenReturn(ZoneId.of("UTC"));

    userService.updateLastLogin(user);

    verify(userRepository, times(1)).save(user);
    assertThat(user.getLastLogin()).isNotNull();
  }
}
