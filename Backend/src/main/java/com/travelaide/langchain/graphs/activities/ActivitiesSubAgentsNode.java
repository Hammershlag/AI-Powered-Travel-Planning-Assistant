package com.travelaide.langchain.graphs.activities;

import com.travelaide.langchain.agents.activities.storage.ActivityAgentStore;
import com.travelaide.langchain.graphs.domainSubGraph.ActivitiesSubGraphNode;
import com.travelaide.node.state.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.RunnableConfig;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.bsc.langgraph4j.checkpoint.BaseCheckpointSaver;
import org.springframework.stereotype.Component;

@CustomLog
@Component
@RequiredArgsConstructor
public class ActivitiesSubAgentsNode extends Node
    implements AsyncNodeAction<ActivitiesSubGraph.ActivitiesSubGraphState> {

  private final ExecutorService graphExecutorService;

  public static final String NODE_ID = "activities_sub_agents";
  private final ActivityAgentStore activityAgentStore;
  private final ActivityCollectorNode activityCollectorNode;
  private final NodeInformationStore nodeInformationStore;
  private final BaseCheckpointSaver checkpointSaver;

  @Override
  public CompletableFuture<Map<String, Object>> apply(
      ActivitiesSubGraph.ActivitiesSubGraphState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          System.out.println("--- ActivitiesSubAgentsNode started ---");
          nodeInformationStore.updateNodeInformation(
              ActivitiesSubAgentsNode.NODE_ID, com.travelaide.node.state.NodeState.RUNNING);

          Map<String, Object> initialData = new HashMap<>();
          initialData.put(
              ActivitiesSubAgentsGraph.ActivitiesSubAgentGraphState.GENERAL_PREFERENCES_KEY,
              state.getGeneralPreferences());

          var conversationId = state.getConversationId();
          initialData.put(
              ActivitiesSubAgentsGraph.ActivitiesSubAgentGraphState.ACTIVITIES_PREFERENCES_KEY,
              state.getActivitiesPreferences());
          initialData.put(
              ActivitiesSubAgentsGraph.ActivitiesSubAgentGraphState.CONVERSATION_ID_KEY,
              List.of(conversationId));
          CompiledGraph<ActivitiesSubAgentsGraph.ActivitiesSubAgentGraphState> graph;
          try {
            graph =
                new ActivitiesSubAgentsGraph()
                    .activitiesSubAgentsGraph(
                        graphExecutorService,
                        activityAgentStore,
                        activityCollectorNode,
                        state.getActivityAgents(),
                        nodeInformationStore,
                        checkpointSaver);
          } catch (GraphStateException e) {
            throw new RuntimeException(e);
          }
          RunnableConfig config = RunnableConfig.builder().threadId(conversationId).build();
          var activitySubAgentsState = graph.invoke(initialData, config).orElseThrow();
          System.out.println("--- ActivitiesSubAgentsNode finished ---");
          nodeInformationStore.updateNodeInformation(
              ActivitiesSubAgentsNode.NODE_ID, NodeState.COMPLETED);

          return Map.of(
              ActivitiesSubGraph.ActivitiesSubGraphState.ACTIVITIES_KEY,
              activitySubAgentsState.getActivitiesResponse());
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
        .name("Activities Sub-Agents Node")
        .description("Node to handle sub-agents for activities")
        .type(NodeType.GRAPH)
        .parentNodeId(ActivitiesSubGraphNode.NODE_ID)
        .prev(List.of(ActivityClassifierNode.NODE_ID))
        .next(List.of("END"))
        .build();
  }
}
