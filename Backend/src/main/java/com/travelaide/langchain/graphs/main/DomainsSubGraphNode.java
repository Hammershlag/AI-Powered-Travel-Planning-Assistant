package com.travelaide.langchain.graphs.main;

import com.travelaide.langchain.agents.coordinator.CoordinatorResponse;
import com.travelaide.langchain.graphs.MockProperties;
import com.travelaide.langchain.graphs.domainSubGraph.DomainsSubGraph;
import com.travelaide.node.state.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
public class DomainsSubGraphNode extends Node implements AsyncNodeAction<MainGraph.MainState> {
  private final ExecutorService graphExecutorService;
  public static final String NODE_ID = "domains_subgraph";
  private final CompiledGraph<DomainsSubGraph.DomainSubGraphState> domainsSubGraph;
  private final NodeInformationStore nodeInformationStore;
  private final MockProperties mockProperties;

  @Override
  public CompletableFuture<Map<String, Object>> apply(MainGraph.MainState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          log.info("--- DomainSubGraphNode started ---");
          nodeInformationStore.updateNodeInformation(
              DomainsSubGraphNode.NODE_ID, NodeState.RUNNING);
          var conversationId = state.getConversationId();
          log.info("[DomainSubGraphNode] conversationId: {}", conversationId);

          var coordinatorResponse = state.getCoordinatorResponse();
          RunnableConfig config = RunnableConfig.builder().threadId(conversationId).build();
          Map<String, Object> initialData;
          if (mockProperties.isSkipToNegotiationsEnabled()) {
            initialData = new HashMap<>();
          } else initialData = getStringObjectMap(coordinatorResponse, conversationId);
          var domainState = domainsSubGraph.invoke(initialData, config).orElseThrow();
          System.out.println("--- DomainSubGraphNode finished ---");
          nodeInformationStore.updateNodeInformation(
              DomainsSubGraphNode.NODE_ID, NodeState.COMPLETED);

          return Map.of(
              MainGraph.MainState.FINAL_RESPONSE_KEY, List.of(domainState.getItinerary()));
        },
        graphExecutorService);
  }

  private static Map<String, Object> getStringObjectMap(
      CoordinatorResponse coordinatorResponse, String conversationId) {
    var activityPreferences = coordinatorResponse.getActivitiesPreferences();
    var accommodationPreferences = coordinatorResponse.getAccommodationPreferences();
    var transportationPreferences = coordinatorResponse.getTransportationPreferences();
    var generalPreferences = coordinatorResponse.getGeneralContext();
    return Map.of(
        DomainsSubGraph.DomainSubGraphState.USER_ACTIVITIES_PREFERENCES_KEY,
        List.of(activityPreferences),
        DomainsSubGraph.DomainSubGraphState.USER_ACCOMMODATION_PREFERENCES_KEY,
        List.of(accommodationPreferences),
        DomainsSubGraph.DomainSubGraphState.USER_TRANSPORTATION_PREFERENCES_KEY,
        List.of(transportationPreferences),
        DomainsSubGraph.DomainSubGraphState.USER_GENERAL_PREFERENCES_KEY,
        List.of(generalPreferences),
        DomainsSubGraph.DomainSubGraphState.CONVERSATION_ID_KEY,
        List.of(conversationId));
  }

  @Override
  public String getNodeId() {
    return NODE_ID;
  }

  public static NodeInformation getNodeInformation() {
    return NodeInformation.builder()
        .id(NODE_ID)
        .name("Domains SubGraph Node")
        .description(
            "Executes the Domains SubGraph to generate itinerary based on user preferences.")
        .type(NodeType.GRAPH)
        .prev(List.of(CoordinatorNode.NODE_ID))
        .next(List.of("END"))
        .build();
  }
}
