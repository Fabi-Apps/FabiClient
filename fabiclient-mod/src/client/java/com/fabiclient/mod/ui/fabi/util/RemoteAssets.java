/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.util;

import net.minecraft.resources.Identifier;

/** FabiClient shim for Velo's RemoteAssets (cosmetic texture downloads). */
public final class RemoteAssets {

    private RemoteAssets() {
    }

    /**
     * Returns the texture id when the texture is available (FabiClient ships the title
     * art as static resources; vanilla's texture manager loads them lazily on blit),
     * or null until present.
     */
    public static Identifier texture(Identifier id, boolean blocking) {
        try {
            if (net.minecraft.client.Minecraft.getInstance().getResourceManager()
                    .getResource(id).isPresent()) {
                return id;
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
