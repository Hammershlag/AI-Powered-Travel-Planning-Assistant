package com.travelaide.langchain.graphs.main;

import com.travelaide.langchain.agents.preference.PreferenceAgentService;
import com.travelaide.langchain.preferences.Preference;
import com.travelaide.langchain.preferences.PreferenceDTO;
import com.travelaide.langchain.preferences.PreferenceService;
import com.travelaide.langchain.preferences.PreferenceStore;
import com.travelaide.node.state.Node;
import com.travelaide.node.state.NodeInformation;
import com.travelaide.node.state.NodeInformationStore;
import com.travelaide.node.state.NodeState;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

@Component
@CustomLog
@RequiredArgsConstructor
public class PreferenceNode extends Node implements AsyncNodeAction<MainGraph.MainState> {

  public static final String NODE_ID = "preference";
  private final PreferenceAgentService preferenceAgentService;
  private final ExecutorService graphExecutorService;
  private final PreferenceService preferenceService;
  private final PreferenceStore preferenceStore;
  private final NodeInformationStore nodeInformationStore;

  @Override
  public String getNodeId() {
    return NODE_ID;
  }

  @Override
  public CompletableFuture<Map<String, Object>> apply(MainGraph.MainState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          log.info("--- PreferenceNode started ---");
          nodeInformationStore.updateNodeInformation(PreferenceNode.NODE_ID, NodeState.RUNNING);

          String conversationId = state.getConversationId();
          Map<String, String> preferences = preferenceStore.getPreferences(conversationId);
          if (preferences.isEmpty()) {
            log.info("[PreferenceAgent]: Retrieving persisted preferences.");
            preferences = preferenceService.getPreferenceKeysAndValues();
            for (Map.Entry<String, String> entry : preferences.entrySet()) {
              log.info(
                  "[conv-id:{}] Adding persisted preference to local {}: {}",
                  conversationId,
                  entry.getKey(),
                  entry.getValue());
              preferenceStore.savePreference(entry.getKey(), entry.getValue(), conversationId);
            }
          }

          var preferenceResponse =
              preferenceAgentService.extractPreferencesFromRecentMessages(conversationId, 2);

          log.info("Preference extraction completed: {}", preferenceResponse);

          List<Preference> updated = new ArrayList<>();
          if (state.isAssistantDone()) {
            log.info("Performing full preference analysis and update.");
            PreferenceDTO preferencesWithImportance =
                preferenceAgentService.analyzeConversationForPreferenceUpdate(conversationId);
            log.info("Preferences with importance extracted: {}", preferencesWithImportance);
            updated = preferenceService.updatePreferences(preferencesWithImportance);
            if (updated != null) {
              log.info(
                  "Preferences updated successfully in the database. New preferences list: {}",
                  updated);
            }
          }

          log.info("--- PreferenceNode finished ---");
          nodeInformationStore.updateNodeInformation(PreferenceNode.NODE_ID, NodeState.COMPLETED);

          return Map.of(MainGraph.MainState.PREFERENCE_RESPONSE_KEY, List.of(updated));
        },
        graphExecutorService);
  }

  public static NodeInformation getNodeInformation() {
    return NodeInformation.builder()
        .id(NODE_ID)
        .name("Preference Node")
        .description(
            "Processes user-assistant conversation through Preference Agent "
                + "to extract user's long- and short-term travel preferences.")
        .prev(List.of(AssistantNode.NODE_ID))
        .next(List.of(CoordinatorNode.NODE_ID))
        .build();
  }
}
