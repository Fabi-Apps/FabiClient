/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import net.millida.core.hud.gfx.Brand;

public final class LogoTier {
    public static final int WORD = -1;

    private LogoTier() {
    }

    public static Brand.Mark mark(String plan, Brand.Mark status) {
        if (status != null && status != Brand.Mark.MILLIDA) {
            return status;
        }
        if ("diamond".equals(plan)) {
            return Brand.Mark.DIAMOND;
        }
        return "plus".equals(plan) ? Brand.Mark.PLUS : Brand.Mark.MILLIDA;
    }
}

