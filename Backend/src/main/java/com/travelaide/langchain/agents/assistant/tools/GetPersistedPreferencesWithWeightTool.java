package com.travelaide.langchain.agents.assistant.tools;

import com.travelaide.langchain.AgentTool;
import com.travelaide.langchain.preferences.Preference;
import com.travelaide.langchain.preferences.PreferenceService;
import dev.langchain4j.agent.tool.ToolSpecification;
import java.util.List;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@CustomLog
@Component
@RequiredArgsConstructor
public class GetPersistedPreferencesWithWeightTool implements AgentTool<List<Preference>, Void> {

  private final PreferenceService preferenceService;

  @Override
  public ToolSpecification toSpecification() {
    return ToolSpecification.builder()
        .name("getPersistedPreferences")
        .description("Retrieve general preferences persisted in database")
        .build();
  }

  @Override
  public List<Preference> execute(Void unused, String conversationId) {
    log.info("[Assistant] Retrieving persisted preferences");
    return preferenceService.getPreferencesWithoutCount();
  }
}
