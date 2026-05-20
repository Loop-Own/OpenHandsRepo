package com.flowplugin.filetype;

import com.intellij.openapi.fileTypes.FileType;
import com.intellij.openapi.fileTypes.FileTypeManager;
import com.intellij.openapi.util.io.ByteSequenceRef;
import com.intellij.openapi.util.io.CharSequenceRef;
import com.intellij.openapi.vfs.VirtualFile;
import com.flowplugin.language.FlowLanguage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;

/**
 * File type definition for .flw flow diagram files.
 */
public class FlowFileType implements FileType {
    public static final FlowFileType INSTANCE = new FlowFileType();

    private FlowFileType() {
    }

    @NotNull
    @Override
    public String getName() {
        return "FlowDiagram";
    }

    @NotNull
    @Override
    public String getDescription() {
        return "Flow Diagram File";
    }

    @NotNull
    @Override
    public String getDefaultExtension() {
        return FlowLanguage.FLOW_FILE_EXTENSION;
    }

    @Nullable
    @Override
    public Icon getIcon() {
        return UIManager.getIcon("FileType.spi");
    }

    @NotNull
    @Override
    public String getCharset(@NotNull VirtualFile file, @NotNull ByteSequenceRef content) {
        return "UTF-8";
    }

    @Override
    public boolean isBinary() {
        return false;
    }

    @Override
    public boolean isReadOnly() {
        return false;
    }

    @Nullable
    @Override
    public String getCharset(@NotNull VirtualFile file, @NotNull CharSequenceRef content) {
        return "UTF-8";
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        return obj instanceof FlowFileType;
    }

    @Override
    public int hashCode() {
        return FlowLanguage.FLOW_FILE_EXTENSION.hashCode();
    }
}