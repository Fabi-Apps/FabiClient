/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_155
 *  net.minecraft.class_310
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package net.millida.mod;

import java.nio.file.Path;
import net.millida.core.platform.ModLogger;
import net.millida.core.platform.Platform;
import net.millida.core.platform.Scheduler;
import net.millida.core.platform.ThreadPoolScheduler;
import net.millida.mod.hud.GameLanguage;
import net.minecraft.class_155;
import net.minecraft.class_310;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public abstract class ClientPlatform
implements Platform {
    private static final Logger LOGGER = LoggerFactory.getLogger((String)"FabiClient");
    private final ModLogger logger = new ModLogger(){

        @Override
        public void info(String message) {
            LOGGER.info(message);
        }

        @Override
        public void warn(String message) {
            LOGGER.warn(message);
        }

        @Override
        public void debug(String message) {
            LOGGER.debug(message);
        }
    };
    private final Scheduler scheduler = new ThreadPoolScheduler(6){

        @Override
        public void runOnGameThread(Runnable task) {
            class_310.method_1551().execute(task);
        }
    };

    @Override
    public String gameVersion() {
        try {
            return class_155.method_16673().comp_4025();
        }
        catch (RuntimeException e) {
            return "unknown";
        }
    }

    @Override
    public ModLogger logger() {
        return this.logger;
    }

    @Override
    public Scheduler scheduler() {
        return this.scheduler;
    }

    @Override
    public String language() {
        return GameLanguage.code();
    }

    @Override
    public abstract Path dataDir();

    @Override
    public abstract Path configFile();

    @Override
    public boolean quitGame() {
        class_310.method_1551().method_1592();
        return true;
    }
}

