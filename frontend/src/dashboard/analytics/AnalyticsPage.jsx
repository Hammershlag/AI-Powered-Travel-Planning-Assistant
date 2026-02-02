import React, { useState, useMemo, useRef, useEffect } from 'react';
import {useLocation, useNavigate} from 'react-router-dom';
import styles from "./AnalyticsPage.module.css";
import Navbar from "../navbar/Navbar.jsx";
import {NodeType} from './mockNodesData.js';
import Loading from "../../loading/Loading.jsx";

const BACKEND_API_URL = import.meta.env.VITE_BACKEND_BASE_URL;
const POLLING_INTERVAL = 5000; // 5 seconds

export default function AnalyticsPage() {
    const navigate = useNavigate();
    const location = useLocation();

    const [selectedNode, setSelectedNode] = useState(null);
    const [zoomLevel, setZoomLevel] = useState(1);
    const [nodesData, setNodesData] = useState([]);
    const [currentLogs, setCurrentLogs] = useState([]);
    const [isLoading, setIsLoading] = useState(false);
    const [error, setError] = useState(null);
    const detailsPanelRef = useRef(null);
    const graphContainerRef = useRef(null);
    const pollingIntervalRef = useRef(null);
    const logsPollingIntervalRef = useRef(null);

    const conversationId = location.state?.conversationId;

    const handleBackToChat = () => {
        if (conversationId) {
            navigate(`/chat/${conversationId}`);
        } else {
            navigate('/chat');
        }
    };

    const fetchAllNodes = async () => {
        try {
            setIsLoading(true);
            setError(null);

            const response = await fetch(`${BACKEND_API_URL}/api/nodes`, {
                method: 'GET',
                credentials: 'include',
                headers: {
                    'Content-Type': 'application/json',
                },
            });

            if (!response.ok) {
                alert(`Error fetching graph data. Status: ${response.status}`);
            }

            const data = await response.json();
            setNodesData(data);
        } catch (err) {
            console.error('Error fetching nodes:', err, ', status: ', err.status);
            setError(err.message);
        } finally {
            setIsLoading(false);
        }
    };

    const fetchLogsForNode = async (nodeId) => {
        try {
            const response = await fetch(`${BACKEND_API_URL}/api/nodes/${nodeId}/logs`, {
                method: 'GET',
                credentials: 'include',
                headers: {
                    'Content-Type': 'application/json',
                },
            });

            if (!response.ok) {
                alert(`Error fetching logs for node ${nodeId}. Status: ${response.status}`);
            }

            const data = await response.json();
            setCurrentLogs(data);
        } catch (err) {
            setError(err.message);
            setCurrentLogs([]);
        }
    };

    const formatLogTime = (timestamp) => {
        try {
            const date = new Date(timestamp);
            return date.toLocaleTimeString('en-US', {
                hour: '2-digit',
                minute: '2-digit',
                second: '2-digit',
                hour12: false
            });
        } catch {
            return timestamp;
        }
    };

    const getLogTypeColor = (type) => {
        const colors = {
            INFO: '#3b82f6',
            DEBUG: '#8b5cf6',
            WARN: '#f59e0b',
            ERROR: '#ef4444',
            TRACE: '#10b981',
        };
        return colors[type] || '#64748b';
    };

    useEffect(() => {
        fetchAllNodes();

        pollingIntervalRef.current = setInterval(() => {
            fetchAllNodes();
        }, POLLING_INTERVAL);

        return () => {
            if (pollingIntervalRef.current) {
                clearInterval(pollingIntervalRef.current);
            }
        };
    }, []);

    useEffect(() => {
        const handleClickOutside = (event) => {
            if (detailsPanelRef.current && !detailsPanelRef.current.contains(event.target)) {
                setSelectedNode(null);
            }
        };

        if (selectedNode) {
            document.addEventListener('mousedown', handleClickOutside);

            fetchLogsForNode(selectedNode.id);

            logsPollingIntervalRef.current = setInterval(() => {
                fetchLogsForNode(selectedNode.id);
            }, POLLING_INTERVAL);
        } else {
            setCurrentLogs([]);

            if (logsPollingIntervalRef.current) {
                clearInterval(logsPollingIntervalRef.current);
                logsPollingIntervalRef.current = null;
            }
        }

        return () => {
            document.removeEventListener('mousedown', handleClickOutside);

            if (logsPollingIntervalRef.current) {
                clearInterval(logsPollingIntervalRef.current);
                logsPollingIntervalRef.current = null;
            }
        };
    }, [selectedNode]);

    // Zoom with Ctrl+Scroll
    useEffect(() => {
        const handleWheel = (e) => {
            const container = graphContainerRef.current;
            if (!container || !container.contains(e.target)) {
                return;
            }

            if (e.ctrlKey) {
                e.preventDefault();
                e.stopPropagation();
                const delta = e.deltaY > 0 ? -0.1 : 0.1;
                setZoomLevel(prev => Math.max(0.3, Math.min(3, prev + delta)));
            }
        };

        document.addEventListener('wheel', handleWheel, { passive: false, capture: true });

        return () => {
            document.removeEventListener('wheel', handleWheel, { capture: true });
        };
    }, []);

    // Zoom with keyboard shortcuts
    useEffect(() => {
        const handleKeyDown = (e) => {
            if (e.ctrlKey || e.metaKey) {
                if (e.key === '+' || e.key === '=') {
                    e.preventDefault();
                    setZoomLevel(prev => Math.min(3, prev + 0.1));
                } else if (e.key === '-' || e.key === '_') {
                    e.preventDefault();
                    setZoomLevel(prev => Math.max(0.3, prev - 0.1));
                } else if (e.key === '0') {
                    e.preventDefault();
                    setZoomLevel(1);
                }
            }
        };

        window.addEventListener('keydown', handleKeyDown);
        return () => window.removeEventListener('keydown', handleKeyDown);
    }, []);

    const handleZoomIn = () => {
        setZoomLevel(prev => Math.min(3, prev + 0.1));
    };

    const handleZoomOut = () => {
        setZoomLevel(prev => Math.max(0.3, prev - 0.1));
    };

    const handleZoomReset = () => {
        setZoomLevel(1);
    };

    const processedNodes = useMemo(() => {
        const filteredNodes = nodesData
            .filter(node => node.id !== 'START' && node.id !== 'END')
            .map(n => ({
                ...n,
                prev: n.prevIds.filter(id => id !== 'START' && id !== 'END'),
                next: n.nextIds.filter(id => id !== 'START' && id !== 'END'),
                children: []
            }));
        const nodes = filteredNodes.map(node => ({ ...node, children: [] }));

        const nodeMap = new Map(nodes.map(n => [n.id, n]));

        // Populate children arrays based on parentNodeId
        nodes.forEach(node => {
            if (node.parentNodeId) {
                const parent = nodeMap.get(node.parentNodeId);
                if (parent) {
                    parent.children.push(node.id);
                }
            }
        });

        return nodes;
    }, [nodesData]);

    const getStateColor = (state) => ({
        COMPLETED: '#10b981', RUNNING: '#3b82f6', PENDING: '#f59e0b',
        FAILED: '#ef4444'
    }[state] || '#9ca3af');

    const calculateLevelDimensions = (nodeIds, nodeMap, graphBounds, spacing) => {
        const maxHeightInLevel = Math.max(...nodeIds.map(nodeId => {
            const node = nodeMap.get(nodeId);
            return node.type === NodeType.GRAPH ? (graphBounds.get(nodeId)?.height || 0) : 90;
        }), 0);

        // Calculate total width including graph widths and spacing
        const nodeWidths = nodeIds.map(nodeId => {
            const node = nodeMap.get(nodeId);
            if (node.type === NodeType.GRAPH) {
                const nodeBounds = graphBounds.get(nodeId);
                return nodeBounds ? nodeBounds.width : 90;
            }
            return 90; // Regular node diameter
        });

        const totalWidth = nodeWidths.reduce((sum, width) => sum + width, 0) +
            (nodeIds.length - 1) * spacing;

        return { maxHeightInLevel, totalWidth, nodeWidths };
    };

    const layoutData = useMemo(() => {
        const nodes = processedNodes;
        const nodeMap = new Map(nodes.map(n => [n.id, n]));
        const topLevelNodes = nodes.filter(n => !n.parentNodeId);
        const graphBounds = new Map();

        const assignLevels = (nodeIds, parentId = null) => {
            const visited = new Set();
            const levels = new Map();

            const traverse = (nodeId, level) => {
                if (visited.has(nodeId)) return;
                visited.add(nodeId);
                levels.set(nodeId, Math.max(levels.get(nodeId) || 0, level));

                const node = nodeMap.get(nodeId);
                if (!node?.next) return;

                node.next.forEach(nextId => {
                    const nextNode = nodeMap.get(nextId);
                    const sameScope = parentId ? nextNode?.parentNodeId === parentId : !nextNode?.parentNodeId;
                    if (nextNode && sameScope) traverse(nextId, level + 1);
                });
            };

            const rootNodes = nodeIds.filter(n => n.prev.length === 0 ||
                (parentId && !n.prev.some(prevId => nodeMap.get(prevId)?.parentNodeId === parentId)));
            rootNodes.forEach(n => traverse(n.id, 0));
            return levels;
        };

        const calculateChildrenLayout = (graphNode) => {
            if (!graphNode.children?.length) {
                return null;
            }

            const childNodes = graphNode.children.map(id => nodeMap.get(id)).filter(Boolean);

            // Process nested graphs
            childNodes.forEach(child => {
                if (child.type === NodeType.GRAPH && !graphBounds.has(child.id)) {
                    const nestedBounds = calculateChildrenLayout(child);
                    if (nestedBounds) {
                        graphBounds.set(child.id, nestedBounds);
                    }
                }
            });

            const childLevels = assignLevels(childNodes, graphNode.id);
            const childLevelGroups = new Map();
            childLevels.forEach((level, nodeId) => {
                if (!childLevelGroups.has(level)) childLevelGroups.set(level, []);
                childLevelGroups.get(level).push(nodeId);
            });

            const childSpacing = 40;
            const childVertSpacing = 120;
            const nodeRadius = 45;
            const padding = 35;
            const bounds = { minX: Infinity, maxX: -Infinity, minY: Infinity, maxY: -Infinity };
            const childPositions = new Map();

            let currentChildY = 0;
            const maxChildLevel = Math.max(...childLevels.values(), 0);

            // Calculate the maximum number of nodes at any level to determine graph width
            let maxNodesAtAnyLevel = 0;
            for (let level = 0; level <= maxChildLevel; level++) {
                const nodeIds = childLevelGroups.get(level) || [];
                maxNodesAtAnyLevel = Math.max(maxNodesAtAnyLevel, nodeIds.length);
            }

            for (let level = 0; level <= maxChildLevel; level++) {
                const nodeIds = childLevelGroups.get(level) || [];

                const { maxHeightInLevel, totalWidth, nodeWidths } = calculateLevelDimensions(
                    nodeIds,
                    nodeMap,
                    graphBounds,
                    childSpacing
                );

                let currentX = -totalWidth / 2;

                nodeIds.forEach((nodeId, index) => {
                    const nodeWidth = nodeWidths[index];
                    const x = currentX + nodeWidth / 2;
                    const y = currentChildY;
                    childPositions.set(nodeId, { x, y });

                    const node = nodeMap.get(nodeId);
                    if (node.type === NodeType.GRAPH) {
                        const nodeBounds = graphBounds.get(nodeId);
                        if (nodeBounds) {
                            bounds.minX = Math.min(bounds.minX, x + nodeBounds.minX);
                            bounds.maxX = Math.max(bounds.maxX, x + nodeBounds.maxX);
                            bounds.minY = Math.min(bounds.minY, y + nodeBounds.minY);
                            bounds.maxY = Math.max(bounds.maxY, y + nodeBounds.maxY);
                        }
                    } else {
                        bounds.minX = Math.min(bounds.minX, x - nodeRadius);
                        bounds.maxX = Math.max(bounds.maxX, x + nodeRadius);
                        bounds.minY = Math.min(bounds.minY, y - nodeRadius);
                        bounds.maxY = Math.max(bounds.maxY, y + nodeRadius);
                    }

                    currentX += nodeWidth + childSpacing;
                });

                currentChildY += Math.max(maxHeightInLevel, childVertSpacing);
            }

            return {
                minX: bounds.minX - padding,
                maxX: bounds.maxX + padding,
                minY: bounds.minY - padding,
                maxY: bounds.maxY + padding,
                width: bounds.maxX - bounds.minX + 2 * padding,
                height: bounds.maxY - bounds.minY + 2 * padding,
                childPositions
            };
        };

        // Calculate graph bounds for top-level nodes
        topLevelNodes.forEach(node => {
            if (node.type === NodeType.GRAPH) {
                const bounds = calculateChildrenLayout(node);
                if (bounds) {
                    graphBounds.set(node.id, bounds);
                }
            }
        });

        // Assign levels and group top-level nodes
        const levels = assignLevels(topLevelNodes);
        const levelGroups = new Map();
        levels.forEach((level, nodeId) => {
            if (!levelGroups.has(level)) levelGroups.set(level, []);
            levelGroups.get(level).push(nodeId);
        });

        // Calculate positions
        const positions = new Map();
        const horizontalSpacing = 150;
        const baseVerticalSpacing = 220;
        let currentY = 0;
        const maxLevel = Math.max(...levels.values(), 0);

        for (let level = 0; level <= maxLevel; level++) {
            const nodeIds = levelGroups.get(level) || [];

            const { maxHeightInLevel, totalWidth, nodeWidths } = calculateLevelDimensions(
                nodeIds,
                nodeMap,
                graphBounds,
                horizontalSpacing
            );

            let currentX = -totalWidth / 2;

            nodeIds.forEach((nodeId, index) => {
                const nodeWidth = nodeWidths[index];
                const x = currentX + nodeWidth / 2;
                const y = currentY;
                positions.set(nodeId, { x, y });

                currentX += nodeWidth + horizontalSpacing;
            });

            currentY += Math.max(maxHeightInLevel, baseVerticalSpacing);
        }

        // Store child positions
        graphBounds.forEach((bounds) => {
            bounds.childPositions?.forEach((pos, childId) => {
                positions.set(childId, pos);
            });
        });

        // Absolute position with regard to parent graph
        const getAbsolutePosition = (nodeId) => {
            const node = nodeMap.get(nodeId);
            const pos = positions.get(nodeId);
            if (!node || !pos) return null;

            if (node.parentNodeId) {
                const parentPos = positions.get(node.parentNodeId);
                if (parentPos) return { x: parentPos.x + pos.x, y: parentPos.y + pos.y };
            }
            return pos;
        };

        // Bottom-center exit point for GRAPH nodes
        const getGraphExitPoint = (graphId) => {
            const bounds = graphBounds.get(graphId);
            const graphPos = positions.get(graphId);
            if (!bounds || !graphPos) return null;

            return {
                x: graphPos.x,
                y: graphPos.y + 2* bounds.height - bounds.minY + 65
            };
        };

        // Connection point on graph border (for entry points)
        const getGraphConnectionPoint = (graphId, fromX, fromY) => {
            const bounds = graphBounds.get(graphId);
            const graphPos = positions.get(graphId);
            if (!bounds || !graphPos) return null;

            const centerX = graphPos.x;
            const centerY = graphPos.y;
            const dx = fromX - centerX;
            const dy = fromY - centerY;
            const angle = Math.atan2(dy, dx);

            const left = centerX + bounds.minX;
            const right = centerX + bounds.maxX;
            const top = centerY + bounds.minY;
            const bottom = centerY + bounds.maxY;
            const width = bounds.maxX - bounds.minX;
            const height = bounds.maxY - bounds.minY;
            const cornerAngle = Math.atan2(height, width);
            const absAngle = Math.abs(angle);

            let x, y;
            if (absAngle <= cornerAngle) {
                x = right;
                y = centerY - (right - centerX) * Math.tan(angle);
            } else if (absAngle >= Math.PI - cornerAngle) {
                x = left;
                y = centerY - (left - centerX) * Math.tan(angle);
            } else if (angle > 0) {
                y = bottom;
                x = centerX - (bottom - centerY) / Math.tan(angle);
            } else {
                y = top;
                x = centerX - (top - centerY) / Math.tan(angle);
            }

            return { x, y };
        };

        // Edges
        const crossBoundaryEdges = [];
        const topLevelEdges = [];
        const edgesByParent = new Map();

        nodes.forEach(node => {

            node.next.forEach(nextId => {
                const nextNode = nodeMap.get(nextId);
                const start = positions.get(node.id);
                const end = positions.get(nextId);

                if (!nextNode || !start || !end) {
                    return;
                }

                // For same nesting level
                if (nextNode.parentNodeId === node.parentNodeId) {

                    let x1 = start.x, y1 = start.y, x2 = end.x, y2 = end.y;
                    let offsetStart = 45, offsetEnd = 45;

                    const absStart = getAbsolutePosition(node.id);
                    const absEnd = getAbsolutePosition(nextId);

                    // Adjust for GRAPH node source
                    if (node.type === NodeType.GRAPH) {
                        const exitPoint = getGraphExitPoint(node.id);
                        if (exitPoint) {
                            if (node.parentNodeId) {
                                const parentPos = positions.get(node.parentNodeId);
                                if (parentPos) {
                                    x1 = exitPoint.x - parentPos.x;
                                    y1 = exitPoint.y - parentPos.y;
                                }
                            } else {
                                x1 = exitPoint.x;
                                y1 = exitPoint.y;
                            }
                            offsetStart = 0;
                        }
                    }

                    // Adjust for GRAPH node target
                    if (nextNode.type === NodeType.GRAPH && absStart && absEnd) {
                        const entryPoint = getGraphConnectionPoint(nextId, absStart.x, absStart.y);
                        if (entryPoint) {
                            if (nextNode.parentNodeId) {
                                const parentPos = positions.get(nextNode.parentNodeId);
                                if (parentPos) {
                                    x2 = entryPoint.x - parentPos.x;
                                    y2 = entryPoint.y - parentPos.y;
                                }
                            } else {
                                x2 = entryPoint.x;
                                y2 = entryPoint.y;
                            }
                            offsetEnd = 0;
                        }
                    }

                    const dx = x2 - x1;
                    const dy = y2 - y1;
                    const distance = Math.sqrt(dx * dx + dy * dy);

                    if (distance > 0) {
                        const dirX = dx / distance;
                        const dirY = dy / distance;

                        const edge = {
                            from: node.id,
                            to: nextId,
                            x1: x1 + dirX * offsetStart,
                            y1: y1 + dirY * offsetStart,
                            x2: x2 - dirX * offsetEnd,
                            y2: y2 - dirY * offsetEnd,
                            parentId: node.parentNodeId
                        };

                        if (node.parentNodeId) {
                        if (!edgesByParent.has(node.parentNodeId)) {
                            edgesByParent.set(node.parentNodeId, []);
                        }
                        edgesByParent.get(node.parentNodeId).push(edge);
                    } else {
                        topLevelEdges.push(edge);
                    }
                }
            } else if (node.parentNodeId && !nextNode.parentNodeId) {
                    // Cross-boundary edge
                    const absStart = getAbsolutePosition(node.id);
                    const absEnd = getAbsolutePosition(nextId);

                    if (absStart && absEnd) {
                        let x2 = absEnd.x, y2 = absEnd.y, offsetEnd = 45;

                        if (nextNode.type === NodeType.GRAPH) {
                            const entryPoint = getGraphConnectionPoint(nextId, absStart.x, absStart.y);
                            if (entryPoint) {                                x2 = entryPoint.x;
                                y2 = entryPoint.y;
                                offsetEnd = 0;
                            }
                        }

                        const dx = x2 - absStart.x;
                        const dy = y2 - absStart.y;
                        const distance = Math.sqrt(dx * dx + dy * dy);

                        if (distance > 0) {
                            const dirX = dx / distance;
                            const dirY = dy / distance;

                            const edge = {
                                from: node.id,
                                to: nextId,
                                x1: absStart.x + dirX * 45,
                                y1: absStart.y + dirY * 45,
                                x2: x2 - dirX * offsetEnd,
                                y2: y2 - dirY * offsetEnd,
                                fromParent: node.parentNodeId
                            };

                            crossBoundaryEdges.push(edge);
                        }
                    }
                }
            });
        });

        return { positions, graphBounds, nodeMap, crossBoundaryEdges, topLevelEdges, edgesByParent };
    }, [processedNodes]);

    const { positions, graphBounds, nodeMap, crossBoundaryEdges, topLevelEdges, edgesByParent } = layoutData;

    const viewBox = useMemo(() => {
        if (positions.size === 0) return "0 0 1000 1000";

        let minX = Infinity, maxX = -Infinity, minY = Infinity, maxY = -Infinity;

        positions.forEach((pos, nodeId) => {
            const node = nodeMap.get(nodeId);
            if (!node) return;

            if (node.type === NodeType.GRAPH) {
                const bounds = graphBounds.get(nodeId);
                if (bounds) {
                    minX = Math.min(minX, pos.x + bounds.minX);
                    maxX = Math.max(maxX, pos.x + bounds.maxX);
                    minY = Math.min(minY, pos.y + bounds.minY);
                    maxY = Math.max(maxY, pos.y + bounds.maxY);
                }
            } else {
                // Regular node (radius = 45)
                minX = Math.min(minX, pos.x - 45);
                maxX = Math.max(maxX, pos.x + 45);
                minY = Math.min(minY, pos.y - 45);
                maxY = Math.max(maxY, pos.y + 45);
            }
        });

        const padding = 100;
        minX -= padding;
        maxX += padding;
        minY -= padding;
        maxY += padding;

        const width = maxX - minX;
        const height = maxY - minY;

        return `${minX} ${minY} ${width} ${height}`;
    }, [positions, graphBounds, nodeMap]);

    // Render either a NODE or a GRAPH
    const renderNode = (node, depth = 0) => {
        const pos = positions.get(node.id);
        if (!pos) return null;

        if (node.type === NodeType.GRAPH) {
            const bounds = graphBounds.get(node.id);
            if (!bounds) return null;

            return (
                <g key={node.id} transform={`translate(${pos.x}, ${pos.y})`}>
                    {/* GRAPH container border */}
                    <rect
                        x={bounds.minX}
                        y={bounds.minY}
                        width={bounds.width}
                        height={bounds.height}
                        rx="12"
                        ry="12"
                        className={styles.graphBorder}
                        onClick={() => setSelectedNode(node)}
                    />

                    {/* GRAPH label */}
                    <text
                        x={bounds.minX + 10}
                        y={bounds.minY - 10}
                        className={styles.graphLabel}
                    >
                        {node.name.replace('Node', '')}
                    </text>

                    {/* Edges within this graph */}
                    <g>
                        {(edgesByParent.get(node.id) || []).map((edge, i) => (
                            <line
                                key={`edge-${node.id}-${i}`}
                                x1={edge.x1}
                                y1={edge.y1}
                                x2={edge.x2}
                                y2={edge.y2}
                                className={styles.edge}
                                markerEnd="url(#arrowhead)"
                            />
                        ))}
                    </g>

                    {/* Render child nodes */}
                    {node.children.map(childId => {
                        const childNode = nodeMap.get(childId);
                        if (!childNode) return null;
                        return renderNode(childNode, depth + 1);
                    })}
                </g>
            );
        } else {
            const nodeText = node.name.replace('Node', '').trim();
            const maxCharsPerLine = 8;
            const words = nodeText.split(/\s+/);
            const lines = [];
            let currentLine = '';

            // Wrap text to fit within the circle
            words.forEach(word => {
                if ((currentLine + ' ' + word).trim().length <= maxCharsPerLine) {
                    currentLine = (currentLine + ' ' + word).trim();
                } else {
                    if (currentLine) lines.push(currentLine);
                    currentLine = word;
                }
            });
            if (currentLine) lines.push(currentLine);

            // Limit to 3 lines max within a node
            const displayLines = lines.slice(0, 3);
            if (lines.length > 3) {
                displayLines[2] = displayLines[2].substring(0, 6) + '...';
            }

            const lineHeight = 11;
            const totalHeight = displayLines.length * lineHeight;
            const startY = -(totalHeight / 2) + (lineHeight / 2);

            return (
                <g
                    key={node.id}
                    transform={`translate(${pos.x}, ${pos.y})`}
                    onClick={(e) => {
                        if (depth > 0) e.stopPropagation();
                        setSelectedNode(node);
                    }}
                    className={styles.nodeGroup}
                >
                    <circle
                        r="45"
                        fill={getStateColor(node.state)}
                        className={`${styles.nodeCircle} ${node.state === 'RUNNING' ? styles.pulsingNode : ''}`}
                    />
                    {displayLines.map((line, i) => (
                        <text
                            key={i}
                            y={startY + i * lineHeight}
                            textAnchor="middle"
                            className={styles.nodeText}
                        >
                            {line}
                        </text>
                    ))}
                </g>
            );
        }
    };

    return (
        <div className={styles.analyticsPageContainer}>
            <Navbar />
            <div className={styles.analyticsContent}>
                <div className={styles.headerContainer}>
                    <button
                        onClick={handleBackToChat}
                        className={styles.buttons}
                    >
                        ← Back to Chat
                    </button>
                </div>

                { (isLoading && !error) && (
                    <Loading />
                )}

                {(error && !isLoading) && (
                    <div className={styles.errorBanner}>
                        <span>Error loading data: {error}</span>
                        <button
                            onClick={() => {
                                setError(null);
                                fetchAllNodes();
                            }}
                            className={styles.retryButton}
                        >
                            Retry
                        </button>
                    </div>
                )}

                {(!isLoading && !error) && (
                    <div className={styles.mainContainer}>
                        <div className={styles.graphContainer} ref={graphContainerRef}>
                            <div className={styles.zoomControls}>
                                <button
                                    className={styles.zoomButton}
                                    onClick={handleZoomIn}
                                    title="Zoom In (Ctrl +)"
                                >
                                    +
                                </button>
                                <button
                                    className={styles.zoomButton}
                                    onClick={handleZoomReset}
                                    title="Reset Zoom (Ctrl 0)"
                                >
                                    {Math.round(zoomLevel * 100)}%
                                </button>
                                <button
                                    className={styles.zoomButton}
                                    onClick={handleZoomOut}
                                    title="Zoom Out (Ctrl -)"
                                >
                                    −
                                </button>
                            </div>

                            <svg
                                className={styles.graphSvg}
                                viewBox={viewBox}
                                style={{ transform: `scale(${zoomLevel})`, transformOrigin: 'top left' }}
                            >
                                <defs>
                                    <marker
                                        id="arrowhead"
                                        markerWidth="10"
                                        markerHeight="10"
                                        refX="9"
                                        refY="3"
                                        orient="auto"
                                    >
                                        <polygon points="0 0, 10 3, 0 6" fill="#64748b" />
                                    </marker>
                                </defs>

                                <g>
                                    {topLevelEdges.map((edge, i) => (
                                        <line
                                            key={i}
                                            x1={edge.x1}
                                            y1={edge.y1}
                                            x2={edge.x2}
                                            y2={edge.y2}
                                            className={styles.edge}
                                            markerEnd="url(#arrowhead)"
                                        />
                                    ))}
                                </g>

                                <g>
                                    {crossBoundaryEdges.map((edge, i) => (
                                        <line
                                            key={`cross-${i}`}
                                            x1={edge.x1}
                                            y1={edge.y1}
                                            x2={edge.x2}
                                            y2={edge.y2}
                                            className={styles.crossBoundaryEdge}
                                            markerEnd="url(#arrowhead)"
                                        />
                                    ))}
                                </g>

                                <g>
                                    {processedNodes.filter(n => !n.parentNodeId).map(node => renderNode(node))}
                                </g>
                            </svg>
                        </div>

                        {selectedNode && (
                            <div className={styles.detailsPanel} ref={detailsPanelRef}>
                                <div className={styles.detailsHeader}>
                                    <h3>{selectedNode.name}</h3>
                                    <button
                                        onClick={() => setSelectedNode(null)}
                                        className={styles.closeButton}
                                    >
                                        ×
                                    </button>
                                </div>
                                <p className={styles.description}>{selectedNode.description}</p>
                                <div className={styles.statusBadge} style={{ backgroundColor: getStateColor(selectedNode.state) }}>
                                    {selectedNode.state}
                                </div>
                                <div className={styles.logsSection}>
                                    <h4>Logs</h4>
                                    <div className={styles.logsList}>
                                        {currentLogs.length === 0 ? (
                                            <div className={styles.noLogs}>No logs available</div>
                                        ) : (
                                            [...currentLogs].reverse().map((log, index) => (
                                                <div key={index} className={styles.logEntry}>
                                                    <div className={styles.logHeader}>
                                                        <span
                                                            className={styles.logType}
                                                            style={{ color: getLogTypeColor(log.type) }}
                                                        >
                                                            [{log.type}]
                                                        </span>
                                                        <span className={styles.logTimestamp}>
                                                            {formatLogTime(log.timestamp)}
                                                        </span>
                                                    </div>
                                                    <div className={styles.logMessage}>
                                                        {log.message}
                                                    </div>
                                                </div>
                                            ))
                                        )}
                                    </div>
                                </div>
                            </div>
                        )}
                    </div>)
                }
            </div>
        </div>
    );
}