/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class ServerPolicy {
    public static final int MAX_MODULES = 256;
    private volatile Set<String> disabled = Collections.emptySet();
    private volatile boolean disableAll;
    private volatile Set<String> hidden = Collections.emptySet();
    private volatile Set<String> local = Collections.emptySet();

    public boolean accept(String json) {
        return this.accept(Json.parse(json));
    }

    public boolean accept(JsonValue root) {
        if (root == null || !root.isObject() || !root.get("policy").isObject()) {
            return false;
        }
        JsonValue policy = root.get("policy");
        ArrayList<String> named = new ArrayList<String>();
        JsonValue list = policy.get("disabledModules");
        if (list.isArray()) {
            for (JsonValue item : list.items()) {
                named.add(item.asString(null));
            }
        }
        this.disabled = Collections.unmodifiableSet(ServerPolicy.normalized(named));
        this.disableAll = policy.get("disableAll").asBoolean(false);
        return true;
    }

    public void hide(Collection<String> moduleIds) {
        this.hidden = Collections.unmodifiableSet(ServerPolicy.normalized(moduleIds));
    }

    public void local(Collection<String> moduleIds) {
        this.local = Collections.unmodifiableSet(ServerPolicy.normalized(moduleIds));
    }

    public boolean blocks(String moduleId) {
        if (moduleId == null || this.disableAll) {
            return this.disableAll;
        }
        Set<String> off = this.disabled;
        Set<String> out = this.hidden;
        Set<String> own = this.local;
        if (off.isEmpty() && out.isEmpty() && own.isEmpty()) {
            return false;
        }
        String id = moduleId.toLowerCase(Locale.ROOT);
        return off.contains(id) || out.contains(id) || own.contains(id);
    }

    public boolean hides(String moduleId) {
        if (moduleId == null) {
            return false;
        }
        String id = moduleId.toLowerCase(Locale.ROOT);
        return this.hidden.contains(id) || this.local.contains(id);
    }

    public Set<String> hidden() {
        return this.hidden;
    }

    public Set<String> disabled() {
        return this.disabled;
    }

    public boolean disableAll() {
        return this.disableAll;
    }

    public void reset() {
        this.disabled = Collections.emptySet();
        this.disableAll = false;
        this.hidden = Collections.emptySet();
    }

    private static Set<String> normalized(Collection<String> moduleIds) {
        LinkedHashSet<String> ids = new LinkedHashSet<String>();
        if (moduleIds == null) {
            return ids;
        }
        for (String id : moduleIds) {
            if (id == null || id.trim().isEmpty() || ids.size() >= 256) continue;
            ids.add(id.trim().toLowerCase(Locale.ROOT));
        }
        return ids;
    }
}

