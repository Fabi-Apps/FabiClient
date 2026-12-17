/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_3264
 *  net.minecraft.class_3300
 *  net.minecraft.class_3302$class_11558
 *  net.minecraft.class_378
 *  net.minecraft.class_6861
 */
package net.millida.mod.hud;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.millida.mod.mixin.HudFontManagerAccessor;
import net.minecraft.class_310;
import net.minecraft.class_3264;
import net.minecraft.class_3300;
import net.minecraft.class_3302;
import net.minecraft.class_378;
import net.minecraft.class_6861;

final class HudFontReload {
    private HudFontReload() {
    }

    static CompletableFuture<Void> start(class_310 client, Executor background) {
        class_6861 resources = new class_6861(class_3264.field_14188, client.method_1520().method_29211());
        try {
            class_378 fonts = ((HudFontManagerAccessor)client).millida$fontManager();
            class_3302.class_11558 state = new class_3302.class_11558((class_3300)resources);
            fonts.prepareSharedState(state);
            return fonts.method_25931(state, background, CompletableFuture::completedFuture, (Executor)client).whenComplete((done, failed) -> resources.close());
        }
        catch (LinkageError | RuntimeException failed2) {
            resources.close();
            throw failed2;
        }
    }
}

