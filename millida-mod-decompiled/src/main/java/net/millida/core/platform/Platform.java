/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.platform;

import java.nio.file.Path;
import net.millida.core.platform.ModLogger;
import net.millida.core.platform.Scheduler;

public interface Platform {
    public String loaderName();

    public String gameVersion();

    public String modVersion();

    public Path dataDir();

    public Path configFile();

    public ModLogger logger();

    public Scheduler scheduler();

    default public boolean development() {
        return false;
    }

    default public String language() {
        return "";
    }

    default public String worldFolder() {
        return null;
    }

    default public boolean quitGame() {
        return false;
    }
}

