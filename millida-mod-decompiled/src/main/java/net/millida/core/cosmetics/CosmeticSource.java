/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.millida.core.cosmetics.CosmeticSet;

public interface CosmeticSource {
    public String id();

    public Map<UUID, CosmeticSet> fetch(List<UUID> var1);

    public boolean available();
}

