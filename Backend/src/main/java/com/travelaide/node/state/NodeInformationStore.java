package com.travelaide.node.state;

import com.travelaide.user.CurrentUserService;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@CustomLog
public class NodeInformationStore {

  public static Map<String, Map<String, NodeInformationDTO>> nodeInformationMap = new HashMap<>();
  private final CurrentUserService currentUserService;

  private String getUserIdSafe() {
    try {
      return currentUserService.getId();
    } catch (IllegalStateException e) {
      log.warn("Unable to get current user id: {}", e.getMessage());
      return null;
    }
  }

  public void clearNodeInformationForUser() {
    String userId = getUserIdSafe();
    if (userId == null) {
      return;
    }
    nodeInformationMap.remove(userId);
  }

  public void updateNodeInformation(String nodeId, NodeState state) {
    String userId = getUserIdSafe();
    if (userId == null) {
      return;
    }

    nodeInformationMap
        .computeIfAbsent(
            userId,
            k -> {
              Map<String, NodeInformationDTO> initialNodes =
                  InitialGraphInformation.getInitialGraph().stream()
                      .collect(Collectors.toMap(NodeInformationDTO::getId, dto -> dto));
              return new HashMap<>(initialNodes);
            })
        .computeIfPresent(
            nodeId,
            (k, nodeInformation) -> {
              nodeInformation.setState(state);
              return nodeInformation;
            });
  }

  public void addNodeInformation(NodeInformationDTO nodeInformationDTO) {
    String userId = getUserIdSafe();
    if (userId == null) {
      return;
    }

    nodeInformationMap
        .computeIfAbsent(
            userId,
            k -> {
              Map<String, NodeInformationDTO> initialNodes =
                  InitialGraphInformation.getInitialGraph().stream()
                      .collect(Collectors.toMap(NodeInformationDTO::getId, dto -> dto));
              return new HashMap<>(initialNodes);
            })
        .putIfAbsent(nodeInformationDTO.getId(), nodeInformationDTO);
  }

  public void appendPrev(String nodeId, String prevNodeId) {
    String userId = getUserIdSafe();
    if (userId == null) {
      return;
    }

    nodeInformationMap
        .computeIfAbsent(
            userId,
            k -> {
              Map<String, NodeInformationDTO> initialNodes =
                  InitialGraphInformation.getInitialGraph().stream()
                      .collect(Collectors.toMap(NodeInformationDTO::getId, dto -> dto));
              return new HashMap<>(initialNodes);
            })
        .computeIfPresent(
            nodeId,
            (k, nodeInformation) -> {
              if (!(nodeInformation.getPrevIds() instanceof ArrayList)) {
                nodeInformation.setPrevIds(new ArrayList<>(nodeInformation.getPrevIds()));
              }

              nodeInformation.getPrevIds().add(prevNodeId);
              return nodeInformation;
            });
  }

  public List<NodeInformationDTO> getNodeInformation() {
    String userId = getUserIdSafe();
    if (userId == null) {
      return InitialGraphInformation.getInitialGraph();
    }
    Map<String, NodeInformationDTO> userNodes = nodeInformationMap.get(userId);
    if (userNodes == null) {
      return InitialGraphInformation.getInitialGraph();
    }
    return userNodes.values().stream().toList();
  }
}
