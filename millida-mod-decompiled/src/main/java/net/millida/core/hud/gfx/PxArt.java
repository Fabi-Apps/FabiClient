/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.gfx;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.function.ToIntFunction;
import javax.imageio.ImageIO;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.platform.Resources;

public final class PxArt {
    private static final String ROOT = "/assets/millida/menu/";
    private static final String MOD_ROOT = "/assets/millida/textures/gui/menu/mods/";
    private static final int OUTLINE = 1777436;
    private static Map<String, Sprite> icons;
    private static Map<String, Sprite> monoIcons;
    private static Map<String, Sprite> volumes;
    private static volatile boolean colourful;
    private static volatile ToIntFunction<String> moduleTints;
    private static final Map<String, String> VOL_OF;
    private static Map<String, String[]> modules;
    private static final Map<String, Sprite> PICTURES;
    private static final Map<String, Sprite> TINTED;

    private PxArt() {
    }

    public static boolean icon(HudCanvas canvas, String name, float x, float y, float size, boolean mono, int tint) {
        Sprite volume;
        if (!mono && (volume = PxArt.volume(name)) != null && PxArt.bigEnough(canvas, volume, size) && PxArt.draw(canvas, "px3d." + name, volume, false, x, y, size, tint)) {
            return true;
        }
        Sprite sprite = PxArt.sprite(name);
        return sprite != null && PxArt.draw(canvas, "px." + name + (mono ? ".m" : ".c"), sprite, mono, x, y, size, tint);
    }

    public static boolean item(HudCanvas canvas, String name, float x, float y, float size, int tint) {
        Sprite volume = PxArt.volume(name);
        if (volume != null && PxArt.bigEnough(canvas, volume, size) && PxArt.draw(canvas, "px3d." + name, volume, false, x, y, size, tint)) {
            return true;
        }
        return PxArt.icon(canvas, name, x, y, size, true, tint);
    }

    public static boolean colourful() {
        return colourful;
    }

    public static void colourful(boolean value) {
        colourful = value;
    }

    public static void moduleTints(ToIntFunction<String> value) {
        moduleTints = value;
    }

    public static boolean styled(HudCanvas canvas, String name, float x, float y, float size) {
        if (colourful) {
            return PxArt.icon(canvas, name, x, y, size, false, -1);
        }
        Sprite line = PxArt.monoSprite(name);
        if (line != null) {
            return PxArt.draw(canvas, "pxl." + name, line, false, x, y, size, -1);
        }
        Sprite sprite = PxArt.sprite(name);
        return sprite != null && PxArt.draw(canvas, "px." + name + ".c", sprite, false, x, y, size, -1);
    }

