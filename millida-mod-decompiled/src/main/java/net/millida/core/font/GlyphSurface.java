/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.font;

public interface GlyphSurface {
    public Object createPage(int var1);

    public void upload(Object var1, int var2, int var3, int var4, int var5, int[] var6);

    public void deletePage(Object var1);

    public void begin();

    public void glyph(Object var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11, int var12);

    public void rect(float var1, float var2, float var3, float var4, int var5);

    public void end();

    public int fallbackWidth(char var1);

    public void fallback(String var1, float var2, float var3, int var4, boolean var5);
}

