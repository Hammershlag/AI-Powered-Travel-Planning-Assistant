package com.travelaide.langchain.graphs.domainSubGraph;

import com.travelaide.langchain.graphs.MockProperties;
import com.travelaide.langchain.graphs.accommodation.AccommodationSubGraph;
import com.travelaide.langchain.graphs.main.DomainsSubGraphNode;
import com.travelaide.node.state.*;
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
public class AccommodationSubGraphNode extends Node
    implements AsyncNodeAction<DomainsSubGraph.DomainSubGraphState> {
  private final ExecutorService graphExecutorService;
  public static final String NODE_ID = "accommodation_subgraph";
  private final CompiledGraph<AccommodationSubGraph.AccommodationSubGraphState>
      accommodationSubGraph;
  private final NodeInformationStore nodeInformationStore;
  private final MockProperties mockProperties;

  @Override
  public CompletableFuture<Map<String, Object>> apply(DomainsSubGraph.DomainSubGraphState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          if (mockProperties.isAccommodationEnabled()) {
            log.info("--- AccommodationSubGraphNode mocked response ---");
            return Map.of(
                DomainsSubGraph.DomainSubGraphState.ACCOMMODATION_RESPONSE_KEY,
                List.of("Mocked accommodation response"));
          }

          log.info("--- AccommodationSubGraphNode started ---");
          nodeInformationStore.updateNodeInformation(
              AccommodationSubGraphNode.NODE_ID, NodeState.RUNNING);
          var conversationId = state.getConversationId();
          Map<String, Object> initialData =
              Map.of(
                  AccommodationSubGraph.AccommodationSubGraphState.ACCOMMODATION_PREFERENCES_KEY,
                  state.getAccommodationPreferences(),
                  AccommodationSubGraph.AccommodationSubGraphState.GENERAL_PREFERENCES_KEY,
                  state.getGeneralPreferences(),
                  AccommodationSubGraph.AccommodationSubGraphState.CONVERSATION_ID_KEY,
                  List.of(state.getConversationId()));
          RunnableConfig config = RunnableConfig.builder().threadId(conversationId).build();
          var accommodationState = accommodationSubGraph.invoke(initialData, config).orElseThrow();
          log.info("--- AccommodationSubGraphNode finished ---");
          nodeInformationStore.updateNodeInformation(
              AccommodationSubGraphNode.NODE_ID, NodeState.COMPLETED);

          return Map.of(
              DomainsSubGraph.DomainSubGraphState.ACCOMMODATION_RESPONSE_KEY,
              List.of(accommodationState.getAccommodationResponse()));
        },
        graphExecutorService);
  }

  public static NodeInformation getNodeInformation() {
    return NodeInformation.builder()
        .id(NODE_ID)
        .name("Accommodation SubGraph Node")
        .description("Processes accommodation preferences using the Accommodation SubGraph.")
        .type(NodeType.GRAPH)
        .parentNodeId(DomainsSubGraphNode.NODE_ID)
        .prev(List.of("START"))
        .next(List.of(DomainResponseCollectorNode.NODE_ID))
        .build();
  }

  @Override
  public String getNodeId() {
    return NODE_ID;
  }
}
