/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.Collections;
import java.util.List;

public final class Room {
    public final String id;
    public final String title;
    public final String host;
    public final String mode;
    public final String language;
    public final String address;
    public final int size;
    public final int capacity;
    public final String version;
    public final boolean modded;
    public final boolean locked;
    public final List<String[]> mods;
    public final String modpack;
    public final String loader;
    public String source = "";
    public String code = "";
    public String region = "";
    public String packType = "";
    public String packName = "";
    public boolean packVerified = true;
    public int unknownMods;
    public boolean onlineMode;
    public int reserved;
    public boolean fullFlag;
    public int ping = -1;
    public String role = "";

    public Room(String id, String title, String host, String mode, String language, String address, int size, int capacity) {
        this(id, title, host, mode, language, address, size, capacity, "", false, false, Collections.emptyList());
    }

    public Room(String id, String title, String host, String mode, String language, String address, int size, int capacity, String version, boolean modded, boolean locked, List<String[]> mods) {
        this(id, title, host, mode, language, address, size, capacity, version, modded, locked, mods, "", "");
    }

    public Room(String id, String title, String host, String mode, String language, String address, int size, int capacity, String version, boolean modded, boolean locked, List<String[]> mods, String modpack, String loader) {
        this.modpack = modpack == null ? "" : modpack;
        this.loader = loader == null ? "" : loader;
        this.version = version;
        this.modded = modded;
        this.locked = locked;
        this.mods = mods;
        this.id = id;
        this.title = title;
        this.host = host;
        this.mode = mode;
        this.language = language;
        this.address = address;
        this.size = size;
        this.capacity = capacity;
    }

    public boolean full() {
        return this.fullFlag || this.capacity > 0 && this.size + this.reserved >= this.capacity;
    }

    public boolean risky() {
        return this.unknownMods > 0 && !this.packVerified;
    }

    public boolean manageable() {
        return "owner".equals(this.role) || "mod".equals(this.role);
    }

    public boolean anyClientVersion() {
        return "millida".equals(this.source) && !this.modded;
    }

    public boolean otherVersion(String gameVersion) {
        return !this.anyClientVersion() && !this.version.isEmpty() && gameVersion != null && !this.version.equals(gameVersion);
    }
}

