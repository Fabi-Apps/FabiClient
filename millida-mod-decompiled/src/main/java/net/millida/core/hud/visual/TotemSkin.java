/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.VisualEffects;
import net.millida.core.model.TotemMesh;
import net.millida.core.model.TotemSprite;

public final class TotemSkin {
    public static final String STYLE = "style";
    public static final String FLAT = "flat";
    public static final String SOLID = "solid";
    static final int LIMIT = 8;
    private static final int OLD_LAYOUT_ROWS = 32;
    private static final int LAYOUT_ROWS = 64;
    private static final Map<String, Look> LOOKS = new LinkedHashMap<String, Look>(16, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Look> eldest) {
            return this.size() > 8;
        }
    };

    private TotemSkin() {
    }

    public static boolean on() {
        return VisualEffects.state("skin_totem") != null;
    }

    public static boolean solid() {
        ModuleState state = VisualEffects.state("skin_totem");
        return state != null && SOLID.equals(state.text(STYLE));
    }

    public static Look known(String skin, boolean slim) {
        return LOOKS.get(TotemSkin.key(skin, slim));
    }

    public static Look learn(String skin, boolean slim, int width, int height, int[] argb) {
        int[] sprite = TotemSprite.paint(width, height, argb);
        if (sprite == null) {
            return null;
        }
        Look look = new Look(sprite, TotemMesh.flat(sprite), TotemMesh.figure(slim, height * 2 == width ? 32 : 64));
        LOOKS.put(TotemSkin.key(skin, slim), look);
        return look;
    }

    public static int[] recentSprite() {
        Look last = null;
        Iterator<Look> iterator = LOOKS.values().iterator();
        while (iterator.hasNext()) {
            Look look;
            last = look = iterator.next();
        }
        return last == null ? null : last.sprite;
    }

    public static void forget() {
        LOOKS.clear();
    }

    private static String key(String skin, boolean slim) {
        return (slim ? "s:" : "w:") + skin;
    }

    public static final class Look {
        public final int[] sprite;
        public final TotemMesh.Shape flat;
        public final TotemMesh.Shape figure;

        Look(int[] sprite, TotemMesh.Shape flat, TotemMesh.Shape figure) {
            this.sprite = sprite;
            this.flat = flat;
            this.figure = figure;
        }
    }
}

