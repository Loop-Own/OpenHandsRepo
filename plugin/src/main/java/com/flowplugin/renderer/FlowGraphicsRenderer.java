package com.flowplugin.renderer;

import com.flowplugin.model.FlowDiagram;
import com.flowplugin.model.FlowLine;
import com.flowplugin.model.FlowNode;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Graphics renderer for flow diagrams.
 * Renders nodes, lines, arrows, and handles viewport transformation.
 */
public class FlowGraphicsRenderer extends JPanel {
    private FlowDiagram diagram;
    private double scale;
    private int viewOffsetX;
    private int viewOffsetY;
    private boolean editMode;
    private String selectedNodeId;
    private String hoveredNodeId;
    
    // Default colors
    private static final Color NODE_DEFAULT = new Color(135, 206, 250);
    private static final Color NODE_FINALLY = new Color(255, 182, 193);
    private static final Color NODE_SELECTED = new Color(100, 149, 237);
    private static final Color NODE_HOVERED = new Color(176, 226, 255);
    private static final Color LINE_COLOR = new Color(80, 80, 80);
    private static final Color GRID_COLOR = new Color(240, 240, 240);
    private static final Color LABEL_BACKGROUND = new Color(255, 255, 220);
    
    // Node dimensions
    private static final int CORNER_RADIUS = 8;
    private static final int ARROW_SIZE = 10;
    
    // Cached node bounds for hit testing
    private Map<String, Rectangle2D> nodeBounds;

    public FlowGraphicsRenderer() {
        this.diagram = null;
        this.scale = 1.0;
        this.viewOffsetX = 0;
        this.viewOffsetY = 0;
        this.editMode = false;
        this.selectedNodeId = null;
        this.hoveredNodeId = null;
        this.nodeBounds = new HashMap<>();
        
        initialize();
    }

    private void initialize() {
        setBackground(Color.WHITE);
        setFocusable(true);
    }

    /**
     * Set the diagram to render.
     */
    public void setDiagram(FlowDiagram diagram) {
        this.diagram = diagram;
        updateNodeBounds();
        repaint();
    }

    /**
     * Get the current diagram.
     */
    public FlowDiagram getDiagram() {
        return diagram;
    }

    /**
     * Set edit mode.
     */
    public void setEditMode(boolean editMode) {
        this.editMode = editMode;
        repaint();
    }

    /**
     * Get edit mode status.
     */
    public boolean isEditMode() {
        return editMode;
    }

    /**
     * Get current zoom level.
     */
    public double getScale() {
        return scale;
    }

    /**
     * Set zoom level.
     */
    public void setScale(double scale) {
        this.scale = Math.max(0.1, Math.min(3.0, scale));
        updateNodeBounds();
        repaint();
    }

    /**
     * Zoom in.
     */
    public void zoomIn() {
        setScale(scale * 1.2);
    }

    /**
     * Zoom out.
     */
    public void zoomOut() {
        setScale(scale / 1.2);
    }

    /**
     * Set view offset for infinite canvas scrolling.
     */
    public void setViewOffset(int x, int y) {
        this.viewOffsetX = x;
        this.viewOffsetY = y;
        repaint();
    }

    /**
     * Get view offset X.
     */
    public int getViewOffsetX() {
        return viewOffsetX;
    }

    /**
     * Get view offset Y.
     */
    public int getViewOffsetY() {
        return viewOffsetY;
    }

    /**
     * Set selected node.
     */
    public void setSelectedNode(String nodeId) {
        this.selectedNodeId = nodeId;
        repaint();
    }

    /**
     * Set hovered node.
     */
    public void setHoveredNode(String nodeId) {
        this.hoveredNodeId = nodeId;
        repaint();
    }

    /**
     * Convert screen coordinates to world coordinates.
     */
    public Point screenToWorld(int screenX, int screenY) {
        int worldX = (int) ((screenX - viewOffsetX) / scale);
        int worldY = (int) ((screenY - viewOffsetY) / scale);
        return new Point(worldX, worldY);
    }

    /**
     * Convert world coordinates to screen coordinates.
     */
    public Point worldToScreen(int worldX, int worldY) {
        int screenX = (int) (worldX * scale + viewOffsetX);
        int screenY = (int) (worldY * scale + viewOffsetY);
        return new Point(screenX, screenY);
    }

    /**
     * Get the node at the given world coordinates.
     */
    public String getNodeAt(int worldX, int worldY) {
        if (nodeBounds == null) {
            return null;
        }
        
        for (Map.Entry<String, Rectangle2D> entry : nodeBounds.entrySet()) {
            if (entry.getValue().contains(worldX, worldY)) {
                return entry.getKey();
            }
        }
        
        return null;
    }

