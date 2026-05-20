package com.flowplugin.editor;

import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.flowplugin.model.FlowDiagram;
import com.flowplugin.parser.FlowXmlParser;
import com.flowplugin.renderer.FlowGraphicsRenderer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;

/**
 * Editor panel for rendering and editing flow diagrams.
 * This is the main graphical container that displays and handles interactions.
 */
public class FlowEditorPanel extends JPanel implements PropertyChangeListener {
    private final Project project;
    private final VirtualFile file;
    private final FlowGraphicsRenderer renderer;
    private final FlowXmlParser parser;
    private FlowDiagram diagram;
    private EditorMode mode;
    
    private String selectedNodeId;
    private String hoveredNodeId;
    private Point dragStart;
    private Point dragOffset;
    
    // Viewport position for infinite canvas
    private int viewOffsetX;
    private int viewOffsetY;
    
    // File watcher for auto-refresh
    private FlowFileWatcher fileWatcher;
    
    public enum EditorMode {
        PREVIEW,  // View only
        EDIT     // Edit mode
    }

    public FlowEditorPanel(@NotNull Project project, @NotNull VirtualFile file) {
        this.project = project;
        this.file = file;
        this.parser = new FlowXmlParser();
        this.renderer = new FlowGraphicsRenderer();
        this.diagram = null;
        this.mode = EditorMode.PREVIEW;
        this.selectedNodeId = null;
        this.hoveredNodeId = null;
        this.dragStart = null;
        this.dragOffset = new Point(0, 0);
        this.viewOffsetX = 0;
        this.viewOffsetY = 0;
        
        initialize();
    }

    private void initialize() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        // Load diagram content
        loadDiagram();
        
        // Add renderer as center component
        add(renderer, BorderLayout.CENTER);
        
        // Add toolbar
        add(createToolbar(), BorderLayout.NORTH);
        
