package com.travelaide.langchain.graphs.accommodation;

import com.travelaide.langchain.agents.accommodation.subagents.HotelAgent;
import com.travelaide.langchain.graphs.domainSubGraph.AccommodationSubGraphNode;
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
public class HotelAgentNode extends Node
    implements AsyncNodeAction<AccommodationSubGraph.AccommodationSubGraphState> {

  private final HotelAgent hotelAgent;
  public static final String NODE_ID = "hotel";
  private final NodeInformationStore nodeInformationStore;
  private final ExecutorService graphExecutorService;

  @Override
  public CompletableFuture<Map<String, Object>> apply(
      AccommodationSubGraph.AccommodationSubGraphState state) {

    return CompletableFuture.supplyAsync(
        () -> {
          log.info("[AccommodationProvider:{}] Started", NODE_ID);
          nodeInformationStore.updateNodeInformation(NODE_ID, NodeState.RUNNING);

          if (hotelAgent == null) {
            log.warn(
                "[AccommodationProvider:{}] HotelAgent is null. Returning empty result.", NODE_ID);
            nodeInformationStore.updateNodeInformation(NODE_ID, NodeState.FAILED);
            return Map.of(
                AccommodationSubGraph.AccommodationSubGraphState.HOTEL_RESPONSE_KEY,
                Map.of(
                    "providerId", NODE_ID, "results", null, "error", "HotelAgent not initialized"));
          }

          var generalPreferences = state.getGeneralPreferences();
          var hotelPreferences = state.getHotelPreferences();

          String prompt =
              String.format(
                  "Current user hotel preferences: %s; General preferences: %s; Current date and time: %s - plan dates no older than the current date",
                  hotelPreferences.toString(),
                  generalPreferences.toString(),
                  LocalDateTime.now().toString());

          var response = hotelAgent.process(state.getConversationId(), prompt);

          log.info("[AccommodationProvider:{}] Finished", NODE_ID);
          nodeInformationStore.updateNodeInformation(NODE_ID, NodeState.COMPLETED);

          return Map.of(
              AccommodationSubGraph.AccommodationSubGraphState.HOTEL_RESPONSE_KEY,
              Map.of(
                  "providerId", NODE_ID,
                  "results", response));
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
        .name("Hotel Agent Node")
        .description("Node that processes hotel accommodation requests using HotelAgent.")
        .parentNodeId(AccommodationSubGraphNode.NODE_ID)
        .prev(List.of(AccommodationDomainSplitPreferencesNode.NODE_ID))
        .next(List.of(AccommodationCollectorNode.NODE_ID))
        .build();
  }
}