    public static boolean module(HudCanvas canvas, String moduleId, float x, float y, float size) {
        String[] entry = PxArt.moduleEntries().get(moduleId);
        if (entry == null) {
            return PxArt.styled(canvas, "book", x, y, size);
        }
        if ("px".equals(entry[0])) {
            return colourful && PxArt.tinted(canvas, moduleId, entry[1], x, y, size) || PxArt.styled(canvas, entry[1], x, y, size);
        }
        Sprite picture = PxArt.picture(MOD_ROOT + entry[1] + ".png");
        return picture != null && PxArt.draw(canvas, "pxm." + entry[1], picture, false, x, y, size, -1);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static boolean tinted(HudCanvas canvas, String moduleId, String name, float x, float y, float size) {
        Sprite painted;
        Sprite sprite;
        ToIntFunction<String> tints = moduleTints;
        int rgb = tints == null ? 0 : tints.applyAsInt(moduleId);
        Sprite sprite2 = sprite = rgb == 0 ? null : PxArt.sprite(name);
        if (sprite == null || sprite.current == null) {
            return false;
        }
        String key = "pxt." + name + "." + Integer.toHexString(rgb & 0xFFFFFF);
        Map<String, Sprite> map = TINTED;
        synchronized (map) {
            painted = TINTED.get(key);
            if (painted == null) {
                painted = new Sprite(sprite.width, sprite.height, sprite.tinted(rgb), sprite.mono);
                TINTED.put(key, painted);
            }
        }
        return PxArt.draw(canvas, key, painted, false, x, y, size, -1);
    }

    public static boolean modeIcon(HudCanvas canvas, String code, float x, float y, float size) {
        if (code == null || !code.matches("[a-z_]{1,24}")) {
            return false;
        }
        Sprite picture = PxArt.picture("/assets/millida/menu/modes/" + code + ".png");
        return picture != null && PxArt.draw(canvas, "mode." + code, picture, false, x, y, size, -1);
    }

    public static boolean picture(HudCanvas canvas, String file, float x, float y, float width, float height) {
        Sprite picture = PxArt.picture("/assets/millida/textures/gui/menu/" + file);
        return picture != null && Gfx.image(canvas, "pic." + file, picture.colour, picture.width, picture.height, x, y, width, height);
    }

    public static float aspect(String file) {
        Sprite picture = PxArt.picture("/assets/millida/textures/gui/menu/" + file);
        return picture == null ? 1.0f : (float)picture.width / (float)picture.height;
    }

    private static boolean draw(HudCanvas canvas, String key, final Sprite sprite, final boolean mono, float x, float y, float size, int tint) {
        Object texture = Gfx.texture(canvas, key, sprite.width, sprite.height, new Gfx.Source(){

            @Override
            public int[] pixels() {
                return mono ? sprite.mono : sprite.colour;
            }
        });
        if (texture == null) {
            return false;
        }
        int px = Math.max(1, canvas.guiScale());
        int grid = Math.max(sprite.width, sprite.height);
        float cell = Math.max(1.0f, (float)Math.floor(size * (float)px / (float)grid + 0.25f));
        float scale = cell / (float)px;
        float left = (float)Math.round((x + (size - (float)sprite.width * scale) / 2.0f) * (float)px) / (float)px;
        float top = (float)Math.round((y + (size - (float)sprite.height * scale) / 2.0f) * (float)px) / (float)px;
        canvas.push();
        canvas.translate(left, top);
        canvas.scale(scale);
        boolean drawn = canvas.image(texture, 0, 0, sprite.width, sprite.height, Gfx.fade(mono ? tint : -1));
        canvas.pop();
        return drawn;
    }

    static synchronized Sprite sprite(String name) {
        if (icons == null) {
            icons = PxArt.parse("/assets/millida/menu/px.txt");
        }
        return icons.get(name);
    }

    static synchronized Sprite monoSprite(String name) {
        if (monoIcons == null) {
            monoIcons = PxArt.parse("/assets/millida/menu/px_mono.txt");
        }
        return monoIcons.get(name);
    }

    static boolean bigEnough(HudCanvas canvas, Sprite volume, float size) {
        return size * (float)Math.max(1, canvas.guiScale()) >= 1.65f * (float)Math.max(volume.width, volume.height);
    }

    static synchronized Sprite volume(String name) {
        String own;
        if (volumes == null) {
            volumes = PxArt.parse("/assets/millida/menu/px3d.txt");
        }
        return volumes.get((own = VOL_OF.get(name)) != null ? own : name);
    }

    private static synchronized Map<String, String[]> moduleEntries() {
        if (modules == null) {
            modules = new HashMap<String, String[]>();
            InputStream in = Resources.open("/assets/millida/menu/icons.txt");
            if (in != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));){
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String[] parts = line.trim().split(" ");
                        if (parts.length != 3) continue;
                        modules.put(parts[0], new String[]{parts[1], parts[2]});
                    }
                }
                catch (Exception unreadable) {
                    modules.clear();
                }
            }
        }
        return modules;
    }

    static Map<String, Sprite> parse(String path) {
        HashMap<String, Sprite> out = new HashMap<String, Sprite>();
        InputStream in = Resources.open(path);
        if (in == null) {
            return out;
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));){
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith("icon ")) continue;
                String[] head = line.split(" ");
                int width = Integer.parseInt(head[2]);
                int height = Integer.parseInt(head[3]);
                HashMap<Character, String> palette = new HashMap<Character, String>();
                if (head.length > 4) {
                    for (String pair : head[4].split(",")) {
                        palette.put(Character.valueOf(pair.charAt(0)), pair.substring(2));
                    }
                }
                int[] colour = new int[width * height];
                int[] mono = new int[width * height];
                boolean[] current = new boolean[width * height];
                boolean anyCurrent = false;
                for (int row = 0; row < height; ++row) {
                    String cells = reader.readLine();
                    for (int column = 0; column < width && cells != null && column < cells.length(); ++column) {
                        String spec = (String)palette.get(Character.valueOf(cells.charAt(column)));
                        if (spec == null) continue;
                        colour[row * width + column] = PxArt.colourOf(spec);
                        mono[row * width + column] = PxArt.monoOf(spec);
                        if (!spec.startsWith("cur")) continue;
                        current[row * width + column] = true;
                        anyCurrent = true;
                    }
                }
                out.put(head[1], new Sprite(width, height, colour, mono, (boolean[])(anyCurrent ? current : null)));
            }
        }
        catch (Exception unreadable) {
            out.clear();
        }
        return out;
    }

    static int colourOf(String spec) {
        int alpha = PxArt.alphaOf(spec);
        String body = spec.indexOf(64) < 0 ? spec : spec.substring(0, spec.indexOf(64));
        int rgb = "cur".equals(body) ? 0xFFFFFF : Integer.parseInt(body, 16);
        return alpha << 24 | rgb;
    }

    static int monoOf(String spec) {
        String body;
        String string = body = spec.indexOf(64) < 0 ? spec : spec.substring(0, spec.indexOf(64));
        if ("cur".equals(body)) {
            return PxArt.alphaOf(spec) << 24 | 0xFFFFFF;
        }
        int rgb = Integer.parseInt(body, 16);
        if (rgb == 1777436) {
            return 0;
        }
        float lum = ((float)(rgb >> 16 & 0xFF) * 0.3f + (float)(rgb >> 8 & 0xFF) * 0.59f + (float)(rgb & 0xFF) * 0.11f) / 255.0f;
        return (lum > 0.6f ? 255 : 140) << 24 | 0xFFFFFF;
    }

    private static int alphaOf(String spec) {
        int at = spec.indexOf(64);
        return at < 0 ? 255 : Math.round((float)Integer.parseInt(spec.substring(at + 1)) * 2.55f);
    }

    private static synchronized Sprite picture(String path) {
        if (PICTURES.containsKey(path)) {
            return PICTURES.get(path);
        }
        Sprite made = null;
        try (InputStream in = Resources.open(path);){
            BufferedImage image;
            BufferedImage bufferedImage = image = in == null ? null : ImageIO.read(in);
            if (image != null) {
                int[] argb = image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
                made = new Sprite(image.getWidth(), image.getHeight(), argb, argb);
            }
        }
        catch (Exception unreadable) {
            made = null;
        }
        PICTURES.put(path, made);
        return made;
    }

    static {
        VOL_OF = new HashMap<String, String>();
        String[] pairs = new String[]{"chest", "catalog", "server", "servers", "shirt", "skins", "gem", "rubies", "trophy", "award", "users", "friends", "msg", "chats", "crown", "plus", "user", "profile", "headset", "support", "play", "game", "ws-looks", "layers", "ws-cases", "catalog", "ws-shop", "shop", "ws-skin", "skins", "ws-cape", "cape", "ws-head", "hat", "ws-body", "pants", "ws-back", "backpack", "ws-pet", "paw", "ws-emote", "like", "plus", "-", "blocks", "-", "key", "-", "clock", "-"};
        for (int i = 0; i < pairs.length; i += 2) {
            VOL_OF.put(pairs[i], pairs[i + 1]);
        }
        PICTURES = new HashMap<String, Sprite>();
        TINTED = new HashMap<String, Sprite>();
    }

    static final class Sprite {
        final int width;
        final int height;
        final int[] colour;
        final int[] mono;
        final boolean[] current;

        Sprite(int width, int height, int[] colour, int[] mono) {
            this(width, height, colour, mono, null);
        }

        Sprite(int width, int height, int[] colour, int[] mono, boolean[] current) {
            this.width = width;
            this.height = height;
            this.colour = colour;
            this.mono = mono;
            this.current = current;
        }

        int[] tinted(int rgb) {
            int[] out = (int[])this.colour.clone();
            for (int i = 0; i < out.length; ++i) {
                if (!this.current[i]) continue;
                out[i] = out[i] & 0xFF000000 | rgb & 0xFFFFFF;
            }
            return out;
        }
    }
}

