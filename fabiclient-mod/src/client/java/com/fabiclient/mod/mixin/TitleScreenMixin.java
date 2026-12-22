package com.fabiclient.mod.mixin;

import com.fabiclient.mod.ui.fabi.FabiScreens;
import com.fabiclient.mod.ui.fabi.title.TitleMenu;
import com.fabiclient.mod.ui.fabi.title.TitleScreenTheme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/**
 * The Velo title screen glue - drawn by {@link TitleMenu}: adds FabiClient's own clickable entries,
 * tells the menu which buttons are vanilla's (by real translation key) and lets it stop vanilla from
 * painting what the menu paints. Ported from Velo Client (MIT) - see THIRD_PARTY_NOTICES.md.
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {

    @Shadow
    private com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen realmsNotificationsScreen;

    @Inject(method = "realmsNotificationsEnabled", at = @At("HEAD"), cancellable = true, require = 0)
    private void fabiclient$noRealmsIcons(CallbackInfoReturnable<Boolean> cir) {
        if (FabiScreens.title()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void fabiclient$dropUninitRealms(CallbackInfo ci) {
        if (realmsNotificationsScreen != null && FabiScreens.title()) {
            realmsNotificationsScreen = null;
        }
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void fabiclient$restyle(CallbackInfo ci) {
        if (!FabiScreens.title()) {
            return;
        }
        TitleScreen self = (TitleScreen) (Object) this;
        @SuppressWarnings("unchecked")
        List<GuiEventListener> children = (List<GuiEventListener>) self.children();
        children.addAll(TitleMenu.createHotspots(self));
        for (var child : self.children()) {
            if (child instanceof Button widget && TitleScreenTheme.TITLE_KEY_ORDER.contains(String.valueOf(fabiclient$keyOf(widget.getMessage())))) {
                TitleMenu.adopt(widget);
            }
        }
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void fabiclient$beforeVanilla(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!FabiScreens.title()) {
            return;
        }
        TitleMenu.beforeVanilla();
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void fabiclient$overlay(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!FabiScreens.title()) {
            return;
        }
        TitleScreen self = (TitleScreen) (Object) this;
        List<Renderable> renderables = ((ScreenAccessMixin) (Object) this).fabiclient$renderables();
        TitleMenu.render(context, self.width, self.height, mouseX, mouseY, new TitleMenu.Env() {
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
                return fabiclient$keyOf(widget.getMessage());
            }

            @Override
            public void undraw(AbstractWidget widget) {
                renderables.remove(widget);
            }

            @Override
            public AbstractWidget ukulib() {
                return null; // ukulib is a Velo-specific third party button - not present in FabiClient
            }
        });
    }

    @Unique
    private static String fabiclient$keyOf(net.minecraft.network.chat.Component text) {
        return text != null && text.getContents() instanceof TranslatableContents t ? t.getKey() : null;
    }
}
