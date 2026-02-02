package com.travelaide.langchain.graphs.main;

import com.travelaide.langchain.agents.coordinator.CoordinatorResponse;
import com.travelaide.langchain.preferences.Preference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import lombok.CustomLog;
import org.bsc.langgraph4j.CompileConfig;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.checkpoint.BaseCheckpointSaver;
import org.bsc.langgraph4j.state.AgentState;
import org.bsc.langgraph4j.state.Channel;
import org.bsc.langgraph4j.state.Channels;

@CustomLog
public class MainGraph {

  public CompiledGraph<MainState> mainGraphConfiguration(
      ExecutorService graphExecutorService,
      AssistantNode assistantNode,
      PreferenceNode preferencesNode,
      CoordinatorNode coordinatorNode,
      DomainsSubGraphNode domainsSubGraphNode,
      BaseCheckpointSaver checkpointSaver)
      throws GraphStateException {

    StateGraph<MainState> graphBuilder = new StateGraph<>(MainState.SCHEMA, MainState::new);

    graphBuilder.addNode(AssistantNode.NODE_ID, assistantNode);
    graphBuilder.addNode(PreferenceNode.NODE_ID, preferencesNode);

    graphBuilder.addNode(CoordinatorNode.NODE_ID, coordinatorNode);
    graphBuilder.addNode(DomainsSubGraphNode.NODE_ID, domainsSubGraphNode);

    graphBuilder.addEdge(StateGraph.START, AssistantNode.NODE_ID);
    graphBuilder.addEdge(AssistantNode.NODE_ID, PreferenceNode.NODE_ID);

    graphBuilder.addConditionalEdges(
        PreferenceNode.NODE_ID,
        state ->
            CompletableFuture.supplyAsync(
                () -> {
                  boolean done = state.isAssistantDone();
                  String edgeKey = !done ? "endPath" : "coordinatorPath";
                  log.info(
                      "[Graph] PreferenceNode finished. isAssistantDone={} -> taking edge '{}'",
                      done,
                      edgeKey);
                  return edgeKey;
                },
                graphExecutorService),
        Map.of(
            "coordinatorPath", CoordinatorNode.NODE_ID,
            "endPath", StateGraph.END));

    graphBuilder.addEdge(CoordinatorNode.NODE_ID, DomainsSubGraphNode.NODE_ID);
    graphBuilder.addEdge(DomainsSubGraphNode.NODE_ID, StateGraph.END);

    return graphBuilder.compile(CompileConfig.builder().checkpointSaver(checkpointSaver).build());
  }

  public static class MainState extends AgentState {

    public static final String CONVERSATION_ID_KEY = "conversation_id";
    public static final String USER_INPUT_KEY = "user_input";
    public static final String ASSISTANT_RESPONSE_KEY = "assistant_response";
    public static final String PREFERENCE_RESPONSE_KEY = "preference_response";
    public static final String ASSISTANT_DONE_KEY = "assistant_done";
    public static final String COORDINATOR_RESPONSE_KEY = "coordinator_response";
    public static final String FINAL_RESPONSE_KEY = "final_response";

    public static final Map<String, Channel<?>> SCHEMA =
        Map.ofEntries(
            Map.entry(CONVERSATION_ID_KEY, Channels.appender(ArrayList::new)),
            Map.entry(USER_INPUT_KEY, Channels.appender(ArrayList::new)),
            Map.entry(ASSISTANT_RESPONSE_KEY, Channels.appender(ArrayList::new)),
            Map.entry(PREFERENCE_RESPONSE_KEY, Channels.appender(ArrayList::new)),
            Map.entry(ASSISTANT_DONE_KEY, Channels.appender(ArrayList::new)),
            Map.entry(COORDINATOR_RESPONSE_KEY, Channels.appender(ArrayList::new)),
            Map.entry(FINAL_RESPONSE_KEY, Channels.appender(ArrayList::new)));

    public String getConversationId() {
      List<String> convoIds = this.<List<String>>value(CONVERSATION_ID_KEY).orElse(List.of());
      if (convoIds.isEmpty()) {
        return "";
      }
      return convoIds.getLast();
    }

    public String getInput() {
      List<String> inputs = this.<List<String>>value(USER_INPUT_KEY).orElse(List.of());
      if (inputs.isEmpty()) {
        return "";
      }
      return inputs.getLast();
    }

    public Object getAssistantResponse() {
      List<Object> responses = this.<List<Object>>value(ASSISTANT_RESPONSE_KEY).orElse(List.of());
      if (responses.isEmpty()) {
        return null;
      }
      return responses.getLast();
    }

    @SuppressWarnings("unchecked")
    public List<Preference> getPreferences() {
      List<Object> responses = this.<List<Object>>value(PREFERENCE_RESPONSE_KEY).orElse(List.of());
      if (responses.isEmpty()) {
        return null;
      }
      return (List<Preference>) responses.getLast();
    }

    public boolean isAssistantDone() {
      List<Boolean> doneList = this.<List<Boolean>>value(ASSISTANT_DONE_KEY).orElse(List.of());
      log.warn(doneList.toString());
      if (doneList.isEmpty()) {
        return false;
      }
      return doneList.getLast();
    }

    public CoordinatorResponse getCoordinatorResponse() {
      List<CoordinatorResponse> responses =
          this.<List<CoordinatorResponse>>value(COORDINATOR_RESPONSE_KEY).orElse(List.of());
      if (responses.isEmpty()) {
        return null;
      }
      return responses.getLast();
    }

    public Object getFinalResponse() {
      List<Object> responses = this.<List<Object>>value(FINAL_RESPONSE_KEY).orElse(List.of());
      if (responses.isEmpty()) {
        return null;
      }
      return responses.getLast();
    }

    public MainState(Map<String, Object> initData) {
      super(initData);
    }
  }
}
