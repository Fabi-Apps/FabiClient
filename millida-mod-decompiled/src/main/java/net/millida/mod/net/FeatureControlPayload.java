/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2540
 *  net.minecraft.class_8710
 *  net.minecraft.class_8710$class_9154
 *  net.minecraft.class_9139
 */
package net.millida.mod.net;

import net.millida.mod.compat.Compat;
import net.minecraft.class_2540;
import net.minecraft.class_8710;
import net.minecraft.class_9139;

public record FeatureControlPayload(byte[] body) implements class_8710
{
    public static final class_8710.class_9154<FeatureControlPayload> ID = new class_8710.class_9154(Compat.id("liteapi", "feature-control"));
    public static final class_9139<class_2540, FeatureControlPayload> CODEC = class_9139.method_56437(FeatureControlPayload::write, FeatureControlPayload::read);

    static void write(class_2540 buf, FeatureControlPayload payload) {
        buf.method_52983(payload.body);
    }

    static FeatureControlPayload read(class_2540 buf) {
        byte[] body = new byte[Math.min(buf.readableBytes(), 65537)];
        buf.method_52979(body);
        buf.method_52994(buf.readableBytes());
        return new FeatureControlPayload(body);
    }

    public class_8710.class_9154<? extends class_8710> method_56479() {
        return ID;
    }
}

