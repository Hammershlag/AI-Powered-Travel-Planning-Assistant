package com.travelaide.langchain.graphs.negotiations;

import com.travelaide.langchain.agents.negotiations.ItineraryNarratorAgent;
import com.travelaide.langchain.agents.negotiations.MediatorResponse;
import com.travelaide.langchain.agents.negotiations.NarratedItineraryResponse;
import com.travelaide.langchain.graphs.domainSubGraph.NegotiationsSubGraphNode;
import com.travelaide.langchain.graphs.negotiations.acceptation.AcceptationCollectorNode;
import com.travelaide.node.state.Node;
import com.travelaide.node.state.NodeInformation;
import com.travelaide.node.state.NodeInformationStore;
import com.travelaide.node.state.NodeState;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

@CustomLog
@Component
@RequiredArgsConstructor
public class ItineraryNarrationNode extends Node
    implements AsyncNodeAction<NegotiationsSubGraph.NegotiationsState> {

  public static final String NODE_ID = "itinerary_narration";

  private final ItineraryNarratorAgent itineraryNarratorAgent;
  private final NodeInformationStore nodeInformationStore;
  private final ExecutorService executorService;

  @Override
  public CompletableFuture<Map<String, Object>> apply(
      NegotiationsSubGraph.NegotiationsState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          log.info("[ItineraryNarrationNode] Starting narration process.");
          nodeInformationStore.updateNodeInformation(getNodeId(), NodeState.RUNNING);

          try {
            MediatorResponse originalItinerary = state.getItinerary();
            log.debug("[ItineraryNarrationNode] Input Itinerary to narrate: {}", originalItinerary);

            String prompt =
                "Please add a narrative to this approved itinerary: "
                    + originalItinerary.toString();
            NarratedItineraryResponse narratedResponse =
                itineraryNarratorAgent.process(state.getConversationId(), prompt);

            mergeItemsAndFixStructure(originalItinerary, narratedResponse);

            log.info("[ItineraryNarrationNode] Narration completed successfully.");
            log.debug("[ItineraryNarrationNode] Narrated Result: {}", narratedResponse);

            nodeInformationStore.updateNodeInformation(getNodeId(), NodeState.COMPLETED);
            return Map.of(
                NegotiationsSubGraph.NegotiationsState.NARRATED_ITINERARY_KEY, narratedResponse);

          } catch (Exception e) {
            log.error("[ItineraryNarrationNode] Error during narration: {}", e.getMessage(), e);
            nodeInformationStore.updateNodeInformation(getNodeId(), NodeState.FAILED);
            throw e;
          }
        },
        executorService);
  }

  private void mergeItemsAndFixStructure(
      MediatorResponse original, NarratedItineraryResponse narrated) {
    if (original.getDays() == null || narrated.getDays() == null) return;

    List<DayItinerary> originalDays = original.getDays();
    List<NarratedDayItinerary> narratedDays = narrated.getDays();

    for (int i = 0; i < narratedDays.size(); i++) {
      NarratedDayItinerary narratedDay = narratedDays.get(i);
      DayItinerary originalDay = null;

      if (narratedDay.getDayNumber() > 0) {
        originalDay =
            originalDays.stream()
                .filter(d -> d.getDayNumber() == narratedDay.getDayNumber())
                .findFirst()
                .orElse(null);
      }

      if (originalDay == null && i < originalDays.size()) {
        originalDay = originalDays.get(i);
        log.debug(
            "[ItineraryNarrationNode] Merging by index {} because dayNumber matched nothing.", i);
      }

      if (originalDay != null) {
        narratedDay.setItems(originalDay.getItems());

        if (narratedDay.getDayNumber() == 0) {
          narratedDay.setDayNumber(originalDay.getDayNumber());
        }

        if (narratedDay.getTitle() == null) {
          narratedDay.setTitle(originalDay.getTitle());
        }
      }
    }
  }

  @Override
  public String getNodeId() {
    return NODE_ID;
  }

  public static NodeInformation getNodeInformation() {
    return NodeInformation.builder()
        .id(NODE_ID)
        .name("Itinerary Narration Node")
        .description("Adds storytelling narrative to the accepted itinerary structure.")
        .parentNodeId(NegotiationsSubGraphNode.NODE_ID)
        .prev(List.of(AcceptationCollectorNode.NODE_ID))
        .next(List.of())
        .build();
  }
}
