/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.duo;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.millida.core.animation.EmoteSounds;
import net.millida.core.duo.DuoEmote;
import net.millida.core.duo.DuoService;
import net.millida.core.platform.ModLogger;

public final class DuoHooks {
    public static final String GLUE_CLASS = "net.millida.mod.duo.DuoGlue";
    private static volatile DuoService service;
    private static volatile Frame frame;
    private static volatile KeyName acceptKey;
    private static volatile KeyName declineKey;

    private DuoHooks() {
    }

    public static void load(ModLogger logger) {
        try {
            Class.forName(GLUE_CLASS).getMethod("install", new Class[0]).invoke(null, new Object[0]);
        }
        catch (ReflectiveOperationException absent) {
            logger.debug("Duo emotes are not available on this game version");
        }
        catch (LinkageError absent) {
            logger.debug("Duo emotes are not available on this game version");
        }
    }

    public static void install(DuoService value, Frame onFrame) {
        service = value;
        frame = onFrame;
    }

    public static DuoService service() {
        return service;
    }

    public static boolean available() {
        return service != null;
    }

    public static void acceptKey(KeyName value) {
        acceptKey = value;
    }

    public static void declineKey(KeyName value) {
        declineKey = value;
    }

    public static String acceptKeyName() {
        return DuoHooks.nameOf(acceptKey, "Y");
    }

    public static String declineKeyName() {
        return DuoHooks.nameOf(declineKey, "N");
    }

    private static String nameOf(KeyName key, String fallback) {
        String name = key == null ? null : key.name();
        return name == null || name.isEmpty() ? fallback : name;
    }

    public static void tick() {
        EmoteSounds.tick(System.currentTimeMillis());
        DuoService current = service;
        if (current == null) {
            return;
        }
        long now = System.currentTimeMillis();
        current.tick(now);
        Frame onFrame = frame;
        if (onFrame != null) {
            onFrame.frame(now);
        }
    }

    public static void acceptPressed() {
        DuoService current = service;
        if (current != null) {
            current.accept(System.currentTimeMillis());
        }
    }

    public static void declinePressed() {
        DuoService current = service;
        if (current != null) {
            current.decline(System.currentTimeMillis());
        }
    }

    public static DuoService.Start start(DuoEmote emote) {
        DuoService current = service;
        if (current == null || emote == null) {
            return DuoService.Start.NO_PARTNER;
        }
        return current.start(emote, System.currentTimeMillis());
    }

    public static List<DuoService.Partner> partners() {
        DuoService current = service;
        return current == null ? new ArrayList() : current.partners();
    }

    public static void invite(DuoEmote emote, UUID target) {
        DuoService current = service;
        if (current != null && emote != null && target != null) {
            current.invite(emote, target, System.currentTimeMillis());
        }
    }

    public static void reset() {
        DuoService current = service;
        if (current != null) {
            current.reset();
        }
    }

    public static interface Frame {
        public void frame(long var1);
    }

    public static interface KeyName {
        public String name();
    }
}

