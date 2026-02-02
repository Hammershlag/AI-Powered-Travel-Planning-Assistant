package com.travelaide.node.state;

import lombok.Getter;


@Getter
public enum NodeState {
  PENDING("PENDING"),
  RUNNING("RUNNING"),
  COMPLETED("COMPLETED"),
  FAILED("FAILED"),
  IDLE("IDLE"),
  PAUSED("PAUSED");

  private final String state;

  NodeState(String state) {
    this.state = state;
  }
}
