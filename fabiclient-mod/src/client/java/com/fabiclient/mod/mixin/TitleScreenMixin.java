package com.fabiclient.mod.mixin;

import com.fabiclient.mod.ui.fabi.FabiScreens;
import com.fabiclient.mod.ui.fabi.title.TitleMenu;
import com.fabiclient.mod.ui.fabi.title.TitleScreenTheme;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Integración de la pantalla principal de FabiClient: oculta el texto de versión de
 * Minecraft/Fabric y el aviso de copyright inferior de Mojang, sustituyéndolos por
 * la línea centrada de FabiClient en {@link TitleMenu}.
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
            if (child instanceof AbstractWidget widget && fabiclient$isCopyrightWidget(widget)) {
                widget.visible = false;
                widget.active = false;
            }
        }
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void fabiclient$beforeVanilla(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!FabiScreens.title()) {
            return;
        }
        TitleMenu.beforeVanilla();
        TitleScreen self = (TitleScreen) (Object) this;
        List<Renderable> renderables = ((ScreenAccessMixin) (Object) this).fabiclient$renderables();
        for (var child : self.children()) {
            if (child instanceof AbstractWidget widget && fabiclient$isCopyrightWidget(widget)) {
                widget.visible = false;
                widget.active = false;
                renderables.remove(widget);
            }
        }
    }

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)V"
        ),
        require = 0
    )
    private void fabiclient$hideVanillaVersionText(GuiGraphics graphics, Font font, String text, int x, int y, int color) {
        if (FabiScreens.title() && fabiclient$isBottomVanillaText(text, y)) {
            return;
        }
        graphics.drawString(font, text, x, y, color);
    }

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V"
        ),
        require = 0
    )
    private void fabiclient$hideVanillaVersionTextShadow(GuiGraphics graphics, Font font, String text, int x, int y, int color, boolean dropShadow) {
        if (FabiScreens.title() && fabiclient$isBottomVanillaText(text, y)) {
            return;
        }
        graphics.drawString(font, text, x, y, color, dropShadow);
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
                return null;
            }
        });
    }

    @Unique
    private boolean fabiclient$isBottomVanillaText(String text, int y) {
        TitleScreen self = (TitleScreen) (Object) this;
        if (y >= self.height - 16) {
            return true;
        }
        if (text == null) {
            return false;
        }
        String lower = text.toLowerCase(Locale.ROOT);
        return lower.startsWith("minecraft ") || lower.contains("copyright mojang") || lower.contains("distribu");
    }

    @Unique
    private static boolean fabiclient$isCopyrightWidget(AbstractWidget widget) {
        String key = fabiclient$keyOf(widget.getMessage());
        if ("title.credits".equals(key)) {
            return true;
        }
        String text = widget.getMessage() != null ? widget.getMessage().getString() : "";
        String lower = text.toLowerCase(Locale.ROOT);
        return lower.contains("copyright") || lower.contains("mojang") || lower.contains("distribu");
    }

    @Unique
    private static String fabiclient$keyOf(net.minecraft.network.chat.Component text) {
        return text != null && text.getContents() instanceof TranslatableContents t ? t.getKey() : null;
    }
}
