/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.identity;

import java.util.UUID;
import net.millida.core.http.HttpTransport;
import net.millida.core.identity.PlayedProfileReporter;
import net.millida.core.json.Json;

public final class PlayedProfileClient
implements PlayedProfileReporter.Api {
    private final HttpTransport transport;
    private final String url;

    public PlayedProfileClient(HttpTransport transport, String apiRoot) {
        String root;
        this.transport = transport;
        String string = root = apiRoot == null ? "" : apiRoot.trim();
        while (root.endsWith("/")) {
            root = root.substring(0, root.length() - 1);
        }
        this.url = root + "/launcher/played-profile";
    }

    @Override
    public int report(UUID player, String name, String challenge, String nonce) {
        return this.transport.postJsonReply(this.url, PlayedProfileClient.body(player, name, challenge, nonce), true).status();
    }

    static String body(UUID player, String name, String challenge, String nonce) {
        return "{\"uuid\":\"" + player + "\",\"name\":\"" + Json.escape(name == null ? "" : name) + "\"" + (challenge == null || nonce == null ? "" : ",\"challenge\":\"" + Json.escape(challenge) + "\",\"nonce\":\"" + Json.escape(nonce) + "\"") + "}";
    }
}

