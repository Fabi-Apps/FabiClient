/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.sound.EffectSounds;

@ModuleInfo(id="hit_sounds", name="\u0417\u0432\u0443\u043a\u0438 \u0443\u0434\u0430\u0440\u043e\u0432", description="\u0421\u0432\u043e\u0439 \u0437\u0432\u0443\u043a \u043f\u043e\u043f\u0430\u0434\u0430\u043d\u0438\u044f \u0438 \u043f\u043e\u0431\u0435\u0434\u044b", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.combat")
public final class HitSounds
extends Visual {
    final ChoiceSetting hit = this.choice("hit", "\u041f\u043e\u043f\u0430\u0434\u0430\u043d\u0438\u0435", "click", EffectSounds.hitChoices());
    final ChoiceSetting kill = this.choice("kill", "\u041f\u043e\u0431\u0435\u0434\u0430", "bell", EffectSounds.killChoices());
    final IntSetting volume = this.slider("volume", "\u0413\u0440\u043e\u043c\u043a\u043e\u0441\u0442\u044c", 5, 100, 5, 60, "%");
    final BoolSetting comboPitch = this.bool("comboPitch", "\u0422\u043e\u043d \u0443\u0434\u0430\u0440\u0430 \u0440\u0430\u0441\u0442\u0451\u0442 \u043f\u043e \u043a\u043e\u043c\u0431\u043e", false);
    final BoolSetting streakPitch = this.bool("streakPitch", "\u0422\u043e\u043d \u043f\u043e\u0431\u0435\u0434\u044b \u0440\u0430\u0441\u0442\u0451\u0442 \u043f\u043e \u0441\u0435\u0440\u0438\u0438", false);
    final IntSetting streakSeconds = this.slider("streakSeconds", "\u041e\u043a\u043d\u043e \u0441\u0435\u0440\u0438\u0438", 2, 20, 1, 8, " \u0441");

    public HitSounds() {
        this.streakSeconds.visibleWhen(() -> (Boolean)this.streakPitch.get());
    }
}

