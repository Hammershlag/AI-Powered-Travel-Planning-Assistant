package com.travelaide.langchain.agents.domain;

import com.travelaide.langchain.graphs.negotiations.ItineraryItem;
import com.travelaide.utils.jsonschema.NullableField;
import com.travelaide.utils.jsonschema.SchemaDescription;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

@Data
@SchemaDescription("The response object for Domain Agents.")
public class DomainEvaluationResponse implements Serializable {

  // --- RANKING MODE FIELDS ---

  @NullableField
  @SchemaDescription(
      "RANKING MODE: List of ACCOMMODATION options ranked from Best to Worst according to your domain's bias. Leave null if Acceptance Mode.")
  private List<ItineraryItem> rankedAccommodations;

  @NullableField
  @SchemaDescription(
      "RANKING MODE: List of ACTIVITY options ranked from Best to Worst according to your domain's bias. Leave null if Acceptance Mode.")
  private List<ItineraryItem> rankedActivities;

  @NullableField
  @SchemaDescription(
      "RANKING MODE: List of TRANSPORTATION options ranked from Best to Worst according to your domain's bias. Leave null if Acceptance Mode.")
  private List<ItineraryItem> rankedTransportation;

  @NullableField
  @SchemaDescription(
      "RANKING MODE: Detailed explanation of your ranking logic for all categories, referencing user preferences. Leave null if Acceptance Mode.")
  private String rankingReasoning;

  // --- ACCEPTANCE MODE FIELDS ---

  @NullableField
  @SchemaDescription(
      "ACCEPTANCE MODE: Set to 'true' if the itinerary is logical. Set to 'false' if there are conflicts.")
  private Boolean isAccepted;

  @NullableField
  @SchemaDescription("ACCEPTANCE MODE: If 'isAccepted' is false, provide a detailed critique.")
  private String feedback;

  @NullableField
  @SchemaDescription("ACCEPTANCE MODE: If 'isAccepted' is false, provide actionable suggestions.")
  private String modificationSuggestions;
}
