package com.travelaide.langchain.agents.activities.storage;

import com.travelaide.langchain.AgentTool;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.model.chat.request.json.JsonObjectSchema;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@CustomLog
@Component
@RequiredArgsConstructor
public class ActivityAgentStoreTool implements AgentTool<String, String> {

  private final ActivityAgentStore activityAgentStore;

  @Override
  public ToolSpecification toSpecification() {
    return ToolSpecification.builder()
        .name("attractionAgentNames")
        .description(
            "Returns an array with the names of all cached attraction agents in the system")
        .parameters(JsonObjectSchema.builder().build())
        .build();
  }

  @Override
  public String execute(String argumentsJson, String conversationId) {
    var att = activityAgentStore.getCachedKeys();
    log.info("attractionAgentNames");
    log.info(att.toString());
    return att.toString();
  }
}
