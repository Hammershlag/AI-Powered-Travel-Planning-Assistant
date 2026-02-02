package com.travelaide.langchain.graphs.transportation;

import com.travelaide.langchain.agents.transportation.subagents.flight.FlightAgent;
import com.travelaide.langchain.graphs.domainSubGraph.TransportationSubGraphNode;
import com.travelaide.node.state.Node;
import com.travelaide.node.state.NodeInformation;
import com.travelaide.node.state.NodeInformationStore;
import com.travelaide.node.state.NodeState;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

@CustomLog
@Component
@RequiredArgsConstructor
public class FlightAgentNode extends Node
    implements AsyncNodeAction<TransportationSubGraph.TransportationSubGraphState> {
  private final FlightAgent flightAgent;
  public static final String NODE_ID = "flights";
  private final NodeInformationStore nodeInformationStore;
  private final ExecutorService graphExecutorService;

  @Override
  public CompletableFuture<Map<String, Object>> apply(
      TransportationSubGraph.TransportationSubGraphState state) {

    return CompletableFuture.supplyAsync(
        () -> {
          log.info("[TransportationProvider:{}] Started", NODE_ID);
          nodeInformationStore.updateNodeInformation(NODE_ID, NodeState.RUNNING);

          if (flightAgent == null) {
            log.warn(
                "[TransportationProvider:{}] FlightAgent is null. Returning empty result.",
                NODE_ID);
            nodeInformationStore.updateNodeInformation(NODE_ID, NodeState.FAILED);
            return Map.of(
                TransportationSubGraph.TransportationSubGraphState.FLIGHT_RESPONSE_KEY,
                "Error processing flight agent: FlightAgent is not initialized");
          }

          var preferences = state.getFlightPreferences();

          String prompt =
              String.format(
                  "Current user transportation preferences: %s; Current date and time: %s",
                  preferences.toString(), LocalDateTime.now());

          log.info("[TransportationProvider:{}] Generated Prompt for Agent: {}", NODE_ID, prompt);

          var response = flightAgent.process(state.getConversationId(), prompt);
          log.info("[TransportationProvider:{}] Agent Response: {}", NODE_ID, response);

          log.info("[TransportationProvider:{}] Finished", NODE_ID);
          nodeInformationStore.updateNodeInformation(NODE_ID, NodeState.COMPLETED);

          return Map.of(
              TransportationSubGraph.TransportationSubGraphState.FLIGHT_RESPONSE_KEY, response);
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
        .name("Flight Agent Node")
        .description(
            "Node responsible for processing flight transportation preferences using SerpAPI.")
        .parentNodeId(TransportationSubGraphNode.NODE_ID)
        .prev(List.of(TransportationDomainSplitPreferencesNode.NODE_ID))
        .next(List.of(TransportationCollectorNode.NODE_ID))
        .build();
  }
}
