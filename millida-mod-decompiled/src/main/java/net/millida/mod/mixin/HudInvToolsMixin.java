/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_1735
 *  net.minecraft.class_465
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Coerce
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.core.hud.inventory.ClickQueue;
import net.millida.core.hud.inventory.InventoryTools;
import net.millida.mod.hud.HudSlotView;
import net.millida.mod.ui.HudSlotLook;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_1735;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Mixin(value={class_465.class})
public abstract class HudInvToolsMixin {
    private static final int SHIFT = 1;
    @Shadow
    protected int field_2776;
    @Shadow
    protected int field_2800;
    @Shadow
    protected class_1735 field_2787;

    private HudSlotView millida$view() {
        return InventoryTools.wanted() ? HudSlotView.of((class_465)(Object)this, this.field_2776, this.field_2800) : null;
    }

    @Inject(method={"method_25402"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$press(class_11909 event, boolean doubleClick, CallbackInfoReturnable<Boolean> info) {
        HudSlotView view = this.millida$view();
        if (view == null) {
            return;
        }
        if (InventoryTools.clickButton(view, this.field_2776, this.field_2800, event.comp_4798(), event.comp_4799(), event.method_74245()) || InventoryTools.press(view, view.slotAt(event.comp_4798(), event.comp_4799()), event.method_74245(), (event.comp_4797() & 1) != 0)) {
            info.setReturnValue((Boolean)((Object)true));
        }
    }

    @Inject(method={"method_25403"}, at={@At(value="HEAD")}, require=0)
    private void millida$drag(class_11909 event, double dx, double dy, CallbackInfoReturnable<Boolean> info) {
        HudSlotView view = this.millida$view();
        if (view != null) {
            InventoryTools.drag(view, view.slotAt(event.comp_4798(), event.comp_4799()));
        }
    }

    @Inject(method={"method_25406"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$release(class_11909 event, CallbackInfoReturnable<Boolean> info) {
        if (InventoryTools.release()) {
            info.setReturnValue((Boolean)((Object)true));
        }
    }

    @Inject(method={"method_25401"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$wheel(double x, double y, double scrollX, double scrollY, CallbackInfoReturnable<Boolean> info) {
        HudSlotView view = this.millida$view();
        if (view != null && InventoryTools.scroll(view, view.slotAt(x, y), scrollY)) {
            info.setReturnValue((Boolean)((Object)true));
        }
    }

    @Inject(method={"method_25404"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$key(class_11908 event, CallbackInfoReturnable<Boolean> info) {
        HudSlotView view = this.millida$view();
        if (view != null && InventoryTools.key(view, this.field_2787 == null ? -1 : this.field_2787.field_7874, event.comp_4795(), event.comp_4797())) {
            info.setReturnValue((Boolean)((Object)true));
        }
    }

    @Inject(method={"method_25394", "extractRenderState"}, at={@At(value="RETURN")}, require=0)
    private void millida$frame(@Coerce Object graphics, int mouseX, int mouseY, float partial, CallbackInfo info) {
        HudSlotView view = this.millida$view();
        if (view == null) {
            InventoryTools.reset();
            return;
        }
        InventoryTools.frame(System.identityHashCode(this));
        ClickQueue.Click click = InventoryTools.next(System.currentTimeMillis());
        if (click != null) {
            if (click.slot >= 0 && click.slot < view.size() && click.fits(view.holding())) {
                HudSlotLook.sendClick(view.containerId(), click.slot, click.button, click.type);
            } else {
                InventoryTools.skipped(click);
            }
        }
        HudSlotLook.tools(graphics, view, this.field_2776, this.field_2800, mouseX, mouseY);
    }
}

