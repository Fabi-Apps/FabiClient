/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.text;

import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.text.SafeText;

public final class ServiceMessage {
    static final int MAX_LENGTH = 200;

    private ServiceMessage() {
    }

    public static String from(String body) {
        if (body == null) {
            return null;
        }
        JsonValue message = Json.parse(body).get("message");
        String text = message.isArray() && message.size() > 0 ? message.get(0).asString(null) : message.asString(null);
        String clean = SafeText.clean(text, 200);
        return clean.isEmpty() ? null : clean;
    }
}

