package com.travelaide.langchain.graphs.negotiations;

import com.travelaide.langchain.agents.domain.DomainEvaluationResponse;
import com.travelaide.langchain.agents.negotiations.MediatorResponse;
import com.travelaide.langchain.agents.negotiations.NarratedItineraryResponse;
import com.travelaide.langchain.graphs.negotiations.acceptation.AcceptationCollectorNode;
import com.travelaide.langchain.graphs.negotiations.acceptation.AccommodationDomainItineraryAcceptationNode;
import com.travelaide.langchain.graphs.negotiations.acceptation.ActivityDomainItineraryAcceptationNode;
import com.travelaide.langchain.graphs.negotiations.acceptation.TransportationDomainItineraryAcceptationNode;
import com.travelaide.langchain.graphs.negotiations.ranking.AccommodationDomainRankingNode;
import com.travelaide.langchain.graphs.negotiations.ranking.ActivityDomainRankingNode;
import com.travelaide.langchain.graphs.negotiations.ranking.RankingCollectorNode;
import com.travelaide.langchain.graphs.negotiations.ranking.TransportationDomainRankingNode;
import lombok.CustomLog;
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
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

@CustomLog
public class NegotiationsSubGraph {

  public CompiledGraph<NegotiationsState> negotiationsSubGraph(
      ExecutorService graphExecutorService,
      BaseCheckpointSaver checkpointSaver,
      AccommodationDomainRankingNode accommodationDomainRankingNode,
      ActivityDomainRankingNode activityDomainRankingNode,
      TransportationDomainRankingNode transportationDomainRankingNode,
      RankingCollectorNode rankingCollectorNode,
      AccommodationDomainItineraryAcceptationNode accommodationDomainItineraryAcceptationNode,
      ActivityDomainItineraryAcceptationNode activityDomainItineraryAcceptationNode,
      TransportationDomainItineraryAcceptationNode transportationDomainItineraryAcceptationNode,
      AcceptationCollectorNode acceptationCollectorNode,
      ItineraryNarrationNode itineraryNarrationNode,
      MediatorNode mediatorNode,
      NegotiationContextManagerNode negotiationContextManagerNode,
      NegotiationPersistenceService persistenceService)
      throws GraphStateException {
    StateGraph<NegotiationsState> graphBuilder =
        new StateGraph<>(NegotiationsState.SCHEMA, NegotiationsState::new);

    graphBuilder.addNode(NegotiationContextManagerNode.NODE_ID, negotiationContextManagerNode);

    graphBuilder.addNode(
        "ranking_fork", (state, config) -> CompletableFuture.completedFuture(Map.of()));

    graphBuilder.addNode(
        "result_saver",
        (state, config) -> {
          persistenceService.saveItineraryResult(state.data());
          return CompletableFuture.completedFuture(Map.of());
        });

    graphBuilder.addNode(AccommodationDomainRankingNode.NODE_ID, accommodationDomainRankingNode);
    graphBuilder.addNode(ActivityDomainRankingNode.NODE_ID, activityDomainRankingNode);
    graphBuilder.addNode(TransportationDomainRankingNode.NODE_ID, transportationDomainRankingNode);
    graphBuilder.addNode(RankingCollectorNode.NODE_ID, rankingCollectorNode);

    graphBuilder.addNode(
        AccommodationDomainItineraryAcceptationNode.NODE_ID,
        accommodationDomainItineraryAcceptationNode);
    graphBuilder.addNode(
        ActivityDomainItineraryAcceptationNode.NODE_ID, activityDomainItineraryAcceptationNode);
    graphBuilder.addNode(
        TransportationDomainItineraryAcceptationNode.NODE_ID,
        transportationDomainItineraryAcceptationNode);
    graphBuilder.addNode(AcceptationCollectorNode.NODE_ID, acceptationCollectorNode);

    // add mediator here
    graphBuilder.addNode(MediatorNode.NODE_ID, mediatorNode);
    graphBuilder.addNode(ItineraryNarrationNode.NODE_ID, itineraryNarrationNode);

    // Edges
    graphBuilder.addEdge(StateGraph.START, NegotiationContextManagerNode.NODE_ID);

    // Conditional Edge: If we loaded a mock result (Itinerary is present), skip to Saver/End.
    // Otherwise, continue to ranking fork.
    graphBuilder.addConditionalEdges(
        NegotiationContextManagerNode.NODE_ID,
        state ->
            CompletableFuture.completedFuture(
                state.getNarratedItinerary() != null ? "finished" : "continue"),
        Map.of("finished", "result_saver", "continue", "ranking_fork"));

    // Fork to Ranking Nodes
    graphBuilder.addEdge("ranking_fork", AccommodationDomainRankingNode.NODE_ID);
    graphBuilder.addEdge("ranking_fork", ActivityDomainRankingNode.NODE_ID);
    graphBuilder.addEdge("ranking_fork", TransportationDomainRankingNode.NODE_ID);

    graphBuilder.addEdge(AccommodationDomainRankingNode.NODE_ID, RankingCollectorNode.NODE_ID);
    graphBuilder.addEdge(ActivityDomainRankingNode.NODE_ID, RankingCollectorNode.NODE_ID);
    graphBuilder.addEdge(TransportationDomainRankingNode.NODE_ID, RankingCollectorNode.NODE_ID);

    graphBuilder.addEdge(RankingCollectorNode.NODE_ID, MediatorNode.NODE_ID);
    graphBuilder.addEdge(MediatorNode.NODE_ID, AccommodationDomainItineraryAcceptationNode.NODE_ID);
    graphBuilder.addEdge(MediatorNode.NODE_ID, ActivityDomainItineraryAcceptationNode.NODE_ID);
    graphBuilder.addEdge(
        MediatorNode.NODE_ID, TransportationDomainItineraryAcceptationNode.NODE_ID);

    graphBuilder.addEdge(
        AccommodationDomainItineraryAcceptationNode.NODE_ID, AcceptationCollectorNode.NODE_ID);
    graphBuilder.addEdge(
        ActivityDomainItineraryAcceptationNode.NODE_ID, AcceptationCollectorNode.NODE_ID);
    graphBuilder.addEdge(
        TransportationDomainItineraryAcceptationNode.NODE_ID, AcceptationCollectorNode.NODE_ID);

    graphBuilder.addConditionalEdges(
        AcceptationCollectorNode.NODE_ID,
        state -> {

          boolean isAccepted = state.getNegotiationFeedback() != null && !state.getNegotiationFeedback().isEmpty() && state.getNegotiationFeedback().equals("accepted");
          String result = isAccepted ? "accepted" : "retry";

          log.info(
              "[NegotiationsGraph] Conditional Edge: feedback present='{}', decision='{}'",
              !isAccepted,
              result);

          return CompletableFuture.completedFuture(result);
        },
        Map.of(
            "accepted", ItineraryNarrationNode.NODE_ID,
            "retry", MediatorNode.NODE_ID));

    graphBuilder.addEdge(ItineraryNarrationNode.NODE_ID, "result_saver");
    graphBuilder.addEdge("result_saver", StateGraph.END);

    return graphBuilder.compile(CompileConfig.builder().checkpointSaver(checkpointSaver).build());
  }

