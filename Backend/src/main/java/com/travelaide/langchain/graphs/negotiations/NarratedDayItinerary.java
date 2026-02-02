package com.travelaide.langchain.graphs.negotiations;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.travelaide.utils.jsonschema.SchemaDescription;
import jakarta.validation.constraints.AssertTrue;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class NarratedDayItinerary extends DayItinerary implements Serializable {
  private static final long serialVersionUID = 1L;

  @SchemaDescription(
      "Storytelling text describing the day's plan. MUST use {{item_id}} placeholders for items.")
  private String narrative;

  @JsonIgnore
  private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{\\{(.*?)\\}\\}");

  @JsonIgnore
  @AssertTrue(
      message = "Narrative contains references to items that do not exist in the items list")
  public boolean isNarrativeConsistent() {
    if (narrative == null) return true;
    if (items == null) return false;

    Matcher matcher = PLACEHOLDER_PATTERN.matcher(narrative);
    Set<String> missingKeys = new HashSet<>();

    Set<String> availableIds = new HashSet<>();
    for (ItineraryItem item : items) {
      if (item.getId() != null) {
        availableIds.add(item.getId());
      }
    }

    while (matcher.find()) {
      String key = matcher.group(1).trim();
      if (!availableIds.contains(key)) {
        missingKeys.add(key);
      }
    }

    if (!missingKeys.isEmpty()) {
      System.err.println("Validation Error in Day " + dayNumber + ": Missing keys " + missingKeys);
      return false;
    }

    String strippedNarrative = narrative.replaceAll("\\{\\{.*?\\}\\}", "");
    return !strippedNarrative.contains("{") && !strippedNarrative.contains("}");
  }
}
