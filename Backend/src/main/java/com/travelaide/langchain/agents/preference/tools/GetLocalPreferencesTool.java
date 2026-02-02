package com.travelaide.langchain.agents.preference.tools;

import com.travelaide.langchain.AgentTool;
import com.travelaide.langchain.preferences.PreferenceStore;
import dev.langchain4j.agent.tool.ToolSpecification;
import java.util.Map;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@CustomLog
@Component
@RequiredArgsConstructor
public class GetLocalPreferencesTool implements AgentTool<Map<String, String>, Void> {

  private final PreferenceStore preferenceStore;

  @Override
  public ToolSpecification toSpecification() {
    return ToolSpecification.builder()
        .name("getLocalPreferences")
        .description("Retrieve temporary preferences collected during the conversation")
        .build();
  }

  @Override
  public Map<String, String> execute(Void unused, String conversationId) {
    log.info("[Assistant] Retrieving local preferences");
    var pref = preferenceStore.getPreferences(conversationId);
    log.info("[Assistant] Retrieved local preferences: {}", pref);
    return pref;
  }
}
