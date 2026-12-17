/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.skin;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.millida.core.skin.PlayerIdentity;
import net.millida.core.skin.SkinProfile;

public interface SkinSource {
    public String id();

    public SkinProfile fetch(PlayerIdentity var1);

    public boolean enabled();

    public boolean resolvesByName();

    default public void forgetAbsence(UUID player) {
    }

    default public boolean batches() {
        return false;
    }

    default public Map<UUID, SkinProfile> fetchBatch(List<PlayerIdentity> players) {
        return null;
    }
}

