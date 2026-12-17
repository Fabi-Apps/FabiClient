/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_437
 */
package net.millida.mod.mods;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.millida.mod.Millida;
import net.millida.mod.mods.GameScreen;
import net.minecraft.class_310;
import net.minecraft.class_437;

public final class ConfigScreens {
    private static final Set<String> WARNED = Collections.synchronizedSet(new HashSet());

    private ConfigScreens() {
    }

    public static boolean open(String modId, Factory factory) {
        class_310 client = class_310.method_1551();
        if (!client.method_18854()) {
            client.execute(() -> ConfigScreens.open(modId, factory));
            return true;
        }
        class_437 screen = ConfigScreens.create(modId, factory, GameScreen.current(client));
        if (screen == null) {
            return false;
        }
        GameScreen.show(client, screen);
        return true;
    }

    public static class_437 create(String modId, Factory factory, class_437 parent) {
        try {
            return factory.create(parent);
        }
        catch (Exception | LinkageError failed) {
            ConfigScreens.warnOnce(modId, "Config screen of " + modId + " could not be created: " + String.valueOf(failed));
            return null;
        }
    }

    public static void warnOnce(String key, String message) {
        if (WARNED.add(key)) {
            Millida.platform().logger().warn(message);
        }
    }

    public static interface Factory {
        public class_437 create(class_437 var1) throws Exception;
    }
}

