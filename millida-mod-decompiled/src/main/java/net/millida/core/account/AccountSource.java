/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.account;

import java.util.List;
import net.millida.core.account.AccountEntry;

public interface AccountSource {
    public List<AccountEntry> list();

    public boolean managed();

    public Result switchTo(String var1);

    public Result add();

    public Result remove(String var1);

    public static final class Result {
        public static final Result OK = new Result(true, null);
        public final boolean ok;
        public final String errorKey;

        public Result(boolean ok, String errorKey) {
            this.ok = ok;
            this.errorKey = errorKey;
        }

        public static Result fail(String errorKey) {
            return new Result(false, errorKey);
        }
    }
}

