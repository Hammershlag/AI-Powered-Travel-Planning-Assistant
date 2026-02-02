package com.travelaide.langchain.graphs.domainSubGraph;

import com.travelaide.langchain.graphs.activities.ActivitiesSubAgentsNode;
import com.travelaide.langchain.graphs.main.DomainsSubGraphNode;
import com.travelaide.node.state.*;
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
public class DomainResponseCollectorNode extends Node
    implements AsyncNodeAction<DomainsSubGraph.DomainSubGraphState> {
  private final ExecutorService graphExecutorService;
  public static final String NODE_ID = "domain_response_collector_node";
  private final NodeInformationStore nodeInformationStore;

  @Override
  public CompletableFuture<Map<String, Object>> apply(DomainsSubGraph.DomainSubGraphState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          nodeInformationStore.updateNodeInformation(
              DomainResponseCollectorNode.NODE_ID, NodeState.RUNNING);
          var accommodationResponse = state.getAccommodationResponse();
          var activityResponse = state.getActivityResponse();
          var transportationResponse = state.getTransportationResponse();
          log.info("--- Collecting results from all domain subgraphs ---");
          log.info("Accommodation: {}", accommodationResponse);
          log.info("Activities: {}", activityResponse);
          log.info("Transportation: {}", transportationResponse);
          log.info("--- All domain subgraphs completed ---");
          nodeInformationStore.updateNodeInformation(
              DomainResponseCollectorNode.NODE_ID, NodeState.COMPLETED);
          return Map.of(
              DomainsSubGraph.DomainSubGraphState.ACTIVITIES_RESPONSE_KEY,
              activityResponse,
              DomainsSubGraph.DomainSubGraphState.ACCOMMODATION_RESPONSE_KEY,
              accommodationResponse,
              DomainsSubGraph.DomainSubGraphState.TRANSPORTATION_RESPONSE_KEY,
              transportationResponse);
        },
        graphExecutorService);
  }

  public static NodeInformation getNodeInformation() {
    return NodeInformation.builder()
        .id(NODE_ID)
        .name("Domain Response Collector Node")
        .description("Collects and logs responses from all domain subgraphs.")
        .type(NodeType.NODE)
        .parentNodeId(DomainsSubGraphNode.NODE_ID)
        .prev(
            List.of(
                AccommodationSubGraphNode.NODE_ID,
                ActivitiesSubAgentsNode.NODE_ID,
                TransportationSubGraphNode.NODE_ID))
        .next(List.of(NegotiationsSubGraphNode.NODE_ID))
        .build();
  }

  @Override
  public String getNodeId() {
    return NODE_ID;
  }
}
