package com.travelaide.langchain.graphs.transportation;

import org.bsc.langgraph4j.CompileConfig;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.checkpoint.BaseCheckpointSaver;
import org.bsc.langgraph4j.state.AgentState;
import org.bsc.langgraph4j.state.Channel;
import org.bsc.langgraph4j.state.Channels;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;

public class TransportationSubGraph {

  public CompiledGraph<TransportationSubGraphState> transporationSubGraph(
      ExecutorService graphExecutorService,
      TransportationCollectorNode transportationCollectorNode,
      TransportationDomainSplitPreferencesNode transportationDomainSplitPreferencesNode,
      FlightAgentNode flightAgentNode,
      DriveAgentNode driveAgentNode,
      BicycleAgentNode bicycleAgentNode,
      TransitAgentNode transitAgentNode,
      WalkAgentNode walkAgentNode,
      BaseCheckpointSaver checkpointSaver)
      throws GraphStateException {

    StateGraph<TransportationSubGraphState> graphBuilder =
        new StateGraph<>(TransportationSubGraphState.SCHEMA, TransportationSubGraphState::new);

    graphBuilder.addNode(
        TransportationDomainSplitPreferencesNode.NODE_ID, transportationDomainSplitPreferencesNode);
    graphBuilder.addNode(FlightAgentNode.NODE_ID, flightAgentNode);
    graphBuilder.addNode(DriveAgentNode.NODE_ID, driveAgentNode);
    graphBuilder.addNode(BicycleAgentNode.NODE_ID, bicycleAgentNode);
    graphBuilder.addNode(TransitAgentNode.NODE_ID, transitAgentNode);
    graphBuilder.addNode(WalkAgentNode.NODE_ID, walkAgentNode);
    graphBuilder.addNode(TransportationCollectorNode.NODE_ID, transportationCollectorNode);

    graphBuilder.addEdge(StateGraph.START, TransportationDomainSplitPreferencesNode.NODE_ID);

    graphBuilder.addEdge(TransportationDomainSplitPreferencesNode.NODE_ID, FlightAgentNode.NODE_ID);
    graphBuilder.addEdge(TransportationDomainSplitPreferencesNode.NODE_ID, DriveAgentNode.NODE_ID);
    graphBuilder.addEdge(
        TransportationDomainSplitPreferencesNode.NODE_ID, BicycleAgentNode.NODE_ID);
    graphBuilder.addEdge(
        TransportationDomainSplitPreferencesNode.NODE_ID, TransitAgentNode.NODE_ID);
    graphBuilder.addEdge(TransportationDomainSplitPreferencesNode.NODE_ID, WalkAgentNode.NODE_ID);

    graphBuilder.addEdge(FlightAgentNode.NODE_ID, TransportationCollectorNode.NODE_ID);
    graphBuilder.addEdge(DriveAgentNode.NODE_ID, TransportationCollectorNode.NODE_ID);
    graphBuilder.addEdge(BicycleAgentNode.NODE_ID, TransportationCollectorNode.NODE_ID);
    graphBuilder.addEdge(TransitAgentNode.NODE_ID, TransportationCollectorNode.NODE_ID);
    graphBuilder.addEdge(WalkAgentNode.NODE_ID, TransportationCollectorNode.NODE_ID);

    graphBuilder.addEdge(TransportationCollectorNode.NODE_ID, StateGraph.END);

    return graphBuilder.compile(CompileConfig.builder().checkpointSaver(checkpointSaver).build());
  }

  public static class TransportationSubGraphState extends AgentState {

    public static final String CONVERSATION_ID_KEY = "conversation_id";
    public static final String GENERAL_PREFERENCES_KEY = "general_preferences";
    public static final String TRANSPORTATION_PREFERENCES_KEY = "transportation_preferences";
    public static final String FLIGHT_PREFERENCES_KEY = "flight_preferences";
    public static final String FLIGHT_RESPONSE_KEY = "flight_response";
    public static final String BICYCLE_PREFERENCES_KEY = "bicycle_preferences";
    public static final String BICYCLE_RESPONSE_KEY = "bicycle_response";
    public static final String DRIVE_PREFERENCES_KEY = "drive_preferences";
    public static final String DRIVE_RESPONSE_KEY = "drive_response";
    public static final String TRANSIT_PREFERENCES_KEY = "transit_preferences";
    public static final String TRANSIT_RESPONSE_KEY = "transit_response";
    public static final String WALK_PREFERENCES_KEY = "walk_preferences";
    public static final String WALK_RESPONSE_KEY = "walk_response";

