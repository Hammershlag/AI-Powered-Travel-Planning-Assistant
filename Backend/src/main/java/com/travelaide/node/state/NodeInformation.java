package com.travelaide.node.state;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NodeInformation {

  private String id;
  private String name;
  private String description;

  @Builder.Default private NodeType type = NodeType.NODE;
  @Builder.Default private NodeState state = NodeState.PENDING;

  @Builder.Default private String parentNodeId = null;
  @Builder.Default List<String> prev = List.of();
  @Builder.Default List<String> next = List.of();
}
