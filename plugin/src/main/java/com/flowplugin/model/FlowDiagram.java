package com.flowplugin.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a complete flow diagram containing nodes and lines.
 */
public class FlowDiagram {
    private String version;
    private List<FlowNode> nodes;
    private List<FlowLine> lines;
    private Map<String, FlowNode> nodeMap;

    public FlowDiagram() {
        this.nodes = new ArrayList<>();
        this.lines = new ArrayList<>();
        this.nodeMap = new HashMap<>();
    }

    public FlowDiagram(String version) {
        this.version = version;
        this.nodes = new ArrayList<>();
        this.lines = new ArrayList<>();
        this.nodeMap = new HashMap<>();
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public List<FlowNode> getNodes() {
        return nodes;
    }

    public void setNodes(List<FlowNode> nodes) {
        this.nodes = nodes;
        rebuildNodeMap();
    }

    public List<FlowLine> getLines() {
        return lines;
    }

    public void setLines(List<FlowLine> lines) {
        this.lines = lines;
    }

    public void addNode(FlowNode node) {
        nodes.add(node);
        nodeMap.put(node.getId(), node);
    }

    public void removeNode(String nodeId) {
        FlowNode node = nodeMap.remove(nodeId);
        if (node != null) {
            nodes.remove(node);
        }
    }

    public void addLine(FlowLine line) {
        lines.add(line);
    }

    public void removeLine(int index) {
        if (index >= 0 && index < lines.size()) {
            lines.remove(index);
        }
    }

    public FlowNode getNode(String id) {
        return nodeMap.get(id);
    }

    /**
     * Rebuild the node ID map for quick lookup.
     */
    private void rebuildNodeMap() {
        nodeMap.clear();
        for (FlowNode node : nodes) {
            nodeMap.put(node.getId(), node);
        }
    }

    /**
     * Get all line indices that connect from a given node.
     */
    public List<Integer> getLineIndicesFrom(String nodeId) {
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).getFrom().equals(nodeId)) {
                indices.add(i);
            }
        }
        return indices;
    }

    /**
     * Get all line indices that connect to a given node.
     */
    public List<Integer> getLineIndicesTo(String nodeId) {
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).getTo().equals(nodeId)) {
                indices.add(i);
            }
        }
        return indices;
    }

    /**
     * Check if a node has any incoming or outgoing lines.
     */
    public boolean isNodeConnected(String nodeId) {
        return !getLineIndicesFrom(nodeId).isEmpty() || !getLineIndicesTo(nodeId).isEmpty();
    }

    @Override
    public String toString() {
        return "FlowDiagram{" +
                "version='" + version + '\'' +
                ", nodes=" + nodes.size() +
                ", lines=" + lines.size() +
                '}';
    }
}