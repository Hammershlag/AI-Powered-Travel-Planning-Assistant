package com.travelaide.langchain.preferences;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

@Data
@AllArgsConstructor
public class Preference implements Serializable {
  private String key;
  private String value;
  private Short weight;
  private Integer count;
}