  public static class NegotiationsState extends AgentState {

    public static final String CONVERSATION_ID_KEY = "conversation_id";
    public static final String USER_PREFERENCES_KEY = "user_preferences";

    public static final String RAW_ACTIVITIES_KEY = "raw_activities_response";
    public static final String RAW_ACCOMMODATION_KEY = "raw_accommodation_response";
    public static final String RAW_TRANSPORTATION_KEY = "raw_transportation_response";

    public static final String RANKING_ACCOMMODATION_RESPONSE_KEY =
        "ranking_accommodation_response";
    public static final String RANKING_ACTIVITY_RESPONSE_KEY = "ranking_activity_response";
    public static final String RANKING_TRANSPORTATION_RESPONSE_KEY =
        "ranking_transportation_response";

    public static final String ACCEPTANCE_ACCOMMODATION_RESPONSE_KEY =
        "acceptance_accommodation_response";
    public static final String ACCEPTANCE_ACTIVITY_RESPONSE_KEY = "acceptance_activity_response";
    public static final String ACCEPTANCE_TRANSPORTATION_RESPONSE_KEY =
        "acceptance_transportation_response";

    public static final String ITINERARY_KEY = "itinerary";
    public static final String NARRATED_ITINERARY_KEY = "narrated_itinerary"; // Final Output
    public static final String NEGOTIATION_FEEDBACK_KEY = "negotiation_feedback";

