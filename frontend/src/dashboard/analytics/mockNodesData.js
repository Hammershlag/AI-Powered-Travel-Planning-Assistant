const NodeState = {
    PENDING: "PENDING",
    RUNNING: "RUNNING",
    COMPLETED: "COMPLETED",
    FAILED: "FAILED"
};

const NodeType = {
    NODE: "NODE",
    GRAPH: "GRAPH"
}

const staticNodesDataFromBackend = [
    {
        "id": "activities_sub_agents",
        "name": "Activities Sub-Agents Node",
        "description": "Node to handle sub-agents for activities",
        "type": "GRAPH",
        "state": "COMPLETED",
        "parentNodeId": "activities_subgraph",
        "prevIds": [
            "activity_classifier"
        ],
        "nextIds": [
            "END"
        ]
    },
    {
        "id": "negotiations_subgraph",
        "name": "Negotiations SubGraph Node",
        "description": "Handles negotiations between different domain responses to create a cohesive itinerary.",
        "type": "GRAPH",
        "state": "COMPLETED",
        "parentNodeId": "domains_subgraph",
        "prevIds": [
            "domain_response_collector_node"
        ],
        "nextIds": [
            "END"
        ]
    },
    {
        "id": "transportation_subgraph",
        "name": "Transportation SubGraph Node",
        "description": "Processes transportation preferences using the Transportation SubGraph.",
        "type": "GRAPH",
        "state": "COMPLETED",
        "parentNodeId": "domains_subgraph",
        "prevIds": [
            "START"
        ],
        "nextIds": [
            "domain_response_collector_node"
        ]
    },
    {
        "id": "activity_provider_fortresses",
        "name": "Activity Provider Node - fortresses",
        "description": "Node that processes activity preferences using the fortresses activity agent.",
        "type": "NODE",
        "state": "COMPLETED",
        "parentNodeId": "activities_sub_agents",
        "prevIds": [
            "START"
        ],
        "nextIds": [
            "activity_collector"
        ]
    },
    {
        "id": "googleDirectionsTransit",
        "name": "Google Directions Transit Agent",
        "description": "Agent that provides transit directions using Google Directions API",
        "type": "NODE",
        "state": "COMPLETED",
        "parentNodeId": "transportation_subgraph",
        "prevIds": [
            "transportation_split_preferences_node"
        ],
        "nextIds": [
            "transportation_collector"
        ]
    },
    {
        "id": "activities_subgraph",
        "name": "Activities SubGraph Node",
        "description": "Executes activity agents to gather activity options based on user preferences.",
        "type": "GRAPH",
        "state": "RUNNING",
        "parentNodeId": "domains_subgraph",
        "prevIds": [
            "START"
        ],
        "nextIds": [
            "domain_response_collector_node"
        ]
    },
    {
        "id": "accommodation_subgraph",
        "name": "Accommodation SubGraph Node",
        "description": "Processes accommodation preferences using the Accommodation SubGraph.",
        "type": "GRAPH",
        "state": "COMPLETED",
        "parentNodeId": "domains_subgraph",
        "prevIds": [
            "START"
        ],
        "nextIds": [
            "domain_response_collector_node"
        ]
    },
    {
        "id": "googleDirectionsBicycle",
        "name": "Google Directions Bicycle Agent",
        "description": "Agent that provides bicycle directions using Google Directions API",
        "type": "NODE",
        "state": "COMPLETED",
        "parentNodeId": "transportation_subgraph",
        "prevIds": [
            "transportation_split_preferences_node"
        ],
        "nextIds": [
            "transportation_collector"
        ]
    },
    {
        "id": "hotel",
        "name": "Hotel Agent Node",
        "description": "Node that processes hotel accommodation requests using HotelAgent.",
        "type": "NODE",
        "state": "COMPLETED",
        "parentNodeId": "accommodation_subgraph",
        "prevIds": [
            "accommodation_split_preferences_node"
        ],
        "nextIds": [
            "accommodation_collector"
        ]
    },
    {
        "id": "activity_provider_ancient castles",
        "name": "Activity Provider Node - ancient castles",
        "description": "Node that processes activity preferences using the ancient castles activity agent.",
        "type": "NODE",
        "state": "COMPLETED",
        "parentNodeId": "activities_sub_agents",
        "prevIds": [
            "START"
        ],
        "nextIds": [
            "activity_collector"
        ]
    },
    {
        "id": "activity_provider_middle ages",
        "name": "Activity Provider Node - middle ages",
        "description": "Node that processes activity preferences using the middle ages activity agent.",
        "type": "NODE",
        "state": "COMPLETED",
        "parentNodeId": "activities_sub_agents",
        "prevIds": [
            "START"
        ],
        "nextIds": [
            "activity_collector"
        ]
    },
    {
        "id": "activity_provider_equestrian activities",
        "name": "Activity Provider Node - equestrian activities",
        "description": "Node that processes activity preferences using the equestrian activities activity agent.",
        "type": "NODE",
        "state": "COMPLETED",
        "parentNodeId": "activities_sub_agents",
        "prevIds": [
            "START"
        ],
        "nextIds": [
            "activity_collector"
        ]
    },
    {
        "id": "activity_provider_ancient history",
        "name": "Activity Provider Node - ancient history",
        "description": "Node that processes activity preferences using the ancient history activity agent.",
        "type": "NODE",
        "state": "COMPLETED",
        "parentNodeId": "activities_sub_agents",
        "prevIds": [
            "START"
        ],
        "nextIds": [
            "activity_collector"
        ]
    },
    {
        "id": "coordinator",
        "name": "Coordinator Node",
        "description": "Processes assistant preferences and coordinates itinerary planning.",
        "type": "NODE",
        "state": "COMPLETED",
        "parentNodeId": null,
        "prevIds": [
            "assistant"
        ],
        "nextIds": [
            "domains_subgraph"
        ]
    },
    {
        "id": "googleDirectionsDrive",
        "name": "Google Directions Drive Agent",
        "description": "Agent that provides driving directions using Google Directions API",
        "type": "NODE",
        "state": "COMPLETED",
        "parentNodeId": "transportation_subgraph",
        "prevIds": [
            "transportation_split_preferences_node"
        ],
        "nextIds": [
            "transportation_collector"
        ]
    },
    {
        "id": "activity_provider_seaside",
        "name": "Activity Provider Node - seaside",
        "description": "Node that processes activity preferences using the seaside activity agent.",
        "type": "NODE",
        "state": "COMPLETED",
        "parentNodeId": "activities_sub_agents",
        "prevIds": [
            "START"
        ],
        "nextIds": [
            "activity_collector"
        ]
    },
    {
        "id": "transportation_split_preferences_node",
        "name": "Transportation Split Preferences Node",
        "description": "Splits the general and transportation preferences for the Transportation SubGraph.",
        "type": "NODE",
        "state": "RUNNING",
        "parentNodeId": "transportation_subgraph",
        "prevIds": [
            "START"
        ],
        "nextIds": [
            "googleDirectionsBicycle",
            "googleDirectionsDrive",
            "flights",
            "googleDirectionsTransit",
            "googleDirectionsWalk"
        ]
    },
    {
        "id": "assistant",
        "name": "Assistant Node",
        "description": "Processes user input through the Assistant Agent to generate responses and preferences.",
        "type": "NODE",
        "state": "COMPLETED",
        "parentNodeId": null,
        "prevIds": [
            "START"
        ],
        "nextIds": [
            "coordinator",
            "END"
        ]
    },
    {
        "id": "transportation_collector",
        "name": "Transportation Collector Node",
        "description": "Collects and aggregates transportation provider responses into a single structure",
        "type": "NODE",
        "state": "COMPLETED",
        "parentNodeId": "transportation_subgraph",
        "prevIds": [
            "flights",
            "googleDirectionsDrive",
            "googleDirectionsBicycle",
            "googleDirectionsTransit",
            "googleDirectionsWalk"
        ],
        "nextIds": [
            "END"
        ]
    },
    {
        "id": "domains_subgraph",
        "name": "Domains SubGraph Node",
        "description": "Executes the Domains SubGraph to generate itinerary based on user preferences.",
        "type": "GRAPH",
        "state": "COMPLETED",
        "parentNodeId": null,
        "prevIds": [
            "coordinator"
        ],
        "nextIds": [
            "END"
        ]
    },
    {
        "id": "accommodation_split_preferences_node",
        "name": "Accommodation Split Preferences Node",
        "description": "Splits accommodation-related preferences for processing.",
        "type": "NODE",
        "state": "COMPLETED",
        "parentNodeId": "accommodation_subgraph",
        "prevIds": [
            "START"
        ],
        "nextIds": [
            "hotel"
        ]
    },
    {
        "id": "googleDirectionsWalk",
        "name": "Walk Transportation Provider",
        "description": "Provides walking transportation options based on user preferences.",
        "type": "NODE",
        "state": "COMPLETED",
        "parentNodeId": "transportation_subgraph",
        "prevIds": [
            "transportation_split_preferences_node"
        ],
        "nextIds": [
            "transportation_collector"
        ]
    },
    {
        "id": "accommodation_collector",
        "name": "Accommodation Collector Node",
        "description": "Collects accommodation provider responses.",
        "type": "NODE",
        "state": "COMPLETED",
        "parentNodeId": "accommodation_subgraph",
        "prevIds": [
            "hotel"
        ],
        "nextIds": [
            "END"
        ]
    },
    {
        "id": "domain_response_collector_node",
        "name": "Domain Response Collector Node",
        "description": "Collects and logs responses from all domain subgraphs.",
        "type": "NODE",
        "state": "COMPLETED",
        "parentNodeId": "domains_subgraph",
        "prevIds": [
            "accommodation_subgraph",
            "activities_subgraph",
            "transportation_subgraph"
        ],
        "nextIds": [
            "negotiations_subgraph"
        ]
    },
    {
        "id": "flights",
        "name": "Flight Agent Node",
        "description": "Node responsible for processing flight transportation preferences using SerpAPI.",
        "type": "NODE",
        "state": "COMPLETED",
        "parentNodeId": "transportation_subgraph",
        "prevIds": [
            "transportation_split_preferences_node"
        ],
        "nextIds": [
            "transportation_collector"
        ]
    },
    {
        "id": "activity_collector",
        "name": "Activity Collector Node",
        "description": "Collects and aggregates responses from multiple activity agents.",
        "type": "NODE",
        "state": "PENDING",
        "parentNodeId": "activities_sub_agents",
        "prevIds": [
            "activity_provider_ancient castles",
            "activity_provider_fortresses",
            "activity_provider_middle ages",
            "activity_provider_ancient history",
            "activity_provider_seaside",
            "activity_provider_equestrian activities"
        ],
        "nextIds": [
            "END"
        ]
    }
];

export { NodeState, NodeType, staticNodesDataFromBackend };
