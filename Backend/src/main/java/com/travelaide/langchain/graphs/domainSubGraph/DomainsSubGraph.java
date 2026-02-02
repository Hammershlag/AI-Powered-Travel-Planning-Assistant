package com.travelaide.langchain.graphs.domainSubGraph;

import com.travelaide.langchain.graphs.MockProperties;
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
public class DomainsSubGraph {

  public CompiledGraph<DomainSubGraphState> domainSubGraph(
      ExecutorService graphExecutorService,
      AccommodationSubGraphNode accommodationSubGraphNode,
      ActivitiesSubGraphNode activitiesSubGraphNode,
      TransportationSubGraphNode transportationSubGraphNode,
      NegotiationsSubGraphNode negotiationsSubGraphNode,
      DomainResponseCollectorNode domainResponseCollectorNode,
      BaseCheckpointSaver checkpointSaver,
      MockProperties mockProperties)
      throws GraphStateException {

    StateGraph<DomainSubGraphState> graphBuilder =
        new StateGraph<>(DomainSubGraphState.SCHEMA, DomainSubGraphState::new);

    graphBuilder.addNode(AccommodationSubGraphNode.NODE_ID, accommodationSubGraphNode);
    graphBuilder.addNode(ActivitiesSubGraphNode.NODE_ID, activitiesSubGraphNode);
    graphBuilder.addNode(TransportationSubGraphNode.NODE_ID, transportationSubGraphNode);

    graphBuilder.addNode(DomainResponseCollectorNode.NODE_ID, domainResponseCollectorNode);

    graphBuilder.addNode(NegotiationsSubGraphNode.NODE_ID, negotiationsSubGraphNode);

    if (mockProperties.isSkipToNegotiationsEnabled()) {
      log.info("[DomainsSubGraph] Skipping to negotiations as per configuration.");
      graphBuilder.addEdge(StateGraph.START, NegotiationsSubGraphNode.NODE_ID);
      graphBuilder.addEdge(NegotiationsSubGraphNode.NODE_ID, StateGraph.END);
    } else {
      graphBuilder.addEdge(StateGraph.START, AccommodationSubGraphNode.NODE_ID);
      graphBuilder.addEdge(StateGraph.START, ActivitiesSubGraphNode.NODE_ID);
      graphBuilder.addEdge(StateGraph.START, TransportationSubGraphNode.NODE_ID);

      graphBuilder.addEdge(AccommodationSubGraphNode.NODE_ID, DomainResponseCollectorNode.NODE_ID);
      graphBuilder.addEdge(ActivitiesSubGraphNode.NODE_ID, DomainResponseCollectorNode.NODE_ID);
      graphBuilder.addEdge(TransportationSubGraphNode.NODE_ID, DomainResponseCollectorNode.NODE_ID);

      graphBuilder.addEdge(DomainResponseCollectorNode.NODE_ID, NegotiationsSubGraphNode.NODE_ID);
      graphBuilder.addEdge(NegotiationsSubGraphNode.NODE_ID, StateGraph.END);
    }

    return graphBuilder.compile(CompileConfig.builder().checkpointSaver(checkpointSaver).build());
  }

  public static class DomainSubGraphState extends AgentState {

    public static final String CONVERSATION_ID_KEY = "conversation_id";
    public static final String USER_GENERAL_PREFERENCES_KEY = "user_general_preferences";

    public static final String USER_ACTIVITIES_PREFERENCES_KEY = "user_activities_preferences";
    public static final String USER_ACCOMMODATION_PREFERENCES_KEY =
        "user_accommodation_preferences";
    public static final String USER_TRANSPORTATION_PREFERENCES_KEY =
        "user_transportation_preferences";

    public static final String ACTIVITIES_RESPONSE_KEY = "activities_response";
    public static final String ACCOMMODATION_RESPONSE_KEY = "accommodation_response";
    public static final String TRANSPORTATION_RESPONSE_KEY = "transportation_response";

    public static final String ITINERARY_KEY = "itinerary";

    public static final Map<String, Channel<?>> SCHEMA =
        Map.ofEntries(
            Map.entry(CONVERSATION_ID_KEY, Channels.appender(ArrayList::new)),
            Map.entry(USER_GENERAL_PREFERENCES_KEY, Channels.appender(ArrayList::new)),
            Map.entry(USER_ACTIVITIES_PREFERENCES_KEY, Channels.appender(ArrayList::new)),
            Map.entry(USER_ACCOMMODATION_PREFERENCES_KEY, Channels.appender(ArrayList::new)),
            Map.entry(USER_TRANSPORTATION_PREFERENCES_KEY, Channels.appender(ArrayList::new)),
            Map.entry(ACTIVITIES_RESPONSE_KEY, Channels.appender(ArrayList::new)),
            Map.entry(ACCOMMODATION_RESPONSE_KEY, Channels.appender(ArrayList::new)),
            Map.entry(TRANSPORTATION_RESPONSE_KEY, Channels.appender(ArrayList::new)),
            Map.entry(ITINERARY_KEY, Channels.appender(ArrayList::new)));

    public String getConversationId() {
      List<Object> responses = this.<List<Object>>value(CONVERSATION_ID_KEY).orElse(List.of());
      if (responses.isEmpty()) {
        return "";
      }
      return responses.getLast().toString();
    }

    public Object getGeneralPreferences() {
      List<Object> inputs =
          this.<List<Object>>value(USER_GENERAL_PREFERENCES_KEY).orElse(List.of());
      if (inputs.isEmpty()) {
        return "";
      }
      return inputs.getFirst();
    }

    public Object getActivityPreferences() {
      List<Object> inputs =
          this.<List<Object>>value(USER_ACTIVITIES_PREFERENCES_KEY).orElse(List.of());
      if (inputs.isEmpty()) {
        return "";
      }
      return inputs.getFirst();
    }

    public Object getAccommodationPreferences() {
      List<Object> inputs =
          this.<List<Object>>value(USER_ACCOMMODATION_PREFERENCES_KEY).orElse(List.of());
      if (inputs.isEmpty()) {
        return "";
      }
      return inputs.getFirst();
    }

    public Object getTransportationPreferences() {
      List<Object> inputs =
          this.<List<Object>>value(USER_TRANSPORTATION_PREFERENCES_KEY).orElse(List.of());
      if (inputs.isEmpty()) {
        return "";
      }
      return inputs.getFirst();
    }

    public Object getActivityResponse() {
      List<Object> inputs = this.<List<Object>>value(ACTIVITIES_RESPONSE_KEY).orElse(List.of());
      if (inputs.isEmpty()) {
        return "";
      }
      return inputs.getFirst();
    }

    public Object getAccommodationResponse() {
      List<Object> inputs = this.<List<Object>>value(ACCOMMODATION_RESPONSE_KEY).orElse(List.of());
      if (inputs.isEmpty()) {
        return "";
      }
      return inputs.getFirst();
    }

    public Object getTransportationResponse() {
      List<Object> inputs = this.<List<Object>>value(TRANSPORTATION_RESPONSE_KEY).orElse(List.of());
      if (inputs.isEmpty()) {
        return "";
      }
      return inputs.getFirst();
    }

    public Object getItinerary() {
      List<Object> responses = this.<List<Object>>value(ITINERARY_KEY).orElse(List.of());
      if (responses.isEmpty()) {
        return "itinerary not found";
      }
      return responses.getLast();
    }

    public DomainSubGraphState(Map<String, Object> initData) {
      super(initData);
    }
  }
}
