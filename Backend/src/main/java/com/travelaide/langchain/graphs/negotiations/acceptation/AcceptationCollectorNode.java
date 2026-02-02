package com.travelaide.langchain.graphs.negotiations.acceptation;

import com.travelaide.langchain.agents.domain.DomainEvaluationResponse;
import com.travelaide.langchain.graphs.domainSubGraph.NegotiationsSubGraphNode;
import com.travelaide.langchain.graphs.negotiations.ItineraryNarrationNode;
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
public class AcceptationCollectorNode extends Node
    implements AsyncNodeAction<NegotiationsSubGraph.NegotiationsState> {

  public static final String NODE_ID = "acceptation_collector_node";
  private final NodeInformationStore nodeInformationStore;
  private final ExecutorService graphExecutorService;

  //todo check if w just acceept even if they dont acceept
  @Override
  public CompletableFuture<Map<String, Object>> apply(
      NegotiationsSubGraph.NegotiationsState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          log.info("[{}] Aggregating acceptation results...", NODE_ID);
          nodeInformationStore.updateNodeInformation(getNodeId(), NodeState.RUNNING);

          DomainEvaluationResponse accRes = state.getAccommodationAcceptanceResponse();
          DomainEvaluationResponse actRes = state.getActivityAcceptanceResponse();
          DomainEvaluationResponse transRes = state.getTransportationAcceptanceResponse();

          log.debug(
              "[AcceptationCollectorNode] Raw Responses - Acc: {}, Act: {}, Trans: {}",
              accRes != null ? accRes.getIsAccepted() : "NULL",
              actRes != null ? actRes.getIsAccepted() : "NULL",
              transRes != null ? transRes.getIsAccepted() : "NULL");

          StringBuilder consolidatedFeedback = new StringBuilder();
          boolean allAccepted = true;

          if (accRes != null && Boolean.FALSE.equals(accRes.getIsAccepted())) {
            allAccepted = false;
            log.info("[{}] Accommodation rejected: {}", NODE_ID, accRes.getFeedback());
            consolidatedFeedback
                .append("[ACCOMMODATION FEEDBACK]: ")
                .append(accRes.getFeedback())
                .append(" Suggestion: ")
                .append(accRes.getModificationSuggestions())
                .append("\n");
          }

          if (actRes != null && Boolean.FALSE.equals(actRes.getIsAccepted())) {
            allAccepted = false;
            log.info("[{}] Activity rejected: {}", NODE_ID, actRes.getFeedback());
            consolidatedFeedback
                .append("[ACTIVITY FEEDBACK]: ")
                .append(actRes.getFeedback())
                .append(" Suggestion: ")
                .append(actRes.getModificationSuggestions())
                .append("\n");
          }

          if (transRes != null && Boolean.FALSE.equals(transRes.getIsAccepted())) {
            allAccepted = false;
            log.info("[{}] Transportation rejected: {}", NODE_ID, transRes.getFeedback());
            consolidatedFeedback
                .append("[TRANSPORTATION FEEDBACK]: ")
                .append(transRes.getFeedback())
                .append(" Suggestion: ")
                .append(transRes.getModificationSuggestions())
                .append("\n");
          }

          log.info("[{}] All Accepted: {}", NODE_ID, allAccepted);

          nodeInformationStore.updateNodeInformation(getNodeId(), NodeState.COMPLETED);

          String feedbackResult = allAccepted ? "accepted" : consolidatedFeedback.toString();
          return Map.of(
              NegotiationsSubGraph.NegotiationsState.NEGOTIATION_FEEDBACK_KEY, feedbackResult);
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
        .name("Acceptation Collector")
        .description("Aggregates acceptation results from all domains.")
        .parentNodeId(NegotiationsSubGraphNode.NODE_ID)
        .prev(
            List.of(
                AccommodationDomainItineraryAcceptationNode.NODE_ID,
                ActivityDomainItineraryAcceptationNode.NODE_ID,
                TransportationDomainItineraryAcceptationNode.NODE_ID))
        .next(List.of(ItineraryNarrationNode.NODE_ID))
        .build();
  }
}
