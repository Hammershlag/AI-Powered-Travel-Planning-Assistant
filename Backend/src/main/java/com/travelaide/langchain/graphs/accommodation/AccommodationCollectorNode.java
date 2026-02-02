package com.travelaide.langchain.graphs.accommodation;

import com.travelaide.langchain.graphs.domainSubGraph.AccommodationSubGraphNode;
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
public class AccommodationCollectorNode extends Node
    implements AsyncNodeAction<AccommodationSubGraph.AccommodationSubGraphState> {

  private final ExecutorService graphExecutorService;

  public static final String NODE_ID = "accommodation_collector";
  private final NodeInformationStore nodeInformationStore;

  @Override
  public CompletableFuture<Map<String, Object>> apply(
      AccommodationSubGraph.AccommodationSubGraphState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          log.info("[AccommodationCollector] Collecting accommodation provider responses");
          nodeInformationStore.updateNodeInformation(
              AccommodationCollectorNode.NODE_ID, NodeState.RUNNING);

          JsonParsableMap aggregated = new JsonParsableMap(new ArrayList<>());

          var hotelResponses = state.getHotelResponse();
          String hotelValue = String.valueOf(hotelResponses);
          aggregated.getEntries().add(new JsonParsableMap.Entry("hotel", hotelValue));

          log.info("[AccommodationCollector] Aggregated keys: {}", aggregated);
          nodeInformationStore.updateNodeInformation(
              AccommodationCollectorNode.NODE_ID, NodeState.COMPLETED);

          return Map.of(
              AccommodationSubGraph.AccommodationSubGraphState.ACCOMMODATION_KEY, aggregated);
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
        .name("Accommodation Collector Node")
        .description("Collects accommodation provider responses.")
        .parentNodeId(AccommodationSubGraphNode.NODE_ID)
        .prev(List.of(HotelAgentNode.NODE_ID))
        .next(List.of("END"))
        .build();
  }
}
