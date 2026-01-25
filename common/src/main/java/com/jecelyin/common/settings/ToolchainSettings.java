package com.jecelyin.common.settings;

import java.nio.file.*;
import java.util.*;
import com.duy.tools.ToolchainManager;

/**
 * High-level settings facade for toolchains. The IDE settings UI should call
 * these methods to read available toolchains and set the selected ones.
 */
public class ToolchainSettings {
    private static ToolchainSettings instance;
    private final ToolchainManager manager;

    private ToolchainSettings(Path repoRoot) {
        this.manager = new ToolchainManager(repoRoot);
    }

    public static synchronized ToolchainSettings getInstance(Path repoRoot) {
        if (instance == null) instance = new ToolchainSettings(repoRoot);
        return instance;
    }

    public List<String> getAvailableJdks() {
        return manager.discoverEmbeddedJdks();
    }

    public List<String> getAvailableNdks() {
        return manager.discoverEmbeddedNdks();
    }

    public Map<String,String> getSelectedToolchains() throws Exception {
        return manager.loadSelectedToolchains();
    }

    public void setSelectedToolchains(String jdk, String ndk) throws Exception {
        manager.saveSelectedToolchains(jdk == null ? "" : jdk, ndk == null ? "" : ndk);
    }

    /**
     * Install an archive provided by the user into third_party. This is
     * how the IDE lets the user add toolchains offline.
     *
     * Example:
     *   installToolchainZip(Paths.get("/sdcard/jdk-17-bundle.zip"), "jdk", "jdk-17")
     */
    public void installToolchainZip(Path zipFile, String type, String destName) throws Exception {
        manager.installToolchainFromZip(zipFile, type, destName);
    }
}