package com.fabianclient.mod.bridge;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import com.fabianclient.mod.ClientPlatform;

/**
 * Contrato entre el launcher FabiClient (Tauri) y el mod.
 *
 * El launcher escribe `<gamedir>/fabianclient/fabianclient-bridge.properties` antes de
 * arrancar la partida y puede pasar el token por la variable de entorno
 * FABIANCLIENT_TOKEN (o la propiedad del sistema fabianclient.token).
 *
 * Contenido esperado del archivo de bridge:
 *   launcher=fabiclient
 *   launcher_version=1.2.3
 *   api_base=https://api.fabiclient.net   (opcional)
 *   token=...                             (opcional si se pasa por entorno)
 */
public final class LauncherBridge {
    public static final String ENV_TOKEN = "FABIANCLIENT_TOKEN";
    public static final String PROPERTY_TOKEN = "fabianclient.token";
    private static final String BRIDGE_FILE = "fabianclient-bridge.properties";

    private final boolean present;
    private final String launcher;
    private final String launcherVersion;
    private final String apiBase;
    private final String token;

    private LauncherBridge(boolean present, String launcher, String launcherVersion, String apiBase, String token) {
        this.present = present;
        this.launcher = launcher == null ? "" : launcher;
        this.launcherVersion = launcherVersion == null ? "" : launcherVersion;
        this.apiBase = apiBase == null || apiBase.isBlank() ? null : apiBase.trim();
        this.token = token;
    }

    /** Descubre el bridge: archivo de propiedades + token por entorno/propiedad. */
    public static LauncherBridge discover(Path dataDir) {
        Path file = dataDir.resolve(BRIDGE_FILE);
        Properties props = new Properties();
        boolean present = false;
        if (Files.isRegularFile(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                props.load(in);
                present = true;
            } catch (IOException ignored) {
                // archivo ilegible: seguimos sin bridge
            }
        }
        String token = props.getProperty("token");
        if (token == null || token.isBlank()) {
            token = System.getenv(ENV_TOKEN);
        }
        if (token == null || token.isBlank()) {
            token = System.getProperty(PROPERTY_TOKEN);
        }
        if (token != null && token.isBlank()) {
            token = null;
        }
        return new LauncherBridge(present || token != null,
                props.getProperty("launcher"),
                props.getProperty("launcher_version"),
                props.getProperty("api_base"),
                token);
    }

    /** true si hay sesión de launcher (archivo de bridge o token). */
    public boolean connected() {
        return present;
    }

    public String launcher() {
        return launcher;
    }

    public String launcherVersion() {
        return launcherVersion;
    }

    /** Base de la API del launcher (sin barra final) o null si el launcher no la declara. */
    public String apiBase() {
        return apiBase;
    }

    /** Token de sesión del launcher o null. */
    public String token() {
        return token;
    }
}
