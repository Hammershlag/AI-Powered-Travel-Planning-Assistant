package com.travelaide.langchain.graphs.negotiations;

import lombok.Getter;

import java.io.Serializable;

@Getter
public enum ItemType implements Serializable {
  TRANSPORTATION("transportation"),
  ACCOMMODATION("accommodation"),
  ACTIVITY("activity");

  private final String name;

  ItemType(String name) {
    this.name = name;
  }
}
