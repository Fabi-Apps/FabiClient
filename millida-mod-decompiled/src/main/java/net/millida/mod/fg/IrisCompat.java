/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

import java.nio.file.Path;
import net.millida.mod.fg.IrisWrapper;
import net.millida.mod.fg.VersionCompat;

public final class IrisCompat {
    private static final boolean IRIS_LOADED = VersionCompat.isShaderModLoaded();

    private IrisCompat() {
    }

    public static boolean isIrisLoaded() {
        return IRIS_LOADED;
    }

    public static boolean isShaderPackInUse() {
        return !IRIS_LOADED ? false : IrisWrapper.isShaderPackInUse();
    }

    public static String getCurrentShaderPackName() {
        return IRIS_LOADED && IrisWrapper.isShaderPackInUse() ? IrisWrapper.getCurrentPackName() : null;
    }

    public static Path getShaderpacksDirectory() {
        return !IRIS_LOADED ? null : IrisWrapper.getShaderpacksDirectory();
    }

    public static void reloadShaderpack() {
        if (IRIS_LOADED) {
            IrisWrapper.reload();
        }
    }

    public static boolean areShadowsBeingRendered() {
        return IRIS_LOADED && IrisWrapper.areShadowsBeingRendered();
    }
}

