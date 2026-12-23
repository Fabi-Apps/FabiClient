package com.fabiclient.mod.core;

import com.fabiclient.mod.FabiClientMod;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;

/**
 * Conecta el mod con el puente local del launcher (src-tauri/src/engine/accounts/bridge.rs)
 * para compartir la lista de cuentas, agregar o eliminar cuentas y cambiar de sesión
 * dinámicamente sin reiniciar el juego.
 */
public final class AccountBridgeClient {
    public record Account(String id, String nick, String kind, String uuid, boolean current) {
        public String kindLabel() {
            String offlineLabel = FabiClientMod.lang().trOr("account.kind.offline", "Offline");
            if (kind == null) return offlineLabel;
            return switch (kind.toLowerCase(Locale.ROOT)) {
                case "microsoft" -> "Microsoft";
                case "millida", "tg" -> "FabiClient";
                default -> offlineLabel;
            };
        }
    }

    public record ListResult(List<Account> accounts, boolean liveBridge, String sourceError) {
    }

    public record ActionResult(boolean ok, boolean same, String message) {
    }

    private static final String ENV_API = "FABICLIENT_LAUNCHER_API";
    private static final String ENV_KEY = "FABICLIENT_LAUNCHER_KEY";
    private static final String ENV_KIND = "FABICLIENT_ACCOUNT_KIND";
    private static final String HEADER_KEY = "X-FabiClient-Key";
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4))
            .build();

    private static volatile String currentKind = System.getenv(ENV_KIND);

    private AccountBridgeClient() {
    }

    public static String currentKindHint() {
        String kind = currentKind;
        return (kind == null || kind.isBlank()) ? "offline" : kind.trim().toLowerCase(Locale.ROOT);
    }

    public static void noteCurrentKind(String kind) {
        if (kind != null && !kind.isBlank()) {
            currentKind = kind.trim().toLowerCase(Locale.ROOT);
        }
    }

    private static String bridgeUrl() {
        String raw = System.getenv(ENV_API);
        if (raw == null || raw.isBlank()) return null;
        String trimmed = raw.trim().replaceAll("/+$", "");
        if (!trimmed.startsWith("http://127.0.0.1:") && !trimmed.startsWith("http://localhost:")) {
            return null;
        }
        return trimmed;
    }

    private static String bridgeKey() {
        String key = System.getenv(ENV_KEY);
        return (key == null || key.isBlank()) ? null : key.trim();
    }

    public static boolean isLiveBridgeAvailable() {
        return bridgeUrl() != null && bridgeKey() != null;
    }

    public static CompletableFuture<ListResult> listAccountsAsync() {
        return CompletableFuture.supplyAsync(AccountBridgeClient::listAccountsBlocking);
    }

    public static ListResult listAccountsBlocking() {
        String base = bridgeUrl();
        String key = bridgeKey();
        if (base != null && key != null) {
            try {
                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create(base + "/v1/accounts"))
                        .timeout(TIMEOUT)
                        .header(HEADER_KEY, key)
                        .GET()
                        .build();
                HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                if (resp.statusCode() == 200) {
                    List<Account> parsed = parseListJson(resp.body(), true);
                    syncCurrentKindFrom(parsed);
                    return new ListResult(parsed, true, null);
                }
                FabiClientMod.LOGGER.warn("AccountBridge /v1/accounts devolvió HTTP {}", resp.statusCode());
                List<Account> fallback = markCurrentBySession(readLauncherStoreFallback());
                return new ListResult(fallback, false, "El puente del launcher respondió HTTP " + resp.statusCode());
            } catch (Exception e) {
                FabiClientMod.LOGGER.warn("No se pudo conectar con AccountBridge del launcher: {}", e.getMessage());
                List<Account> fallback = markCurrentBySession(readLauncherStoreFallback());
                return new ListResult(fallback, false, "No se pudo conectar con el launcher");
            }
        }
        List<Account> fallback = markCurrentBySession(readLauncherStoreFallback());
        return new ListResult(fallback, false, null);
    }

    private static void syncCurrentKindFrom(List<Account> list) {
        for (Account acc : list) {
            if (acc.current()) {
                noteCurrentKind(acc.kind());
                return;
            }
        }
    }

    private static List<Account> markCurrentBySession(List<Account> list) {
        Minecraft mc = Minecraft.getInstance();
        String activeNick = (mc != null && mc.getUser() != null) ? mc.getUser().getName() : "";
        if (activeNick == null || activeNick.isBlank()) {
            syncCurrentKindFrom(list);
            return list;
        }
        List<Account> out = new ArrayList<>(list.size());
        for (Account acc : list) {
            boolean cur = activeNick.equalsIgnoreCase(acc.nick());
            if (cur) {
                noteCurrentKind(acc.kind());
            }
            out.add(new Account(acc.id(), acc.nick(), acc.kind(), acc.uuid(), cur));
        }
        return out;
    }

    /**
     * Cambia dinámicamente de cuenta en memoria sin reiniciar el juego.
     * Si el puente del launcher está activo, usa /v1/accounts/switch-live para obtener
     * el token actualizado (en Microsoft) y sincronizar accounts.json.
     */
    public static CompletableFuture<ActionResult> switchAccountLiveAsync(Account account) {
        if (account == null) {
            return CompletableFuture.completedFuture(new ActionResult(false, false, "Cuenta no válida."));
        }
        return CompletableFuture.supplyAsync(() -> {
            String base = bridgeUrl();
            String key = bridgeKey();
            boolean isOffline = account.kind() == null || "offline".equalsIgnoreCase(account.kind());

            if (base != null && key != null) {
                try {
                    JsonObject body = new JsonObject();
                    body.addProperty("id", account.id());
                    HttpRequest req = HttpRequest.newBuilder()
                            .uri(URI.create(base + "/v1/accounts/switch-live"))
                            .timeout(Duration.ofSeconds(25))
                            .header(HEADER_KEY, key)
                            .header("Content-Type", "application/json")
                            .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8))
                            .build();
                    HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                    int code = resp.statusCode();
                    if (code == 200) {
                        JsonObject json = JsonParser.parseString(resp.body()).getAsJsonObject();
                        boolean same = json.has("same") && json.get("same").getAsBoolean();
                        if (same) {
                            return new ActionResult(true, true, "Esta cuenta ya está activa.");
                        }
                        String nick = str(json, "nick").isBlank() ? account.nick() : str(json, "nick");
                        String kind = str(json, "kind").isBlank() ? account.kind() : str(json, "kind");
                        String uuid = str(json, "uuid").isBlank() ? account.uuid() : str(json, "uuid");
                        String xuid = str(json, "xuid");
                        String accessToken = str(json, "accessToken");
                        return applySessionOnMainThread(nick, uuid, kind, accessToken, xuid, true);
                    }
                    if (code == 404 || code == 405) {
                        // Launcher anterior sin switch-live: permitir cambio en vivo para offline.
                        if (isOffline) {
                            return applySessionOnMainThread(account.nick(), account.uuid(), "offline", "0", "", false);
                        }
                        return new ActionResult(false, false, "Actualiza el launcher para cambiar cuentas Microsoft sin reiniciar.");
                    }
                    String err = parseError(resp.body());
                    return switch (err) {
                        case "expired" -> new ActionResult(false, false, "La sesión de Microsoft expiró. Vuelve a iniciar sesión en el launcher.");
                        case "busy" -> new ActionResult(false, false, "Ya hay un cambio de cuenta en curso.");
                        case "unknown" -> new ActionResult(false, false, "Esa cuenta ya no existe en el launcher.");
                        default -> new ActionResult(false, false, "No se pudo cambiar de cuenta (HTTP " + code + ").");
                    };
                } catch (Exception e) {
                    if (isOffline) {
                        return applySessionOnMainThread(account.nick(), account.uuid(), "offline", "0", "", false);
                    }
                    return new ActionResult(false, false, "Error de conexión con el launcher.");
                }
            }

            if (isOffline) {
                return applySessionOnMainThread(account.nick(), account.uuid(), "offline", "0", "", false);
            }
            return new ActionResult(false, false, "Abre el juego desde el launcher para cambiar cuentas Microsoft sin reiniciar.");
        });
    }

    private static ActionResult applySessionOnMainThread(String nick, String uuid, String kind, String accessToken, String xuid, boolean syncedWithLauncher) {
        CompletableFuture<Boolean> applied = new CompletableFuture<>();
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            return new ActionResult(false, false, "Cliente de Minecraft no disponible.");
        }
        mc.execute(() -> applied.complete(LiveSessionSwitcher.apply(mc, nick, uuid, kind, accessToken, xuid)));
        try {
            boolean ok = applied.get();
            if (!ok) {
                return new ActionResult(false, false, "No se pudo aplicar la nueva sesión.");
            }
            boolean inRemoteServer = mc.level != null && !mc.isSingleplayer();
            if (inRemoteServer) {
                return new ActionResult(true, false, "Cuenta cambiada a " + nick + ". Reconéctate al servidor para entrar con ella.");
            }
            String suffix = syncedWithLauncher ? " (sincronizado con el launcher)." : " en esta sesión.";
            return new ActionResult(true, false, "Cuenta cambiada dinámicamente a " + nick + suffix);
        } catch (Exception e) {
            return new ActionResult(false, false, "No se pudo completar el cambio de sesión.");
        }
    }

    public static CompletableFuture<ActionResult> switchAccountAsync(String id) {
        return listAccountsAsync().thenCompose(res -> {
            for (Account acc : res.accounts()) {
                if (acc.id().equals(id)) {
                    return switchAccountLiveAsync(acc);
                }
            }
            return CompletableFuture.completedFuture(new ActionResult(false, false, "No se encontró esa cuenta."));
        });
    }

    public static CompletableFuture<ActionResult> requestAddAccountAsync() {
        return CompletableFuture.supplyAsync(() -> {
            String base = bridgeUrl();
            String key = bridgeKey();
            if (base == null || key == null) {
                return new ActionResult(false, false, "Abre el launcher de FabiClient para agregar cuentas.");
            }
            try {
                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create(base + "/v1/accounts/add"))
                        .timeout(TIMEOUT)
                        .header(HEADER_KEY, key)
                        .POST(HttpRequest.BodyPublishers.noBody())
                        .build();
                HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                if (resp.statusCode() == 202 || resp.statusCode() == 200) {
                    return new ActionResult(true, false, "Se abrió el launcher para agregar una cuenta.");
                }
                return new ActionResult(false, false, "El launcher respondió HTTP " + resp.statusCode() + ".");
            } catch (Exception e) {
                return new ActionResult(false, false, "No se pudo avisar al launcher.");
            }
        });
    }

    public static CompletableFuture<ActionResult> removeAccountAsync(String id) {
        return CompletableFuture.supplyAsync(() -> {
            String base = bridgeUrl();
            String key = bridgeKey();
            if (base == null || key == null) {
                return new ActionResult(false, false, "Abre el juego desde el launcher para eliminar cuentas.");
            }
            try {
                JsonObject body = new JsonObject();
                body.addProperty("id", id);
                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create(base + "/v1/accounts/remove"))
                        .timeout(TIMEOUT)
                        .header(HEADER_KEY, key)
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8))
                        .build();
                HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                if (resp.statusCode() == 200) {
                    return new ActionResult(true, false, "Cuenta eliminada del launcher.");
                }
                String err = parseError(resp.body());
                return switch (err) {
                    case "current" -> new ActionResult(false, false, "No puedes eliminar la cuenta que está en uso.");
                    case "unknown" -> new ActionResult(false, false, "Esa cuenta ya no existe.");
                    default -> new ActionResult(false, false, "No se pudo eliminar (HTTP " + resp.statusCode() + ").");
                };
            } catch (Exception e) {
                return new ActionResult(false, false, "Error de conexión con el launcher.");
            }
        });
    }

    private static List<Account> parseListJson(String json, boolean bridgeFormat) {
        List<Account> out = new ArrayList<>();
        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            String active = !bridgeFormat && root.has("active") && !root.get("active").isJsonNull()
                    ? root.get("active").getAsString() : "";
            JsonArray arr = root.has("accounts") && root.get("accounts").isJsonArray()
                    ? root.getAsJsonArray("accounts") : null;
            if (arr == null) return out;
            for (JsonElement el : arr) {
                if (!el.isJsonObject()) continue;
                JsonObject obj = el.getAsJsonObject();
                String id = str(obj, "id");
                String nick = str(obj, "nick");
                String kind = str(obj, "kind");
                String uuid = str(obj, "uuid");
                if (id.isBlank() || nick.isBlank()) continue;
                boolean current = bridgeFormat
                        ? obj.has("current") && !obj.get("current").isJsonNull() && obj.get("current").getAsBoolean()
                        : id.equals(active);
                out.add(new Account(id, nick, kind.isBlank() ? "offline" : kind, uuid, current));
            }
        } catch (Exception e) {
            FabiClientMod.LOGGER.debug("No se pudo parsear la lista de cuentas", e);
        }
        return out;
    }

    private static List<Account> readLauncherStoreFallback() {
        Path file = launcherAccountsFile();
        if (file == null || !Files.isRegularFile(file)) {
            return Collections.emptyList();
        }
        try {
            String raw = Files.readString(file, StandardCharsets.UTF_8);
            return parseListJson(raw, false);
        } catch (Exception e) {
            FabiClientMod.LOGGER.debug("No se pudo leer {}", file, e);
            return Collections.emptyList();
        }
    }

    /** Matches dirs::data_dir().join(".fabiclient").join("accounts.json") in src-tauri/src/engine/core/paths.rs. */
    private static Path launcherAccountsFile() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String home = System.getProperty("user.home", "");
        if (os.contains("win")) {
            String appData = System.getenv("APPDATA");
            if (appData != null && !appData.isBlank()) {
                return Path.of(appData, ".fabiclient", "accounts.json");
            }
        } else if (os.contains("mac")) {
            if (!home.isBlank()) {
                return Path.of(home, "Library", "Application Support", ".fabiclient", "accounts.json");
            }
        } else {
            String xdg = System.getenv("XDG_DATA_HOME");
            if (xdg != null && !xdg.isBlank()) {
                return Path.of(xdg, ".fabiclient", "accounts.json");
            }
            if (!home.isBlank()) {
                return Path.of(home, ".local", "share", ".fabiclient", "accounts.json");
            }
        }
        return null;
    }

    private static String parseError(String body) {
        try {
            JsonObject obj = JsonParser.parseString(body).getAsJsonObject();
            return str(obj, "error");
        } catch (Exception ignored) {
            return "";
        }
    }

    private static String str(JsonObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) return "";
        try {
            return obj.get(key).getAsString();
        } catch (Exception ignored) {
            return "";
        }
    }
}
