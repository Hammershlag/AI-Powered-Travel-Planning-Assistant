package com.travelaide.langchain.graphs.transportation;

import com.travelaide.langchain.agents.transportation.subagents.transit.TransitAgent;
import com.travelaide.langchain.graphs.domainSubGraph.TransportationSubGraphNode;
import com.travelaide.node.state.Node;
import com.travelaide.node.state.NodeInformation;
import com.travelaide.node.state.NodeInformationStore;
import com.travelaide.node.state.NodeState;
import java.time.LocalDateTime;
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
public class WalkAgentNode extends Node
    implements AsyncNodeAction<TransportationSubGraph.TransportationSubGraphState> {
  private final TransitAgent walkAgent;
  public static final String NODE_ID = "googleDirectionsWalk";
  private final NodeInformationStore nodeInformationStore;
  private final ExecutorService graphExecutorService;

  @Override
  public CompletableFuture<Map<String, Object>> apply(
      TransportationSubGraph.TransportationSubGraphState state) {

    return CompletableFuture.supplyAsync(
        () -> {
          log.info("[TransportationProvider:{}] Started", NODE_ID);
          nodeInformationStore.updateNodeInformation(NODE_ID, NodeState.RUNNING);

          if (walkAgent == null) {
            log.warn(
                "[TransportationProvider:{}] WalkAgent is null. Returning empty result.", NODE_ID);
            nodeInformationStore.updateNodeInformation(NODE_ID, NodeState.FAILED);
            return Map.of(
                TransportationSubGraph.TransportationSubGraphState.WALK_RESPONSE_KEY,
                "Error processing walk agent: WalkAgent is not initialized");
          }

          var preferences = state.getWalkPreferences();

          String prompt =
              String.format(
                  "Current user transportation preferences: %s; Current date and time: %s - plan dates no older than the current date",
                  preferences.toString(), LocalDateTime.now().toString());

          var response = walkAgent.process(state.getConversationId(), prompt);

          log.info("[TransportationProvider:{}] Finished", NODE_ID);
          nodeInformationStore.updateNodeInformation(NODE_ID, NodeState.COMPLETED);

          return Map.of(
              TransportationSubGraph.TransportationSubGraphState.WALK_RESPONSE_KEY, response);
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
        .name("Walk Transportation Provider")
        .description("Provides walking transportation options based on user preferences.")
        .parentNodeId(TransportationSubGraphNode.NODE_ID)
        .prev(List.of(TransportationDomainSplitPreferencesNode.NODE_ID))
        .next(List.of(TransportationCollectorNode.NODE_ID))
        .build();
  }
}
