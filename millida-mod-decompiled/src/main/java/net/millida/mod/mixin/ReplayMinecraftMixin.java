/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_437
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.core.rewind.ClipRecorder;
import net.millida.core.rewind.sound.Voice;
import net.millida.mod.rewind.GameVideoAccess;
import net.millida.mod.rewind.SoundTap;
import net.millida.mod.rewind.replay.ReplayRecorder;
import net.millida.mod.rewind.replay.ReplaySession;
import net.millida.mod.speed.Occlusion;
import net.millida.mod.ui.PauseRecPanel;
import net.millida.mod.ui.ReplayScreen;
import net.minecraft.class_310;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Mixin(value={class_310.class})
abstract class ReplayMinecraftMixin {
    ReplayMinecraftMixin() {
    }

    @Inject(method={"<init>"}, at={@At(value="TAIL")})
    private void millida$replays(CallbackInfo info) {
        ReplayRecorder.install();
        ReplaySession.install();
        PauseRecPanel.install();
        GameVideoAccess.install();
    }

    @Inject(method={"method_1574"}, at={@At(value="TAIL")})
    private void millida$recordTick(CallbackInfo info) {
        ReplayRecorder.INSTANCE.tick();
        SoundTap.install();
        SoundTap.tick();
        GameVideoAccess.offer();
        Voice.get().tick(((class_310)(Object)this).field_1687 != null && (ClipRecorder.get().enabled() || ClipRecorder.get().fullRecording()));
    }

    @Inject(method={"method_1523"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_11980;method_74449()V")})
    private void millida$replayFrame(boolean renderLevel, CallbackInfo info) {
        Occlusion.frame();
        ReplaySession.frame();
    }

    @ModifyArg(method={"method_1523"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_9779$class_9781;method_60640(JZ)I"), index=0)
    private long millida$filmClock(long millis) {
        return ReplaySession.clock(millis);
    }

    @Inject(method={"method_1508"}, at={@At(value="HEAD")})
    private void millida$replayKeys(CallbackInfo info) {
        if (ReplaySession.current() != null) {
            ReplaySession.swallowGameKeys();
        }
    }

    @Inject(method={"method_20539"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$replayMenu(boolean pauseOnly, CallbackInfo info) {
        class_310 self = (class_310)(Object)this;
        ReplaySession session = ReplaySession.current();
        if (session != null && self.field_1755 == null) {
            if (!session.exporting()) {
                self.method_1507((class_437)new ReplayScreen());
            }
            info.cancel();
        }
    }

    @Inject(method={"method_1536"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$replayClick(CallbackInfoReturnable<Boolean> info) {
        if (ReplaySession.current() != null) {
            ReplaySession.attack();
            info.setReturnValue((Boolean)((Object)false));
        }
    }

    @Inject(method={"method_1583"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$replayUse(CallbackInfo info) {
        if (ReplaySession.current() != null) {
            info.cancel();
        }
    }
}

