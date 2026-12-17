/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

import net.millida.mod.fg.Pipeline;
import net.millida.mod.fg.Sampler;
import net.millida.mod.fg.TexView;
import net.millida.mod.fg.Ubo;

public interface Pass
extends AutoCloseable {
    public void setPipeline(Pipeline var1);

    public void bindTexture(String var1, TexView var2, Sampler var3);

    public void setUniform(String var1, Ubo var2);

    @Override
    public void close();
}

