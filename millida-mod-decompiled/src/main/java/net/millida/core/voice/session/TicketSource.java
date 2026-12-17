/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.session;

import java.util.UUID;
import net.millida.core.voice.session.TicketResult;

public interface TicketSource {
    public String challenge();

    public TicketResult fetch(String var1, UUID var2, String var3, String var4, String var5);

    default public TicketResult fetchParty(String party) {
        return TicketResult.failed(0, null);
    }
}