    public static final Map<String, Channel<?>> SCHEMA =
        Map.ofEntries(
            Map.entry(CONVERSATION_ID_KEY, Channels.appender(ArrayList::new)),
            Map.entry(USER_PREFERENCES_KEY, Channels.appender(ArrayList::new)),
            Map.entry(RAW_ACTIVITIES_KEY, Channels.appender(ArrayList::new)),
            Map.entry(RAW_ACCOMMODATION_KEY, Channels.appender(ArrayList::new)),
            Map.entry(RAW_TRANSPORTATION_KEY, Channels.appender(ArrayList::new)),
            Map.entry(RANKING_ACCOMMODATION_RESPONSE_KEY, Channels.appender(ArrayList::new)),
            Map.entry(RANKING_ACTIVITY_RESPONSE_KEY, Channels.appender(ArrayList::new)),
            Map.entry(RANKING_TRANSPORTATION_RESPONSE_KEY, Channels.appender(ArrayList::new)),
            Map.entry(ACCEPTANCE_ACCOMMODATION_RESPONSE_KEY, Channels.appender(ArrayList::new)),
            Map.entry(ACCEPTANCE_ACTIVITY_RESPONSE_KEY, Channels.appender(ArrayList::new)),
            Map.entry(ACCEPTANCE_TRANSPORTATION_RESPONSE_KEY, Channels.appender(ArrayList::new)),
            Map.entry(ITINERARY_KEY, Channels.appender(ArrayList::new)),
            Map.entry(NARRATED_ITINERARY_KEY, Channels.appender(ArrayList::new)),
            Map.entry(NEGOTIATION_FEEDBACK_KEY, Channels.appender(ArrayList::new)));

    public NegotiationsState(Map<String, Object> initData) {
      super(initData);
    }

    public String getConversationId() {
      List<Object> responses =
          this.<List<Object>>value(CONVERSATION_ID_KEY).orElse(new ArrayList<>());
      return responses.isEmpty() ? "" : responses.getLast().toString();
    }

    public Object getUserPreferences() {
      List<Object> inputs =
          this.<List<Object>>value(USER_PREFERENCES_KEY).orElse(new ArrayList<>());
      return inputs.isEmpty() ? "" : inputs.getLast();
    }

    public Object getRawActivities() {
      List<Object> inputs = this.<List<Object>>value(RAW_ACTIVITIES_KEY).orElse(new ArrayList<>());
      return inputs.isEmpty() ? null : inputs.getLast();
    }

    public Object getRawAccommodation() {
      List<Object> inputs =
          this.<List<Object>>value(RAW_ACCOMMODATION_KEY).orElse(new ArrayList<>());
      return inputs.isEmpty() ? null : inputs.getLast();
    }

    public Object getRawTransportation() {
      List<Object> inputs =
          this.<List<Object>>value(RAW_TRANSPORTATION_KEY).orElse(new ArrayList<>());
      return inputs.isEmpty() ? null : inputs.getLast();
    }

    @SuppressWarnings("unchecked")
    public MediatorResponse getItinerary() {
      List<Object> inputs = this.<List<Object>>value(ITINERARY_KEY).orElse(new ArrayList<>());
      if (inputs.isEmpty()) {
        return null;
      }
      return (MediatorResponse) inputs.getLast();
    }

