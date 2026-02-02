package com.travelaide.langchain.graphs.main;

import com.travelaide.langchain.agents.coordinator.CoordinatorAgent;
import com.travelaide.langchain.agents.coordinator.CoordinatorResponse;
import com.travelaide.langchain.graphs.MockProperties;
import com.travelaide.langchain.preferences.Preference;
import com.travelaide.node.state.Node;
import com.travelaide.node.state.NodeInformation;
import com.travelaide.node.state.NodeInformationStore;
import com.travelaide.node.state.NodeState;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@CustomLog
@RequiredArgsConstructor
public class CoordinatorNode extends Node implements AsyncNodeAction<MainGraph.MainState> {
  private final CoordinatorAgent agent;

  public static final String NODE_ID = "coordinator";
  private final NodeInformationStore nodeInformationStore;
  private final MockProperties mockProperties;

  @Override
  public CompletableFuture<Map<String, Object>> apply(MainGraph.MainState state) {
    SecurityContext securityContext = SecurityContextHolder.getContext();

    return CompletableFuture.supplyAsync(
        () -> {
          if (mockProperties.isSkipToNegotiationsEnabled()) {
            log.info("[CoordinatorNode] No processing needed, skipping CoordinatorNode.");
            return Map.of();
          }
          SecurityContext previous = SecurityContextHolder.getContext();
          SecurityContextHolder.setContext(securityContext);
          try {
            log.info("--- CoordinatorNode started ---");
            nodeInformationStore.updateNodeInformation(CoordinatorNode.NODE_ID, NodeState.RUNNING);

            List<Preference> preferences = state.getPreferences();
            String input;

            if (preferences != null) {
              if (!preferences.isEmpty()) {
                log.info("Received {} preferences from PreferenceNode", preferences.size());

                input =
                    preferences.stream()
                        .map(p -> String.format("%s: %s", p.getKey(), p.getValue()))
                        .collect(Collectors.joining(", ", "{", "}"));

                log.info("Formatted preferences for coordinator: {}", input);
              } else {
                log.warn(
                    "[WARN] Preferences list is empty. Using empty input for CoordinatorAgent.");
                input = "{}";
              }
            } else {
              log.warn(
                  "[WARN] Preferences not available or in unexpected format. Using empty input for CoordinatorAgent.");
              input = "{}";
            }

            CoordinatorResponse response = agent.process(state.getConversationId(), input);

            log.info("Agent Output: " + response);
            log.info("--- CoordinatorNode finished ---");
            nodeInformationStore.updateNodeInformation(
                CoordinatorNode.NODE_ID, NodeState.COMPLETED);

            return Map.of(MainGraph.MainState.COORDINATOR_RESPONSE_KEY, List.of(response));
          } finally {
            SecurityContextHolder.setContext(previous);
          }
        });
  }

  @Override
  public String getNodeId() {
    return NODE_ID;
  }

  public static NodeInformation getNodeInformation() {
    return NodeInformation.builder()
        .id(NODE_ID)
        .name("Coordinator Node")
        .description(
            "Processes user preferences from PreferenceNode and coordinates itinerary planning.")
        .prev(List.of(PreferenceNode.NODE_ID))
        .next(List.of(DomainsSubGraphNode.NODE_ID))
        .build();
  }
}
