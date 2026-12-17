/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.account;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.account.AccountEntry;
import net.millida.core.account.AccountKind;
import net.millida.core.account.AccountSource;

public final class CurrentAccountSource
implements AccountSource {
    private final String nick;
    private final AccountKind kind;

    public CurrentAccountSource(String nick, AccountKind kind) {
        this.nick = nick;
        this.kind = kind;
    }

    @Override
    public List<AccountEntry> list() {
        ArrayList<AccountEntry> out = new ArrayList<AccountEntry>();
        out.add(new AccountEntry("current", this.nick, this.kind, true));
        return out;
    }

    @Override
    public boolean managed() {
        return false;
    }

    @Override
    public AccountSource.Result switchTo(String id) {
        return AccountSource.Result.fail("account.err.no_launcher");
    }

    @Override
    public AccountSource.Result add() {
        return AccountSource.Result.fail("account.err.no_launcher");
    }

    @Override
    public AccountSource.Result remove(String id) {
        return AccountSource.Result.fail("account.err.no_launcher");
    }
}

