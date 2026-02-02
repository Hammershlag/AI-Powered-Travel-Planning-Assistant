package com.travelaide.langchain.graphs.negotiations;

import com.travelaide.langchain.agents.negotiations.MediatorAgent;
import com.travelaide.langchain.graphs.domainSubGraph.NegotiationsSubGraphNode;
import com.travelaide.langchain.graphs.negotiations.acceptation.AccommodationDomainItineraryAcceptationNode;
import com.travelaide.langchain.graphs.negotiations.acceptation.ActivityDomainItineraryAcceptationNode;
import com.travelaide.langchain.graphs.negotiations.acceptation.TransportationDomainItineraryAcceptationNode;
import com.travelaide.langchain.graphs.negotiations.ranking.RankingCollectorNode;
import com.travelaide.node.state.Node;
import com.travelaide.node.state.NodeInformation;
import com.travelaide.node.state.NodeInformationStore;
import com.travelaide.node.state.NodeState;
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
public class MediatorNode extends Node
    implements AsyncNodeAction<NegotiationsSubGraph.NegotiationsState> {

  public static final String NODE_ID = "mediator_create_itinerary";

  private final MediatorAgent mediatorAgent;
  private final NodeInformationStore nodeInformationStore;
  private final ExecutorService graphExecutorService; // Injected

  @Override
  public CompletableFuture<Map<String, Object>> apply(
      NegotiationsSubGraph.NegotiationsState state) {

    return CompletableFuture.supplyAsync(
        () -> {
          log.info("[MediatorNode:{}] Started", NODE_ID);
          nodeInformationStore.updateNodeInformation(getNodeId(), NodeState.RUNNING);

          try {
            String prompt = buildMediatorPrompt(state);
            log.info("[MediatorNode] Built Prompt: \n{}", prompt);
            var itineraryResponse = mediatorAgent.process(state.getConversationId(), prompt);

            log.info(
                "[MediatorNode:{}] Generated Itinerary with {} days",
                NODE_ID,
                itineraryResponse.getDays() != null ? itineraryResponse.getDays().size() : 0);

            nodeInformationStore.updateNodeInformation(getNodeId(), NodeState.COMPLETED);

            log.info("Itinerary: {}", itineraryResponse);

            return Map.of(NegotiationsSubGraph.NegotiationsState.ITINERARY_KEY, itineraryResponse);

          } catch (Exception e) {
            log.error("[MediatorNode:{}] Failed", NODE_ID, e);
            nodeInformationStore.updateNodeInformation(getNodeId(), NodeState.FAILED);
            throw e;
          }
        },
        graphExecutorService);
  }

  private String buildMediatorPrompt(NegotiationsSubGraph.NegotiationsState state) {
    StringBuilder promptBuilder = new StringBuilder();

    String feedback = state.getNegotiationFeedback();
    boolean isRetry = feedback != null && !feedback.isEmpty();

    if (isRetry) {
      log.info("[MediatorNode:{}] Processing Retry with feedback", NODE_ID);
      promptBuilder
          .append("### PREVIOUS ITINERARY REJECTED ###\n")
          .append(
              "The following domains have provided specific feedback on your previous attempt:\n")
          .append(feedback)
          .append("\n\n")
          .append("### PREVIOUS ITINERARY ###\n")
          .append("Please refine the following itinerary to resolve the conflicts above:\n")
          .append(state.getItinerary())
          .append("\n\n");
    } else {
      promptBuilder.append(
          "Create a new initial itinerary based on the following available options.\n");
    }

    promptBuilder
        .append("### DOMAIN RANKINGS AND OPTIONS ###\n")
        .append("Accommodation Options: ")
        .append(state.getRankedAccommodation())
        .append("\n")
        .append("Activity Options: ")
        .append(state.getRankedActivities())
        .append("\n")
        .append("Transportation Options: ")
        .append(state.getRankedTransportation())
        .append("\n\n");

    promptBuilder.append("Build a logical daily schedule ensuring all logistics make sense.");

    return promptBuilder.toString();
  }

  @Override
  public String getNodeId() {
    return NODE_ID;
  }

  public static NodeInformation getNodeInformation() {
    return NodeInformation.builder()
        .id(NODE_ID)
        .name("Mediator Agent Node")
        .description(
            "Orchestrates the creation of the itinerary structure based on domain rankings.")
        .parentNodeId(NegotiationsSubGraphNode.NODE_ID)
        .prev(List.of(RankingCollectorNode.NODE_ID))
        .next(
            List.of(
                AccommodationDomainItineraryAcceptationNode.NODE_ID,
                ActivityDomainItineraryAcceptationNode.NODE_ID,
                TransportationDomainItineraryAcceptationNode.NODE_ID))
        .build();
  }
}
