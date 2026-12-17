/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.skin;

import java.nio.charset.Charset;
import java.util.List;
import net.millida.core.cache.TextureStore;
import net.millida.core.skin.PngImage;
import net.millida.core.skin.SkinMask;

public final class MaskedSkin {
    private MaskedSkin() {
    }

    public static String key(String skinIdentity, List<String> maskUrls) {
        StringBuilder text = new StringBuilder(skinIdentity == null ? "" : skinIdentity);
        for (String url : maskUrls) {
            text.append('\n').append(url);
        }
        return "mask/" + TextureStore.digest(text.toString().getBytes(Charset.forName("UTF-8")));
    }

    public static byte[] apply(byte[] skinPng, List<byte[]> maskPngs) {
        PngImage skin = PngImage.read(skinPng);
        if (skin == null) {
            return null;
        }
        boolean changed = false;
        for (byte[] maskPng : maskPngs) {
            PngImage mask = PngImage.read(maskPng);
            if (mask == null || !SkinMask.hidesAnything(mask.pixels())) continue;
            SkinMask.apply(skin.pixels(), skin.width(), skin.height(), mask.pixels(), mask.width(), mask.height());
            changed = true;
        }
        return changed ? skin.toPng() : null;
    }
}

