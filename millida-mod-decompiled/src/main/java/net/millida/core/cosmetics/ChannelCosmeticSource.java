/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.core.cosmetics.CosmeticSet;
import net.millida.core.cosmetics.CosmeticSource;

public final class ChannelCosmeticSource
implements CosmeticSource {
    private final Map<UUID, CosmeticSet> pushed = new ConcurrentHashMap<UUID, CosmeticSet>();
    private volatile boolean connected;

    @Override
    public String id() {
        return "server-channel";
    }

    @Override
    public boolean available() {
        return this.connected;
    }

    public void connected(boolean value) {
        this.connected = value;
        if (!value) {
            this.pushed.clear();
        }
    }

    public void accept(UUID player, CosmeticSet set) {
        if (player == null) {
            return;
        }
        if (set == null || set.isEmpty()) {
            this.pushed.remove(player);
        } else {
            this.pushed.put(player, set);
        }
    }

    public void forget(UUID player) {
        if (player != null) {
            this.pushed.remove(player);
        }
    }

    @Override
    public Map<UUID, CosmeticSet> fetch(List<UUID> players) {
        if (!this.connected) {
            return Collections.emptyMap();
        }
        HashMap<UUID, CosmeticSet> out = new HashMap<UUID, CosmeticSet>();
        for (UUID player : players) {
            CosmeticSet set = this.pushed.get(player);
            if (set == null) continue;
            out.put(player, set);
        }
        return Collections.unmodifiableMap(out);
    }
}

