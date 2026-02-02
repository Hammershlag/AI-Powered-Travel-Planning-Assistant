package com.travelaide.node.state;

import com.travelaide.logging.node.NodeLog;
import com.travelaide.logging.node.NodeLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/api/nodes")
@RequiredArgsConstructor
public class NodeInformationController {

  private final NodeInformationService nodeInformationService;
  private final NodeLogService nodeLogService;

  @GetMapping
  @PreAuthorize("@permissionEvaluator.hasAnyRole('CHAT')")
  public List<NodeInformationDTO> getAllNodes() {
    return nodeInformationService.getAllNodes();
  }

  @GetMapping("/{nodeId}/logs")
  @PreAuthorize("@permissionEvaluator.hasAnyRole('CHAT')")
  public List<NodeLog> getNodeLogs(@PathVariable String nodeId) {
    return nodeLogService.getLogs(nodeId);
  }
}
