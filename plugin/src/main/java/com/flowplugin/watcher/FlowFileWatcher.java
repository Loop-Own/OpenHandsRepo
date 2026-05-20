package com.flowplugin.watcher;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.ApplicationComponent;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileAdapter;
import com.intellij.openapi.vfs.VirtualFileEvent;
import com.intellij.openapi.vfs.VirtualFileListener;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.flowplugin.language.FlowLanguage;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

/**
 * File watcher for monitoring .flw file changes.
 * Implements real-time preview by detecting external file modifications.
 */
public class FlowFileWatcher extends ApplicationComponent {
    private final Map<String, Long> fileTimestamps;
    private final Map<String, FlowFileListener> listeners;
    private final Timer debounceTimer;
    private static final long DEBOUNCE_DELAY = 300; // ms

    public FlowFileWatcher() {
        this.fileTimestamps = new HashMap<>();
        this.listeners = new HashMap<>();
        this.debounceTimer = new Timer("FlowFileWatcher");
    }

    @Override
    public void initComponent() {
        // Register file listener with VirtualFileManager
        VirtualFileManager vfm = VirtualFileManager.getInstance();
        
        // Add listener for all .flw files
        vfm.addVirtualFileListener(new VirtualFileAdapter() {
            @Override
            public void contentsChanged(@NotNull VirtualFileEvent event) {
                handleFileChange(event);
            }
        });
    }

    @Override
    public void disposeComponent() {
        debounceTimer.cancel();
    }

    @NotNull
    @Override
    public String getComponentName() {
        return "FlowFileWatcher";
    }

    /**
     * Register a listener for a specific .flw file.
     */
    public void registerFile(String path, FlowFileListener listener) {
        VirtualFile file = VirtualFileManager.getInstance().findFileByPath(path);
        if (file != null && isFlowFile(file)) {
            listeners.put(path, listener);
            fileTimestamps.put(path, file.getModificationStamp());
        }
    }

    /**
     * Unregister a listener for a file.
     */
    public void unregisterFile(String path) {
        listeners.remove(path);
        fileTimestamps.remove(path);
    }

    private void handleFileChange(VirtualFileEvent event) {
        VirtualFile file = event.getFile();
        if (file == null || !isFlowFile(file)) {
            return;
        }

        String path = file.getPath();
        
        // Check if we have a listener for this file
        if (!listeners.containsKey(path)) {
            return;
        }

        // Check if content actually changed
        long newTimestamp = file.getModificationStamp();
        Long oldTimestamp = fileTimestamps.get(path);
        
        if (oldTimestamp != null && newTimestamp == oldTimestamp) {
            return;
        }

        // Debounce to prevent rapid fire events
        debounceTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                notifyListener(path, file);
            }
        }, DEBOUNCE_DELAY);

        fileTimestamps.put(path, newTimestamp);
    }

    private void notifyListener(String path, VirtualFile file) {
        FlowFileListener listener = listeners.get(path);
        if (listener != null) {
            ApplicationManager.getApplication().invokeLater(() -> {
                listener.fileChanged(file);
            });
        }
    }

    private boolean isFlowFile(VirtualFile file) {
        String extension = file.getExtension();
        return FlowLanguage.FLOW_FILE_EXTENSION.equalsIgnoreCase(extension);
    }

    /**
     * Listener interface for file changes.
     */
    public interface FlowFileListener {
        void fileChanged(VirtualFile file);
    }
}