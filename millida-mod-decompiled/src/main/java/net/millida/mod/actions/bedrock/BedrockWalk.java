/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1309
 *  net.minecraft.class_8080
 */
package net.millida.mod.actions.bedrock;

import net.minecraft.class_1309;
import net.minecraft.class_8080;

public interface BedrockWalk {
    public static final boolean ENABLED = !"false".equalsIgnoreCase(System.getProperty("ans.bedrockWalk", "true"));

    public class_8080 actions$bedrockWalk();

    public static class_8080 of(class_1309 e) {
        if (ENABLED && e instanceof BedrockWalk) {
            BedrockWalk w = (BedrockWalk)e;
            return w.actions$bedrockWalk();
        }
        return e == null ? null : e.field_42108;
    }
}

