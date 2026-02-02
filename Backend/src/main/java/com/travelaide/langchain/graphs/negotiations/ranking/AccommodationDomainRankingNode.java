package com.travelaide.langchain.graphs.negotiations.ranking;

import com.travelaide.langchain.agents.accommodation.domain.AccommodationDomainAgent;
import com.travelaide.langchain.agents.domain.DomainEvaluationResponse;
import com.travelaide.langchain.agents.domain.DomainWorkMode;
import com.travelaide.langchain.graphs.domainSubGraph.NegotiationsSubGraphNode;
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
public class AccommodationDomainRankingNode extends Node
    implements AsyncNodeAction<NegotiationsSubGraph.NegotiationsState> {

  public static final String NODE_ID = "accommodation_ranking_node";
  private final AccommodationDomainAgent agent;
  private final NodeInformationStore nodeInformationStore;
  private final ExecutorService graphExecutorService;

  @Override
  public CompletableFuture<Map<String, Object>> apply(
      NegotiationsSubGraph.NegotiationsState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          log.info("[{}] Ranking started", NODE_ID);
          nodeInformationStore.updateNodeInformation(getNodeId(), NodeState.RUNNING);

          try {
            log.debug("[{}] User Preferences: {}", NODE_ID, state.getUserPreferences());
            log.debug(
                "[{}] Raw Accommodation Count: {}",
                NODE_ID,
                state.getRawAccommodation() != null
                    ? state.getRawAccommodation().toString().length()
                    : "null");

            String input =
                String.format(
                    """
                        USER PREFERENCES:
                        %s

                        AVAILABLE ACCOMMODATION:
                        %s

                        AVAILABLE ACTIVITIES:
                        %s

                        AVAILABLE TRANSPORTATION:
                        %s
                        """,
                    state.getUserPreferences(),
                    state.getRawAccommodation(),
                    state.getRawActivities(),
                    state.getRawTransportation());

            DomainEvaluationResponse response =
                agent.process(state.getConversationId(), input, DomainWorkMode.RANKING);

            log.info(
                "[{}] Ranking completed. Ranked items: {}",
                NODE_ID,
                response.getRankedAccommodations() != null
                    ? response.getRankedAccommodations().size()
                    : 0);

            log.info(
                "[{}] Ranking completed. Ranks for items: {}",
                NODE_ID,
                response.getRankedAccommodations() != null
                    ? response.getRankedAccommodations()
                    : "no ranks");

            nodeInformationStore.updateNodeInformation(getNodeId(), NodeState.COMPLETED);

            return Map.of(
                NegotiationsSubGraph.NegotiationsState.RANKING_ACCOMMODATION_RESPONSE_KEY,
                response);

          } catch (Exception e) {
            log.error("[{}] Ranking failed", NODE_ID, e);
            nodeInformationStore.updateNodeInformation(getNodeId(), NodeState.FAILED);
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
        .name("Accommodation Ranking")
        .description("Ranks available accommodation options based on user preferences.")
        .parentNodeId(NegotiationsSubGraphNode.NODE_ID)
        .prev(List.of())
        .next(List.of(RankingCollectorNode.NODE_ID))
        .build();
  }
}
