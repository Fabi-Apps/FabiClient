/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1011
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_1071
 *  net.minecraft.class_12079$class_12080
 *  net.minecraft.class_12079$class_12081
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 *  net.minecraft.class_8685
 */
package net.millida.mod.ui;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_1071;
import net.minecraft.class_12079;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_8685;

final class SkinBlink {
    private static final int EYE_ROW = 12;
    private static Object source;
    private static class_8685 closed;
    private static boolean failed;

    private SkinBlink() {
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    static class_8685 closed(class_310 client, class_8685 skin) {
        class_12079.class_12081 body = skin.comp_1626();
        if (body == null) {
            return null;
        }
        class_2960 key = body.comp_3627();
        if (!key.equals(source)) {
            source = key;
            closed = null;
            failed = false;
        }
        if (closed != null) return closed;
        if (failed) {
            return closed;
        }
        failed = true;
        try (class_1011 image = SkinBlink.pixels(client, body);){
            if (image == null || image.method_4307() != 64 || image.method_4323() != 64) {
                class_8685 class_86853 = null;
                return class_86853;
            }
            SkinBlink.close(image, 8);
            SkinBlink.close(image, 40);
            class_1011 copy = new class_1011(64, 64, true);
            copy.method_4317(image);
            class_2960 id = body.comp_3627().method_48331("_millida_blink");
            client.method_1531().method_4616(id, (class_1044)new class_1043(() -> "millida blink", copy));
            closed = new class_8685((class_12079.class_12081)new class_12079.class_12080(id, ""), skin.comp_1627(), skin.comp_1628(), skin.comp_1629(), skin.comp_1630());
            failed = false;
            class_8685 class_86852 = closed;
            return class_86852;
        }
        catch (Exception | LinkageError broken) {
            return null;
        }
    }

    private static void close(class_1011 image, int left) {
        for (int x = left; x < left + 8; ++x) {
            int above = image.method_61940(x, 11);
            int eye = image.method_61940(x, 12);
            if (left == 40 && eye >>> 24 == 0) continue;
            image.method_61941(x, 12, above);
        }
    }

    private static class_1011 pixels(class_310 client, class_12079.class_12081 body) throws Exception {
        class_1011 pixels;
        class_1044 held = client.method_1531().method_4619(body.comp_3627());
        if (held instanceof class_1043 && (pixels = ((class_1043)held).method_4525()) != null) {
            class_1011 copy = new class_1011(pixels.method_4307(), pixels.method_4323(), true);
            copy.method_4317(pixels);
            return copy;
        }
        if (body instanceof class_12079.class_12080) {
            Path file;
            String url = ((class_12079.class_12080)body).comp_4939();
            String hash = url == null ? "" : url.substring(url.lastIndexOf(47) + 1);
            Path root = SkinBlink.skinsRoot(client);
            if (root != null && hash.length() > 2 && Files.isRegularFile(file = root.resolve(hash.substring(0, 2)).resolve(hash), new LinkOption[0])) {
                try (InputStream in = Files.newInputStream(file, new OpenOption[0]);){
                    class_1011 class_10112 = class_1011.method_4309((InputStream)in);
                    return class_10112;
                }
            }
            return null;
        }
        Optional resource = client.method_1478().method_14486(body.comp_3627());
        if (resource.isPresent()) {
            try (InputStream in = ((class_3298)resource.get()).method_14482();){
                class_1011 class_10113 = class_1011.method_4309((InputStream)in);
                return class_10113;
            }
        }
        return null;
    }

    private static Path skinsRoot(class_310 client) {
        try {
            class_1071 manager = client.method_1582();
            for (Field field : manager.getClass().getDeclaredFields()) {
                if (field.getType().isPrimitive() || field.getType().getName().startsWith("java.")) continue;
                field.setAccessible(true);
                Object cache = field.get(manager);
                if (cache == null) continue;
                for (Field inner : cache.getClass().getDeclaredFields()) {
                    if (inner.getType() != Path.class) continue;
                    inner.setAccessible(true);
                    Path root = (Path)inner.get(cache);
                    if (root == null) continue;
                    return root;
                }
            }
        }
        catch (Exception | LinkageError broken) {
            return null;
        }
        return null;
    }
}

