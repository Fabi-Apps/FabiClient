/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.milli;

import java.util.Map;
import net.millida.core.hud.HudOption;

public interface MilliBook {
    public boolean module(String var1);

    public HudOption option(String var1, String var2);

    public boolean locked(String var1, HudOption var2, Object var3);

    public boolean bindable(String var1);

    public Map<String, String> binds();

    public String reserved(String var1);

    public boolean glfw();

    public boolean inWorld();

    public boolean canClip();

    public boolean inParty();

    public String friend(String var1);
}

