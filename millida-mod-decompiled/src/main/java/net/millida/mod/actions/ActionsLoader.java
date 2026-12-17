/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 */
package net.millida.mod.actions;

import net.fabricmc.loader.api.FabricLoader;

public final class ActionsLoader {
    private ActionsLoader() {
    }

    public static boolean isLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }
}

