package com.travelaide.langchain.graphs.activities;

import com.travelaide.langchain.agents.activities.ActivityResponse;
import com.travelaide.langchain.agents.activities.storage.ActivityAgentStore;
import com.travelaide.node.state.NodeInformationMapper;
import com.travelaide.node.state.NodeInformationStore;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import org.bsc.langgraph4j.CompileConfig;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.checkpoint.BaseCheckpointSaver;
import org.bsc.langgraph4j.state.AgentState;
import org.bsc.langgraph4j.state.Channel;
import org.bsc.langgraph4j.state.Channels;

public class ActivitiesSubAgentsGraph {

  public CompiledGraph<ActivitiesSubAgentGraphState> activitiesSubAgentsGraph(
      ExecutorService graphExecutorService,
      ActivityAgentStore activityAgentStore,
      ActivityCollectorNode activityCollectorNode,
      List<String> agentNames,
      NodeInformationStore nodeInformationStore,
      BaseCheckpointSaver checkpointSaver)
      throws GraphStateException {

    StateGraph<ActivitiesSubAgentGraphState> graphBuilder =
        new StateGraph<>(ActivitiesSubAgentGraphState.SCHEMA, ActivitiesSubAgentGraphState::new);

    graphBuilder.addNode(ActivityCollectorNode.NODE_ID, activityCollectorNode);

    for (String agentName : agentNames) {
      var templateNode =
          new ActivityAgentTemplateNode(
              agentName, activityAgentStore, nodeInformationStore, graphExecutorService);
      nodeInformationStore.addNodeInformation(
          NodeInformationMapper.toDTO(templateNode.getNodeInformation()));
      nodeInformationStore.appendPrev(
          ActivityCollectorNode.NODE_ID, templateNode.getNodeInformation().getId());
      graphBuilder.addNode(templateNode.getNodeId(), templateNode);
      graphBuilder.addEdge(StateGraph.START, templateNode.getNodeId());
      graphBuilder.addEdge(templateNode.getNodeId(), ActivityCollectorNode.NODE_ID);
    }

    graphBuilder.addEdge(ActivityCollectorNode.NODE_ID, StateGraph.END);

    return graphBuilder.compile(CompileConfig.builder().checkpointSaver(checkpointSaver).build());
  }

  public static class ActivitiesSubAgentGraphState extends AgentState {

    public static final String CONVERSATION_ID_KEY = "conversation_id";
    public static final String GENERAL_PREFERENCES_KEY = "general_preferences";
    public static final String ACTIVITIES_PREFERENCES_KEY = "activities_preferences";
    public static final String ACTIVITY_AGENT_PREFERENCES_KEY = "activity_agent_preferences";
    public static final String ACTIVITY_RESPONSES_KEY = "activity_responses";
    public static final String ACTIVITIES_KEY = "activities";

    public static final Map<String, Channel<?>> SCHEMA =
        Map.ofEntries(
            Map.entry(CONVERSATION_ID_KEY, Channels.appender(ArrayList::new)),
            Map.entry(GENERAL_PREFERENCES_KEY, Channels.appender(ArrayList::new)),
            Map.entry(ACTIVITIES_PREFERENCES_KEY, Channels.appender(ArrayList::new)),
            Map.entry(ACTIVITY_AGENT_PREFERENCES_KEY, Channels.appender(ArrayList::new)),
            Map.entry(ACTIVITY_RESPONSES_KEY, Channels.appender(ArrayList::new)),
            Map.entry(ACTIVITIES_KEY, Channels.appender(ArrayList::new)));

    public ActivitiesSubAgentGraphState(Map<String, Object> initData) {
      super(initData);
    }

    public String getConversationId() {
      List<Object> responses = this.<List<Object>>value(CONVERSATION_ID_KEY).orElse(List.of());
      if (responses.isEmpty()) {
        return "";
      }
      return responses.getLast().toString();
    }

    public Object getGeneralPreferences() {
      return this.<Object>value(GENERAL_PREFERENCES_KEY).orElse(new Object());
    }

    public Object getActivitiesPreferences() {
      return this.<Object>value(ACTIVITIES_PREFERENCES_KEY).orElse(new ArrayList<>());
    }

    public Object getActivityAgentPreferences() {
      return this.<Object>value(ACTIVITY_AGENT_PREFERENCES_KEY).orElse(new ArrayList<>());
    }

    public Object getActivityResponses() {
      return this.<Object>value(ACTIVITY_RESPONSES_KEY).orElse(new ArrayList<>());
    }

    @SuppressWarnings("unchecked")
    public Map<String, ActivityResponse> getActivitiesResponse() {
      Object val = this.<Object>value(ACTIVITIES_KEY).orElse(null);

      if (val == null) {
        return new java.util.LinkedHashMap<>();
      }

      if (val instanceof java.util.List<?> list && !list.isEmpty()) {
        Object last = list.getLast();
        if (last instanceof Map<?, ?>) {
          return (Map<String, ActivityResponse>) last;
        }
      }

      if (val instanceof Map<?, ?>) {
        return (Map<String, ActivityResponse>) val;
      }

      return new java.util.LinkedHashMap<>();
    }
  }
}
