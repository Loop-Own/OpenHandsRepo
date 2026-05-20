package com.flowplugin.editor;

import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.SingleProviderAbleFileEditor;
import com.intellij.openapi.fileTypes.BinaryFilesSchemaDef;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.flowplugin.language.FlowLanguage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;

/**
 * Editor view provider for .flw flow diagram files.
 * Provides a custom graphical editor that renders the flow diagram.
 */
public class FlowEditorProvider implements SingleProviderAbleFileEditor {
    private final Project project;
    private final VirtualFile virtualFile;

    public FlowEditorProvider(@NotNull Project project, @NotNull VirtualFile virtualFile) {
        this.project = project;
        this.virtualFile = virtualFile;
    }

    /**
     * Check if this provider can handle the given file.
     */
    public static boolean canHandleFile(@NotNull VirtualFile file) {
        String extension = file.getExtension();
        return FlowLanguage.FLOW_FILE_EXTENSION.equalsIgnoreCase(extension);
    }

    @Override
    public boolean isSuitable(@NotNull BinaryFilesSchemaDef schemaDef) {
        return false;
    }

    @Nullable
    @Override
    public FileEditor createEditor() {
        if (virtualFile == null) {
            return null;
        }
        return new FlowFileEditor(project, virtualFile);
    }

    @Nullable
    @Override
    public JComponent getComponent() {
        FlowEditorPanel panel = new FlowEditorPanel(project, virtualFile);
        return panel;
    }

    @Nullable
    @Override
    public VirtualFile getFile() {
        return virtualFile;
    }
}