/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_2588
 */
package net.millida.mod.hud;

import net.minecraft.class_2561;
import net.minecraft.class_2588;

public final class HudDeathText {
    private HudDeathText() {
    }

    public static String[] parts(class_2561 message) {
        if (message == null) {
            return null;
        }
        String[] own = HudDeathText.translated(message);
        if (own != null) {
            return own;
        }
        for (class_2561 sibling : message.method_10855()) {
            String[] found = HudDeathText.translated(sibling);
            if (found == null) continue;
            return found;
        }
        return null;
    }

    private static String[] translated(class_2561 message) {
        if (!(message.method_10851() instanceof class_2588)) {
            return null;
        }
        class_2588 contents = (class_2588)message.method_10851();
        Object[] args = contents.method_11023();
        String[] out = new String[args.length + 1];
        out[0] = contents.method_11022();
        for (int i = 0; i < args.length; ++i) {
            out[i + 1] = args[i] instanceof class_2561 ? ((class_2561)args[i]).getString() : String.valueOf(args[i]);
        }
        return out;
    }
}

