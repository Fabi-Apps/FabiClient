/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
 *  net.fabricmc.fabric.api.client.screen.v1.Screens
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_3419
 *  net.minecraft.class_4185
 *  net.minecraft.class_4228
 *  net.minecraft.class_433
 *  net.minecraft.class_437
 */
package net.millida.mod.ui;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import javax.sound.sampled.AudioFormat;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.millida.core.music.Music;
import net.millida.core.music.MusicPlayer;
import net.millida.core.music.MusicText;
import net.millida.mod.Millida;
import net.millida.mod.ui.MenuV23;
import net.millida.mod.ui.MusicScreen;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_3419;
import net.minecraft.class_4185;
import net.minecraft.class_4228;
import net.minecraft.class_433;
import net.minecraft.class_437;

public final class MusicHook {
    private static final int WIDTH = 90;
    private static final int HEIGHT = 20;

    private MusicHook() {
    }

    public static void register() {
        if (Millida.started()) {
            Music.install(Millida.platform().dataDir().toFile(), new MusicPlayer.Decoder(){

                @Override
                public MusicPlayer.PcmStream open(File file) throws IOException {
                    return new Ogg(file);
                }
            }, new MusicPlayer.GameVolume(){

                @Override
                public float level() {
                    class_310 game = class_310.method_1551();
                    return game.field_1690 == null ? 1.0f : game.field_1690.method_1630(class_3419.field_15250);
                }
            });
        }
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof class_433 && Music.player() != null) {
                MusicText.language(MenuV23.prefs().languageId());
                Screens.getButtons((class_437)screen).add(class_4185.method_46430((class_2561)class_2561.method_43470((String)MusicText.t("title")), self -> client.method_1507((class_437)new MusicScreen(screen))).method_46434(6, 6, 90, 20).method_46431());
            }
        });
    }

    private static final class Ogg
    implements MusicPlayer.PcmStream {
        private final FileInputStream in;
        private final class_4228 stream;
        private final AudioFormat format;
        private ByteBuffer rest;

        Ogg(File file) throws IOException {
            this.in = new FileInputStream(file);
            try {
                this.stream = new class_4228((InputStream)this.in);
            }
            catch (IOException | RuntimeException broken) {
                this.in.close();
                throw broken;
            }
            this.format = this.stream.method_19719();
        }

        @Override
        public int rate() {
            return Math.round(this.format.getSampleRate());
        }

        @Override
        public int channels() {
            return this.format.getChannels();
        }

        @Override
        public int read(byte[] out) throws IOException {
            if (this.rest == null || !this.rest.hasRemaining()) {
                this.rest = this.stream.method_19720(out.length);
            }
            if (this.rest == null || !this.rest.hasRemaining()) {
                return -1;
            }
            int count = Math.min(out.length, this.rest.remaining());
            this.rest.get(out, 0, count);
            return count;
        }

        @Override
        public void close() throws IOException {
            try {
                this.stream.close();
            }
            finally {
                this.in.close();
            }
        }
    }
}

