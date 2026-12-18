/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.realtime;

import java.net.URI;
import net.millida.core.http.HttpTransport;
import net.millida.core.http.UrlGuard;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.realtime.CentrifugoClient;

public final class ModTokenGrants
implements CentrifugoClient.Grants {
    static final int MAX_TOKEN_LENGTH = 4096;
    private final HttpTransport transport;
    private final String url;

    public ModTokenGrants(HttpTransport transport, String apiRoot) {
        String root;
        this.transport = transport;
        String string = root = apiRoot == null ? "" : apiRoot.trim();
        while (root.endsWith("/")) {
            root = root.substring(0, root.length() - 1);
        }
        this.url = root + "/realtime/mod-token";
    }

    @Override
    public CentrifugoClient.Grant fetch() {
        return ModTokenGrants.parse(this.transport.getTextSigned(this.url), this.transport.guard());
    }

    static CentrifugoClient.Grant parse(String body, UrlGuard guard) {
        if (body == null) {
            return null;
        }
        JsonValue root = Json.parse(body);
        if (!root.isObject() || !root.get("enabled").asBoolean(false)) {
            return null;
        }
        String token = root.get("token").asString(null);
        if (token == null || token.length() > 4096 || !token.matches("[A-Za-z0-9._-]+")) {
            return null;
        }
        URI uri = guard.acceptWebSocket(root.get("url").asString(null));
        if (uri == null) {
            return null;
        }
        return new CentrifugoClient.Grant(uri, token, (long)root.get("expiresAt").asDouble(0.0));
    }
}

