package com.travelaide.node.state;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NodeInformationDTO {

  private String id;
  private String name;
  private String description;
  private NodeType type;
  private NodeState state;
  private String parentNodeId;
  private List<String> prevIds;
  private List<String> nextIds;
}
