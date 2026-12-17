/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import java.util.concurrent.Callable;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.actions.ActionsOptions;

@ModuleInfo(id="living_animations", name="\u0416\u0438\u0432\u044b\u0435 \u0430\u043d\u0438\u043c\u0430\u0446\u0438\u0438", description="\u041c\u043e\u0431\u044b, \u0438\u0433\u0440\u043e\u043a \u0438 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u044b \u0434\u0432\u0438\u0433\u0430\u044e\u0442\u0441\u044f \u043f\u043e \u0430\u043d\u0438\u043c\u0430\u0446\u0438\u044f\u043c Actions & Stuff; \u043f\u0440\u0438 \u0432\u043a\u043b\u044e\u0447\u0435\u043d\u0438\u0438 \u0441\u043a\u0430\u0447\u0438\u0432\u0430\u0435\u0442\u0441\u044f \u043f\u0430\u043a \u043e\u043a\u043e\u043b\u043e 45 \u041c\u0411", category=HudCategory.VISUAL, group=HudGroup.VISUALS, premium=true, capability="visual.living_animations")
public final class LivingAnimations
extends HudModule {
    final ChoiceSetting textures = this.choice("textures", "\u0422\u0435\u043a\u0441\u0442\u0443\u0440\u044b", "full", "full", "\u0418\u0437 \u043f\u0430\u043a\u0430", "vanilla", "\u0412\u0430\u043d\u0438\u043b\u044c\u043d\u044b\u0435");
    final ChoiceSetting morph = this.choice("morph", "\u041e\u0431\u043b\u0438\u043a \u0438\u0433\u0440\u043e\u043a\u0430", "default", "default", "\u041e\u0431\u044b\u0447\u043d\u044b\u0439", "iivysx", "\u041c\u0438\u043d\u0438-\u044f", "cvqsjl", "\u0420\u0430\u043d\u0430, \u0434\u0435\u0432\u043e\u0447\u043a\u0430-\u043b\u044f\u0433\u0443\u0448\u043a\u0430", "slime", "\u0413\u0443\u0431\u0435\u0440, \u0441\u043b\u0438\u0437\u0435\u043d\u044c", "axolotl", "\u041b\u044e\u0441\u0438, \u0430\u043a\u0441\u043e\u043b\u043e\u0442\u043b\u044c", "allay", "\u041f\u0438\u043a\u0441\u0438, \u0442\u0438\u0445\u043e\u043d\u044f", "ender_eye", "\u0418\u0440\u0438\u0441, \u043e\u043a\u043e \u042d\u043d\u0434\u0435\u0440\u0430", "picuzt", "\u0420\u0430\u0441\u0442\u0438, \u0440\u0435\u0434\u0441\u0442\u043e\u0443\u043d-\u0433\u043e\u043b\u0435\u043c", "gvlkpw", "\u042d\u0445\u043e, \u0448\u0435\u043f\u0447\u0443\u0449\u0438\u0439 \u0441\u043a\u0430\u043b\u043a", "toakpm", "\u042d\u0448, \u0440\u044b\u0446\u0430\u0440\u044c \u0438\u0444\u0440\u0438\u0442\u0430", "fox", "\u0411\u0430\u043d\u0434\u0438\u0442, \u043b\u0438\u0441\u0430", "sulfur_cube", "\u0421\u0430\u043b\u043b\u0438, \u0441\u0435\u0440\u043d\u044b\u0439 \u043a\u0443\u0431", "lgrqnc", "\u0420\u0430\u0441\u0441\u0435\u043b, \u043a\u0443\u0441\u0442\u0438\u043a");
    final ChoiceSetting armor = this.choice("armor", "\u0411\u0440\u043e\u043d\u044f \u043d\u0430 \u0438\u0433\u0440\u043e\u043a\u0435", "enabled", "enabled", "\u0412\u0438\u0434\u043d\u0430 \u0432\u0441\u0435\u0433\u0434\u0430", "third_person", "\u0422\u043e\u043b\u044c\u043a\u043e \u043e\u0442 \u0442\u0440\u0435\u0442\u044c\u0435\u0433\u043e \u043b\u0438\u0446\u0430", "disabled", "\u0421\u043a\u0440\u044b\u0442\u0430");
    final ChoiceSetting glintLook = this.choice("glintLook", "\u0417\u0430\u0447\u0430\u0440\u043e\u0432\u0430\u043d\u043d\u044b\u0435 \u0438\u043d\u0441\u0442\u0440\u0443\u043c\u0435\u043d\u0442\u044b", "default", "default", "\u0421\u0432\u043e\u0439 \u0431\u043b\u0435\u0441\u043a \u0438 \u043a\u043e\u043d\u0442\u0443\u0440", "outline", "\u0422\u043e\u043b\u044c\u043a\u043e \u043a\u043e\u043d\u0442\u0443\u0440", "sdcwxg", "\u0422\u043e\u043b\u044c\u043a\u043e \u0441\u0432\u043e\u0439 \u0431\u043b\u0435\u0441\u043a", "flhgoc", "\u0412\u0430\u043d\u0438\u043b\u044c\u043d\u044b\u0439 \u0431\u043b\u0435\u0441\u043a");
    final ChoiceSetting glintColor = this.choice("glintColor", "\u0426\u0432\u0435\u0442 \u0437\u0430\u0447\u0430\u0440\u043e\u0432\u0430\u043d\u0438\u044f", "magenta", "rpkfql", "\u041f\u043e \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u0443", "magenta", "\u041f\u0443\u0440\u043f\u0443\u0440\u043d\u044b\u0439", "green", "\u0417\u0435\u043b\u0451\u043d\u044b\u0439", "orange", "\u041e\u0440\u0430\u043d\u0436\u0435\u0432\u044b\u0439", "white", "\u0411\u0435\u043b\u044b\u0439", "red", "\u041a\u0440\u0430\u0441\u043d\u044b\u0439", "blue", "\u0421\u0438\u043d\u0438\u0439", "yellow", "\u0416\u0451\u043b\u0442\u044b\u0439", "cyan", "\u0411\u0438\u0440\u044e\u0437\u043e\u0432\u044b\u0439", "purple", "\u0424\u0438\u043e\u043b\u0435\u0442\u043e\u0432\u044b\u0439");
    final ChoiceSetting totem = this.choice("totem", "\u041f\u0440\u043e\u0437\u0440\u0430\u0447\u043d\u044b\u0439 \u0442\u043e\u0442\u0435\u043c", "aqapck", "aqapck", "\u0412\u0441\u0435\u0433\u0434\u0430", "mainhand", "\u0412 \u043e\u0441\u043d\u043e\u0432\u043d\u043e\u0439 \u0440\u0443\u043a\u0435", "offhand", "\u0412\u043e \u0432\u0442\u043e\u0440\u043e\u0439 \u0440\u0443\u043a\u0435", "faunhp", "\u041d\u0438\u043a\u043e\u0433\u0434\u0430");
    final ChoiceSetting biomeVariants = this.choice("biomeVariants", "\u0411\u0438\u043e\u043c\u043d\u044b\u0435 \u043e\u0431\u043b\u0438\u043a\u0438 \u043c\u043e\u0431\u043e\u0432", "enabled", "enabled", "\u0421\u0430\u043c\u0438 \u0438 \u043f\u043e \u0431\u0438\u0440\u043a\u0435", "dhmlqk", "\u0422\u043e\u043b\u044c\u043a\u043e \u043f\u043e \u0431\u0438\u0440\u043a\u0435");
    final ChoiceSetting axolotlBucket = this.choice("axolotlBucket", "\u0410\u043a\u0441\u043e\u043b\u043e\u0442\u043b\u044c \u0432 \u0432\u0435\u0434\u0440\u0435", "pink", "pink", "\u0420\u043e\u0437\u043e\u0432\u044b\u0439", "gold", "\u0417\u043e\u043b\u043e\u0442\u043e\u0439", "cyan", "\u0411\u0438\u0440\u044e\u0437\u043e\u0432\u044b\u0439", "brown", "\u041a\u043e\u0440\u0438\u0447\u043d\u0435\u0432\u044b\u0439", "blue", "\u0421\u0438\u043d\u0438\u0439");
    final BoolSetting expressions = this.bool("expressions", "\u041c\u0438\u043c\u0438\u043a\u0430", true);
    final BoolSetting tools3d = this.bool("tools3d", "\u041e\u0431\u044a\u0451\u043c\u043d\u044b\u0435 \u0438\u043d\u0441\u0442\u0440\u0443\u043c\u0435\u043d\u0442\u044b", false);
    final BoolSetting arrows3d = this.bool("arrows3d", "\u041e\u0431\u044a\u0451\u043c\u043d\u044b\u0435 \u0441\u0442\u0440\u0435\u043b\u044b", false);
    final BoolSetting costumes = this.bool("costumes", "\u041a\u043e\u0441\u0442\u044e\u043c\u044b \u0438\u0437 \u043a\u043e\u0436\u0430\u043d\u043e\u0439 \u0431\u0440\u043e\u043d\u0438", true);
    final BoolSetting hotbarSounds = this.bool("hotbarSounds", "\u0417\u0432\u0443\u043a \u0441\u043c\u0435\u043d\u044b \u0441\u043b\u043e\u0442\u0430", true);
    final BoolSetting rain = this.bool("rain", "\u0421\u0432\u043e\u0438 \u043a\u0430\u043f\u043b\u0438 \u0434\u043e\u0436\u0434\u044f", true);
    final BoolSetting classicChick = this.bool("classicChick", "\u041f\u0440\u0435\u0436\u043d\u0438\u0439 \u0446\u044b\u043f\u043b\u0451\u043d\u043e\u043a", false);
    final BoolSetting hands;
    final IntSetting handX;
    final IntSetting handY;
    final IntSetting handZ;
    final IntSetting handScaleX;
    final IntSetting handScaleY;
    final IntSetting handScaleZ;
    final IntSetting handPitch;
    final IntSetting handYaw;
    final IntSetting handRoll;

    public LivingAnimations() {
        for (int i = 0; i < ActionsOptions.moveCount(); ++i) {
            this.bool(ActionsOptions.moveId(i), ActionsOptions.moveLabel(i), ActionsOptions.moveDefault(i));
        }
        this.hands = this.bool("hands", "\u0421\u0432\u043e\u0451 \u043f\u043e\u043b\u043e\u0436\u0435\u043d\u0438\u0435 \u0440\u0443\u043a", false);
        this.handX = this.handSlider(0, "\u0420\u0443\u043a\u0438: \u0441\u0434\u0432\u0438\u0433 \u0432\u0431\u043e\u043a", -50, 50, 1, "");
        this.handY = this.handSlider(1, "\u0420\u0443\u043a\u0438: \u0441\u0434\u0432\u0438\u0433 \u0432\u0432\u0435\u0440\u0445", -50, 50, 1, "");
        this.handZ = this.handSlider(2, "\u0420\u0443\u043a\u0438: \u0441\u0434\u0432\u0438\u0433 \u0432\u043f\u0435\u0440\u0451\u0434", -50, 50, 1, "");
        this.handScaleX = this.handSlider(3, "\u0420\u0443\u043a\u0438: \u0448\u0438\u0440\u0438\u043d\u0430", -100, 100, 1, "%");
        this.handScaleY = this.handSlider(4, "\u0420\u0443\u043a\u0438: \u0432\u044b\u0441\u043e\u0442\u0430", -100, 100, 1, "%");
        this.handScaleZ = this.handSlider(5, "\u0420\u0443\u043a\u0438: \u0434\u043b\u0438\u043d\u0430", -100, 100, 1, "%");
        this.handPitch = this.handSlider(6, "\u0420\u0443\u043a\u0438: \u043d\u0430\u043a\u043b\u043e\u043d", -50, 50, 1, "\u00b0");
        this.handYaw = this.handSlider(7, "\u0420\u0443\u043a\u0438: \u043f\u043e\u0432\u043e\u0440\u043e\u0442", -50, 50, 1, "\u00b0");
        this.handRoll = this.handSlider(8, "\u0420\u0443\u043a\u0438: \u043a\u0440\u0435\u043d", -50, 50, 1, "\u00b0");
    }

    private IntSetting handSlider(int index, String label, int min, int max, int step, String unit) {
        IntSetting slider = this.slider(ActionsOptions.HAND_SLIDERS[index], label, min, max, step, 0, unit);
        slider.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return HudHooks.bool("living_animations", "hands");
            }
        });
        return slider;
    }
}

