package com.travelaide.langchain.agents.activities;

import com.travelaide.langchain.agents.activities.classification.ActivitiesSpecification;
import com.travelaide.langchain.agents.activities.storage.ActivityAgentStore;
import com.travelaide.langchain.agents.format.AbstractFormattedAgent;
import lombok.AllArgsConstructor;
import lombok.CustomLog;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@CustomLog
@Service
@AllArgsConstructor
public class ActivityAgentFactory {

  private final ActivityAgentTemplate.Builder attractionAgentBuilder;
  private final ActivityAgentStore activityAgentStore;

  public AbstractFormattedAgent<ActivityResponse> createAttractionAgent(String attractionType) {
    var attractionAgent =
        attractionAgentBuilder
            .copy()
            .setAttractionType(attractionType.toLowerCase())
            .setAgentName(attractionType)
            .build();
    activityAgentStore.put(attractionType.toLowerCase(), attractionAgent);
    return attractionAgent;
  }

  public List<AbstractFormattedAgent<ActivityResponse>> createAttractionAgentsFromSpecification(
      ActivitiesSpecification specification) {
    log.info(
        "Creating attraction agents from specification {}",
        specification.getAgentsSpecifications().stream()
            .map(ActivitiesSpecification.AttractionAgentSpecification::getAttractionType)
            .map(String::toLowerCase)
            .toList());
    if (specification.getAgentsSpecifications() == null) {
      return List.of();
    }

    return specification.getAgentsSpecifications().stream()
        .map(ActivitiesSpecification.AttractionAgentSpecification::getAttractionType)
        .map(
            (attractionType) -> {
              if (activityAgentStore.containsKey(attractionType.toLowerCase())) {
                log.info("Found attraction agent with type {}", attractionType);
                return activityAgentStore.get(attractionType);
              }
              return createAttractionAgent(attractionType);
            })
        .toList();
  }

  public List<String> createAttractionAgentsFromSpecificationAndGetNames(
      ActivitiesSpecification specification) {
    log.info(
        "Creating attraction agents from specification {}",
        specification.getAgentsSpecifications().stream()
            .map(ActivitiesSpecification.AttractionAgentSpecification::getAttractionType)
            .map(String::toLowerCase)
            .toList());
    if (specification.getAgentsSpecifications() == null) {
      return List.of();
    }

    List<String> agentNames = new ArrayList<>();

    var agents =
        specification.getAgentsSpecifications().stream()
            .map(ActivitiesSpecification.AttractionAgentSpecification::getAttractionType)
            .map(
                (attractionType) -> {
                  agentNames.add(attractionType);
                  if (activityAgentStore.containsKey(attractionType.toLowerCase())) {
                    log.info("Found attraction agent with type {}", attractionType);
                    return activityAgentStore.get(attractionType);
                  }
                  return createAttractionAgent(attractionType);
                })
            .toList();

    return agentNames;
  }
}
