/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_342
 *  net.minecraft.class_408
 *  net.minecraft.class_437
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudChatInput;
import net.millida.mod.hud.HudChatTabs;
import net.millida.mod.ui.HudChatEdit;
import net.millida.mod.ui.HudChatTyping;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_408;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_408.class})
public abstract class HudChatScreenMixin
extends class_437 {
    @Shadow
    protected class_342 field_2382;

    protected HudChatScreenMixin(class_2561 title) {
        super(title);
    }

    @Inject(method={"method_25394"}, at={@At(value="HEAD")})
    private void millida$hud(class_332 graphics, int mouseX, int mouseY, float partialTick, CallbackInfo info) {
        HudChatTabs.frame(class_310.method_1551(), this.field_2382);
        HudChatEdit.render(graphics, mouseX, mouseY);
    }

    @Inject(method={"method_25394"}, at={@At(value="RETURN")}, require=0)
    private void millida$typing(class_332 graphics, int mouseX, int mouseY, float partialTick, CallbackInfo info) {
        HudChatTyping.render(graphics, this.field_2382);
    }

    @Inject(method={"method_25404"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$tabsKey(class_11908 event, CallbackInfoReturnable<Boolean> info) {
        if (HudChatTabs.key(class_310.method_1551(), this.field_2382, HudChatScreenMixin.millida$tabsAction(event.comp_4795()))) {
            info.setReturnValue((Boolean)((Object)true));
        }
    }

    private static int millida$tabsAction(int key) {
        if (key == 257 || key == 335) {
            return 1;
        }
        if (key == 256) {
            return 2;
        }
        if (key == 265) {
            return 3;
        }
        return key == 264 ? 4 : 0;
    }

    @Inject(method={"method_25402"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$press(class_11909 event, boolean doubleClick, CallbackInfoReturnable<Boolean> info) {
        if (HudChatInput.press(event.comp_4798(), event.comp_4799(), event.method_74245())) {
            info.setReturnValue((Boolean)((Object)true));
        }
    }

    @Inject(method={"method_25401"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$scroll(double x, double y, double horizontal, double vertical, CallbackInfoReturnable<Boolean> info) {
        if (HudChatInput.scroll(x, y, vertical)) {
            info.setReturnValue((Boolean)((Object)true));
        }
    }

    @Inject(method={"method_25432"}, at={@At(value="HEAD")})
    private void millida$closed(CallbackInfo info) {
        HudChatInput.closed();
    }

    public boolean method_25406(class_11909 event) {
        HudChatInput.released(event.method_74245());
        return super.method_25406(event);
    }
}

