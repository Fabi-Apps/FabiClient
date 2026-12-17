/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

import java.util.List;
import net.millida.core.friends.FriendsCodec;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.Palette;
import net.millida.core.hud.visual.VisualEffects;

public final class BodyGlowLook {
    public static final int TINT_WIDTH = 4;
    public static final int UNIFORMS = 10;
    public static final int MIN_THICKNESS = 1;
    public static final int MAX_THICKNESS = 8;
    public static final int MIN_SOFTNESS = 1;
    public static final int MAX_SOFTNESS = 10;
    public static final int MAX_INTENSITY = 200;
    static final long PHASE_PERIOD_MS = 6000L;
    static final float CHROMA_SPREAD = 0.35f;

    private BodyGlowLook() {
    }

    public static boolean wanted(boolean self, boolean thirdPerson, String nick) {
        ModuleState state = VisualEffects.state("body_glow");
        if (state == null) {
            return false;
        }
        if (self) {
            return thirdPerson;
        }
        return state.bool("friends") && BodyGlowLook.friend(nick);
    }

    public static boolean tint(long now, int[] out) {
        int second;
        ModuleState state = VisualEffects.state("body_glow");
        if (state == null) {
            return false;
        }
        String mode = state.text("mode");
        int first = state.integer("color");
        int n = second = "gradient".equals(mode) ? state.integer("color2") : first;
        if ("chroma".equals(mode)) {
            first = Palette.pick("chroma", first, first, 0.0f, now);
            second = Palette.pick("chroma", first, first, 0.35f, now);
        }
        out[0] = 0xFF000000 | first;
        out[1] = 0xFF000000 | second;
        out[2] = BodyGlowLook.pixel(BodyGlowLook.clamp(state.integer("thickness"), 1, 8), BodyGlowLook.clamp(state.integer("softness"), 1, 10), Math.round((float)BodyGlowLook.clamp(state.integer("intensity"), 0, 200) * 255.0f / 200.0f));
        out[3] = BodyGlowLook.pixel(Math.round((float)Math.floorMod(now, 6000L) * 255.0f / 6000.0f), 0, 0);
        return true;
    }

    public static void uniforms(int[] tint, float[] out) {
        BodyGlowLook.channels(tint[0], out, 0);
        BodyGlowLook.channels(tint[1], out, 3);
        out[6] = tint[2] >>> 16 & 0xFF;
        out[7] = tint[2] >>> 8 & 0xFF;
        out[8] = (float)(tint[2] & 0xFF) * 2.0f / 255.0f;
        out[9] = (float)(tint[3] >>> 16 & 0xFF) / 255.0f;
    }

    private static void channels(int argb, float[] out, int at) {
        out[at] = (float)(argb >>> 16 & 0xFF) / 255.0f;
        out[at + 1] = (float)(argb >>> 8 & 0xFF) / 255.0f;
        out[at + 2] = (float)(argb & 0xFF) / 255.0f;
    }

    public static boolean friend(String nick) {
        FriendsFeed feed;
        HudHooks.Sources sources = HudHooks.sources();
        FriendsFeed friendsFeed = feed = sources == null || nick == null ? null : sources.friends();
        if (feed == null) {
            return false;
        }
        List<FriendsCodec.Friend> friends = feed.friends();
        for (FriendsCodec.Friend friend : friends) {
            if (!nick.equalsIgnoreCase(friend.gameNick)) continue;
            return true;
        }
        return false;
    }

    private static int pixel(int red, int green, int blue) {
        return 0xFF000000 | (red & 0xFF) << 16 | (green & 0xFF) << 8 | blue & 0xFF;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}

