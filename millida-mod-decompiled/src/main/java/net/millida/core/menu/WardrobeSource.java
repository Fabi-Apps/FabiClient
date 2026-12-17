/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.List;
import net.millida.core.MillidaCore;
import net.millida.core.cosmetics.Wardrobe;

public interface WardrobeSource {
    public Wardrobe wardrobe();

    public MillidaCore core();

    public void bind();

    public Object picture(String var1);

    public void preload(List<String> var1);

    public Object head();

    public void skinChanged();

    public void openClassic();
}

