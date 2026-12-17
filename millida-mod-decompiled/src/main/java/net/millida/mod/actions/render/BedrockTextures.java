/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1011
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_10537
 *  net.minecraft.class_10539
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3300
 */
package net.millida.mod.actions.render;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntUnaryOperator;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.ActionsSwitch;
import net.millida.mod.actions.attachable.AtlasSources;
import net.millida.mod.actions.mixin.client.TextureManagerAccessor;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_10537;
import net.minecraft.class_10539;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3300;

public final class BedrockTextures {
    private static final Map<class_2960, Recipe> COMPOSITES = new ConcurrentHashMap<class_2960, Recipe>();
    private static final Map<class_2960, class_2960> RESOLVED = new ConcurrentHashMap<class_2960, class_2960>();
    private static final Map<class_2960, Split> SPLITS = new ConcurrentHashMap<class_2960, Split>();
    private static final Map<class_2960, Split> EMISSIVE_SPLITS = new ConcurrentHashMap<class_2960, Split>();
    private static final Map<class_2960, Split> EMISSIVE_OPAQUE_SPLITS = new ConcurrentHashMap<class_2960, Split>();
    private static final Map<class_2960, class_2960> WHITE_MASKS = new ConcurrentHashMap<class_2960, class_2960>();

    public static Split emissiveOpaqueSplit(class_2960 texture) {
        return EMISSIVE_OPAQUE_SPLITS.computeIfAbsent(texture, t -> new Split(BedrockTextures.register(BedrockTextures.derivedId(t, "olit"), t, Mode.OPAQUE_LIT), BedrockTextures.register(BedrockTextures.derivedId(t, "oglow"), t, Mode.OPAQUE_GLOW)));
    }

    public static class_2960 whiteMask(class_2960 texture) {
        return WHITE_MASKS.computeIfAbsent(texture, t -> BedrockTextures.register(BedrockTextures.derivedId(t, "white"), t, Mode.WHITE));
    }

    private BedrockTextures() {
    }

    public static Part part(class_2960 texture, int dstX, int dstY, boolean tinted) {
        return new Part(texture, 0, 0, -1, -1, dstX, dstY, tinted);
    }

    public static Part crop(class_2960 texture, int srcX, int srcY, int width, int height, int dstX, int dstY, boolean tinted) {
        return new Part(texture, srcX, srcY, width, height, dstX, dstY, tinted);
    }

    public static void composite(class_2960 bedrockTexture, int width, int height, Part ... parts) {
        COMPOSITES.put(bedrockTexture, new Recipe(width, height, List.of(parts)));
    }

    public static class_2960 resolve(class_2960 texture) {
        if (!COMPOSITES.containsKey(texture)) {
            return texture.method_12832().startsWith("textures/attachable/") && AtlasSources.has(texture) ? RESOLVED.computeIfAbsent(texture, t -> BedrockTextures.register(BedrockTextures.derivedId(t, "atlas"), t, Mode.RAW)) : texture;
        }
        return RESOLVED.computeIfAbsent(texture, t -> BedrockTextures.register(BedrockTextures.derivedId(t, "all"), t, Mode.ALL));
    }

    public static Split colorMask(class_2960 texture) {
        return SPLITS.computeIfAbsent(texture, t -> new Split(BedrockTextures.register(BedrockTextures.derivedId(t, "plain"), t, Mode.PLAIN), BedrockTextures.register(BedrockTextures.derivedId(t, "tinted"), t, Mode.TINTED)));
    }

    public static Split emissiveSplit(class_2960 texture) {
        return EMISSIVE_SPLITS.computeIfAbsent(texture, t -> new Split(BedrockTextures.register(BedrockTextures.derivedId(t, "lit"), t, Mode.LIT), BedrockTextures.register(BedrockTextures.derivedId(t, "glow"), t, Mode.GLOW)));
    }

    private static class_2960 derivedId(class_2960 source, String suffix) {
        String path = source.method_12832().replaceAll("\\.png$", "");
        return ActionsCommon.id("derived/" + source.method_12836() + "/" + path + "_" + suffix + ".png");
    }

    private static class_2960 register(class_2960 id, class_2960 source, Mode mode) {
        class_310.method_1551().method_1531().method_65876(id, (class_10537)new Derived(id, source, mode));
        return id;
    }

