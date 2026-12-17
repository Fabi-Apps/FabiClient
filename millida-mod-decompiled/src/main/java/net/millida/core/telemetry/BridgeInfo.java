/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.telemetry;

import java.io.InputStream;
import java.util.Properties;
import net.millida.core.platform.Resources;
import net.millida.core.telemetry.ModTelemetry;

public final class BridgeInfo {
    private static volatile Properties cached;

    private BridgeInfo() {
    }

    public static String id(String loader, String gameVersion) {
        String id = BridgeInfo.properties().getProperty("bridge");
        if (id != null && !id.isEmpty()) {
            return id;
        }
        return (loader == null ? "unknown" : loader) + "-" + (gameVersion == null ? "unknown" : gameVersion);
    }

    public static void reportFacts() {
        Properties p = BridgeInfo.properties();
        for (String key : new String[]{"built_for", "layer", "compat", "ui", "figure"}) {
            String value = p.getProperty(key);
            if (value == null || value.isEmpty()) continue;
            ModTelemetry.fact(key, value);
        }
    }

    static Properties properties() {
        Properties loaded;
        block6: {
            Properties known = cached;
            if (known != null) {
                return known;
            }
            loaded = new Properties();
            try {
                InputStream in = Resources.open("millida-bridge.properties");
                if (in == null) break block6;
                try {
                    loaded.load(in);
                }
                finally {
                    in.close();
                }
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        cached = loaded;
        return loaded;
    }
}

