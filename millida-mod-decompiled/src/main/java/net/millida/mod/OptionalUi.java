/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod;

import net.millida.mod.Millida;

final class OptionalUi {
    private OptionalUi() {
    }

    static void register() {
        try {
            Class.forName("net.millida.mod.ui.WardrobeKey").getMethod("register", new Class[0]).invoke(null, new Object[0]);
            Class.forName("net.millida.mod.ui.MenuButton").getMethod("register", new Class[0]).invoke(null, new Object[0]);
            Class.forName("net.millida.mod.ui.MenuFabric").getMethod("panel", new Class[0]).invoke(null, new Object[0]);
        }
        catch (LinkageError | ReflectiveOperationException absent) {
            Millida.platform().logger().debug("Wardrobe screen is not part of this build");
            return;
        }
        try {
            Class.forName("net.millida.mod.ui.MenuFabric").getMethod("v23", new Class[0]).invoke(null, new Object[0]);
        }
        catch (LinkageError | ReflectiveOperationException absent) {
            Millida.platform().logger().debug("Main menu v23 is not part of this build");
        }
        try {
            Class.forName("net.millida.mod.ui.MusicHook").getMethod("register", new Class[0]).invoke(null, new Object[0]);
        }
        catch (LinkageError | ReflectiveOperationException absent) {
            Millida.platform().logger().debug("Music player is not part of this build");
        }
    }
}

