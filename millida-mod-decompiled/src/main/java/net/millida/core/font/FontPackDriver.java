/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.font;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import net.millida.core.font.FontPack;
import net.millida.core.font.FontSwitch;
import net.millida.core.font.GameFont;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.platform.ModLogger;

public final class FontPackDriver {
    private final FontSwitch switcher = new FontSwitch();
    private String version;
    private boolean offered;
    private boolean supported;
    private CompletableFuture<Void> reloading;

    public void tick(Game game) {
        String wish;
        if (!this.offered) {
            this.version = game.gameVersion();
            boolean bl = this.supported = game.canSelect() && FontPack.supported(this.version);
            if (this.supported) {
                HudHooks.provide("custom_font");
            }
            this.offered = true;
        }
        if (!this.supported) {
            return;
        }
        GameFont font = GameFont.of(FontPackDriver.fontId());
        int oversample = FontPack.oversampleFor(game.guiScale());
        String string = wish = HudHooks.active("custom_font") ? FontSwitch.wish(font, oversample) : null;
        if (!this.switcher.due(wish) || this.reloading != null && !this.reloading.isDone()) {
            return;
        }
        this.switcher.applied(wish);
        try {
            CompletableFuture<Void> started = this.apply(game, wish == null ? null : font, oversample);
            if (started != null) {
                this.reloading = started.whenComplete((done, failed) -> {
                    if (failed != null) {
                        FontPackDriver.warn(wish, failed);
                    }
                });
            }
        }
        catch (IOException | LinkageError | RuntimeException failed2) {
            FontPackDriver.warn(wish, failed2);
        }
    }

    static void warn(String wish, Throwable failed) {
        ModLogger log = HudHooks.logger();
        if (log != null) {
            log.warn("FabiClient: the font pack was not " + (wish == null ? "turned off" : "applied") + "; turn the Font module off and on to retry: " + failed);
        }
    }

    static String fontId() {
        ModuleState state = HudHooks.state("custom_font");
        return state == null ? null : state.text("font");
    }

    private CompletableFuture<Void> apply(Game game, GameFont font, int oversample) throws IOException {
        boolean selected = game.selected("file/millida-font");
        if (font == null) {
            if (!selected) {
                return null;
            }
            game.select("file/millida-font", false);
            return game.reloadFonts();
        }
        boolean changed = FontPack.write(game.packsFolder(), font, this.version, oversample);
        if (!selected) {
            if (!game.select("file/millida-font", true)) {
                throw new IOException("the game does not list file/millida-font among its packs");
            }
        } else if (!changed) {
            return null;
        }
        return game.reloadFonts();
    }

    public static interface Game {
        public String gameVersion();

        public boolean canSelect();

        public int guiScale();

        public File packsFolder();

        public boolean selected(String var1);

        public boolean select(String var1, boolean var2);

        public CompletableFuture<Void> reloadFonts();
    }
}

