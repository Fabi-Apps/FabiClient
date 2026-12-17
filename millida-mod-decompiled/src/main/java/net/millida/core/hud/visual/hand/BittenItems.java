/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.hand;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.hud.visual.hand.BiteSprite;
import net.millida.core.hud.visual.hand.ItemLayers;
import net.millida.core.skin.PngImage;

public final class BittenItems {
    static final int MAX_LOOKS = 32;
    static final int MAX_BASES = 64;
    static final int MAX_SIDE = 64;
    private static final BiteSprite.Picture MISSING = new BiteSprite.Picture(0, 0, new int[0], new boolean[0]);
    private static final BittenItems CLIENT = new BittenItems();
    private final Map<String, Look> looks = new LinkedHashMap<String, Look>(16, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Look> eldest) {
            return this.size() > 32;
        }
    };
    private final Map<String, BiteSprite.Picture> bases = new LinkedHashMap<String, BiteSprite.Picture>(16, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, BiteSprite.Picture> eldest) {
            return this.size() > 64;
        }
    };

    public static BittenItems client() {
        return CLIENT;
    }

    public synchronized Look look(String itemId, int tint, boolean drink, int stage, int stages, ItemLayers.Reader reader) {
        int[] argb;
        if (stage <= 0 || stages <= 0 || itemId == null) {
            return null;
        }
        String key = itemId + "#" + Integer.toHexString(tint) + "#" + (drink ? "d" : "f") + stage + "/" + stages;
        Look known = this.looks.get(key);
        if (known != null) {
            return known;
        }
        BiteSprite.Picture base = this.base(itemId, tint, reader);
        if (base == MISSING) {
            return null;
        }
        if (drink) {
            if (!base.hasLiquid()) {
                return null;
            }
            argb = BiteSprite.drain(base, stage, stages);
        } else {
            argb = BiteSprite.bite(base.argb, base.width, base.height, BiteSprite.seed(itemId), stage);
        }
        Look look = new Look(key, base.width, base.height, argb);
        this.looks.put(key, look);
        return look;
    }

    private BiteSprite.Picture base(String itemId, int tint, ItemLayers.Reader reader) {
        String key = itemId + "#" + Integer.toHexString(tint);
        BiteSprite.Picture known = this.bases.get(key);
        if (known != null) {
            return known;
        }
        BiteSprite.Picture made = BittenItems.build(itemId, tint, reader);
        this.bases.put(key, made == null ? MISSING : made);
        return made == null ? MISSING : made;
    }

    static BiteSprite.Picture build(String itemId, int tint, ItemLayers.Reader reader) {
        ItemLayers layers = ItemLayers.resolve(itemId, reader);
        if (layers == null) {
            return null;
        }
        List<String> textures = layers.textures;
        int[][] pixels = new int[textures.size()][];
        int[] tints = new int[textures.size()];
        int width = -1;
        int height = -1;
        for (int i = 0; i < textures.size(); ++i) {
            String texture = textures.get(i);
            PngImage image = PngImage.read(reader.read(ItemLayers.textureNamespace(texture), ItemLayers.texturePath(texture)));
            if (image == null) {
                return null;
            }
            int w = image.width();
            int h = Math.min(image.height(), w);
            if (w > 64 || width >= 0 && (w != width || h != height)) {
                return null;
            }
            width = w;
            height = h;
            int[] frame = new int[w * h];
            System.arraycopy(image.pixels(), 0, frame, 0, frame.length);
            pixels[i] = frame;
            tints[i] = layers.tinted.get(i) != false ? tint | 0xFF000000 : 0;
        }
        return width <= 0 ? null : BiteSprite.compose(width, height, pixels, tints);
    }

    public synchronized void clear() {
        this.looks.clear();
        this.bases.clear();
    }

    public static final class Look {
        public final String key;
        public final int width;
        public final int height;
        public final int[] argb;

        Look(String key, int width, int height, int[] argb) {
            this.key = key;
            this.width = width;
            this.height = height;
            this.argb = argb;
        }
    }
}

