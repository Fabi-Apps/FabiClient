/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.media;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.util.concurrent.atomic.AtomicInteger;

/** FabiClient shim for Velo's MediaTextures: registers an in-memory texture and returns its id. */
public final class MediaTextures {

    private static final AtomicInteger SEQ = new AtomicInteger();

    public record Handle(Identifier id) {
        public Identifier id() {
            return id;
        }
    }

    private MediaTextures() {
    }

    public static Handle register(NativeImage image, String label) {
        int n = SEQ.incrementAndGet();
        Identifier id = Identifier.fromNamespaceAndPath("fabiclient", "media/" + label.replaceAll("[^a-z0-9]", "_") + "_" + n);
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "fabiclient-" + label, image));
        return new Handle(id);
    }
}
