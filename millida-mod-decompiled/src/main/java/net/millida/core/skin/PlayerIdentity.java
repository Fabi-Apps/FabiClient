/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.skin;

import java.util.UUID;

public final class PlayerIdentity {
    private final UUID uuid;
    private final String name;

    public PlayerIdentity(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name == null ? "" : name.trim();
    }

    public UUID uuid() {
        return this.uuid;
    }

    public String name() {
        return this.name;
    }

    public String dashedId() {
        return this.uuid == null ? "" : this.uuid.toString();
    }

    public String compactId() {
        return this.uuid == null ? "" : this.uuid.toString().replace("-", "");
    }

    public boolean hasName() {
        return !this.name.isEmpty() && this.name.length() <= 32 && this.name.matches("[A-Za-z0-9_.\\-]+");
    }

    public String toString() {
        return "PlayerIdentity[" + this.name + "/" + this.dashedId() + "]";
    }
}

