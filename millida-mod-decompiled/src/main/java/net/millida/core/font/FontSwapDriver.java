/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.font;

import net.millida.core.font.FontPackDriver;
import net.millida.core.font.FontSwitch;
import net.millida.core.font.GameFont;
import net.millida.core.font.GlyphRaster;
import net.millida.core.font.GlyphSurface;
import net.millida.core.font.GlyphText;
import net.millida.core.hud.HudHooks;
import net.millida.core.platform.ModLogger;

public final class FontSwapDriver {
    private final FontSwitch switcher = new FontSwitch();
    private boolean offered;
    private boolean usable;
    private GlyphText current;

    public void tick(Game game) {
        GlyphText next;
        String wish;
        if (!this.offered) {
            this.usable = GlyphRaster.works();
            if (this.usable) {
                HudHooks.provide("custom_font");
            }
            this.offered = true;
        }
        if (!this.usable) {
            return;
        }
        if (this.current != null && this.current.broken()) {
            this.switchTo(game, null, "the game gave no texture for its glyphs");
            this.usable = false;
            return;
        }
        GameFont font = GameFont.of(FontPackDriver.fontId());
        int scale = Math.max(1, game.guiScale());
        String string = wish = HudHooks.active("custom_font") ? FontSwitch.wish(font, scale) : null;
        if (!this.switcher.due(wish)) {
            return;
        }
        this.switcher.applied(wish);
        GlyphText glyphText = next = wish == null ? null : GlyphText.create(font, scale, game.surface());
        if (wish != null && next == null) {
            FontSwapDriver.warn("the font file cannot be read here");
            return;
        }
        this.switchTo(game, next, "the game font cannot be replaced in this version");
    }

    private void switchTo(Game game, GlyphText next, String why) {
        boolean used;
        try {
            used = game.use(next);
        }
        catch (LinkageError | RuntimeException failed) {
            used = false;
            why = String.valueOf(failed);
        }
        if (!used) {
            if (next != null) {
                next.release();
            }
            FontSwapDriver.warn(why);
            return;
        }
        if (this.current != null) {
            this.current.release();
        }
        this.current = next;
    }

    private static void warn(String why) {
        ModLogger log = HudHooks.logger();
        if (log != null) {
            log.warn("FabiClient: the Font module keeps the game font; turn it off and on to retry: " + why);
        }
    }

    public static interface Game {
        public int guiScale();

        public GlyphSurface surface();

        public boolean use(GlyphText var1);
    }
}

