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
public class RemovePreferencesTool implements AgentTool<Void, JsonParsableMap.Entry> {
  private final PreferenceStore preferenceStore;

  @Override
  public ToolSpecification toSpecification() {
    return ToolSpecification.builder()
        .name("removePreferences")
        .description("Remove user preference based on conversation context")
        .parameters(JsonSchemaUtils.buildObjectSchema(JsonParsableMap.Entry.class))
        .build();
  }

  @Override
  public Void execute(JsonParsableMap.Entry preference, String conversationId) {
    preferenceStore.deletePreference(preference.getKey(), conversationId);
    log.info("[PreferenceAgent]: Removing preference: {}.", preference.getKey());
    return null;
  }
}
