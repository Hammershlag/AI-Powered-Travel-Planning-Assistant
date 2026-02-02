package com.travelaide.langchain.agents.preference.tools;

import com.travelaide.langchain.AgentTool;
import com.travelaide.langchain.preferences.PreferenceStore;
import com.travelaide.utils.jsonschema.JsonParsableMap;
import com.travelaide.utils.jsonschema.JsonSchemaUtils;
import dev.langchain4j.agent.tool.ToolSpecification;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@CustomLog
@Component
@RequiredArgsConstructor
public class SavePreferencesTool implements AgentTool<Void, JsonParsableMap.Entry> {

  private final PreferenceStore preferenceStore;

  @Override
  public ToolSpecification toSpecification() {
    return ToolSpecification.builder()
        .name("savePreferences")
        .description("Add new user preferences based on conversation context")
        .parameters(JsonSchemaUtils.buildObjectSchema(JsonParsableMap.Entry.class))
        .build();
  }

  /** Expects a Map<String,String> with keys "key" and "value" */
  @Override
  public Void execute(JsonParsableMap.Entry arguments, String conversationId) {
    log.info("[Preference] Saving preferences");
    log.info("[Preference] Key: {}, Value: {}", arguments.getKey(), arguments.getValue());
    String key = arguments.getKey();
    String value = arguments.getValue();
    preferenceStore.savePreference(key, value, conversationId);
    return null;
  }
}
