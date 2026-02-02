package com.travelaide.langchain.graphs.negotiations.acceptation;

import com.travelaide.langchain.agents.accommodation.domain.AccommodationDomainAgent;
import com.travelaide.langchain.agents.domain.DomainEvaluationResponse;
import com.travelaide.langchain.agents.domain.DomainWorkMode;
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
public class AccommodationDomainItineraryAcceptationNode extends Node
    implements AsyncNodeAction<NegotiationsSubGraph.NegotiationsState> {

  public static final String NODE_ID = "accommodation_domain_itinerary_acceptation_node";
  private final NodeInformationStore nodeInformationStore;
  private final AccommodationDomainAgent accommodationDomainAgent;
  private final ExecutorService graphExecutorService;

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
            log.error("[{}] No itinerary found to validate!", NODE_ID);
            nodeInformationStore.updateNodeInformation(getNodeId(), NodeState.FAILED);
            return Map.of();
          }

          log.debug("[{}] validating itinerary: {}", NODE_ID, itinerary);

          String input =
              "ITINERARY TO VALIDATE:\n" + itinerary + "\n\nUSER PREFERENCES:\n" + preferences;

          try {
            DomainEvaluationResponse response =
                accommodationDomainAgent.process(conversationId, input, DomainWorkMode.ACCEPTANCE);

            log.info(
                "[{}] Accepted: {}, Feedback: {}",
                NODE_ID,
                response.getIsAccepted(),
                response.getFeedback());
            nodeInformationStore.updateNodeInformation(getNodeId(), NodeState.COMPLETED);

            return Map.of(
                NegotiationsSubGraph.NegotiationsState.ACCEPTANCE_ACCOMMODATION_RESPONSE_KEY,
                response);
          } catch (Exception e) {
            log.error("[{}] Agent processing failed", NODE_ID, e);
            throw e;
          }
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
        .name("Accommodation Itinerary Acceptation")
        .description("Accepts or rejects the accommodation part of the itinerary.")
        .parentNodeId(NegotiationsSubGraphNode.NODE_ID)
        .prev(List.of(MediatorNode.NODE_ID))
        .next(List.of(AcceptationCollectorNode.NODE_ID))
        .build();
  }
}
