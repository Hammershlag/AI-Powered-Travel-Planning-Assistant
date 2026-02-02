package com.travelaide.langchain.graphs.main;

import com.travelaide.langchain.agents.assistant.AssistantService;
import com.travelaide.langchain.graphs.MockProperties;
import com.travelaide.node.state.Node;
import com.travelaide.node.state.NodeInformation;
import com.travelaide.node.state.NodeInformationStore;
import com.travelaide.node.state.NodeState;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.springframework.stereotype.Component;

@Component
@CustomLog
@RequiredArgsConstructor
public class AssistantNode extends Node implements AsyncNodeAction<MainGraph.MainState> {
  private final AssistantService assistantService;
  private final ExecutorService graphExecutorService;
  public static final String NODE_ID = "assistant";
  private final NodeInformationStore nodeInformationStore;
  private final MockProperties mockProperties;

  @Override
  public CompletableFuture<Map<String, Object>> apply(MainGraph.MainState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          if (mockProperties.isSkipToNegotiationsEnabled()) {
            log.info("[AssistantNode] No processing needed, skipping AssistantNode.");
            return Map.of(MainGraph.MainState.ASSISTANT_DONE_KEY, List.of(true));
          }

          log.info("--- AssistantNode started ---");
          nodeInformationStore.updateNodeInformation(AssistantNode.NODE_ID, NodeState.RUNNING);

          log.info("[State Debug] Current State Schema Data: {}", state.data());

          log.info(
              "[State Debug] User Input History: {}",
              state.value(MainGraph.MainState.USER_INPUT_KEY));

          String input = state.getInput();
          var assistantResponse = assistantService.chat(state.getConversationId(), input);

          log.info("Assistant Done: " + assistantResponse.isDone());
          log.info("Assistant Output: " + assistantResponse);
          log.info("--- AssistantNode finished ---");
          nodeInformationStore.updateNodeInformation(AssistantNode.NODE_ID, NodeState.COMPLETED);

          if (assistantResponse.isDone()) {
            return Map.of(
                MainGraph.MainState.ASSISTANT_RESPONSE_KEY,
                List.of(assistantResponse),
                MainGraph.MainState.ASSISTANT_DONE_KEY,
                List.of(true));
          } else {
            return Map.of(
                MainGraph.MainState.FINAL_RESPONSE_KEY,
                List.of(assistantResponse),
                MainGraph.MainState.ASSISTANT_DONE_KEY,
                List.of(false));
          }
        },
        graphExecutorService);
  }

  @Override
  public String getNodeId() {
    return NODE_ID;
  }

  public static NodeInformation getNodeInformation() {
    return NodeInformation.builder()
        .id(NODE_ID)
        .name("Assistant Node")
        .description(
            "Processes user input through the Assistant Agent to generate responses and preferences.")
        .prev(List.of("START"))
        .next(List.of(PreferenceNode.NODE_ID, "END"))
        .build();
  }
}
