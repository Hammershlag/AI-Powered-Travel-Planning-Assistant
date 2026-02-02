package com.travelaide.langchain.agents.assistant.preferences.tools;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.travelaide.langchain.agents.preference.tools.GetLocalPreferencesTool;
import com.travelaide.langchain.agents.preference.tools.SavePreferencesTool;
import com.travelaide.langchain.preferences.*;
import com.travelaide.utils.jsonschema.JsonParsableMap;
import dev.langchain4j.agent.tool.ToolSpecification;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PreferenceToolsTest {

  @Nested
  class GetLocalPreferencesToolTest {

    @Mock private PreferenceStore preferenceStore;

    private GetLocalPreferencesTool tool;

    @BeforeEach
    void setUp() {
      tool = new GetLocalPreferencesTool(preferenceStore);
    }

    @Test
    void constructor_shouldInitializeWithPreferenceStore() {
      // When
      GetLocalPreferencesTool newTool = new GetLocalPreferencesTool(preferenceStore);

      // Then
      assertNotNull(newTool);
    }

    @Test
    void toSpecification_shouldReturnCorrectToolSpecification() {
      // When
      ToolSpecification spec = tool.toSpecification();

      // Then
      assertNotNull(spec);
      assertEquals("getLocalPreferences", spec.name());
      assertEquals(
          "Retrieve temporary preferences collected during the conversation", spec.description());
    }

    @Test
    void execute_shouldRetrievePreferencesFromStore() {
      // Given
      String conversationId = "test-conversation";
      Map<String, String> expectedPreferences = new HashMap<>();
      expectedPreferences.put("destination", "Paris");
      expectedPreferences.put("budget", "2000");

      when(preferenceStore.getPreferences(conversationId)).thenReturn(expectedPreferences);

      // When
      Map<String, String> result = tool.execute(null, conversationId);

      // Then
      assertNotNull(result);
      assertEquals(expectedPreferences, result);
      verify(preferenceStore).getPreferences(conversationId);
    }

    @Test
    void execute_shouldHandleEmptyPreferences() {
      // Given
      String conversationId = "test-conversation";
      Map<String, String> emptyPreferences = new HashMap<>();
      when(preferenceStore.getPreferences(conversationId)).thenReturn(emptyPreferences);

      // When
      Map<String, String> result = tool.execute(null, conversationId);

      // Then
      assertNotNull(result);
      assertTrue(result.isEmpty());
      verify(preferenceStore).getPreferences(conversationId);
    }

    @Test
    void execute_shouldHandleMultiplePreferences() {
      // Given
      String conversationId = "test-conversation";
      Map<String, String> preferences = new HashMap<>();
      preferences.put("destination", "Rome");
      preferences.put("budget", "3000");
      preferences.put("duration", "7 days");
      preferences.put("interests", "art, food");

      when(preferenceStore.getPreferences(conversationId)).thenReturn(preferences);

      // When
      Map<String, String> result = tool.execute(null, conversationId);

      // Then
      assertEquals(4, result.size());
      assertEquals("Rome", result.get("destination"));
      assertEquals("3000", result.get("budget"));
      verify(preferenceStore).getPreferences(conversationId);
    }
  }

  @Nested
  class SavePreferencesToolTest {

    @Mock private PreferenceStore preferenceStore;

    private SavePreferencesTool tool;

    @BeforeEach
    void setUp() {
      tool = new SavePreferencesTool(preferenceStore);
    }

    @Test
    void constructor_shouldInitializeWithPreferenceStore() {
      // When
      SavePreferencesTool newTool = new SavePreferencesTool(preferenceStore);

      // Then
      assertNotNull(newTool);
    }

    @Test
    void toSpecification_shouldReturnCorrectToolSpecification() {
      // When
      ToolSpecification spec = tool.toSpecification();

      // Then
      assertNotNull(spec);
      assertEquals("savePreferences", spec.name());
      assertEquals("Add new user preferences based on conversation context", spec.description());
      assertNotNull(spec.parameters());
    }

    @Test
    void execute_shouldSavePreferenceToStore() {
      // Given
      String conversationId = "test-conversation";
      JsonParsableMap.Entry entry = new JsonParsableMap.Entry();
      entry.setKey("destination");
      entry.setValue("Barcelona");

      // When
      Void result = tool.execute(entry, conversationId);

      // Then
      assertNull(result);
      verify(preferenceStore).savePreference("destination", "Barcelona", conversationId);
    }

    @Test
    void execute_shouldHandleDifferentKeyValuePairs() {
      // Given
      String conversationId = "test-conversation";
      JsonParsableMap.Entry entry = new JsonParsableMap.Entry();
      entry.setKey("budget");
      entry.setValue("5000");

      // When
      tool.execute(entry, conversationId);

      // Then
      verify(preferenceStore).savePreference("budget", "5000", conversationId);
    }

    @Test
    void execute_shouldHandleEmptyValue() {
      // Given
      String conversationId = "test-conversation";
      JsonParsableMap.Entry entry = new JsonParsableMap.Entry();
      entry.setKey("notes");
      entry.setValue("");

      // When
      tool.execute(entry, conversationId);

      // Then
      verify(preferenceStore).savePreference("notes", "", conversationId);
    }

    @Test
    void execute_shouldHandleSpecialCharactersInValue() {
      // Given
      String conversationId = "test-conversation";
      JsonParsableMap.Entry entry = new JsonParsableMap.Entry();
      entry.setKey("activities");
      entry.setValue("hiking & camping, €100/day");

      // When
      tool.execute(entry, conversationId);

      // Then
      verify(preferenceStore)
          .savePreference("activities", "hiking & camping, €100/day", conversationId);
    }

    @Test
    void execute_shouldSaveMultiplePreferencesSequentially() {
      // Given
      String conversationId = "test-conversation";
      JsonParsableMap.Entry entry1 = new JsonParsableMap.Entry();
      entry1.setKey("destination");
      entry1.setValue("Paris");

      JsonParsableMap.Entry entry2 = new JsonParsableMap.Entry();
      entry2.setKey("duration");
      entry2.setValue("5 days");

      // When
      tool.execute(entry1, conversationId);
      tool.execute(entry2, conversationId);

      // Then
      verify(preferenceStore).savePreference("destination", "Paris", conversationId);
      verify(preferenceStore).savePreference("duration", "5 days", conversationId);
    }
  }
}