    private static class_1011 load(class_3300 resources, class_2960 id) throws IOException {
        class_1043 d;
        class_1044 class_10443;
        return resources.method_14486(id).isEmpty() && (class_10443 = ((TextureManagerAccessor)class_310.method_1551().method_1531()).actions$byPath().get(id)) instanceof class_1043 && (d = (class_1043)class_10443).method_4525() != null ? d.method_4525().method_48462(IntUnaryOperator.identity()) : AtlasSources.patch(resources, id, class_10539.method_65871((class_3300)resources, (class_2960)id).comp_3447());
    }

    private static class_1011 bedrockImage(class_3300 resources, class_2960 texture) throws IOException {
        Recipe recipe = COMPOSITES.get(texture);
        if (recipe == null) {
            return BedrockTextures.load(resources, texture);
        }
        class_1011 out = new class_1011(recipe.width(), recipe.height(), true);
        out.method_4326(0, 0, recipe.width(), recipe.height(), 0);
        for (Part p : recipe.parts()) {
            class_1011 src = BedrockTextures.load(resources, p.texture());
            try {
                int w = p.width() < 0 ? src.method_4307() : p.width();
                int h = p.height() < 0 ? src.method_4323() : p.height();
                int alpha = p.tinted() ? 255 : 3;
                for (int y = 0; y < h; ++y) {
                    for (int x = 0; x < w; ++x) {
                        int c;
                        int sx = p.srcX() + x;
                        int sy = p.srcY() + y;
                        int dx = p.dstX() + x;
                        int dy = p.dstY() + y;
                        if (sx >= src.method_4307() || sy >= src.method_4323() || dx >= out.method_4307() || dy >= out.method_4323() || (c = src.method_61940(sx, sy)) >>> 24 < 128) continue;
                        out.method_61941(dx, dy, alpha << 24 | c & 0xFFFFFF);
                    }
                }
            }
            finally {
                if (src == null) continue;
                src.close();
            }
        }
        return out;
    }

    public record Split(class_2960 plain, class_2960 tinted) {
    }

    public record Part(class_2960 texture, int srcX, int srcY, int width, int height, int dstX, int dstY, boolean tinted) {
    }

    private record Recipe(int width, int height, List<Part> parts) {
    }

    private static final class Derived
    extends class_10537 {
        private final class_2960 source;
        private final Mode mode;

        Derived(class_2960 id, class_2960 source, Mode mode) {
            super(id);
            this.source = source;
            this.mode = mode;
        }

        public class_10539 method_65809(class_3300 resources) throws IOException {
            if (!ActionsSwitch.live()) {
                throw new FileNotFoundException(this.method_65859().toString());
            }
            class_1011 image = BedrockTextures.bedrockImage(resources, this.source);
            if (this.mode == Mode.RAW) {
                return new class_10539(image, null);
            }
            for (int y = 0; y < image.method_4323(); ++y) {
                for (int x = 0; x < image.method_4307(); ++x) {
                    int c = image.method_61940(x, y);
                    int a = c >>> 24;
                    if (this.mode == Mode.WHITE) {
                        image.method_61941(x, y, a > 0 ? a << 24 | 0xFFFFFF : 0);
                        continue;
                    }
                    if (this.mode == Mode.GLOW) {
                        image.method_61941(x, y, a > 0 && a < 255 ? 255 - a << 24 | c & 0xFFFFFF : 0);
                        continue;
                    }
                    if (this.mode == Mode.OPAQUE_GLOW) {
                        image.method_61941(x, y, a < 255 ? 255 - a << 24 | c & 0xFFFFFF : 0);
                        continue;
                    }
                    boolean keep = switch (this.mode.ordinal()) {
                        default -> throw new MatchException(null, null);
                        case 0, 3 -> {
                            if (a > 0) {
                                yield true;
                            }
                            yield false;
                        }
                        case 1 -> {
                            if (a > 0 && a < 128) {
                                yield true;
                            }
                            yield false;
                        }
                        case 2 -> {
                            if (a >= 128) {
                                yield true;
                            }
                            yield false;
                        }
                        case 4, 5, 7 -> false;
                        case 6, 8 -> true;
                    };
                    image.method_61941(x, y, keep ? 0xFF000000 | c & 0xFFFFFF : 0);
                }
            }
            return new class_10539(image, null);
        }

        public String toString() {
            return "BedrockTextures.Derived[" + String.valueOf(this.source) + " " + this.mode.name().toLowerCase(Locale.ROOT) + "]";
        }
    }

    private static enum Mode {
        ALL,
        PLAIN,
        TINTED,
        LIT,
        GLOW,
        WHITE,
        OPAQUE_LIT,
        OPAQUE_GLOW,
        RAW;

    }
}

