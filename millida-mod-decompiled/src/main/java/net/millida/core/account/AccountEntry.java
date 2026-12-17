/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.account;

import net.millida.core.account.AccountKind;

public final class AccountEntry {
    public final String id;
    public final String nick;
    public final AccountKind kind;
    public final boolean current;

    public AccountEntry(String id, String nick, AccountKind kind, boolean current) {
        this.id = id == null ? "" : id;
        this.nick = nick == null ? "" : nick;
        this.kind = kind == null ? AccountKind.OFFLINE : kind;
        this.current = current;
    }
}

