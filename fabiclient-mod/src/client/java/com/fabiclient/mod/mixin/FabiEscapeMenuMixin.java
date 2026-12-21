package com.fabiclient.mod.mixin;

import com.fabiclient.mod.ui.velo.FabiScreens;
import com.fabiclient.mod.ui.velo.title.PauseMenu;
import com.fabiclient.mod.ui.velo.title.TitleScreenTheme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * The Velo pause menu glue - drawn by {@link PauseMenu}. Vanilla's "Game Menu" heading (a
 * StringWidget child) is removed; vanilla's buttons stay in the screen, only moved and painted over.
 * Ported from Velo Client (MIT) - see THIRD_PARTY_NOTICES.md.
 */
@Mixin(PauseScreen.class)
public abstract class FabiEscapeMenuMixin {

    @Inject(method = "init", at = @At("RETURN"))
    private void fabiclient$restyle(CallbackInfo ci) {
        if (!FabiScreens.pause()) {
            return;
        }
        PauseScreen self = (PauseScreen) (Object) this;
        List<Renderable> renderables = ((ScreenAccessMixin) (Object) this).fabiclient$renderables();
        @SuppressWarnings("unchecked")
        List<GuiEventListener> children = (List<GuiEventListener>) self.children();
        StringWidget vanillaTitle = null;
        for (var child : self.children()) {
            if (child instanceof Button widget && fabiclient$canonicalKey(widget) != null) {
                PauseMenu.adopt(widget);
            } else if (child instanceof StringWidget widget) {
                vanillaTitle = widget;
            }
        }
        if (vanillaTitle != null) {
            children.remove(vanillaTitle);
            renderables.remove(vanillaTitle);
        }
        children.addAll(PauseMenu.createHotspots(self));
    }

    @Unique
    private static String fabiclient$keyOf(net.minecraft.network.chat.Component text) {
        return text != null && text.getContents() instanceof TranslatableContents t ? t.getKey() : null;
    }

    @Unique
    private static String fabiclient$canonicalKey(Button widget) {
        String key = fabiclient$keyOf(widget.getMessage());
        if (key != null && TitleScreenTheme.ESCAPE_KEY_ORDER.contains(key)) {
            return key;
        }
        if ("Open to LAN".equalsIgnoreCase(widget.getMessage().getString())) {
            return "menu.shareToLan";
        }
        return null;
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void fabiclient$beforeVanilla(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!FabiScreens.pause()) {
            return;
        }
        PauseScreen self = (PauseScreen) (Object) this;
        PauseMenu.beforeVanilla(context, self.width, self.height);
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void fabiclient$overlay(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!FabiScreens.pause()) {
            return;
        }
        PauseScreen self = (PauseScreen) (Object) this;
        List<Renderable> renderables = ((ScreenAccessMixin) (Object) this).fabiclient$renderables();
        PauseMenu.render(context, self.width, self.height, mouseX, mouseY, new PauseMenu.Env() {
            @Override
            public List<AbstractWidget> buttons() {
                List<AbstractWidget> out = new ArrayList<>();
                for (var child : self.children()) {
                    if (child instanceof Button widget) {
                        out.add(widget);
                    }
                }
                return out;
            }

            @Override
            public String keyOf(AbstractWidget widget) {
                return widget instanceof Button button ? fabiclient$canonicalKey(button) : null;
            }

            @Override
            public void undraw(AbstractWidget widget) {
                renderables.remove(widget);
            }

            @Override
            public AbstractWidget ukulib() {
                return null;
            }
        });
    }
}
