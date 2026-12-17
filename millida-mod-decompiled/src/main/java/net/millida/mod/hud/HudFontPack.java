/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 */
package net.millida.mod.hud;

import java.io.File;
import java.util.concurrent.CompletableFuture;
import net.millida.core.font.FontPackDriver;
import net.millida.mod.Millida;
import net.millida.mod.hud.HudPackSelection;
import net.minecraft.class_310;

final class HudFontPack {
    private static final FontPackDriver DRIVER = new FontPackDriver();

    private HudFontPack() {
    }

    static void tick(final class_310 client) {
        DRIVER.tick(new FontPackDriver.Game(){

            @Override
            public String gameVersion() {
                return Millida.platform().gameVersion();
            }

            @Override
            public boolean canSelect() {
                return true;
            }

            @Override
            public int guiScale() {
                return HudPackSelection.guiScale(client);
            }

            @Override
            public File packsFolder() {
                return HudPackSelection.folder(client);
            }

            @Override
            public boolean selected(String id) {
                return HudPackSelection.selected(client, id);
            }

            @Override
            public boolean select(String id, boolean on) {
                return HudPackSelection.select(client, id, on);
            }

            @Override
            public CompletableFuture<Void> reloadFonts() {
                return HudPackSelection.reloadFonts(client);
            }
        });
    }
}

