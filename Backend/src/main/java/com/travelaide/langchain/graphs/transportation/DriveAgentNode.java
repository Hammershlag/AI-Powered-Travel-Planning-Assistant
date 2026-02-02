package com.travelaide.langchain.graphs.transportation;

import com.travelaide.langchain.agents.transportation.subagents.drive.DriveAgent;
import com.travelaide.langchain.graphs.domainSubGraph.TransportationSubGraphNode;
import com.travelaide.node.state.Node;
import com.travelaide.node.state.NodeInformation;
import com.travelaide.node.state.NodeInformationStore;
import com.travelaide.node.state.NodeState;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.springframework.stereotype.Component;

@CustomLog
@Component
@RequiredArgsConstructor
public class DriveAgentNode extends Node
    implements AsyncNodeAction<TransportationSubGraph.TransportationSubGraphState> {
  private final DriveAgent driveAgent;
  public static final String NODE_ID = "googleDirectionsDrive";
  private final NodeInformationStore nodeInformationStore;
  private final ExecutorService graphExecutorService;

  @Override
  public CompletableFuture<Map<String, Object>> apply(
      TransportationSubGraph.TransportationSubGraphState state) {

    return CompletableFuture.supplyAsync(
        () -> {
          log.info("[TransportationProvider:{}] Started", NODE_ID);
          nodeInformationStore.updateNodeInformation(NODE_ID, NodeState.RUNNING);

          if (driveAgent == null) {
            log.warn(
                "[TransportationProvider:{}] DriveAgent is null. Returning empty result.", NODE_ID);
            nodeInformationStore.updateNodeInformation(NODE_ID, NodeState.FAILED);
            return Map.of(
                TransportationSubGraph.TransportationSubGraphState.DRIVE_RESPONSE_KEY,
                "Error processing drive agent: DriveAgent is not initialized");
          }

          var providerPreferences = state.getDrivePreferences();

          String prompt =
              String.format(
                  "Current user transportation preferences: %s; Current date and time: %s - plan dates no older than the current date",
                  providerPreferences.toString(), LocalDateTime.now().toString());

          var response = driveAgent.process(state.getConversationId(), prompt);

          log.info("[TransportationProvider:{}] Finished", NODE_ID);
          nodeInformationStore.updateNodeInformation(NODE_ID, NodeState.COMPLETED);

          return Map.of(
              TransportationSubGraph.TransportationSubGraphState.DRIVE_RESPONSE_KEY, response);
        },
        graphExecutorService);
  }

  @Override
  public String getNodeId() {
    return NODE_ID;
  }

  public static NodeInformation getNodeInformation() {
    return NodeInformation.builder()
        .id(NODE_ID)
        .name("Google Directions Drive Agent")
        .description("Agent that provides driving directions using Google Directions API")
        .parentNodeId(TransportationSubGraphNode.NODE_ID)
        .prev(List.of(TransportationDomainSplitPreferencesNode.NODE_ID))
        .next(List.of(TransportationCollectorNode.NODE_ID))
        .build();
  }
}
