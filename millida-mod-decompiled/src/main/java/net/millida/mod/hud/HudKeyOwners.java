/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1074
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_3675
 */
package net.millida.mod.hud;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import net.millida.core.hud.GameKeys;
import net.minecraft.class_1074;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3675;

final class HudKeyOwners {
    private static final String KEYBOARD = "key.keyboard.";
    private static final String MOUSE = "key.mouse.";
    private static final String DEBUG = "key.debug.";

    private HudKeyOwners() {
    }

    static void offer(final class_310 client) {
        GameKeys.source(new Callable<List<GameKeys.Key>>(){

            @Override
            public List<GameKeys.Key> call() {
                return HudKeyOwners.list(client);
            }
        });
    }

    private static int mouse(String saved) {
        if (!saved.startsWith(MOUSE)) {
            return 0;
        }
        String button = saved.substring(MOUSE.length());
        if ("left".equals(button)) {
            return GameKeys.mouse(0);
        }
        if ("right".equals(button)) {
            return GameKeys.mouse(1);
        }
        if ("middle".equals(button)) {
            return GameKeys.mouse(2);
        }
        try {
            return GameKeys.mouse(Integer.parseInt(button) - 1);
        }
        catch (NumberFormatException other) {
            return 0;
        }
    }

    static List<GameKeys.Key> list(class_310 client) {
        ArrayList<GameKeys.Key> out = new ArrayList<GameKeys.Key>();
        if (client.field_1690 == null) {
            return out;
        }
        for (class_304 mapping : client.field_1690.field_1839) {
            int code;
            String saved;
            String string = saved = mapping.method_1415() ? null : mapping.method_1428();
            int n = saved == null ? 0 : (code = saved.startsWith(KEYBOARD) ? class_3675.method_15981((String)saved).method_1444() : HudKeyOwners.mouse(saved));
            if (code == 0) continue;
            out.add(new GameKeys.Key(class_1074.method_4662((String)mapping.method_1431(), (Object[])new Object[0]), GameKeys.owner(mapping.method_1431()), code, mapping.method_1431().startsWith(DEBUG)));
        }
        return out;
    }
}

