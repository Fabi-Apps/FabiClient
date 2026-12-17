/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.selftest;

import java.io.File;
import java.util.Map;
import java.util.UUID;
import net.millida.core.selftest.VisualDriver;

public interface SelfTestDriver {
    public static final int CAMERA_FIRST = 0;
    public static final int CAMERA_BACK = 1;
    public static final int CAMERA_FRONT = 2;

    public boolean titleReady();

    public boolean inWorld();

    public UUID owner();

    public void openWardrobe();

    public boolean wardrobeOpen();

    public void closeScreen();

    public void screenshot(File var1, Shot var2);

    public String worldUnsupported();

    public void openWorld(String var1);

    public void camera(int var1);

    public void playEmote(String var1);

    public void stopEmote();

    public String assetState(String var1);

    public Map<String, Object> environment();

    public String screenName();

    public void quit();

    default public VisualDriver visuals() {
        return null;
    }

    public static interface Shot {
        public void done(boolean var1, String var2, int var3, int var4);
    }
}

