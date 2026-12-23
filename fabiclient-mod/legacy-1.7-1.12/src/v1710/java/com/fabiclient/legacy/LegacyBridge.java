package com.fabiclient.legacy;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Window;
import net.minecraft.entity.Entity;

public final class LegacyBridge {
    private static boolean fpsResolved;
    private static Method fpsMethod;
    private static Field fpsField;

    private LegacyBridge() {}

    public static Entity player(MinecraftClient client) {
        return client == null ? null : client.field_3805;
    }

    public static Window window(MinecraftClient client) {
        return new Window(client, client.width, client.height);
    }

    public static int fps(MinecraftClient client) {
        if (client == null) {
            return 0;
        }
        if (!fpsResolved) {
            fpsResolved = true;
            String[] methods = {"getCurrentFps", "method_2273", "getFps"};
            for (String name : methods) {
                try {
                    Method m = MinecraftClient.class.getDeclaredMethod(name);
                    m.setAccessible(true);
                    fpsMethod = m;
                    break;
                } catch (NoSuchMethodException ignored) {
                }
            }
            if (fpsMethod == null) {
                String[] fields = {"currentFps", "field_3788", "fps"};
                for (String name : fields) {
                    try {
                        Field f = MinecraftClient.class.getDeclaredField(name);
                        f.setAccessible(true);
                        fpsField = f;
                        break;
                    } catch (NoSuchFieldException ignored) {
                    }
                }
            }
        }
        try {
            if (fpsMethod != null) {
                return ((Number) fpsMethod.invoke(client)).intValue();
            }
            if (fpsField != null) {
                return fpsField.getInt(client);
            }
        } catch (ReflectiveOperationException ignored) {
        }
        return 0;
    }
}
