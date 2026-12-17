/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.skin;

import java.util.Locale;
import java.util.UUID;

public enum SkinModel {
    CLASSIC,
    SLIM;


    public static SkinModel parse(String raw, SkinModel fallback) {
        if (raw == null) {
            return fallback;
        }
        String value = raw.trim().toLowerCase(Locale.ROOT);
        if (value.equals("slim") || value.equals("alex") || value.equals("thin")) {
            return SLIM;
        }
        if (value.equals("classic") || value.equals("steve") || value.equals("default") || value.equals("wide")) {
            return CLASSIC;
        }
        return fallback;
    }

    public static SkinModel defaultFor(UUID uuid) {
        if (uuid == null) {
            return CLASSIC;
        }
        return (uuid.hashCode() & 1) == 1 ? SLIM : CLASSIC;
    }
}