        // Register mouse listeners
        renderer.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e);
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                handleMousePress(e);
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                handleMouseRelease(e);
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                handleMouseEnter(e);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                handleMouseExit(e);
            }
        });
        
        renderer.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                handleMouseMove(e);
            }
            
            @Override
            public void mouseDragged(MouseEvent e) {
                handleMouseDrag(e);
            }
        });
        
        // Add scroll wheel listener for viewport navigation
        renderer.addMouseWheelListener(e -> handleMouseWheel(e));
    }

    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        JButton previewButton = new JButton("Preview");
        previewButton.addActionListener(e -> setMode(EditorMode.PREVIEW));
        
        JButton editButton = new JButton("Edit");
        editButton.addActionListener(e -> setMode(EditorMode.EDIT));
        
        JButton zoomInButton = new JButton("Zoom In");
        zoomInButton.addActionListener(e -> renderer.zoomIn());
        
        JButton zoomOutButton = new JButton("Zoom Out");
        zoomOutButton.addActionListener(e -> renderer.zoomOut());
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadDiagram());
        
        toolbar.add(previewButton);
        toolbar.add(editButton);
        toolbar.add(Box.createHorizontalStrut(10));
        toolbar.add(zoomInButton);
        toolbar.add(zoomOutButton);
        toolbar.add(Box.createHorizontalStrut(10));
        toolbar.add(refreshButton);
        
        return toolbar;
    }

    private void loadDiagram() {
        try {
            byte[] content = file.contentsToByteArray();
            String xmlContent = new String(content, "UTF-8");
            diagram = parser.parse(xmlContent);
            renderer.setDiagram(diagram);
            repaint();
        } catch (IOException e) {
            showError("Failed to load diagram: " + e.getMessage());
        }
    }

    /**
     * Load diagram from a FlowDiagram object.
     */
    public void setDiagram(FlowDiagram diagram) {
        this.diagram = diagram;
        renderer.setDiagram(diagram);
        repaint();
    }

    /**
     * Get the current diagram.
     */
    public FlowDiagram getDiagram() {
        return diagram;
    }

    /**
     * Set editor mode.
     */
    public void setMode(EditorMode mode) {
        this.mode = mode;
        renderer.setEditMode(mode == EditorMode.EDIT);
        repaint();
    }

    /**
     * Get current editor mode.
     */
    public EditorMode getMode() {
        return mode;
    }

    private void handleMouseClick(MouseEvent e) {
        Point worldPos = renderer.screenToWorld(e.getX(), e.getY());
        
        // Check for double-click to edit node
        if (e.getClickCount() == 2) {
            String nodeId = renderer.getNodeAt(worldPos.x, worldPos.y);
            if (nodeId != null) {
                // Open edit dialog
                openNodeEditDialog(nodeId);
            }
        }
    }

    private void handleMousePress(MouseEvent e) {
        if (mode != EditorMode.EDIT) {
            return;
        }
        
        Point worldPos = renderer.screenToWorld(e.getX(), e.getY());
        String nodeId = renderer.getNodeAt(worldPos.x, worldPos.y);
        
        if (nodeId != null) {
            selectedNodeId = nodeId;
            dragStart = worldPos;
            
            FlowNode node = diagram.getNode(nodeId);
            if (node != null) {
                dragOffset = new Point(worldPos.x - node.getX(), worldPos.y - node.getY());
            }
            
            repaint();
        }
    }

    private void handleMouseRelease(MouseEvent e) {
        if (selectedNodeId != null && dragStart != null && mode == EditorMode.EDIT) {
            Point worldPos = renderer.screenToWorld(e.getX(), e.getY());
            
            FlowNode node = diagram.getNode(selectedNodeId);
            if (node != null) {
                int newX = worldPos.x - dragOffset.x;
                int newY = worldPos.y - dragOffset.y;
                
                // Update node position
                node.setX(newX);
                node.setY(newY);
                
                // Save to file
                saveDiagram();
            }
        }
        
        selectedNodeId = null;
        dragStart = null;
        repaint();
    }

    private void handleMouseEnter(MouseEvent e) {
    }

    private void handleMouseExit(MouseEvent e) {
        hoveredNodeId = null;
        repaint();
    }

    private void handleMouseMove(MouseEvent e) {
        if (mode != EditorMode.EDIT) {
            return;
        }
        
        Point worldPos = renderer.screenToWorld(e.getX(), e.getY());
        String nodeId = renderer.getNodeAt(worldPos.x, worldPos.y);
        
        if (nodeId != null) {
            hoveredNodeId = nodeId;
            renderer.setHoveredNode(nodeId);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        } else {
            hoveredNodeId = null;
            renderer.setHoveredNode(null);
            setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
        }
        
        repaint();
    }

    private void handleMouseDrag(MouseEvent e) {
        if (selectedNodeId != null && mode == EditorMode.EDIT) {
            Point worldPos = renderer.screenToWorld(e.getX(), e.getY());
            
            FlowNode node = diagram.getNode(selectedNodeId);
            if (node != null && dragOffset != null) {
                int newX = worldPos.x - dragOffset.x;
                int newY = worldPos.y - dragOffset.y;
                
                // Temporarily update position for visual feedback
                node.setX(newX);
                node.setY(newY);
                
                repaint();
            }
        }
    }

    private void handleMouseWheel(MouseWheelEvent e) {
        int rotation = e.getWheelRotation();
        if (rotation < 0) {
            renderer.zoomIn();
        } else {
            renderer.zoomOut();
        }
    }

    /**
     * Save the diagram to the file.
     */
    public void saveDiagram() {
        if (diagram == null) {
            return;
        }
        
        try {
            String xmlContent = parser.toXml(diagram);
            byte[] content = xmlContent.getBytes("UTF-8");
            file.setContent(this, content, false);
            repaint();
        } catch (IOException e) {
            showError("Failed to save diagram: " + e.getMessage());
        }
    }

    /**
     * Open dialog to edit node properties.
     */
    private void openNodeEditDialog(String nodeId) {
        FlowNode node = diagram.getNode(nodeId);
        if (node == null) {
            return;
        }
        
        // Create and show edit dialog
        FlowNodeEditDialog dialog = new FlowNodeEditDialog(node, dialog -> {
            // Save after edit
            saveDiagram();
        });
        dialog.show();
    }

    /**
     * Add a new node.
     */
    public void addNode(int x, int y) {
        if (diagram == null || mode != EditorMode.EDIT) {
            return;
        }
        
        String newId = generateNodeId();
        FlowNode newNode = new FlowNode(newId, x, y, 150, 40, "New Node", "");
        diagram.addNode(newNode);
        
        saveDiagram();
    }

    /**
     * Delete a node.
     */
    public void deleteNode(String nodeId) {
        if (diagram == null || mode != EditorMode.EDIT) {
            return;
        }
        
        diagram.removeNode(nodeId);
        saveDiagram();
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

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        // Handle property changes from file watcher
        if ("content".equals(evt.getPropertyName())) {
            loadDiagram();
        }
    }
}