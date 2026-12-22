/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.util;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.function.BiConsumer;

/** FabiClient shim for Velo's GifDecoder (animated title backgrounds are a Velo+ feature). */
public final class GifDecoder {

    private GifDecoder() {
    }

    /** Decodes GIF frames; FabiClient keeps the background static, so nothing is decoded. */
    public static void decodeCanvases(InputStream in, BiConsumer<BufferedImage, Integer> frameConsumer) {
    }
}
