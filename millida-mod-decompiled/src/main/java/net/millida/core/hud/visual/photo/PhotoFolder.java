/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.photo;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.platform.Folders;

public final class PhotoFolder {
    public static final String NAME = "FabiClient Photos";
    static final String FORCED = "millida.photos";
    static final int MAX_SAME_NAME = 100;
    public static final int KEY_OPEN = 79;
    public static final String KEY_OPEN_NAME = "O";
    public static final long OFFER_MILLIS = 15000L;
    private static long offeredAt = Long.MIN_VALUE;
    private static boolean held;

    private PhotoFolder() {
    }

    public static File folder() {
        String xdg;
        String forced = System.getProperty(FORCED);
        if (forced != null && !forced.trim().isEmpty()) {
            return new File(forced.trim());
        }
        File home = new File(System.getProperty("user.home", "."));
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        File pictures = new File(home, "Pictures");
        if (!(os.contains("win") || os.contains("mac") || (xdg = System.getenv("XDG_PICTURES_DIR")) == null || xdg.trim().isEmpty())) {
            pictures = new File(xdg.trim());
        }
        return new File(pictures, NAME);
    }

    public static File fresh(String prefix) {
        File dir = PhotoFolder.folder();
        if (!dir.isDirectory() && !dir.mkdirs()) {
            return null;
        }
        String base = prefix + " " + new SimpleDateFormat("yyyy-MM-dd HH-mm-ss", Locale.ROOT).format(new Date());
        File candidate = new File(dir, base + ".png");
        for (int i = 2; candidate.exists() && i <= 100; ++i) {
            candidate = new File(dir, base + " (" + i + ").png");
        }
        return candidate.exists() ? null : candidate;
    }

    public static boolean open() {
        return Folders.open(PhotoFolder.folder(), HudHooks.logger());
    }

    public static synchronized void offer(long now) {
        offeredAt = now;
    }

    public static synchronized boolean offered(long now) {
        return offeredAt != Long.MIN_VALUE && now >= offeredAt && now - offeredAt <= 15000L;
    }

    public static synchronized void poll(Hud hud, HudSnapshot game, long now, boolean always) {
        boolean down = hud != null && game != null && game.inWorld && !game.screenOpen && hud.glfwDown(79);
        boolean pressed = down && !held;
        held = down;
        if (pressed && (always || PhotoFolder.offered(now))) {
            offeredAt = Long.MIN_VALUE;
            PhotoFolder.open();
        }
    }

    public static File raw() {
        File dir = PhotoFolder.folder();
        if (!dir.isDirectory() && !dir.mkdirs()) {
            return null;
        }
        return new File(dir, ".shot-" + System.nanoTime() + ".png");
    }
}

