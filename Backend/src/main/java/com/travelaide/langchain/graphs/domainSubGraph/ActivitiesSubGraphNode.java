package com.travelaide.langchain.graphs.domainSubGraph;

import com.travelaide.langchain.agents.activities.ActivityAgentTemplate;
import com.travelaide.langchain.agents.activities.ActivityResponse;
import com.travelaide.langchain.agents.activities.storage.ActivityAgentStore;
import com.travelaide.langchain.graphs.MockProperties;
import com.travelaide.langchain.graphs.activities.ActivitiesSubGraph;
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

@CustomLog
@Component
@RequiredArgsConstructor
public class ActivitiesSubGraphNode extends Node
    implements AsyncNodeAction<DomainsSubGraph.DomainSubGraphState> {
  private final ExecutorService graphExecutorService;
  private final ActivityAgentStore activityAgentStore;
  public static final String NODE_ID = "activities_subgraph";
  private final NodeInformationStore nodeInformationStore;
  private final CompiledGraph<ActivitiesSubGraph.ActivitiesSubGraphState> activitiesSubGraph;
  private final MockProperties mockProperties;

  @Override
  public CompletableFuture<Map<String, Object>> apply(DomainsSubGraph.DomainSubGraphState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          if (mockProperties.isActivitiesEnabled()) {
            log.info("[ActivitiesSubGraph] Mocked response enabled");
            return Map.of(
                DomainsSubGraph.DomainSubGraphState.ACTIVITIES_RESPONSE_KEY,
                List.of("Mocked activities response"));
          }

          log.info("[ActivitiesSubGraph] Started");
          nodeInformationStore.updateNodeInformation(
              ActivitiesSubGraphNode.NODE_ID, NodeState.RUNNING);

          var conversationId = state.getConversationId();
          Map<String, Object> initialData =
              Map.of(
                  ActivitiesSubGraph.ActivitiesSubGraphState.ACTIVITIES_PREFERENCES_KEY,
                  state.getActivityPreferences(),
                  ActivitiesSubGraph.ActivitiesSubGraphState.GENERAL_PREFERENCES_KEY,
                  state.getGeneralPreferences(),
                  DomainsSubGraph.DomainSubGraphState.CONVERSATION_ID_KEY,
                  List.of(conversationId));

          RunnableConfig config = RunnableConfig.builder().threadId(conversationId).build();
          var activitiesState = activitiesSubGraph.invoke(initialData, config).orElseThrow();

          return Map.of(
              DomainsSubGraph.DomainSubGraphState.ACTIVITIES_RESPONSE_KEY,
              activitiesState.getActivitiesResponse());
        },
        graphExecutorService);
  }

  public static NodeInformation getNodeInformation() {
    return NodeInformation.builder()
        .id(NODE_ID)
        .name("Activities SubGraph Node")
        .description(
            "Executes activity agents to gather activity options based on user preferences.")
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
