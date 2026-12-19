package net.millida.mod.mixin;

import net.millida.mod.FabiClientWindowIcon;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_310.class})
public abstract class WindowTitleMixin {
    @Inject(method={"method_24288"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$windowTitle(CallbackInfoReturnable<String> info) {
        String title = FabiClientWindowIcon.title();
        if (title != null && !title.isEmpty()) {
            info.setReturnValue(title);
        }
    }
}
