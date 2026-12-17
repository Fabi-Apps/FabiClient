/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1920
 *  net.minecraft.class_1937
 *  net.minecraft.class_2338
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_4184
 *  net.minecraft.class_638
 *  net.minecraft.class_761
 */
package net.millida.mod.actions.compat;

import java.util.List;
import net.minecraft.class_1297;
import net.minecraft.class_1920;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_638;
import net.minecraft.class_761;

public final class Client {
    private Client() {
    }

    public static class_4184 camera(class_310 client) {
        return client.field_1773.method_19418();
    }

    public static boolean loading(class_310 client) {
        return client.method_18506() != null;
    }

    public static boolean hudHidden(class_310 client) {
        return client.field_1690.field_1842;
    }

    public static int light(class_638 level, class_2338 pos) {
        return class_761.method_23794((class_1920)level, (class_2338)pos);
    }

    public static class_243 collide(class_243 motion, class_238 box, class_1937 level) {
        return class_1297.method_20736(null, (class_243)motion, (class_238)box, (class_1937)level, List.of());
    }
}

