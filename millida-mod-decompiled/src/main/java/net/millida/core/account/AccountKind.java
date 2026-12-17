/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.account;

import java.util.Locale;

public enum AccountKind {
    LICENSE("microsoft", "account.kind.license", "shield"),
    OFFLINE("offline", "account.kind.offline", "user");

    private final String wire;
    private final String langKey;
    private final String icon;

    private AccountKind(String wire, String langKey, String icon) {
        this.wire = wire;
        this.langKey = langKey;
        this.icon = icon;
    }

    public String wire() {
        return this.wire;
    }

    public String langKey() {
        return this.langKey;
    }

    public String icon() {
        return this.icon;
    }

    public static AccountKind fromWire(String raw) {
        if (raw == null) {
            return OFFLINE;
        }
        String s = raw.trim().toLowerCase(Locale.ROOT);
        if ("microsoft".equals(s) || "license".equals(s)) {
            return LICENSE;
        }
        return OFFLINE;
    }
}

