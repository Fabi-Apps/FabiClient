/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.social;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.millida.core.duo.DuoHooks;
import net.millida.core.duo.DuoService;
import net.millida.core.hud.HudHooks;
import net.millida.core.i18n.Lang;
import net.millida.core.social.ChatBubbles;
import net.millida.core.sound.PhraseSounds;

public final class VoicePhrases {
    public static final String HEAR = "wheelHear";
    public static final String VOLUME = "wheelVolume";
    public static final double HEARD_BLOCKS = 24.0;
    static final long SENDER_GAP_MILLIS = 1500L;
    static final int MAX_SENDERS = 64;
    public static final String[] IDS = new String[]{"no", "careful", "thanks", "follow", "hello", "yes"};
    static final String[] RU = new String[]{"\u041d\u0435\u0442!", "\u041e\u0441\u0442\u043e\u0440\u043e\u0436\u043d\u043e!", "\u0421\u043f\u0430\u0441\u0438\u0431\u043e!", "\u0417\u0430 \u043c\u043d\u043e\u0439!", "\u041f\u0440\u0438\u0432\u0435\u0442!", "\u0414\u0430!"};
    static final String[] EN = new String[]{"No!", "Watch out!", "Thanks!", "Follow me!", "Hello!", "Yes!"};
    private static final Map<String, Long> SPOKE = new HashMap<String, Long>();

    private VoicePhrases() {
    }

    public static String text(int index) {
        return Lang.or("phrase." + IDS[index], RU[index]);
    }

    public static int of(String line) {
        if (line == null) {
            return -1;
        }
        String said = line.trim();
        for (int i = 0; i < IDS.length; ++i) {
            if (!said.equalsIgnoreCase(RU[i]) && !said.equalsIgnoreCase(EN[i])) continue;
            return i;
        }
        return -1;
    }

    static boolean heard(String name, String line, long now) {
        double[] here;
        int phrase = VoicePhrases.of(line);
        if (phrase < 0 || !HudHooks.active("autotext") || !HudHooks.bool("autotext", HEAR)) {
            return false;
        }
        DuoService service = DuoHooks.service();
        DuoService.World world = service == null ? null : service.world();
        UUID self = world == null ? null : world.self();
        double[] dArray = here = self == null ? null : world.locate(self);
        if (here == null || name.equalsIgnoreCase(world.name(self))) {
            return true;
        }
        for (UUID player : world.around(24.0)) {
            double[] at = player == null || player.equals(self) || !name.equalsIgnoreCase(world.name(player)) ? null : world.locate(player);
            if (at == null) continue;
            if (!VoicePhrases.allow(name, now)) break;
            PhraseSounds.play(phrase, VoicePhrases.volume() * VoicePhrases.fade(VoicePhrases.distance(here, at)), now);
            break;
        }
        return true;
    }

    public static void own(int phrase, long now) {
        UUID self;
        DuoService service = DuoHooks.service();
        DuoService.World world = service == null ? null : service.world();
        UUID uUID = self = world == null ? null : world.self();
        if (self != null && world.name(self) != null) {
            ChatBubbles.put(world.name(self), VoicePhrases.text(phrase), now);
        }
        PhraseSounds.play(phrase, VoicePhrases.volume(), now);
    }

    static float volume() {
        return (float)Math.max(0, Math.min(100, HudHooks.integer("autotext", VOLUME, 80))) / 100.0f;
    }

    static float fade(double distance) {
        return (float)Math.max(0.0, Math.min(1.0, 1.0 - distance / 24.0));
    }

    private static double distance(double[] a, double[] b) {
        double dx = a[0] - b[0];
        double dy = a[1] - b[1];
        double dz = a[2] - b[2];
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    static synchronized boolean allow(String name, long now) {
        String key = name.toLowerCase(Locale.ROOT);
        Long last = SPOKE.get(key);
        if (last != null && now - last < 1500L && now >= last) {
            return false;
        }
        if (SPOKE.size() >= 64) {
            SPOKE.clear();
        }
        SPOKE.put(key, now);
        return true;
    }
}

