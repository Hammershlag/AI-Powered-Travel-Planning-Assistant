package com.travelaide.api.linkup;

import com.travelaide.langchain.AgentTool;
import com.travelaide.utils.jsonschema.JsonSchemaUtils;
import dev.langchain4j.agent.tool.ToolSpecification;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@CustomLog
@Component
@RequiredArgsConstructor
public class LinkupSearchTool implements AgentTool<String, Args> {

  private final LinkupClient linkupClient;

  @Override
  public ToolSpecification toSpecification() {
    return ToolSpecification.builder()
        .name("linkupSearch")
        .description(
            "Search the web using Linkup API and return either sourced answer or raw search results")
        .parameters(JsonSchemaUtils.buildObjectSchema(Args.class))
        .build();
  }

  @Override
  public String execute(Args args, String conversationId) {
    log.info(
        "[Linkup] Executing search: q='{}', depth='{}', outputType='{}'",
        args.q,
        args.depth,
        args.outputType);
    var response = linkupClient.search(args.q, "standard", "sourcedAnswer");
    log.info("[Linkup] Search results: {}", response);
    return JsonSchemaUtils.toJson(response);
  }
}
