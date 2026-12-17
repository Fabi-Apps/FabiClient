/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1111
 *  net.minecraft.class_1113
 *  net.minecraft.class_1144
 *  net.minecraft.class_1145
 *  net.minecraft.class_1146
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3419
 *  net.minecraft.class_3532
 *  net.minecraft.class_4228
 *  net.minecraft.class_9054
 */
package net.millida.mod.rewind;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.ShortBuffer;
import javax.sound.sampled.AudioFormat;
import net.millida.core.rewind.sound.SoundBank;
import net.millida.core.rewind.sound.SoundLog;
import net.minecraft.class_1111;
import net.minecraft.class_1113;
import net.minecraft.class_1144;
import net.minecraft.class_1145;
import net.minecraft.class_1146;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3419;
import net.minecraft.class_3532;
import net.minecraft.class_4228;
import net.minecraft.class_9054;

public final class SoundTap
implements class_1145 {
    private static boolean installed;

    private SoundTap() {
    }

    public static void install() {
        if (installed) {
            return;
        }
        installed = true;
        class_310.method_1551().method_1483().method_4878((class_1145)new SoundTap());
        SoundBank.decoder(SoundTap::decode);
    }

    public void method_4884(class_1113 instance, class_1146 events, float range) {
        SoundLog log = SoundLog.get();
        if (!log.enabled()) {
            return;
        }
        class_1111 sound = instance.method_4776();
        if (sound == null || sound == class_1144.field_5592 || sound == class_1144.field_42936) {
            return;
        }
        class_3419 source = instance.method_4774();
        float kind = source == class_3419.field_15250 ? 1.0f : class_310.method_1551().field_1690.method_1630(source);
        float volume = class_3532.method_15363((float)(instance.method_4781() * kind), (float)0.0f, (float)1.0f);
        if (volume <= 0.0f) {
            return;
        }
        float pitch = class_3532.method_15363((float)instance.method_4782(), (float)0.5f, (float)2.0f);
        float carry = Float.isInfinite(range) || Float.isNaN(range) ? 0.0f : range;
        log.played(new SoundLog.Event(System.identityHashCode(instance), SoundLog.now(), sound.method_4766().toString(), volume, pitch, instance.method_4784(), instance.method_4779(), instance.method_4778(), instance.method_4787(), carry, instance.method_4786(), sound.method_4769()));
    }

    public static void stopped(class_1113 instance) {
        SoundLog.get().stopped(System.identityHashCode(instance), SoundLog.now());
    }

    public static void stoppedAll() {
        SoundLog.get().stoppedAll(SoundLog.now());
    }

    public static void tick() {
        class_310 minecraft = class_310.method_1551();
        if (minecraft.field_1687 == null || !SoundLog.get().enabled()) {
            return;
        }
        class_9054 transform = minecraft.method_1483().method_55593();
        class_243 at = transform.comp_2165();
        class_243 right = transform.method_55586();
        SoundLog.get().pose(new SoundLog.Pose(SoundLog.now(), at.field_1352, at.field_1351, at.field_1350, right.field_1352, right.field_1351, right.field_1350));
    }

    static SoundBank.Pcm decode(String path) throws IOException {
        try (InputStream in = path.startsWith("file:") ? new FileInputStream(path.substring(5)) : class_310.method_1551().method_1478().open(class_2960.method_60654((String)path));){
            SoundBank.Pcm pcm;
            try (class_4228 stream = new class_4228(in);){
                AudioFormat format = stream.method_19719();
                ByteBuffer all = stream.method_59757();
                ShortBuffer shorts = all.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer();
                short[] data = new short[shorts.remaining()];
                shorts.get(data);
                pcm = new SoundBank.Pcm(data, Math.round(format.getSampleRate()), format.getChannels());
            }
            return pcm;
        }
    }
}