    private void updateNodeBounds() {
        nodeBounds.clear();
        
        if (diagram == null || diagram.getNodes() == null) {
            return;
        }
        
        for (FlowNode node : diagram.getNodes()) {
            Rectangle2D rect = new Rectangle2D.Double(
                node.getX(),
                node.getY(),
                node.getWidth(),
                node.getHeight()
            );
            nodeBounds.put(node.getId(), rect);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        Graphics2D g2d = (Graphics2D) g;
        
        // Enable anti-aliasing
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        // Clear background
        g2d.setColor(getBackground());
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        // Draw grid
        drawGrid(g2d);
        
        // Apply transformation
        g2d.translate(viewOffsetX, viewOffsetY);
        g2d.scale(scale, scale);
        
        if (diagram != null) {
            // Draw connections first (background layer)
            drawLines(g2d);
            
            // Draw nodes on top
            drawNodes(g2d);
        }
    }

    private void drawGrid(Graphics2D g2d) {
        g2d.setColor(GRID_COLOR);
        
        int gridSize = 20;
        int width = getWidth();
        int height = getHeight();
        
        for (int x = (viewOffsetX % (int)(gridSize * scale)); x < width; x += (int)(gridSize * scale)) {
            g2d.drawLine(x, 0, x, height);
        }
        
        for (int y = (viewOffsetY % (int)(gridSize * scale)); y < height; y += (int)(gridSize * scale)) {
            g2d.drawLine(0, y, width, y);
        }
    }

    private void drawNodes(Graphics2D g2d) {
        if (diagram == null) {
            return;
        }
        
        for (FlowNode node : diagram.getNodes()) {
            drawNode(g2d, node);
        }
    }

    private void drawNode(Graphics2D g2d, FlowNode node) {
        int x = node.getX();
        int y = node.getY();
        int width = node.getWidth();
        int height = node.getHeight();
        
        // Determine node color based on type
        Color nodeColor = NODE_DEFAULT;
        if (node.getType() != null && node.getType().equals("finally")) {
            nodeColor = NODE_FINALLY;
        }
        
        // Highlight selected/hovered node
        if (node.getId().equals(selectedNodeId)) {
            nodeColor = NODE_SELECTED;
        } else if (editMode && node.getId().equals(hoveredNodeId)) {
            nodeColor = NODE_HOVERED;
        }
        
        // Draw rounded rectangle
        RoundRect2D rect = new RoundRect2D.Double(x, y, width, height, CORNER_RADIUS, CORNER_RADIUS);
        
        // Fill
        g2d.setColor(nodeColor);
        g2d.fill(rect);
        
        // Draw border
        if (node.getId().equals(selectedNodeId)) {
            g2d.setColor(Color.BLUE);
            g2d.setStroke(new BasicStroke(2.5f));
        } else {
            g2d.setColor(Color.DARK_GRAY);
            g2d.setStroke(new BasicStroke(1.5f));
        }
        g2d.draw(rect);
        
        // Draw description text
        String desc = node.getDesc();
        if (desc == null || desc.isEmpty()) {
            desc = node.getId();
        }
        
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        
        // Center text
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(desc);
        int textX = x + (width - textWidth) / 2;
        int textY = y + (height + fm.getAscent() - fm.getDescent()) / 2;
        
        g2d.drawString(desc, textX, textY);
        
        // Draw type badge
        if (node.getType() != null && !node.getType().isEmpty()) {
            g2d.setFont(new Font("SansSerif", Font.ITALIC, 9));
            g2d.setColor(Color.GRAY);
            int typeX = x + width - fm.stringWidth(node.getType()) - 5;
            g2d.drawString(node.getType(), typeX, y + height - 5);
        }
    }

    private void drawLines(Graphics2D g2d) {
        if (diagram == null || diagram.getLines() == null) {
            return;
        }
        
        for (FlowLine line : diagram.getLines()) {
            drawLine(g2d, line);
        }
    }

    private void drawLine(Graphics2D g2d, FlowLine line) {
        FlowNode fromNode = diagram.getNode(line.getFrom());
        FlowNode toNode = diagram.getNode(line.getTo());
        
        if (fromNode == null || toNode == null) {
            return;
        }
        
        // Calculate edge points
        Point2D start = getEdgePoint(fromNode, toNode);
        Point2D end = getEdgePoint(toNode, fromNode);
        
        // Calculate angle from direction
        double angle = Math.atan2(toNode.getCenterY() - fromNode.getCenterY(), 
                                 toNode.getCenterX() - fromNode.getCenterX());
        
        // Draw line
        g2d.setColor(LINE_COLOR);
        g2d.setStroke(new BasicStroke(2f));
        g2d.draw(new Line2D.Double(start, end));
        
        // Draw arrow at end
        drawArrow(g2d, end, angle);
        
        // Draw condition/description label
        String label = line.getCondition();
        if (label == null || label.isEmpty()) {
            label = line.getDesc();
        }
        
        if (label != null && !label.isEmpty()) {
            drawLabel(g2d, label, (int)((start.getX() + end.getX()) / 2), (int)((start.getY() + end.getY()) / 2));
        }
    }

    private Point2D getEdgePoint(FlowNode fromNode, FlowNode toNode) {
        int fromCenterX = fromNode.getCenterX();
        int fromCenterY = fromNode.getCenterY();
        int toCenterX = toNode.getCenterX();
        int toCenterY = toNode.getCenterY();
        
        double dx = toCenterX - fromCenterX;
        double dy = toCenterY - fromCenterY;
        double angle = Math.atan2(dy, dx);
        
        // Determine which edge to use
        FlowNode node;
        FlowNode targetNode;
        
        if (Math.abs(dx) > Math.abs(dy)) {
            // Horizontal connection
            if (dx > 0) {
                node = fromNode;
                targetNode = toNode;
            } else {
                node = toNode;
                targetNode = fromNode;
            }
        } else {
            // Vertical connection
            if (dy > 0) {
                node = fromNode;
                targetNode = toNode;
            } else {
                node = toNode;
                targetNode = fromNode;
            }
        }
        
        double nodeCenterX = node.getCenterX();
        double nodeCenterY = node.getCenterY();
        double targetCenterX = targetNode.getCenterX();
        double targetCenterY = targetNode.getCenterY();
        
        double nodeHalfWidth = node.getWidth() / 2.0;
        double nodeHalfHeight = node.getHeight() / 2.0;
        
        // Calculate intersection with node boundary
        double t = Double.MAX_VALUE;
        if (targetCenterX != nodeCenterX) {
            double tx = (targetCenterX > nodeCenterX) ? nodeHalfWidth : -nodeHalfWidth;
            t = Math.min(t, tx / (targetCenterX - nodeCenterX));
        }
        if (targetCenterY != nodeCenterY) {
            double ty = (targetCenterY > nodeCenterY) ? nodeHalfHeight : -nodeHalfHeight;
            t = Math.min(t, ty / (targetCenterY - nodeCenterY));
        }
        
        double edgeX = nodeCenterX + (targetCenterX - nodeCenterX) * t;
        double edgeY = nodeCenterY + (targetCenterY - nodeCenterY) * t;
        
        return new Point2D.Double(edgeX, edgeY);
    }

    private void drawArrow(Graphics2D g2d, Point2D end, double angle) {
        // Draw arrow head
        double angle1 = angle + Math.PI * 0.8;
        double angle2 = angle - Math.PI * 0.8;
        
        int x1 = (int)(end.getX() + ARROW_SIZE * Math.cos(angle1));
        int y1 = (int)(end.getY() + ARROW_SIZE * Math.sin(angle1));
        int x2 = (int)(end.getX() + ARROW_SIZE * Math.cos(angle2));
        int y2 = (int)(end.getY() + ARROW_SIZE * Math.sin(angle2));
        
        Path2D arrow = new Path2D.Double();
        arrow.moveTo(end.getX(), end.getY());
        arrow.lineTo(x1, y1);
        arrow.lineTo(x2, y2);
        arrow.closePath();
        
        g2d.fill(arrow);
    }

    private void drawLabel(Graphics2D g2d, String text, int x, int y) {
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        int textHeight = fm.getHeight();
        
        int labelWidth = textWidth + 10;
        int labelHeight = textHeight + 4;
        
        // Draw background
        g2d.setColor(LABEL_BACKGROUND);
        g2d.fillRect(x - labelWidth / 2, y - labelHeight / 2, labelWidth, labelHeight);
        
        // Draw border
        g2d.setColor(Color.DARK_GRAY);
        g2d.drawRect(x - labelWidth / 2, y - labelHeight / 2, labelWidth, labelHeight);
        
        // Draw text
        g2d.setColor(Color.BLACK);
        int textX = x - textWidth / 2;
        int textY = y + fm.getAscent() / 2;
        g2d.drawString(text, textX, textY);
    }
}