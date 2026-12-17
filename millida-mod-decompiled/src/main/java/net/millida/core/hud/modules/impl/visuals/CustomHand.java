/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.KeySetting;
import net.millida.core.hud.visual.HandPose;
import net.millida.core.hud.visual.hand.HandMotion;
import net.millida.core.hud.visual.hand.ItemInspect;

@ModuleInfo(id="custom_hand", name="\u0421\u0432\u043e\u044f \u0440\u0443\u043a\u0430", description="\u041f\u043e\u043b\u043e\u0436\u0435\u043d\u0438\u0435, \u0440\u0430\u0437\u043c\u0435\u0440 \u0438 \u0432\u0437\u043c\u0430\u0445 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u0430 \u0432 \u0440\u0443\u043a\u0430\u0445", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.hand")
public final class CustomHand
extends Visual {
    final IntSetting rightX = this.offset("rightX", "\u041f\u0440\u0430\u0432\u0430\u044f: \u0432\u0431\u043e\u043a");
    final IntSetting rightY = this.offset("rightY", "\u041f\u0440\u0430\u0432\u0430\u044f: \u0432\u0432\u0435\u0440\u0445");
    final IntSetting rightZ = this.offset("rightZ", "\u041f\u0440\u0430\u0432\u0430\u044f: \u0432\u043f\u0435\u0440\u0451\u0434");
    final IntSetting rightScale = this.slider("rightScale", "\u041f\u0440\u0430\u0432\u0430\u044f: \u0440\u0430\u0437\u043c\u0435\u0440", 50, 150, 5, 100, "%");
    final IntSetting leftX = this.offset("leftX", "\u041b\u0435\u0432\u0430\u044f: \u0432\u0431\u043e\u043a");
    final IntSetting leftY = this.offset("leftY", "\u041b\u0435\u0432\u0430\u044f: \u0432\u0432\u0435\u0440\u0445");
    final IntSetting leftZ = this.offset("leftZ", "\u041b\u0435\u0432\u0430\u044f: \u0432\u043f\u0435\u0440\u0451\u0434");
    final IntSetting leftScale = this.slider("leftScale", "\u041b\u0435\u0432\u0430\u044f: \u0440\u0430\u0437\u043c\u0435\u0440", 50, 150, 5, 100, "%");
    final IntSetting pitch = this.angle("pitch", "\u041d\u0430\u043a\u043b\u043e\u043d");
    final IntSetting yaw = this.angle("yaw", "\u041f\u043e\u0432\u043e\u0440\u043e\u0442");
    final IntSetting roll = this.angle("roll", "\u041a\u0440\u0435\u043d");
    final ChoiceSetting swing = this.choice("swing", "\u0412\u0437\u043c\u0430\u0445", "vanilla", HandPose.styles()).plus(HandPose.plusStyles());
    final IntSetting swingSpeed = this.slider("swingSpeed", "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c \u0432\u0437\u043c\u0430\u0445\u0430", 50, 200, 10, 100, "%");
    final BoolSetting noEquip = this.bool("noEquip", "\u0411\u0435\u0437 \u043e\u043f\u0443\u0441\u043a\u0430\u043d\u0438\u044f \u043f\u0440\u0438 \u0441\u043c\u0435\u043d\u0435", false);
    final KeySetting inspectKey = this.key("inspectKey", "\u041a\u043b\u0430\u0432\u0438\u0448\u0430 \u043e\u0441\u043c\u043e\u0442\u0440\u0430 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u0430");
    final ChoiceSetting inspectStyle = this.choice("inspectStyle", "\u041e\u0441\u043c\u043e\u0442\u0440", "turn", ItemInspect.styles()).plus(ItemInspect.plusStyles());
    final BoolSetting wall = this.bool("wall", "\u041e\u0442\u0432\u043e\u0434\u0438\u0442\u044c \u0443 \u0441\u0442\u0435\u043d\u044b", false);
    final IntSetting wallDistance = this.slider("wallDistance", "\u0420\u0430\u0441\u0441\u0442\u043e\u044f\u043d\u0438\u0435 \u0434\u043e \u0441\u0442\u0435\u043d\u044b", 50, 150, 10, 90, " \u0441\u043c");
    final BoolSetting sleeve = this.bool("sleeve", "\u0411\u0440\u043e\u043d\u044f \u043d\u0430 \u0440\u0443\u043a\u0435", false);

    public CustomHand() {
        this.sleeve.visibleWhen(HudHooks.whenProvided("visual.arm_armor"));
        this.wallDistance.visibleWhen(() -> (Boolean)this.wall.get());
    }

    @Override
    public void keyPressed(String optionId) {
        if ("inspectKey".equals(optionId)) {
            HandMotion.inspect((String)this.inspectStyle.get());
        }
    }
}

