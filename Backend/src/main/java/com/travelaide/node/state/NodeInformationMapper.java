package com.travelaide.node.state;

import java.util.List;


public class NodeInformationMapper {

  public static NodeInformationDTO toDTO(NodeInformation node) {
    NodeInformationDTO dto = new NodeInformationDTO();
    dto.setId(node.getId());
    dto.setName(node.getName());
    dto.setDescription(node.getDescription());
    dto.setType(node.getType());
    dto.setState(node.getState());
    dto.setParentNodeId(node.getParentNodeId());
    dto.setPrevIds(List.copyOf(node.getPrev()));
    dto.setNextIds(List.copyOf(node.getNext()));
    return dto;
  }
}
