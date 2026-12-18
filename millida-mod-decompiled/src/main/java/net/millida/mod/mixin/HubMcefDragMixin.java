/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.cef.browser.CefBrowser
 *  org.cef.callback.CefDragData
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.hub.McefDrags;
import org.cef.browser.CefBrowser;
import org.cef.callback.CefDragData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets={"org/cef/browser/CustomCefBrowserOsr"}, remap=false)
public abstract class HubMcefDragMixin {
    @Inject(method={"startDragging"}, at={@At(value="HEAD")}, cancellable=true, require=0, remap=false)
    private void millida$startDragging(CefBrowser browser, CefDragData data, int mask, int x, int y, CallbackInfoReturnable<Boolean> result) {
        result.setReturnValue((Boolean)((Object)McefDrags.started(browser, data, mask)));
    }

    @Inject(method={"updateDragCursor"}, at={@At(value="HEAD")}, require=0, remap=false)
    private void millida$updateDragCursor(CefBrowser browser, int operation, CallbackInfo info) {
        McefDrags.operation(browser, operation);
    }
}

