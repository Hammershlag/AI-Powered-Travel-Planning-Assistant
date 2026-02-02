package com.travelaide.node.state;

import com.travelaide.langchain.graphs.accommodation.AccommodationCollectorNode;
import com.travelaide.langchain.graphs.accommodation.AccommodationDomainSplitPreferencesNode;
import com.travelaide.langchain.graphs.accommodation.HotelAgentNode;
import com.travelaide.langchain.graphs.activities.ActivitiesSubAgentsNode;
import com.travelaide.langchain.graphs.activities.ActivityClassifierNode;
import com.travelaide.langchain.graphs.activities.ActivityCollectorNode;
import com.travelaide.langchain.graphs.domainSubGraph.*;
import com.travelaide.langchain.graphs.main.AssistantNode;
import com.travelaide.langchain.graphs.main.CoordinatorNode;
import com.travelaide.langchain.graphs.main.DomainsSubGraphNode;
import com.travelaide.langchain.graphs.main.PreferenceNode;
import com.travelaide.langchain.graphs.negotiations.ItineraryNarrationNode;
import com.travelaide.langchain.graphs.negotiations.MediatorNode;
import com.travelaide.langchain.graphs.negotiations.acceptation.AcceptationCollectorNode;
import com.travelaide.langchain.graphs.negotiations.acceptation.AccommodationDomainItineraryAcceptationNode;
import com.travelaide.langchain.graphs.negotiations.acceptation.ActivityDomainItineraryAcceptationNode;
import com.travelaide.langchain.graphs.negotiations.acceptation.TransportationDomainItineraryAcceptationNode;
import com.travelaide.langchain.graphs.negotiations.ranking.AccommodationDomainRankingNode;
import com.travelaide.langchain.graphs.negotiations.ranking.ActivityDomainRankingNode;
import com.travelaide.langchain.graphs.negotiations.ranking.RankingCollectorNode;
import com.travelaide.langchain.graphs.negotiations.ranking.TransportationDomainRankingNode;
import com.travelaide.langchain.graphs.transportation.*;

import java.util.ArrayList;
import java.util.List;


public class InitialGraphInformation {

  public static List<NodeInformationDTO> getInitialGraph() {
    List<NodeInformationDTO> initialGraph = new ArrayList<>(List.of());
    initialGraph.add(NodeInformationMapper.toDTO(AssistantNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(PreferenceNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(CoordinatorNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(DomainsSubGraphNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(AccommodationSubGraphNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(ActivitiesSubGraphNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(TransportationSubGraphNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(DomainResponseCollectorNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(NegotiationsSubGraphNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(WalkAgentNode.getNodeInformation()));
    initialGraph.add(
        NodeInformationMapper.toDTO(TransportationDomainSplitPreferencesNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(TransportationCollectorNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(TransitAgentNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(FlightAgentNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(DriveAgentNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(BicycleAgentNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(HotelAgentNode.getNodeInformation()));
    initialGraph.add(
        NodeInformationMapper.toDTO(AccommodationDomainSplitPreferencesNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(AccommodationCollectorNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(ActivityCollectorNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(ActivitiesSubAgentsNode.getNodeInformation()));
    initialGraph.add(
        NodeInformationMapper.toDTO(AccommodationDomainRankingNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(ActivityDomainRankingNode.getNodeInformation()));
    initialGraph.add(
        NodeInformationMapper.toDTO(TransportationDomainRankingNode.getNodeInformation()));
    initialGraph.add(
        NodeInformationMapper.toDTO(
            AccommodationDomainItineraryAcceptationNode.getNodeInformation()));
    initialGraph.add(
        NodeInformationMapper.toDTO(ActivityDomainItineraryAcceptationNode.getNodeInformation()));
    initialGraph.add(
        NodeInformationMapper.toDTO(
            TransportationDomainItineraryAcceptationNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(RankingCollectorNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(AcceptationCollectorNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(ItineraryNarrationNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(MediatorNode.getNodeInformation()));
    initialGraph.add(NodeInformationMapper.toDTO(ActivityClassifierNode.getNodeInformation()));
    return initialGraph;
  }
}
