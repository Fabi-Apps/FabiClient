package com.fabiclient.mod.mixin;

import com.fabiclient.mod.ui.fabi.title.FabiMenuStyleDraw;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldSelectionList.WorldListEntry.class)
public abstract class FabiMenuWorldRowMixin {

    @Shadow
    @Final
    private StringWidget worldNameText;

    @Inject(method = "renderContent", at = @At("HEAD"), require = 0)
    private void fabiclient$rowHead(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float delta, CallbackInfo info) {
        FabiMenuStyleDraw.worldRow(this.worldNameText);
    }

    @Inject(method = "renderContent", at = @At("TAIL"), require = 0)
    private void fabiclient$rowTail(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float delta, CallbackInfo info) {
        FabiMenuStyleDraw.worldRow(null);
    }
}
