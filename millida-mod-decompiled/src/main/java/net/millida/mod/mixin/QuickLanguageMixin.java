/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_426
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import java.util.concurrent.CompletableFuture;
import net.millida.core.quick.Quick;
import net.millida.mod.quick.QuickControl;
import net.minecraft.class_310;
import net.minecraft.class_426;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_426.class})
abstract class QuickLanguageMixin {
    @Unique
    private String millida$before;

    QuickLanguageMixin() {
    }

    @Inject(method={"method_52184"}, at={@At(value="HEAD")})
    private void millida$remember(CallbackInfo info) {
        this.millida$before = class_310.method_1551().method_1526().method_4669();
    }

    @Redirect(method={"method_52184"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_310;method_1521()Ljava/util/concurrent/CompletableFuture;"))
    private CompletableFuture<Void> millida$languageOnly(class_310 minecraft) {
        QuickControl.reloadLanguage(minecraft);
        minecraft.field_1690.method_1640();
        Quick.switched(this.millida$before);
        Quick.switched(minecraft.method_1526().method_4669());
        return CompletableFuture.completedFuture(null);
    }
}

