/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 */
package net.millida.mod.hud;

import java.io.File;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.photo.PhotoPoses;
import net.millida.core.hud.visual.photo.PhotoSession;
import net.millida.core.hud.visual.photo.Shutter;
import net.millida.core.selftest.SelfTestDriver;
import net.millida.mod.Millida;
import net.millida.mod.hud.HudMomentShot;
import net.millida.mod.ui.SelfTestGame;
import net.minecraft.class_310;

public final class HudShutter {
    private static boolean installed;

    private HudShutter() {
    }

    public static void tick() {
        if (!HudHooks.started()) {
            return;
        }
        if (!installed) {
            installed = true;
            Shutter.lens(new Shutter.Lens(){

                @Override
                public void capture(File file, final Shutter.Taken taken) {
                    SelfTestDriver.Shot shot = new SelfTestDriver.Shot(){

                        @Override
                        public void done(boolean ok, String error, int width, int height) {
                            taken.taken(ok, error, width, height);
                        }
                    };
                    SelfTestGame.shot(class_310.method_1551(), file, shot);
                }
            });
            HudHooks.provide("visual.shutter");
            PhotoPoses.install(new PhotoPoses.Player(){

                @Override
                public void play(CosmeticItem item) {
                    Millida.playEmoteNow(item);
                }

                @Override
                public void stop() {
                    Millida.stopEmoteNow();
                }
            }, Millida.wardrobe(), Millida.core());
        }
        PhotoSession.idle();
        HudMomentShot.tick();
        Shutter.poll(System.currentTimeMillis());
    }
}

