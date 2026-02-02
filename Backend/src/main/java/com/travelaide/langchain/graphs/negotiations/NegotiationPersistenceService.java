package com.travelaide.langchain.graphs.negotiations;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelaide.langchain.agents.negotiations.NarratedItineraryResponse;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.CustomLog;
import org.springframework.stereotype.Service;

@Service
@CustomLog
public class NegotiationPersistenceService {
  private final ObjectMapper mapper = new ObjectMapper();
  private final File cacheFile = new File("negotiations_snapshot.json");
  private final File resultFile = new File("negotiations_result.json");

  public void saveAllContext(Map<String, Object> stateData) {
    try {
      Map<String, Object> snapshot = new HashMap<>();
      saveLastIfPresent(
          stateData, NegotiationsSubGraph.NegotiationsState.USER_PREFERENCES_KEY, snapshot);
      saveLastIfPresent(
          stateData, NegotiationsSubGraph.NegotiationsState.RAW_ACTIVITIES_KEY, snapshot);
      saveLastIfPresent(
          stateData, NegotiationsSubGraph.NegotiationsState.RAW_ACCOMMODATION_KEY, snapshot);
      saveLastIfPresent(
          stateData, NegotiationsSubGraph.NegotiationsState.RAW_TRANSPORTATION_KEY, snapshot);
      saveLastIfPresent(
          stateData, NegotiationsSubGraph.NegotiationsState.CONVERSATION_ID_KEY, snapshot);

      mapper.writeValue(cacheFile, snapshot);
    } catch (IOException e) {
      log.error("Failed to save negotiations snapshot", e);
    }
  }

  public void saveItineraryResult(Map<String, Object> stateData) {
    try {
      Map<String, Object> snapshot = new HashMap<>();
      saveLastIfPresent(
          stateData, NegotiationsSubGraph.NegotiationsState.NARRATED_ITINERARY_KEY, snapshot);

      if (!snapshot.isEmpty()) {
        mapper.writeValue(resultFile, snapshot);
        log.info("Saved negotiations result to {}", resultFile.getAbsolutePath());
      }
    } catch (IOException e) {
      log.error("Failed to save negotiations result", e);
    }
  }

  private void saveLastIfPresent(
      Map<String, Object> source, String key, Map<String, Object> target) {
    Object val = source.get(key);
    if (val instanceof List<?> list && !list.isEmpty()) {
      target.put(key, list.getLast());
    }
  }

  public Map<String, Object> loadAllContext() {
    if (!cacheFile.exists()) return Map.of();
    try {
      return mapper.readValue(cacheFile, new TypeReference<>() {});
    } catch (IOException e) {
      return Map.of();
    }
  }

  public NarratedItineraryResponse loadItineraryResult() {
    if (!resultFile.exists()) return null;
    try {
      Map<String, Object> data = mapper.readValue(resultFile, new TypeReference<>() {});
      if (data.containsKey(NegotiationsSubGraph.NegotiationsState.NARRATED_ITINERARY_KEY)) {
        return mapper.convertValue(
            data.get(NegotiationsSubGraph.NegotiationsState.NARRATED_ITINERARY_KEY),
            NarratedItineraryResponse.class);
      }
    } catch (IOException e) {
      log.error("Failed to load negotiations result", e);
    }
    return null;
  }
}
