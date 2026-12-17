/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.skin;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.core.MillidaCore;
import net.millida.core.cosmetics.CosmeticCover;
import net.millida.core.cosmetics.CosmeticVisibility;
import net.millida.core.skin.PngImage;
import net.millida.core.skin.SkinMask;
import net.millida.core.skin.SkinPart;
import net.millida.core.skin.SkinTexture;

public final class SkinCoverage {
    private final MillidaCore core;
    private final Map<String, EnumSet<SkinPart>> byMask = new ConcurrentHashMap<String, EnumSet<SkinPart>>();
    private final Map<String, Boolean> pending = new ConcurrentHashMap<String, Boolean>();

    public SkinCoverage(MillidaCore core) {
        this.core = core;
    }

    public void clear() {
        this.byMask.clear();
        this.pending.clear();
    }

    public Set<SkinPart> covered(UUID player, boolean slim) {
        if (player == null || !this.core.settings().cosmeticsEnabled() || CosmeticVisibility.get().hidden(player)) {
            return EnumSet.noneOf(SkinPart.class);
        }
        List<String> masks = CosmeticCover.maskUrls(this.core.catalog(), this.core.cosmetics().peek(player), slim, null, this.core.cosmeticsDrawn());
        EnumSet<SkinPart> parts = EnumSet.noneOf(SkinPart.class);
        for (String url : masks) {
            EnumSet<SkinPart> known = this.byMask.get(SkinCoverage.key(url, slim));
            if (known == null) {
                this.request(url, slim);
                continue;
            }
            parts.addAll(known);
        }
        return parts;
    }

    private void request(final String url, final boolean slim) {
        final String key = SkinCoverage.key(url, slim);
        if (this.pending.putIfAbsent(key, Boolean.TRUE) != null) {
            return;
        }
        this.core.submit(new Runnable(){

            @Override
            public void run() {
                try {
                    byte[] png = SkinCoverage.this.core.textureFetcher().fetch(SkinTexture.remote(url));
                    PngImage image = PngImage.read(png);
                    SkinCoverage.this.byMask.put(key, image == null ? EnumSet.noneOf(SkinPart.class) : SkinMask.coveredParts(image.pixels(), image.width(), image.height(), slim));
                }
                finally {
                    SkinCoverage.this.pending.remove(key);
                }
            }
        });
    }

    private static String key(String url, boolean slim) {
        return (slim ? "slim|" : "wide|") + url;
    }
}

