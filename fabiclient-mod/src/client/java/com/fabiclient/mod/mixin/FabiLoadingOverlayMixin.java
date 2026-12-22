package com.fabiclient.mod.mixin;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.ui.fabi.loading.FabiLoadingScreen;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Reemplaza el overlay de carga de Mojang por la pantalla personalizada de FabiClient,
 * conservando intacto el ciclo de vida real de recarga, fade-in y fade-out de Minecraft.
 */
@Mixin(LoadingOverlay.class)
public abstract class FabiLoadingOverlayMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    @Final
    private ReloadInstance reload;

    @Shadow
    @Final
    private Consumer<Optional<Throwable>> onFinish;

    @Shadow
    @Final
    private boolean fadeIn;

    @Shadow
    private float currentProgress;

    @Shadow
    private long fadeOutStart;

    @Shadow
    private long fadeInStart;

    @Unique
    private boolean fabiclient$failed;

    @Unique
    private boolean fabiclient$warned;

    @Unique
    private long fabiclient$firstSeenMs = -1L;

    @Inject(
        method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void fabiclient$renderCustomLoading(
        GuiGraphics graphics,
        int mouseX,
        int mouseY,
        float partialTick,
        CallbackInfo ci
    ) {
        if (this.fabiclient$failed || !FabiLoadingScreen.isEnabled()) {
            return;
        }

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        long now = Util.getMillis();

        if (this.fabiclient$firstSeenMs < 0L) {
            this.fabiclient$firstSeenMs = now;
            FabiLoadingScreen.resetCycle(now);
        }
        if (this.fadeIn && this.fadeInStart == -1L) {
            this.fadeInStart = now;
        }

        float fadeOut = this.fadeOutStart > -1L ? (float) (now - this.fadeOutStart) / 1000.0F : -1.0F;
        float fadeInP = this.fadeInStart > -1L ? (float) (now - this.fadeInStart) / 500.0F : -1.0F;
        float bgAlpha;

        if (fadeOut >= 1.0F) {
            if (this.minecraft.screen != null) {
                this.minecraft.screen.renderWithTooltipAndSubtitles(graphics, mouseX, mouseY, partialTick);
            }
            bgAlpha = 1.0F - fabiclient$clamp01(fadeOut - 1.0F);
        } else if (this.fadeIn) {
            if (this.minecraft.screen != null && fadeInP < 1.0F) {
                this.minecraft.screen.renderWithTooltipAndSubtitles(graphics, mouseX, mouseY, partialTick);
            }
            bgAlpha = fabiclient$clamp01(fadeInP);
        } else {
            bgAlpha = 1.0F;
        }

        float actual = this.reload.getActualProgress();
        this.currentProgress = fabiclient$clamp01(this.currentProgress * 0.95F + actual * 0.050000012F);

        try {
            FabiLoadingScreen.render(
                graphics,
                width,
                height,
                bgAlpha,
                this.currentProgress,
                fadeOut,
                now,
                this.fadeIn
            );
        } catch (LinkageError | RuntimeException err) {
            this.fabiclient$failed = true;
            if (!this.fabiclient$warned) {
                this.fabiclient$warned = true;
                FabiClientMod.LOGGER.warn("La pantalla de carga FabiClient cedió el paso a la original.", err);
            }
            return;
        }

        if (fadeOut >= 2.0F) {
            this.minecraft.setOverlay(null);
        }

        long elapsed = now - this.fabiclient$firstSeenMs;
        boolean introSettled = this.fadeIn || elapsed >= 380L;
        if (this.fadeOutStart == -1L
            && this.reload.isDone()
            && (!this.fadeIn || fadeInP >= 2.0F)
            && introSettled) {
            try {
                this.reload.checkExceptions();
                this.onFinish.accept(Optional.empty());
            } catch (Throwable throwable) {
                this.onFinish.accept(Optional.of(throwable));
            }
            this.fadeOutStart = Util.getMillis();
            if (this.minecraft.screen != null) {
                this.minecraft.screen.init(width, height);
            }
        }

        ci.cancel();
    }

    @Inject(method = "isReadyToFadeOut()Z", at = @At("RETURN"), cancellable = true)
    private void fabiclient$holdBriefIntro(CallbackInfoReturnable<Boolean> cir) {
        if (this.fabiclient$failed || !FabiLoadingScreen.isEnabled() || !cir.getReturnValueZ()) {
            return;
        }
        if (this.fabiclient$firstSeenMs >= 0L && Util.getMillis() - this.fabiclient$firstSeenMs < 380L) {
            cir.setReturnValue(false);
        }
    }

    @Unique
    private static float fabiclient$clamp01(float value) {
        return value <= 0.0F ? 0.0F : (value >= 1.0F ? 1.0F : value);
    }
}
