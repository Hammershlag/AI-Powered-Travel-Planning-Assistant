package com.travelaide.logging.node;

import com.travelaide.node.state.NodeInformation;
import com.travelaide.user.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class NodeLogService {

  private final Map<String, Map<String, List<NodeLog>>> userNodeLogs = new ConcurrentHashMap<>();
  private final CurrentUserService currentUserService;

  public void addLog(String nodeId, NodeLog log) {
    System.out.println(
        "Adding log for user "
            + currentUserService.getId()
            + ", node "
            + nodeId
            + ": "
            + log.getType());
    userNodeLogs
        .computeIfAbsent(currentUserService.getId(), userId -> new ConcurrentHashMap<>())
        .computeIfAbsent(nodeId, k -> Collections.synchronizedList(new ArrayList<>()))
        .add(log);
  }

  public List<NodeLog> getLogs(String nodeId) {
    Map<String, List<NodeLog>> nodeLogs = userNodeLogs.get(currentUserService.getId());
    if (nodeLogs == null) {
      return List.of();
    }
    return nodeLogs.getOrDefault(nodeId, List.of());
  }

  public void process(NodeLog log) {
    try {
      StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();

      for (StackTraceElement element : stackTrace) {
        String className = element.getClassName();

        if (className.contains("com.travelaide.logging") || className.contains("java.lang")) {
          continue;
        }

        Class<?> clazz = Class.forName(className);

        try {
          Method method = clazz.getMethod("getNodeInformation");
          NodeInformation info = (NodeInformation) method.invoke(null);

          if (info != null && info.getId() != null) {
            addLog(info.getId(), log);
            return;
          }
        } catch (NoSuchMethodException e) {
          // This class isn't a Node, keep looking up the stack
        }
      }
    } catch (Exception e) {
      // Fallback: if reflection fails, just let the standard log finish
    }
  }
}
