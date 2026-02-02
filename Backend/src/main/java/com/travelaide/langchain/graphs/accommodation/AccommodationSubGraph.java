package com.travelaide.langchain.graphs.accommodation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
public class AccommodationSubGraph {

  public CompiledGraph<AccommodationSubGraphState> accommodationSubGraph(
      ExecutorService graphExecutorService,
      HotelAgentNode hotelAgentNode,
      AccommodationCollectorNode accommodationCollectorNode,
      AccommodationDomainSplitPreferencesNode accommodationDomainSplitPreferencesNode,
      BaseCheckpointSaver checkpointSaver)
      throws GraphStateException {

    StateGraph<AccommodationSubGraphState> graphBuilder =
        new StateGraph<>(AccommodationSubGraphState.SCHEMA, AccommodationSubGraphState::new);

    graphBuilder.addNode(
        AccommodationDomainSplitPreferencesNode.NODE_ID, accommodationDomainSplitPreferencesNode);
    graphBuilder.addNode(HotelAgentNode.NODE_ID, hotelAgentNode);
    graphBuilder.addNode(AccommodationCollectorNode.NODE_ID, accommodationCollectorNode);

    graphBuilder.addEdge(StateGraph.START, AccommodationDomainSplitPreferencesNode.NODE_ID);

    graphBuilder.addEdge(AccommodationDomainSplitPreferencesNode.NODE_ID, HotelAgentNode.NODE_ID);

    graphBuilder.addEdge(HotelAgentNode.NODE_ID, AccommodationCollectorNode.NODE_ID);
    graphBuilder.addEdge(AccommodationCollectorNode.NODE_ID, StateGraph.END);

    return graphBuilder.compile(CompileConfig.builder().checkpointSaver(checkpointSaver).build());
  }

  public static class AccommodationSubGraphState extends AgentState {

    public static final String CONVERSATION_ID_KEY = "conversation_id";
    public static final String GENERAL_PREFERENCES_KEY = "general_preferences";
    public static final String ACCOMMODATION_PREFERENCES_KEY = "accommodation_preferences";
    public static final String HOTEL_PREFERENCES_KEY = "hotel_preferences";
    public static final String HOTEL_RESPONSE_KEY = "hotel_response";

    public static final String ACCOMMODATION_KEY = "accommodation";

    public static final Map<String, Channel<?>> SCHEMA =
        Map.ofEntries(
            Map.entry(CONVERSATION_ID_KEY, Channels.appender(ArrayList::new)),
            Map.entry(GENERAL_PREFERENCES_KEY, Channels.appender(ArrayList::new)),
            Map.entry(ACCOMMODATION_PREFERENCES_KEY, Channels.appender(ArrayList::new)),
            Map.entry(HOTEL_PREFERENCES_KEY, Channels.appender(ArrayList::new)),
            Map.entry(HOTEL_RESPONSE_KEY, Channels.appender(ArrayList::new)),
            Map.entry(ACCOMMODATION_KEY, Channels.appender(ArrayList::new)));

    public String getConversationId() {
      List<Object> responses = this.<List<Object>>value(CONVERSATION_ID_KEY).orElse(List.of());
      if (responses.isEmpty()) {
        return "";
      }
      return responses.getLast().toString();
    }

    public Object getHotelPreferences() {
      return this.<Object>value(HOTEL_PREFERENCES_KEY).orElse(new Object());
    }

    public Object getGeneralPreferences() {
      return this.<Object>value(GENERAL_PREFERENCES_KEY).orElse(new Object());
    }

    public Object getAccommodationPreferences() {
      return this.<Object>value(ACCOMMODATION_PREFERENCES_KEY).orElse(new Object());
    }

    public Object getAccommodationResponse() {
      return this.<Object>value(ACCOMMODATION_KEY).orElse(new Object());
    }

    public Object getHotelResponse() {
      return this.<Object>value(HOTEL_RESPONSE_KEY).orElse(new Object());
    }

    public AccommodationSubGraphState(Map<String, Object> initData) {
      super(initData);
    }
  }
}