    public NarratedItineraryResponse getNarratedItinerary() {
      List<Object> inputs =
          this.<List<Object>>value(NARRATED_ITINERARY_KEY).orElse(new ArrayList<>());
      if (inputs.isEmpty()) {
        return null;
      }
      return (NarratedItineraryResponse) inputs.getLast();
    }

    public String getNegotiationFeedback() {
      List<Object> inputs =
          this.<List<Object>>value(NEGOTIATION_FEEDBACK_KEY).orElse(new ArrayList<>());
      return inputs.isEmpty() ? null : inputs.getLast().toString();
    }

    public DomainEvaluationResponse getAccommodationRankingResponse() {
      List<DomainEvaluationResponse> inputs =
          this.<List<DomainEvaluationResponse>>value(RANKING_ACCOMMODATION_RESPONSE_KEY)
              .orElse(new ArrayList<>());
      return inputs.isEmpty() ? null : inputs.getLast();
    }

    public DomainEvaluationResponse getActivityRankingResponse() {
      List<DomainEvaluationResponse> inputs =
          this.<List<DomainEvaluationResponse>>value(RANKING_ACTIVITY_RESPONSE_KEY)
              .orElse(new ArrayList<>());
      return inputs.isEmpty() ? null : inputs.getLast();
    }

    public DomainEvaluationResponse getTransportationRankingResponse() {
      List<DomainEvaluationResponse> inputs =
          this.<List<DomainEvaluationResponse>>value(RANKING_TRANSPORTATION_RESPONSE_KEY)
              .orElse(new ArrayList<>());
      return inputs.isEmpty() ? null : inputs.getLast();
    }

    public DomainEvaluationResponse getAccommodationAcceptanceResponse() {
      List<DomainEvaluationResponse> inputs =
          this.<List<DomainEvaluationResponse>>value(ACCEPTANCE_ACCOMMODATION_RESPONSE_KEY)
              .orElse(new ArrayList<>());
      return inputs.isEmpty() ? null : inputs.getLast();
    }

    public DomainEvaluationResponse getActivityAcceptanceResponse() {
      List<DomainEvaluationResponse> inputs =
          this.<List<DomainEvaluationResponse>>value(ACCEPTANCE_ACTIVITY_RESPONSE_KEY)
              .orElse(new ArrayList<>());
      return inputs.isEmpty() ? null : inputs.getLast();
    }

    public DomainEvaluationResponse getTransportationAcceptanceResponse() {
      List<DomainEvaluationResponse> inputs =
          this.<List<DomainEvaluationResponse>>value(ACCEPTANCE_TRANSPORTATION_RESPONSE_KEY)
              .orElse(new ArrayList<>());
      return inputs.isEmpty() ? null : inputs.getLast();
    }

    public List<ItineraryItem> getRankedAccommodation() {
      List<DomainEvaluationResponse> inputs =
          this.<List<DomainEvaluationResponse>>value(RANKING_ACCOMMODATION_RESPONSE_KEY)
              .orElse(new ArrayList<>());
      return (inputs.isEmpty() || inputs.getLast().getRankedAccommodations() == null)
          ? new ArrayList<>()
          : inputs.getLast().getRankedAccommodations();
    }

    public List<ItineraryItem> getRankedActivities() {
      List<DomainEvaluationResponse> inputs =
          this.<List<DomainEvaluationResponse>>value(RANKING_ACTIVITY_RESPONSE_KEY)
              .orElse(new ArrayList<>());
      return (inputs.isEmpty() || inputs.getLast().getRankedActivities() == null)
          ? new ArrayList<>()
          : inputs.getLast().getRankedActivities();
    }

    public List<ItineraryItem> getRankedTransportation() {
      List<DomainEvaluationResponse> inputs =
          this.<List<DomainEvaluationResponse>>value(RANKING_TRANSPORTATION_RESPONSE_KEY)
              .orElse(new ArrayList<>());
      return (inputs.isEmpty() || inputs.getLast().getRankedTransportation() == null)
          ? new ArrayList<>()
          : inputs.getLast().getRankedTransportation();
    }
  }
}
