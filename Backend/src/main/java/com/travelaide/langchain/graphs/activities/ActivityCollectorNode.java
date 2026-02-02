package com.travelaide.langchain.graphs.activities;

import com.travelaide.langchain.agents.activities.ActivityResponse;
import com.travelaide.node.state.Node;
import com.travelaide.node.state.NodeInformation;
import com.travelaide.node.state.NodeInformationStore;
import com.travelaide.node.state.NodeState;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.springframework.stereotype.Component;

@CustomLog
@Component
@RequiredArgsConstructor
public class ActivityCollectorNode extends Node
    implements AsyncNodeAction<ActivitiesSubAgentsGraph.ActivitiesSubAgentGraphState> {

  private final ExecutorService graphExecutorService;

  public static final String NODE_ID = "activity_collector";
  private final NodeInformationStore nodeInformationStore;

  @Override
  public CompletableFuture<Map<String, Object>> apply(
      ActivitiesSubAgentsGraph.ActivitiesSubAgentGraphState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          log.info("[ActivityCollector] Collecting activity agent responses");
          nodeInformationStore.updateNodeInformation(NODE_ID, NodeState.RUNNING);

          @SuppressWarnings("unchecked")
          List<Map<String, Object>> activityResponses =
              (List<Map<String, Object>>) state.getActivityResponses();

          Map<String, ActivityResponse> aggregated = new LinkedHashMap<>();

          for (Map<String, Object> response : activityResponses) {
            String agentName = (String) response.get("providerId");
            ActivityResponse results = (ActivityResponse) response.get("results");
            Object error = response.get("error");

            if (agentName == null || agentName.isBlank()) {
              log.warn(
                  "[ActivityCollector] Skipping response without providerId: keys={}",
                  response.keySet());
              continue;
            }

            if (results == null) {
              if (error != null) {
                log.warn(
                    "[ActivityCollector] No results for provider '{}'. Error: {}",
                    agentName,
                    error);
              } else {
                log.warn("[ActivityCollector] No results for provider '{}'.", agentName);
              }
              continue;
            }

            aggregated.put(agentName, results);
            log.info("[ActivityCollector] Added response from agent: {}", agentName);
          }

          log.info("[ActivityCollector] Aggregated {} providers", aggregated.size());
          nodeInformationStore.updateNodeInformation(NODE_ID, NodeState.COMPLETED);

          return Map.of(
              ActivitiesSubAgentsGraph.ActivitiesSubAgentGraphState.ACTIVITIES_KEY, aggregated);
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
        .name("Activity Collector Node")
        .description("Collects and aggregates responses from multiple activity agents.")
        .parentNodeId(ActivitiesSubAgentsNode.NODE_ID)
        .prev(List.of(/* dynamically from activity agents */ ))
        .next(List.of("END"))
        .build();
  }
}
