/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 */
package net.millida.mod.skin;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.core.MillidaCore;
import net.millida.core.skin.MaskedSkin;
import net.millida.core.skin.SkinTexture;
import net.millida.mod.skin.TextureBridge;
import net.minecraft.class_2960;

public final class MaskedSkins {
    private final MillidaCore core;
    private final TextureBridge textures;
    private final Map<String, Boolean> pending = new ConcurrentHashMap<String, Boolean>();
    private final Map<String, Boolean> useless = new ConcurrentHashMap<String, Boolean>();
    private final Map<String, Long> retryAt = new ConcurrentHashMap<String, Long>();
    private final Map<class_2960, SkinTexture> sources = new ConcurrentHashMap<class_2960, SkinTexture>();
    static final long RETRY_AFTER_MILLIS = 30000L;

    public MaskedSkins(MillidaCore core, TextureBridge textures) {
        this.core = core;
        this.textures = textures;
    }

    public void clear() {
        this.sources.clear();
        this.pending.clear();
        this.useless.clear();
        this.retryAt.clear();
    }

    public boolean building(SkinTexture skin, List<String> maskUrls) {
        if (skin == null || maskUrls.isEmpty()) {
            return false;
        }
        String key = MaskedSkin.key(skin.identity(), maskUrls);
        return this.textures.embedded(key) == null && !this.useless.containsKey(key);
    }

    public class_2960 lookup(final SkinTexture skin, final List<String> maskUrls) {
        if (skin == null || maskUrls.isEmpty()) {
            return null;
        }
        final String key = MaskedSkin.key(skin.identity(), maskUrls);
        class_2960 ready = this.textures.embedded(key);
        if (ready != null) {
            this.sources.put(ready, skin);
            return ready;
        }
        if (this.useless.containsKey(key)) {
            return null;
        }
        Long wait = this.retryAt.get(key);
        if (wait != null && System.currentTimeMillis() < wait) {
            return null;
        }
        if (this.pending.putIfAbsent(key, Boolean.TRUE) == null) {
            this.core.submit(new Runnable(){

                @Override
                public void run() {
                    MaskedSkins.this.build(key, skin, maskUrls);
                }
            });
        }
        return null;
    }

    public SkinTexture sourceOf(class_2960 cut) {
        return cut == null ? null : this.sources.get(cut);
    }

    private void build(String key, SkinTexture skin, List<String> maskUrls) {
        byte[] body = this.core.textureFetcher().fetch(skin);
        if (body == null) {
            this.failed(key);
            return;
        }
        ArrayList<byte[]> masks = new ArrayList<byte[]>();
        boolean whole = true;
        for (String url : maskUrls) {
            byte[] mask = this.core.textureFetcher().fetch(SkinTexture.remote(url));
            if (mask == null) {
                whole = false;
                continue;
            }
            masks.add(mask);
        }
        if (!whole) {
            this.failed(key);
            return;
        }
        byte[] cut = MaskedSkin.apply(body, masks);
        if (cut == null) {
            this.useless.put(key, Boolean.TRUE);
        } else {
            this.textures.embed(key, cut);
        }
        this.pending.remove(key);
    }

    private void failed(String key) {
        this.retryAt.put(key, System.currentTimeMillis() + 30000L);
        this.pending.remove(key);
    }
}

