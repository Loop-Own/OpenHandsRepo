package com.flowplugin.menu;

import com.flowplugin.dialog.FlowNodeEditDialog;
import com.flowplugin.dialog.FlowLineEditDialog;
import com.flowplugin.model.FlowDiagram;
import com.flowplugin.model.FlowLine;
import com.flowplugin.model.FlowNode;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Context menu for flow diagram editing.
 */
public class FlowContextMenu extends JPopupMenu {
    private FlowDiagram diagram;
    private String selectedNodeId;
    private Runnable onDiagramChanged;

    public FlowContextMenu(FlowDiagram diagram, Runnable onDiagramChanged) {
        this.diagram = diagram;
        this.onDiagramChanged = onDiagramChanged;
    }

    /**
     * Show context menu at the specified location.
     */
    public void show(Component invoker, int x, int y, String nodeId) {
        this.selectedNodeId = nodeId;
        
        removeAll();
        
        if (nodeId == null || diagram == null) {
            // Add node at position
            JMenuItem addNodeItem = new JMenuItem("Add Node Here");
            addNodeItem.addActionListener(e -> addNodeAt(x, y));
            add(addNodeItem);
        } else {
            // Node-specific menu
            FlowNode node = diagram.getNode(nodeId);
            
            if (node != null) {
                // Edit node
                JMenuItem editItem = new JMenuItem("Edit Node");
                editItem.addActionListener(e -> editNode(node));
                add(editItem);
                
                addSeparator();
                
                // Add connected node
                JMenuItem addLineItem = new JMenuItem("Add Connection");
                addLineItem.addActionListener(e -> showAddLineMenu(invoker, x, y));
                add(addLineItem);
                
                // View incoming/outgoing lines
                List<Integer> incomingLines = diagram.getLineIndicesTo(nodeId);
                List<Integer> outgoingLines = diagram.getLineIndicesFrom(nodeId);
                
                if (!incomingLines.isEmpty()) {
                    addSeparator();
                    JMenu incomingMenu = new JMenu("Incoming Lines (" + incomingLines.size() + ")");
                    for (int i = 0; i < incomingLines.size(); i++) {
                        int lineIdx = incomingLines.get(i);
                        FlowLine line = diagram.getLines().get(lineIdx);
                        JMenuItem lineItem = new JMenuItem(line.getFrom() + " -> " + line.getCondition());
                        final int idx = lineIdx;
                        lineItem.addActionListener(e -> editLine(idx));
                        incomingMenu.add(lineItem);
                    }
                    add(incomingMenu);
                }
                
                if (!outgoingLines.isEmpty()) {
                    JMenu outgoingMenu = new JMenu("Outgoing Lines (" + outgoingLines.size() + ")");
                    for (int i = 0; i < outgoingLines.size(); i++) {
                        int lineIdx = outgoingLines.get(i);
                        FlowLine line = diagram.getLines().get(lineIdx);
                        JMenuItem lineItem = new JMenuItem(line.getCondition() + " -> " + line.getTo());
                        final int idx = lineIdx;
                        lineItem.addActionListener(e -> editLine(idx));
                        outgoingMenu.add(lineItem);
                    }
                    add(outgoingMenu);
                }
                
                addSeparator();
                
                // Delete node (only if not connected)
                if (!diagram.isNodeConnected(nodeId)) {
                    JMenuItem deleteItem = new JMenuItem("Delete Node");
                    deleteItem.addActionListener(e -> deleteNode(nodeId));
                    add(deleteItem);
                }
            }
        }
        
        show(invoker, x, y);
    }

    private void addNodeAt(int x, int y) {
        if (diagram == null) {
            return;
        }

        String newId = generateNodeId();
        FlowNode newNode = new FlowNode(newId, x, y, 150, 40, "New Node", "");
        diagram.addNode(newNode);
        
        notifyChanged();
    }

    private void editNode(FlowNode node) {
        FlowNodeEditDialog dialog = new FlowNodeEditDialog(node, () -> notifyChanged());
        dialog.show();
    }

    private void showAddLineMenu(Component invoker, int x, int y) {
        if (diagram == null || selectedNodeId == null) {
            return;
        }

        // Show node selection dialog
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        
        JLabel label = new JLabel("Select target node:");
        panel.add(label, BorderLayout.NORTH);
        
        // Get available target nodes (all nodes except the source)
        List<FlowNode> nodes = diagram.getNodes();
        String[] nodeIds = nodes.stream()
            .map(FlowNode::getId)
            .filter(id -> !id.equals(selectedNodeId))
            .toArray(String[]::new);
        
        if (nodeIds.length == 0) {
            JOptionPane.showMessageDialog(invoker, "No available target nodes", "Cannot Add Connection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        JComboBox<String> targetCombo = new JComboBox<>(nodeIds);
        panel.add(targetCombo, BorderLayout.CENTER);
        
        JTextField conditionField = new JTextField("condition");
        
        JPanel buttonPanel = new JPanel();
        JButton okButton = new JButton("Add");
        JButton cancelButton = new JButton("Cancel");
        
        int result = JOptionPane.showConfirmDialog(invoker, panel, "Add Connection", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            String targetId = (String) targetCombo.getSelectedItem();
            String condition = conditionField.getText();
            
            FlowLine newLine = new FlowLine(selectedNodeId, targetId, condition, "");
            diagram.addLine(newLine);
            
            notifyChanged();
        }
    }

    private void editLine(int lineIndex) {
        if (diagram == null) {
            return;
        }
        
        FlowLine line = diagram.getLines().get(lineIndex);
        if (line == null) {
            return;
        }
        
        List<String> nodeIds = diagram.getNodes().stream()
            .map(FlowNode::getId)
            .toList();
        
        FlowLineEditDialog dialog = new FlowLineEditDialog(line, nodeIds, () -> notifyChanged());
        dialog.show();
    }

    private void deleteNode(String nodeId) {
        if (diagram == null) {
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(
            null,
            "Delete node '" + nodeId + "'?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );
        
        if (result == JOptionPane.YES_OPTION) {
            // Remove connected lines first
            List<Integer> incoming = diagram.getLineIndicesTo(nodeId);
            for (int i = incoming.size() - 1; i >= 0; i--) {
                diagram.removeLine(incoming.get(i));
            }
            
            List<Integer> outgoing = diagram.getLineIndicesFrom(nodeId);
            for (int i = outgoing.size() - 1; i >= 0; i--) {
                diagram.removeLine(outgoing.get(i));
            }
            
            // Remove node
            diagram.removeNode(nodeId);
            
            notifyChanged();
        }
    }

    private String generateNodeId() {
        if (diagram == null) {
            return "node_" + System.currentTimeMillis();
        }
        
        int i = 1;
        while (diagram.getNode("node_" + i) != null) {
            i++;
        }
        return "node_" + i;
    }

    private void notifyChanged() {
        if (onDiagramChanged != null) {
            onDiagramChanged.run();
        }
    }
}