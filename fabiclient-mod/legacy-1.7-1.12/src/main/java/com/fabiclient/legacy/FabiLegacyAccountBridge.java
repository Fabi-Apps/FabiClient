package com.fabiclient.legacy;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Cliente HTTP Java 8 para consultar el puente de cuenta local del launcher
 * cuando FABICLIENT_LAUNCHER_API y FABICLIENT_LAUNCHER_KEY están presentes.
 */
public final class FabiLegacyAccountBridge {
    private static final int TIMEOUT_MS = 4000;

    private FabiLegacyAccountBridge() {}

    public static boolean isAvailable() {
        String url = FabiLegacyMod.launcherApiUrl();
        String key = FabiLegacyMod.launcherKey();
        return url != null && !url.trim().isEmpty() && key != null && !key.trim().isEmpty();
    }

    public static String fetchAccountJson() {
        if (!isAvailable()) {
            return null;
        }
        String base = FabiLegacyMod.launcherApiUrl().trim();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        HttpURLConnection conn = null;
        BufferedReader reader = null;
        try {
            URL url = new URL(base + "/account");
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setRequestProperty(FabiLegacyMod.HEADER_LAUNCHER_KEY, FabiLegacyMod.launcherKey().trim());
            int status = conn.getResponseCode();
            if (status < 200 || status >= 300) {
                return null;
            }
            InputStream stream = conn.getInputStream();
            reader = new BufferedReader(new InputStreamReader(stream, "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        } catch (IOException ignored) {
            return null;
        } finally {
            if (reader != null) {
                try { reader.close(); } catch (IOException ignored) {}
            }
            if (conn != null) {
                conn.disconnect();
            }
        }
    }
}
