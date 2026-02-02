package com.travelaide.langchain.preferences;

import lombok.Getter;

@Getter
public enum Importance {
  VERY_UNLIKED(-8),
  UNLIKED(-4),
  NEUTRAL(0),
  LIKED(4),
  VERY_LIKED(8);

  private final int scalar;

  Importance(int scalar) {
    this.scalar = scalar;
  }
}
