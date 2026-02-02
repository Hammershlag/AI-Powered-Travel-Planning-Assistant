package com.travelaide.logging.node;

import com.travelaide.logging.LogType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NodeLog {

  private LogType type;
  private String message;
  private LocalDateTime timestamp;
}
