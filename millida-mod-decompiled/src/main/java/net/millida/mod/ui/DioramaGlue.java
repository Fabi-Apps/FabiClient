/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.ui;

import net.millida.core.hud.map.diorama.Diorama;
import net.millida.mod.ui.DioramaRender;
import net.millida.mod.ui.DioramaWorld;

public final class DioramaGlue {
    private DioramaGlue() {
    }

    public static void install() {
        Diorama.install(new DioramaWorld(), new DioramaRender());
    }
}

