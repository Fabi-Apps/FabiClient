/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2540
 *  net.minecraft.class_8710
 *  net.minecraft.class_8710$class_9154
 *  net.minecraft.class_9139
 */
package net.millida.mod.voice;

import net.millida.mod.compat.Compat;
import net.millida.mod.voice.VoiceGlue;
import net.minecraft.class_2540;
import net.minecraft.class_8710;
import net.minecraft.class_9139;

public record VoicePayload(class_8710.class_9154<VoicePayload> kind, byte[] data) implements class_8710
{
    public static class_8710.class_9154<VoicePayload> type(String channel) {
        String[] parts = VoiceGlue.split(channel);
        return new class_8710.class_9154(Compat.id(parts[0], parts[1]));
    }

    public static class_9139<class_2540, VoicePayload> codec(class_8710.class_9154<VoicePayload> kind) {
        return class_9139.method_56437((buf, payload) -> buf.method_52983(payload.data()), buf -> {
            byte[] data = new byte[buf.readableBytes()];
            buf.method_52979(data);
            return new VoicePayload(kind, data);
        });
    }

    public class_8710.class_9154<? extends class_8710> method_56479() {
        return this.kind;
    }
}

