package com.travelaide.langchain.graphs.domainSubGraph;

import com.travelaide.langchain.graphs.MockProperties;
import com.travelaide.langchain.graphs.main.DomainsSubGraphNode;
import com.travelaide.langchain.graphs.transportation.TransportationSubGraph;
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
public class TransportationSubGraphNode extends Node
    implements AsyncNodeAction<DomainsSubGraph.DomainSubGraphState> {
  private final ExecutorService graphExecutorService;
  public static final String NODE_ID = "transportation_subgraph";
  private final CompiledGraph<TransportationSubGraph.TransportationSubGraphState>
      transportationSubGraph;
  private final NodeInformationStore nodeInformationStore;
  private final MockProperties mockProperties;

  @Override
  public CompletableFuture<Map<String, Object>> apply(DomainsSubGraph.DomainSubGraphState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          if (mockProperties.isTransportationEnabled()) {
            log.info("--- TransportationSubGraphNode mocked response ---");
            return Map.of(
                DomainsSubGraph.DomainSubGraphState.TRANSPORTATION_RESPONSE_KEY,
                List.of("Mocked transportation response"));
          }

          log.info("--- TransportationSubGraphNode started ---");
          nodeInformationStore.updateNodeInformation(
              TransportationSubGraphNode.NODE_ID, NodeState.RUNNING);
          var conversationId = state.getConversationId();
          Map<String, Object> initialData =
              Map.of(
                  TransportationSubGraph.TransportationSubGraphState.TRANSPORTATION_PREFERENCES_KEY,
                  state.getTransportationPreferences(),
                  TransportationSubGraph.TransportationSubGraphState.GENERAL_PREFERENCES_KEY,
                  state.getGeneralPreferences(),
                  TransportationSubGraph.TransportationSubGraphState.CONVERSATION_ID_KEY,
                  List.of(conversationId));
          RunnableConfig config = RunnableConfig.builder().threadId(conversationId).build();
          var transportationState =
              transportationSubGraph.invoke(initialData, config).orElseThrow();
          log.info("--- TransportationSubGraphNode finished ---");
          nodeInformationStore.updateNodeInformation(
              TransportationSubGraphNode.NODE_ID, NodeState.COMPLETED);

          return Map.of(
              DomainsSubGraph.DomainSubGraphState.TRANSPORTATION_RESPONSE_KEY,
              transportationState.getTransportationResponse());
        },
        graphExecutorService);
  }

  public static NodeInformation getNodeInformation() {
    return NodeInformation.builder()
        .id(NODE_ID)
        .name("Transportation SubGraph Node")
        .description("Processes transportation preferences using the Transportation SubGraph.")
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
