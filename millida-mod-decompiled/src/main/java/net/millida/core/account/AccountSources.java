/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.account;

import net.millida.core.account.AccountKind;
import net.millida.core.account.AccountSource;
import net.millida.core.account.CurrentAccountSource;
import net.millida.core.account.LauncherAccountSource;

public final class AccountSources {
    private AccountSources() {
    }

    public static AccountSource detect(String nick, boolean millidaSignedIn) {
        String api = AccountSources.setting("MILLIDA_LAUNCHER_API", "millida.launcher.api");
        String key = AccountSources.setting("MILLIDA_LAUNCHER_KEY", "millida.launcher.key");
        if (api != null && key != null && LauncherAccountSource.loopback(api)) {
            return new LauncherAccountSource(api, key);
        }
        String kind = AccountSources.setting("MILLIDA_ACCOUNT_KIND", "millida.account.kind");
        AccountKind k = kind != null ? AccountKind.fromWire(kind) : AccountKind.OFFLINE;
        return new CurrentAccountSource(nick, k);
    }

    private static String setting(String env, String prop) {
        String v = System.getenv(env);
        if (v == null || v.trim().isEmpty()) {
            v = System.getProperty(prop);
        }
        return v == null || v.trim().isEmpty() ? null : v.trim();
    }
}

