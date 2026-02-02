package com.travelaide.langchain.graphs.activities;

import com.travelaide.langchain.agents.activities.domain.ActivityDomainAgent;
import com.travelaide.langchain.graphs.domainSubGraph.ActivitiesSubGraphNode;
import com.travelaide.node.state.Node;
import com.travelaide.node.state.NodeInformation;
import com.travelaide.node.state.NodeInformationStore;
import com.travelaide.node.state.NodeState;
import com.travelaide.utils.jsonschema.JsonParsableMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.springframework.stereotype.Component;

@CustomLog
@Component
@RequiredArgsConstructor
public class ActivityDomainSplitPreferencesNode extends Node
    implements AsyncNodeAction<ActivitiesSubGraph.ActivitiesSubGraphState> {

  private final ExecutorService graphExecutorService;

  public static final String NODE_ID = "activity_domain_split_preferences";
  private final NodeInformationStore nodeInformationStore;

  @Override
  public CompletableFuture<Map<String, Object>> apply(
      ActivitiesSubGraph.ActivitiesSubGraphState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          log.info("[ActivityDomainSplitPreferences] Splitting preferences for activity agents");
          nodeInformationStore.updateNodeInformation(
              ActivityDomainSplitPreferencesNode.NODE_ID, NodeState.RUNNING);

          var generalPreferences = state.getGeneralPreferences();
          var activitiesPreferences = state.getActivitiesPreferences();
          var activityAgents = (List<String>) state.getActivityAgents();

          log.info("[ActivityDomainSplitPreferences] General preferences: {}", generalPreferences);
          log.info(
              "[ActivityDomainSplitPreferences] Activities preferences: {}", activitiesPreferences);
          log.info(
              "[ActivityDomainSplitPreferences] Activity agents from classifier: {}",
              activityAgents);

          if (activityAgents == null || activityAgents.isEmpty()) {
            log.warn("[ActivityDomainSplitPreferences] No activity agents found in state");
            return Map.of(
                ActivitiesSubGraph.ActivitiesSubGraphState.ACTIVITY_AGENT_PREFERENCES_KEY,
                new ArrayList<>());
          }

          List<JsonParsableMap> agentPreferences = new ArrayList<>();

          for (String agentName : activityAgents) {
            log.info("[ActivityDomainSplitPreferences] Processing agent: {}", agentName);

            // Create a set of preferences for each agent
            JsonParsableMap preferences = new JsonParsableMap(new ArrayList<>());
            preferences.getEntries().add(new JsonParsableMap.Entry("agent_name", agentName));
            preferences
                .getEntries()
                .add(new JsonParsableMap.Entry("general", generalPreferences.toString()));
            preferences
                .getEntries()
                .add(new JsonParsableMap.Entry("activities", activitiesPreferences.toString()));

            agentPreferences.add(preferences);
            log.info("[ActivityDomainSplitPreferences] Added preferences for agent: {}", agentName);
          }

          return Map.of(
              ActivitiesSubGraph.ActivitiesSubGraphState.ACTIVITY_AGENT_PREFERENCES_KEY,
              agentPreferences);
        },
        graphExecutorService);
  }

  @Override
  public String getNodeId() {
    return NODE_ID;
  }

  public static NodeInformation getNodeInformation() {
    return NodeInformation.builder()
        .id(NODE_ID)
        .name("Activity Domain Split Preferences Node")
        .description("Splits activity preferences for each activity domain agent.")
        .parentNodeId(ActivitiesSubGraphNode.NODE_ID)
        .prev(List.of("START"))
        .build();
  }
}
