/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.cef.browser.CefBrowser
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package net.millida.mod.mixin;

import org.cef.browser.CefBrowser;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets={"org/cef/CefClient"}, remap=false)
public abstract class HubMcefFocusMixin {
    @Redirect(method={"onGotFocus"}, require=0, remap=false, at=@At(value="INVOKE", target="Lorg/cef/browser/CefBrowser;setFocus(Z)V", remap=false))
    private void millida$alreadyFocused(CefBrowser browser, boolean focused) {
    }
}

