package com.flowplugin.filetype;

import com.intellij.openapi.fileTypes.FileTypeConsumer;
import com.intellij.openapi.fileTypes.FileTypeFactory;
import com.intellij.openapi.vfs.VirtualFile;
import com.flowplugin.language.FlowLanguage;
import org.jetbrains.annotations.NotNull;

/**
 * Factory to register .flw file type with IntelliJ IDEA.
 */
public class FlowFileTypeFactory extends FileTypeFactory {
    @Override
    public void createFileTypes(@NotNull FileTypeConsumer consumer) {
        consumer.consume(FlowFileType.INSTANCE, FlowLanguage.FLOW_FILE_EXTENSION);
    }

    @Override
    public boolean chooseFileType(@NotNull VirtualFile file) {
        String extension = file.getExtension();
        return FlowLanguage.FLOW_FILE_EXTENSION.equalsIgnoreCase(extension);
    }
}