    public static final String TRANSPORTATION_KEY = "transportation";

    public static final Map<String, Channel<?>> SCHEMA =
        Map.ofEntries(
            Map.entry(CONVERSATION_ID_KEY, Channels.appender(ArrayList::new)),
            Map.entry(GENERAL_PREFERENCES_KEY, Channels.appender(ArrayList::new)),
            Map.entry(TRANSPORTATION_PREFERENCES_KEY, Channels.appender(ArrayList::new)),
            Map.entry(FLIGHT_PREFERENCES_KEY, Channels.appender(ArrayList::new)),
            Map.entry(FLIGHT_RESPONSE_KEY, Channels.appender(ArrayList::new)),
            Map.entry(BICYCLE_PREFERENCES_KEY, Channels.appender(ArrayList::new)),
            Map.entry(BICYCLE_RESPONSE_KEY, Channels.appender(ArrayList::new)),
            Map.entry(DRIVE_PREFERENCES_KEY, Channels.appender(ArrayList::new)),
            Map.entry(DRIVE_RESPONSE_KEY, Channels.appender(ArrayList::new)),
            Map.entry(TRANSIT_PREFERENCES_KEY, Channels.appender(ArrayList::new)),
            Map.entry(TRANSIT_RESPONSE_KEY, Channels.appender(ArrayList::new)),
            Map.entry(WALK_PREFERENCES_KEY, Channels.appender(ArrayList::new)),
            Map.entry(WALK_RESPONSE_KEY, Channels.appender(ArrayList::new)),
            Map.entry(TRANSPORTATION_KEY, Channels.appender(ArrayList::new)));

    public String getConversationId() {
      List<Object> responses = this.<List<Object>>value(CONVERSATION_ID_KEY).orElse(List.of());
      if (responses.isEmpty()) {
        return "";
      }
      return responses.getLast().toString();
    }

    public Object getFlightPreferences() {
      return this.<Object>value(FLIGHT_PREFERENCES_KEY).orElse(new Object());
    }

    public Object getFlightResponse() {
      return this.<Object>value(FLIGHT_RESPONSE_KEY).orElse(new Object());
    }

    public Object getBicyclePreferences() {
      return this.<Object>value(BICYCLE_PREFERENCES_KEY).orElse(new Object());
    }

    public Object getBicycleResponse() {
      return this.<Object>value(BICYCLE_RESPONSE_KEY).orElse(new Object());
    }

    public Object getDrivePreferences() {
      return this.<Object>value(DRIVE_PREFERENCES_KEY).orElse(new Object());
    }

    public Object getDriveResponse() {
      return this.<Object>value(DRIVE_RESPONSE_KEY).orElse(new Object());
    }

    public Object getTransitPreferences() {
      return this.<Object>value(TRANSIT_PREFERENCES_KEY).orElse(new Object());
    }

    public Object getTransitResponse() {
      return this.<Object>value(TRANSIT_RESPONSE_KEY).orElse(new Object());
    }

    public Object getWalkPreferences() {
      return this.<Object>value(WALK_PREFERENCES_KEY).orElse(new Object());
    }

    public Object getWalkResponse() {
      return this.<Object>value(WALK_RESPONSE_KEY).orElse(new Object());
    }

    public Object getGeneralPreferences() {
      return this.<Object>value(GENERAL_PREFERENCES_KEY).orElse(new Object());
    }

    public Object getTransportationPreferences() {
      return this.<Object>value(TRANSPORTATION_PREFERENCES_KEY).orElse(new Object());
    }

    public Object getTransportationResponse() {
      return this.<Object>value(TRANSPORTATION_KEY).orElse(new Object());
    }

    public TransportationSubGraphState(Map<String, Object> initData) {
      super(initData);
    }
  }
}
