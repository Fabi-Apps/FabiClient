/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10055
 *  net.minecraft.class_1297
 *  net.minecraft.class_310
 *  net.minecraft.class_572
 *  net.minecraft.class_591
 *  net.minecraft.class_630
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import net.millida.core.cosmetics.ArmorHiding;
import net.millida.core.cosmetics.CosmeticCover;
import net.millida.core.skin.ArmWidth;
import net.millida.core.skin.SkinPart;
import net.millida.mod.Millida;
import net.millida.mod.emote.Emotes;
import net.millida.mod.hud.HudSkinLayers;
import net.minecraft.class_10055;
import net.minecraft.class_1297;
import net.minecraft.class_310;
import net.minecraft.class_572;
import net.minecraft.class_591;
import net.minecraft.class_630;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Mixin(value={class_591.class})
public abstract class PlayerModelMixin {
    @Unique
    private Set<SkinPart> millida$hiddenParts = Collections.emptySet();

    @Inject(method={"method_62110(Lnet/minecraft/class_10055;)V"}, at={@At(value="TAIL")})
    private void millida$applyEmote(class_10055 state, CallbackInfo info) {
        UUID id = PlayerModelMixin.playerId(state);
        if (id == null) {
            ArmorHiding.clear();
            return;
        }
        class_572 model = (class_572)(Object)this;
        PlayerModelMixin.millida$rememberHiddenArmor(id);
        this.millida$hideCoveredParts(id, state);
        PlayerModelMixin.millida$hideRegularCape(id, state);
        HudSkinLayers.hide((class_591)(Object)this, state, this.millida$hiddenParts);
        Emotes.controller().movementDetected(id, state.field_53451);
        Emotes.apply(id, "head", model.field_3398);
        Emotes.apply(id, "body", model.field_3391);
        Emotes.apply(id, "right_arm", model.field_3401);
        Emotes.apply(id, "left_arm", model.field_27433);
        Emotes.apply(id, "right_leg", model.field_3392);
        Emotes.apply(id, "left_leg", model.field_3397);
    }

    @Unique
    private static void millida$hideRegularCape(UUID id, class_10055 state) {
        if (Millida.started() && Millida.core().hidesRegularCape(id)) {
            state.field_53532 = false;
        }
    }

    @Unique
    private void millida$hideCoveredParts(UUID id, class_10055 state) {
        Set<SkinPart> want = Millida.started() ? Millida.core().skinCoverage().covered(id, ArmWidth.slim(Millida.core().skins(), id)) : Collections.emptySet();
        for (SkinPart part : this.millida$hiddenParts) {
            if (want.contains((Object)part)) continue;
            this.millida$partOf((SkinPart)part).field_3665 = this.millida$wanted(part, state);
        }
        for (SkinPart part : want) {
            this.millida$partOf((SkinPart)part).field_3665 = false;
        }
        this.millida$hiddenParts = want;
    }

    @Unique
    private boolean millida$wanted(SkinPart part, class_10055 state) {
        switch (part) {
            case HAT: {
                return state.field_53543;
            }
            case JACKET: {
                return state.field_53544;
            }
            case RIGHT_SLEEVE: {
                return state.field_53531;
            }
            case LEFT_SLEEVE: {
                return state.field_53530;
            }
            case RIGHT_PANTS: {
                return state.field_53546;
            }
            case LEFT_PANTS: {
                return state.field_53545;
            }
        }
        return true;
    }

    @Unique
    private class_630 millida$partOf(SkinPart part) {
        class_591 model = (class_591)(Object)this;
        switch (part) {
            case HEAD: {
                return model.field_3398;
            }
            case HAT: {
                return model.field_3394;
            }
            case BODY: {
                return model.field_3391;
            }
            case JACKET: {
                return model.field_3483;
            }
            case RIGHT_ARM: {
                return model.field_3401;
            }
            case RIGHT_SLEEVE: {
                return model.field_3486;
            }
            case LEFT_ARM: {
                return model.field_27433;
            }
            case LEFT_SLEEVE: {
                return model.field_3484;
            }
            case RIGHT_LEG: {
                return model.field_3392;
            }
            case RIGHT_PANTS: {
                return model.field_3479;
            }
            case LEFT_LEG: {
                return model.field_3397;
            }
        }
        return model.field_3482;
    }

    private static UUID playerId(class_10055 state) {
        class_310 client = class_310.method_1551();
        if (client.field_1687 == null) {
            return Millida.started() ? Millida.wardrobe().owner() : null;
        }
        class_1297 entity = client.field_1687.method_8469(state.field_53528);
        return entity == null ? null : entity.method_5667();
    }

    private static void millida$rememberHiddenArmor(UUID id) {
        if (!Millida.started()) {
            ArmorHiding.clear();
            return;
        }
        ArmorHiding.begin(id, CosmeticCover.hiddenArmor(Millida.core().catalog(), Millida.core().cosmetics().peek(id)));
    }
}

