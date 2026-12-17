/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 *  net.minecraft.class_8710
 *  net.minecraft.class_8710$class_9154
 *  net.minecraft.class_9129
 *  net.minecraft.class_9135
 *  net.minecraft.class_9139
 */
package net.millida.mod.net;

import net.minecraft.class_2960;
import net.minecraft.class_8710;
import net.minecraft.class_9129;
import net.minecraft.class_9135;
import net.minecraft.class_9139;

public record CosmeticPayload(String json) implements class_8710
{
    public static final int MAX_JSON_CHARS = 65536;
    public static final class_8710.class_9154<CosmeticPayload> ID = new class_8710.class_9154(class_2960.method_60655((String)"millida", (String)"cosmetics"));
    public static final class_9139<class_9129, CosmeticPayload> CODEC = class_9139.method_56434((class_9139)class_9135.method_56364((int)65536), CosmeticPayload::json, CosmeticPayload::new);

    public class_8710.class_9154<? extends class_8710> method_56479() {
        return ID;
    }
}

