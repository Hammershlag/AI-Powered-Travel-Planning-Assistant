package com.travelaide.langchain.graphs.activities;

import com.travelaide.langchain.agents.activities.ActivityAgentFactory;
import com.travelaide.langchain.agents.activities.classification.ActivitiesSpecification;
import com.travelaide.langchain.agents.activities.classification.ActivityClassifierAgent;
import com.travelaide.langchain.graphs.domainSubGraph.ActivitiesSubGraphNode;
import com.travelaide.node.state.*;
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
public class ActivityClassifierNode extends Node
    implements AsyncNodeAction<ActivitiesSubGraph.ActivitiesSubGraphState> {

  private final ExecutorService graphExecutorService;
  private final ActivityClassifierAgent activityClassifierAgent;
  private final ActivityAgentFactory activityAgentFactory;

  public static final String NODE_ID = "activity_classifier";
  private final NodeInformationStore nodeInformationStore;

  @Override
  public CompletableFuture<Map<String, Object>> apply(
      ActivitiesSubGraph.ActivitiesSubGraphState state) {
    return CompletableFuture.supplyAsync(
        () -> {
          log.info("[ActivityClassifier] Starting classification of activities");
          nodeInformationStore.updateNodeInformation(
              ActivityClassifierNode.NODE_ID, NodeState.RUNNING);

          var generalPreferences = state.getGeneralPreferences();
          var activitiesPreferences = state.getActivitiesPreferences();

          log.info("[ActivityClassifier] General preferences: {}", generalPreferences);
          log.info("[ActivityClassifier] Activities preferences: {}", activitiesPreferences);

          JsonParsableMap generalPrefsMap;
          JsonParsableMap activitiesPrefsMap;

          if (generalPreferences instanceof JsonParsableMap) {
            generalPrefsMap = (JsonParsableMap) generalPreferences;
          } else {
            generalPrefsMap = new JsonParsableMap(new ArrayList<>());
            generalPrefsMap
                .getEntries()
                .add(new JsonParsableMap.Entry("general", generalPreferences.toString()));
          }

          if (activitiesPreferences instanceof JsonParsableMap) {
            activitiesPrefsMap = (JsonParsableMap) activitiesPreferences;
          } else {
            activitiesPrefsMap = new JsonParsableMap(new ArrayList<>());
            activitiesPrefsMap
                .getEntries()
                .add(new JsonParsableMap.Entry("activities", activitiesPreferences.toString()));
          }

          var joinedContext = JsonParsableMap.join(generalPrefsMap, activitiesPrefsMap);

          // Use classifier agent to determine which activity agents to create
          log.info(
              "[ActivityClassifier] Joined context for classifier: {}", joinedContext.toString());
          var specification =
              activityClassifierAgent.process(state.getConversationId(), joinedContext.toString());
          log.info("[ActivityClassifier] Classifier specification result: {}", specification);

          if (specification == null
              || specification.getAgentsSpecifications() == null
              || specification.getAgentsSpecifications().isEmpty()) {
            log.warn("[ActivityClassifier] No agent specifications returned by classifier");
            nodeInformationStore.updateNodeInformation(
                ActivityClassifierNode.NODE_ID, NodeState.FAILED);
            return Map.of(
                ActivitiesSubGraph.ActivitiesSubGraphState.ACTIVITY_AGENTS_KEY, new ArrayList<>());
          }

          log.info(
              "[ActivityClassifier] Attraction types determined by classifier: {}",
              specification.getAgentsSpecifications().stream()
                  .map(ActivitiesSpecification.AttractionAgentSpecification::getAttractionType)
                  .toList());

          // Create activity agents based on specification
          List<String> activityAgentNames =
              activityAgentFactory.createAttractionAgentsFromSpecificationAndGetNames(
                  specification);

          log.info("[ActivityClassifier] Created activity agents: {}", activityAgentNames);
          nodeInformationStore.updateNodeInformation(
              ActivityClassifierNode.NODE_ID, NodeState.COMPLETED);

          return Map.of(
              ActivitiesSubGraph.ActivitiesSubGraphState.ACTIVITY_AGENTS_KEY,
              new ArrayList<>(activityAgentNames));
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
        .name("Activity Classifier")
        .description("Classifies user preferences to determine which activity agents to create")
        .type(NodeType.NODE)
        .parentNodeId(ActivitiesSubGraphNode.NODE_ID)
        .prev(List.of("START"))
        .next(List.of(ActivitiesSubAgentsNode.NODE_ID))
        .build();
  }
}
