package com.flowplugin.editor;

import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.FileEditorState;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import org.jdom2.JDOMException;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeListener;
import java.io.IOException;

/**
 * Custom file editor for .flw flow diagram files.
 * This is the main editor entry point that wraps the FlowEditorPanel.
 */
public class FlowFileEditor implements FileEditor {
    private final Project project;
    private final VirtualFile file;
    private final FlowEditorPanel editorPanel;
    private final JComponent component;
    private boolean disposed = false;

    public FlowFileEditor(@NotNull Project project, @NotNull VirtualFile file) {
        this.project = project;
        this.file = file;
        this.editorPanel = new FlowEditorPanel(project, file);
        
        // Create wrapper component
        this.component = new JPanel(new BorderLayout());
        component.add(editorPanel, BorderLayout.CENTER);
    }

    @NotNull
    @Override
    public JComponent getComponent() {
        return component;
    }

    @NotNull
    @Override
    public JComponent getPreferredFocusedComponent() {
        return editorPanel;
    }

    @NotNull
    @Override
    public String getName() {
        return "Flow Diagram";
    }

    @Override
    public void setState(@NotNull FileEditorState state) {
        // Handle editor state changes if needed
    }

    @Override
    public boolean isModified() {
        return false;
    }

    @Override
    public boolean isValid() {
        return !disposed && file.isValid();
    }

    @Override
    public void selectNotify() {
    }

    @Override
    public void deselectNotify() {
    }

    @Override
    public void addPropertyChangeListener(@NotNull PropertyChangeListener listener) {
    }

    @Override
    public void removePropertyChangeListener(@NotNull PropertyChangeListener listener) {
    }

    @Nullable
    @Override
    public VirtualFile getFile() {
        return file;
    }

    @Override
    public void dispose() {
        disposed = true;
    }
}