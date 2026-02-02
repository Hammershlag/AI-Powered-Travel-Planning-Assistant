package com.travelaide.langchain.graphs.accommodation;

import com.travelaide.langchain.graphs.domainSubGraph.AccommodationSubGraphNode;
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
public class AccommodationDomainSplitPreferencesNode extends Node
    implements AsyncNodeAction<AccommodationSubGraph.AccommodationSubGraphState> {

  private final ExecutorService graphExecutorService;

  public static final String NODE_ID = "accommodation_split_preferences_node";
  private final NodeInformationStore nodeInformationStore;

  @Override
  public CompletableFuture<Map<String, Object>> apply(
      AccommodationSubGraph.AccommodationSubGraphState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          log.info("[AccommodationSplitPreferencesNode] Splitting preferences");
          nodeInformationStore.updateNodeInformation(
              AccommodationDomainSplitPreferencesNode.NODE_ID, NodeState.RUNNING);

          log.info(
              "[AccommodationSplitPreferencesNode] General Prefs: {}",
              state.getGeneralPreferences());
          log.info(
              "[AccommodationSplitPreferencesNode] Hotel Prefs: {}",
              state.getAccommodationPreferences());

          Map<String, Object> splitPreferences = new HashMap<>();

          String combinedPreferences =
              "General Trip Preferences: "
                  + state.getGeneralPreferences().toString()
                  + "; Specific Hotel Preferences: "
                  + state.getAccommodationPreferences().toString();

          splitPreferences.put(
              AccommodationSubGraph.AccommodationSubGraphState.HOTEL_PREFERENCES_KEY,
              combinedPreferences);

          log.info(
              "[AccommodationSplitPreferencesNode] Final Combined Prefs: {}", combinedPreferences);
          nodeInformationStore.updateNodeInformation(
              AccommodationDomainSplitPreferencesNode.NODE_ID,
              com.travelaide.node.state.NodeState.COMPLETED);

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
        .name("Accommodation Split Preferences Node")
        .description("Splits accommodation-related preferences for processing.")
        .parentNodeId(AccommodationSubGraphNode.NODE_ID)
        .prev(List.of("START"))
        .next(List.of(HotelAgentNode.NODE_ID))
        .build();
  }
}
