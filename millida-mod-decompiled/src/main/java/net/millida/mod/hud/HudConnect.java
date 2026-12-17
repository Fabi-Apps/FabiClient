/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_412
 *  net.minecraft.class_437
 *  net.minecraft.class_639
 *  net.minecraft.class_642
 *  net.minecraft.class_642$class_8678
 */
package net.millida.mod.hud;

import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_412;
import net.minecraft.class_437;
import net.minecraft.class_639;
import net.minecraft.class_642;

public final class HudConnect {
    private HudConnect() {
    }

    public static void connect(class_310 client, class_437 parent, class_642 server) {
        class_412.method_36877((class_437)parent, (class_310)client, (class_639)class_639.method_2950((String)server.field_3761), (class_642)server, (boolean)false, null);
    }

    public static void leave(class_310 client, class_437 next) {
        if (client.field_1687 != null) {
            client.field_1687.method_8525((class_2561)class_2561.method_43471((String)"multiplayer.status.quitting"));
        }
        client.method_76795(next, false);
    }

    public static class_642 server(String name, String address) {
        return new class_642(name, address, class_642.class_8678.field_45611);
    }
}

