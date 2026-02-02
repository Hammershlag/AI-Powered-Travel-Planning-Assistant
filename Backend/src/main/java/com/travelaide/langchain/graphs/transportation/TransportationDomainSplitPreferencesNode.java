package com.travelaide.langchain.graphs.transportation;

import com.travelaide.langchain.graphs.domainSubGraph.TransportationSubGraphNode;
import com.travelaide.node.state.Node;
import com.travelaide.node.state.NodeInformation;
import com.travelaide.node.state.NodeInformationStore;
import com.travelaide.node.state.NodeState;
import java.util.HashMap;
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
public class TransportationDomainSplitPreferencesNode extends Node
    implements AsyncNodeAction<TransportationSubGraph.TransportationSubGraphState> {

  private final ExecutorService graphExecutorService;

  public static final String NODE_ID = "transportation_split_preferences_node";
  private final NodeInformationStore nodeInformationStore;

  @Override
  public CompletableFuture<Map<String, Object>> apply(
      TransportationSubGraph.TransportationSubGraphState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          log.info("[TransportationDomainSplitPreferencesNode] Splitting preferences");
          nodeInformationStore.updateNodeInformation(NODE_ID, NodeState.RUNNING);

          var preferences =
              "Transportation: "
                  + state.getTransportationPreferences().toString()
                  + "; General: "
                  + state.getGeneralPreferences().toString();
          Map<String, Object> splitPreferences = new HashMap<>();
          splitPreferences.put(
              TransportationSubGraph.TransportationSubGraphState.FLIGHT_PREFERENCES_KEY,
              preferences);
          splitPreferences.put(
              TransportationSubGraph.TransportationSubGraphState.DRIVE_PREFERENCES_KEY,
              preferences);
          splitPreferences.put(
              TransportationSubGraph.TransportationSubGraphState.BICYCLE_PREFERENCES_KEY,
              preferences);
          splitPreferences.put(
              TransportationSubGraph.TransportationSubGraphState.TRANSIT_PREFERENCES_KEY,
              preferences);
          splitPreferences.put(
              TransportationSubGraph.TransportationSubGraphState.WALK_PREFERENCES_KEY, preferences);

          log.info("[TransportationDomainSplitPreferencesNode] Done splitting preferences");
          nodeInformationStore.updateNodeInformation(NODE_ID, NodeState.COMPLETED);

          return splitPreferences;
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
        .name("Transportation Split Preferences Node")
        .description(
            "Splits the general and transportation preferences for the Transportation SubGraph.")
        .parentNodeId(TransportationSubGraphNode.NODE_ID)
        .prev(List.of("START"))
        .next(
            List.of(
                BicycleAgentNode.NODE_ID,
                DriveAgentNode.NODE_ID,
                FlightAgentNode.NODE_ID,
                TransitAgentNode.NODE_ID,
                WalkAgentNode.NODE_ID))
        .build();
  }
}
