package com.travelaide.langchain.graphs.domainSubGraph;

import com.travelaide.langchain.graphs.main.DomainsSubGraphNode;
import com.travelaide.langchain.graphs.negotiations.NegotiationsSubGraph;
import com.travelaide.node.state.*;
import com.travelaide.utils.jsonschema.JsonParsableMap;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.RunnableConfig;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.springframework.stereotype.Component;

@Component
@CustomLog
@RequiredArgsConstructor
public class NegotiationsSubGraphNode extends Node
    implements AsyncNodeAction<DomainsSubGraph.DomainSubGraphState> {

  private final ExecutorService graphExecutorService;
  public static final String NODE_ID = "negotiations_subgraph";
  private final CompiledGraph<NegotiationsSubGraph.NegotiationsState> negotiationsSubGraph;
  private final NodeInformationStore nodeInformationStore;

  @Override
  public CompletableFuture<Map<String, Object>> apply(DomainsSubGraph.DomainSubGraphState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          log.info("--- NegotiationsSubGraphNode started ---");
          nodeInformationStore.updateNodeInformation(
              NegotiationsSubGraphNode.NODE_ID, NodeState.RUNNING);

          try {
            String conversationId = state.getConversationId();

            // Prepare initial data for the Negotiations SubGraph with separate keys
            Map<String, Object> initialData = new HashMap<>();

            initialData.put(
                NegotiationsSubGraph.NegotiationsState.CONVERSATION_ID_KEY,
                List.of(conversationId));

            if (state.getAccommodationResponse() != null) {
              initialData.put(
                  NegotiationsSubGraph.NegotiationsState.RAW_ACCOMMODATION_KEY,
                  List.of(state.getAccommodationResponse()));
            }

            if (state.getActivityResponse() != null) {
              initialData.put(
                  NegotiationsSubGraph.NegotiationsState.RAW_ACTIVITIES_KEY,
                  List.of(state.getActivityResponse()));
            }

            if (state.getTransportationResponse() != null) {
              initialData.put(
                  NegotiationsSubGraph.NegotiationsState.RAW_TRANSPORTATION_KEY,
                  List.of(state.getTransportationResponse()));
            }

            JsonParsableMap activityPrefs = safelyCast(state.getActivityPreferences());
            JsonParsableMap accomPrefs = safelyCast(state.getAccommodationPreferences());
            JsonParsableMap transPrefs = safelyCast(state.getTransportationPreferences());
            JsonParsableMap generalPrefs = safelyCast(state.getGeneralPreferences());

            JsonParsableMap mergedPreferences =
                mergeUniquePreferences(generalPrefs, accomPrefs, activityPrefs, transPrefs);

            initialData.put(
                NegotiationsSubGraph.NegotiationsState.USER_PREFERENCES_KEY,
                List.of(mergedPreferences));
            log.info("Invoking Negotiations SubGraph with keys: {}", initialData.keySet());

            RunnableConfig config = RunnableConfig.builder().threadId(conversationId).build();
            var negotiationsState = negotiationsSubGraph.invoke(initialData, config).orElseThrow();

            log.info("--- NegotiationsSubGraphNode finished ---");
            nodeInformationStore.updateNodeInformation(
                NegotiationsSubGraphNode.NODE_ID, NodeState.COMPLETED);

            Object finalItinerary = negotiationsState.getNarratedItinerary();

            if (finalItinerary == null) {
              log.warn("Narrated itinerary missing, falling back to draft itinerary.");
              finalItinerary = negotiationsState.getItinerary();
            }

            if (finalItinerary == null) {
              throw new RuntimeException(
                  "Negotiations SubGraph finished but returned no itinerary (neither narrated nor draft).");
            }

            return Map.of(
                DomainsSubGraph.DomainSubGraphState.ITINERARY_KEY, List.of(finalItinerary));
          } catch (Exception e) {
            log.error("Error executing NegotiationsSubGraph", e);
            nodeInformationStore.updateNodeInformation(
                NegotiationsSubGraphNode.NODE_ID, NodeState.FAILED);
            throw new RuntimeException("Failed to execute Negotiations SubGraph", e);
          }
        },
        graphExecutorService);
  }

  private JsonParsableMap safelyCast(Object obj) {
    if (obj instanceof JsonParsableMap) {
      return (JsonParsableMap) obj;
    }
    return null;
  }

  private JsonParsableMap mergeUniquePreferences(JsonParsableMap... maps) {
    Map<String, String> distinctEntries = new LinkedHashMap<>();

    for (JsonParsableMap map : maps) {
      if (map != null && map.getEntries() != null) {
        for (JsonParsableMap.Entry entry : map.getEntries()) {
          if (entry.getKey() != null) {
            distinctEntries.put(entry.getKey(), entry.getValue());
          }
        }
      }
    }

    List<JsonParsableMap.Entry> entryList = new ArrayList<>();
    for (Map.Entry<String, String> e : distinctEntries.entrySet()) {
      entryList.add(new JsonParsableMap.Entry(e.getKey(), e.getValue()));
    }

    return new JsonParsableMap(entryList);
  }

  public static NodeInformation getNodeInformation() {
    return NodeInformation.builder()
        .id(NODE_ID)
        .name("Negotiations SubGraph Node")
        .description(
            "Handles negotiations between different domain responses to create a cohesive itinerary.")
        .type(NodeType.GRAPH)
        .parentNodeId(DomainsSubGraphNode.NODE_ID)
        .prev(List.of(DomainResponseCollectorNode.NODE_ID))
        .next(List.of("END"))
        .build();
  }

  @Override
  public String getNodeId() {
    return NODE_ID;
  }
}
