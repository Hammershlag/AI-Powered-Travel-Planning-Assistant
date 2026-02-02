package com.travelaide.langchain.graphs.transportation;

import com.travelaide.langchain.graphs.domainSubGraph.TransportationSubGraphNode;
import com.travelaide.node.state.Node;
import com.travelaide.node.state.NodeInformation;
import com.travelaide.node.state.NodeInformationStore;
import com.travelaide.node.state.NodeState;
import com.travelaide.utils.jsonschema.JsonParsableMap;
import java.util.ArrayList;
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
public class TransportationCollectorNode extends Node
    implements AsyncNodeAction<TransportationSubGraph.TransportationSubGraphState> {

  private final ExecutorService graphExecutorService;

  public static final String NODE_ID = "transportation_collector";
  private final NodeInformationStore nodeInformationStore;

  @Override
  public CompletableFuture<Map<String, Object>> apply(
      TransportationSubGraph.TransportationSubGraphState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          log.info("[TransportationCollector] Collecting accommodation provider responses");
          nodeInformationStore.updateNodeInformation(NODE_ID, NodeState.RUNNING);

          JsonParsableMap aggregated = new JsonParsableMap(new ArrayList<>());

          var flightResponse = state.getFlightResponse();
          String flightValue = String.valueOf(flightResponse);
          aggregated.getEntries().add(new JsonParsableMap.Entry("flight", flightValue));

          var driveResponse = state.getDriveResponse();
          String driveValue = String.valueOf(driveResponse);
          aggregated.getEntries().add(new JsonParsableMap.Entry("drive", driveValue));

          var bicycleResponse = state.getBicycleResponse();
          String bicycleValue = String.valueOf(bicycleResponse);
          aggregated.getEntries().add(new JsonParsableMap.Entry("bicycle", bicycleValue));

          var transitResponse = state.getTransitResponse();
          String transitValue = String.valueOf(transitResponse);
          aggregated.getEntries().add(new JsonParsableMap.Entry("transit", transitValue));

          var walkResponse = state.getWalkResponse();
          String walkValue = String.valueOf(walkResponse);
          aggregated.getEntries().add(new JsonParsableMap.Entry("walk", walkValue));

          log.info("[TransportationCollector] Aggregated keys: {}", aggregated);
          nodeInformationStore.updateNodeInformation(NODE_ID, NodeState.COMPLETED);

          return Map.of(
              TransportationSubGraph.TransportationSubGraphState.TRANSPORTATION_KEY, aggregated);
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
        .name("Transportation Collector Node")
        .description(
            "Collects and aggregates transportation provider responses into a single structure")
        .parentNodeId(TransportationSubGraphNode.NODE_ID)
        .prev(
            List.of(
                FlightAgentNode.NODE_ID,
                DriveAgentNode.NODE_ID,
                BicycleAgentNode.NODE_ID,
                TransitAgentNode.NODE_ID,
                WalkAgentNode.NODE_ID))
        .next(List.of("END"))
        .build();
  }
}
