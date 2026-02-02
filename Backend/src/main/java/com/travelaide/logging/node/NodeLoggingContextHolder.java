package com.travelaide.logging.node;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class NodeLoggingContextHolder {
  @Getter private static NodeLogService nodeLogService;

  @Autowired
  public void setNodeLogService(NodeLogService service) {
    System.out.println("NodeLogService has been set in NodeLoggingContextHolder");
    NodeLoggingContextHolder.nodeLogService = service;
  }
}
