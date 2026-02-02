package com.travelaide.langchain.graphs.negotiations.ranking;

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
public class RankingCollectorNode extends Node
    implements AsyncNodeAction<NegotiationsSubGraph.NegotiationsState> {

  public static final String NODE_ID = "ranking_collector_node";
  private final NodeInformationStore nodeInformationStore;
  private final ExecutorService graphExecutorService;

  @Override
  public CompletableFuture<Map<String, Object>> apply(
      NegotiationsSubGraph.NegotiationsState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          log.info("[{}] Collecting rankings...", NODE_ID);
          nodeInformationStore.updateNodeInformation(getNodeId(), NodeState.RUNNING);

          if (state.getAccommodationRankingResponse() == null) {
            log.error(
                "[{}] Missing Accommodation Ranking Response! Check previous node logs.", NODE_ID);
          } else {
            log.debug("[{}] Accommodation Rankings present.", NODE_ID);
          }

          if (state.getActivityRankingResponse() == null) {
            log.error("[{}] Missing Activity Ranking Response! Check previous node logs.", NODE_ID);
          } else {
            log.debug("[{}] Activity Rankings present.", NODE_ID);
          }

          if (state.getTransportationRankingResponse() == null) {
            log.error(
                "[{}] Missing Transportation Ranking Response! Check previous node logs.", NODE_ID);
          } else {
            log.debug("[{}] Transportation Rankings present.", NODE_ID);
          }

          nodeInformationStore.updateNodeInformation(getNodeId(), NodeState.COMPLETED);
          return Map.of();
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
        .name("Ranking Collector")
        .description("Aggregates ranked options from all domains.")
        .parentNodeId(NegotiationsSubGraphNode.NODE_ID)
        .prev(
            List.of(
                AccommodationDomainRankingNode.NODE_ID,
                ActivityDomainRankingNode.NODE_ID,
                TransportationDomainRankingNode.NODE_ID))
        .next(List.of(MediatorNode.NODE_ID))
        .build();
  }
}
