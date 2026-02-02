package com.travelaide.langchain.agents.assistant;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.travelaide.utils.jsonschema.SchemaDescription;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AssistantAgentResponse implements Serializable {

  @SchemaDescription(
      "Response from the assistant, this field should be populated if user is not done."
          + "This field should only contain next question for the user what information to provide. "
          + "DO NOT include any kind of suggestions.")
  private String response;

  @SchemaDescription(
      "Whether the user has finished giving preferences, set it to true if user implies in any way that he is done")
  private boolean done;
}
