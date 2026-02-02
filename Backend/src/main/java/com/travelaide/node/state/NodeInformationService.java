package com.travelaide.node.state;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class NodeInformationService {

  private final NodeInformationStore nodeInformationStore;

  public List<NodeInformationDTO> getAllNodes() {
    return nodeInformationStore.getNodeInformation();
  }
}
