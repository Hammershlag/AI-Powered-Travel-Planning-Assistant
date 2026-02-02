package com.travelaide.langchain.graphs.negotiations.acceptation;

import com.travelaide.langchain.agents.domain.DomainEvaluationResponse;
import com.travelaide.langchain.agents.domain.DomainWorkMode;
import com.travelaide.langchain.agents.transportation.domain.TransportationDomainAgent;
import com.travelaide.langchain.graphs.domainSubGraph.NegotiationsSubGraphNode;
import com.travelaide.langchain.graphs.negotiations.MediatorNode;
import com.travelaide.langchain.graphs.negotiations.NegotiationsSubGraph;
import com.travelaide.node.state.Node;
import com.travelaide.node.state.NodeInformation;
import com.travelaide.node.state.NodeInformationStore;
import com.travelaide.node.state.NodeState;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

@CustomLog
@Component
@RequiredArgsConstructor
public class TransportationDomainItineraryAcceptationNode extends Node
    implements AsyncNodeAction<NegotiationsSubGraph.NegotiationsState> {

  public static final String NODE_ID = "transportation_domain_itinerary_acceptation_node";
  private final NodeInformationStore nodeInformationStore;
  private final TransportationDomainAgent transportationDomainAgent;
  private final ExecutorService executorService;

  @Override
  public CompletableFuture<Map<String, Object>> apply(
      NegotiationsSubGraph.NegotiationsState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          log.info("[{}] Validating itinerary...", NODE_ID);
          nodeInformationStore.updateNodeInformation(getNodeId(), NodeState.RUNNING);

          Object itinerary = state.getItinerary();
          String preferences = state.getUserPreferences().toString();
          String conversationId = state.getConversationId();

          if (itinerary == null) {
            log.error("[{}] No itinerary found!", NODE_ID);
            return Map.of();
          }

          String input =
              "ITINERARY TO VALIDATE:\n" + itinerary + "\n\nUSER PREFERENCES:\n" + preferences;

          DomainEvaluationResponse response =
              transportationDomainAgent.process(conversationId, input, DomainWorkMode.ACCEPTANCE);

          log.info("[{}] Accepted: {}", NODE_ID, response.getIsAccepted());
          nodeInformationStore.updateNodeInformation(getNodeId(), NodeState.COMPLETED);

          return Map.of(
              NegotiationsSubGraph.NegotiationsState.ACCEPTANCE_TRANSPORTATION_RESPONSE_KEY,
              response);
        },
        executorService);
  }

  @Override
  public String getNodeId() {
    return NODE_ID;
  }

  public static NodeInformation getNodeInformation() {
    return NodeInformation.builder()
        .id(NODE_ID)
        .name("Transportation Itinerary Acceptation")
        .description("Accepts or rejects the transportation part of the itinerary.")
        .parentNodeId(NegotiationsSubGraphNode.NODE_ID)
        .prev(List.of(MediatorNode.NODE_ID))
        .next(List.of(AcceptationCollectorNode.NODE_ID))
        .build();
  }
}
