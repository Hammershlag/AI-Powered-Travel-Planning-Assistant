package com.travelaide.langchain.graphs.negotiations;

import com.travelaide.langchain.graphs.MockProperties;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.bsc.langgraph4j.RunnableConfig;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.springframework.stereotype.Component;

@Component
@CustomLog
@RequiredArgsConstructor
public class NegotiationContextManagerNode
    implements AsyncNodeAction<NegotiationsSubGraph.NegotiationsState> {
  public static final String NODE_ID = "context_manager";
  private final NegotiationPersistenceService persistenceService;
  private final MockProperties mockProperties;

  public CompletableFuture<Map<String, Object>> apply(
      NegotiationsSubGraph.NegotiationsState state, RunnableConfig config) {
    if (mockProperties.isNegotiationsEnabled()) {
      var cachedResult = persistenceService.loadItineraryResult();
      if (cachedResult != null) {
        log.info("[Negotiations] Mocking enabled. Returning cached NarratedItineraryResponse.");
        return CompletableFuture.completedFuture(
            Map.of(
                NegotiationsSubGraph.NegotiationsState.NARRATED_ITINERARY_KEY,
                (Object) cachedResult));
      } else {
        log.warn(
            "[Negotiations] Mocking enabled but no cached result found. Proceeding with normal flow.");
      }
    }

    if (mockProperties.isSkipToNegotiationsEnabled()) {
      Map<String, Object> cachedData = persistenceService.loadAllContext();
      log.info(
          "[Negotiations] Skip enabled (SKIP_TO_NEGOTIATIONS=true). Loaded cached preferences and raw data: {}",
          cachedData.keySet());
      return CompletableFuture.completedFuture(cachedData);
    } else {
      log.info("[Negotiations] Normal execution. Saving snapshot for future debugging/skipping.");
      persistenceService.saveAllContext(state.data());
      return CompletableFuture.completedFuture(Map.of());
    }
  }

  @Override
  public CompletableFuture<Map<String, Object>> apply(
      NegotiationsSubGraph.NegotiationsState state) {
    return apply(state, null);
  }
}
