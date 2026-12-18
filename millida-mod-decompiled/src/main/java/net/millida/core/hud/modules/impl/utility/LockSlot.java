/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.play.PlayTweaks;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.KeySetting;

@ModuleInfo(id="lock_slot", name="\u0417\u0430\u043a\u0440\u0435\u043f\u043b\u0435\u043d\u0438\u0435 \u0441\u043b\u043e\u0442\u043e\u0432", description="\u041f\u0440\u0435\u0434\u043c\u0435\u0442 \u0438\u0437 \u0437\u0430\u043a\u0440\u0435\u043f\u043b\u0451\u043d\u043d\u043e\u0433\u043e \u0441\u043b\u043e\u0442\u0430 \u0445\u043e\u0442\u0431\u0430\u0440\u0430 \u043d\u0435 \u0432\u044b\u0431\u0440\u0430\u0441\u044b\u0432\u0430\u0435\u0442\u0441\u044f \u043a\u043b\u0430\u0432\u0438\u0448\u0435\u0439 \u0432\u044b\u0431\u0440\u043e\u0441\u0430", category=HudCategory.INFO, group=HudGroup.UTILITIES, capability="lock_slot")
public final class LockSlot
extends HudModule {
    final KeySetting toggle = this.key("toggle", "\u0417\u0430\u043a\u0440\u0435\u043f\u0438\u0442\u044c \u0432\u044b\u0431\u0440\u0430\u043d\u043d\u044b\u0439 \u0441\u043b\u043e\u0442");
    final BoolSetting[] slots = new BoolSetting[9];

    public LockSlot() {
        for (int i = 0; i < this.slots.length; ++i) {
            this.slots[i] = this.bool(PlayTweaks.slotOption(i), "\u0421\u043b\u043e\u0442 " + (i + 1), false);
        }
    }

    @Override
    public void keyPressed(String optionId) {
        String option;
        Hud hud = HudHooks.hud();
        if (hud == null || !this.toggle.option().id.equals(optionId)) {
            return;
        }
        int slot = hud.game().selectedSlot;
        ModuleState state = hud.state(this.id());
        if (slot < 0 || slot >= this.slots.length || state == null) {
            return;
        }
        option = PlayTweaks.slotOption(slot);
        state.set(option, !state.bool(option));
        hud.save();
    }
}

