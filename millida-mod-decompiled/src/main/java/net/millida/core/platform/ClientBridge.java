/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.platform;

import java.util.UUID;

public interface ClientBridge {
    public void forgetPlayer(UUID var1);

    public void forgetEverything();

    public void frame();
}

