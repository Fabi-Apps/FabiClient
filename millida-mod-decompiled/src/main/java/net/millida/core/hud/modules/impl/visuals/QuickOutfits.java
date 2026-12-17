/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.KeySetting;
import net.millida.core.sound.UiSounds;
import net.millida.core.wardrobe.OutfitSwitch;

@ModuleInfo(id="quick_outfits", name="\u0411\u044b\u0441\u0442\u0440\u044b\u0435 \u043e\u0431\u0440\u0430\u0437\u044b", description="\u041e\u0431\u0440\u0430\u0437\u044b \u0438\u0437 \u0433\u0430\u0440\u0434\u0435\u0440\u043e\u0431\u0430 \u043d\u0430\u0434\u0435\u0432\u0430\u044e\u0442\u0441\u044f \u043a\u043b\u0430\u0432\u0438\u0448\u0435\u0439: \u0441\u043b\u0435\u0434\u0443\u044e\u0449\u0438\u0439, \u043f\u0440\u0435\u0434\u044b\u0434\u0443\u0449\u0438\u0439 \u0438\u043b\u0438 \u043f\u043e \u043d\u043e\u043c\u0435\u0440\u0443", category=HudCategory.VISUAL, group=HudGroup.UTILITIES, capability="")
public final class QuickOutfits
extends Visual {
    public static final String ID = "quick_outfits";
    static final String NEXT = "next";
    static final String PREVIOUS = "previous";
    static final String SLOT = "look";
    static final int SLOTS = 3;
    final KeySetting next = this.key("next", "\u0421\u043b\u0435\u0434\u0443\u044e\u0449\u0438\u0439 \u043e\u0431\u0440\u0430\u0437");
    final KeySetting previous = this.key("previous", "\u041f\u0440\u0435\u0434\u044b\u0434\u0443\u0449\u0438\u0439 \u043e\u0431\u0440\u0430\u0437");
    final KeySetting[] looks = new KeySetting[3];

    public QuickOutfits() {
        for (int i = 0; i < 3; ++i) {
            this.looks[i] = this.key(SLOT + (i + 1), "\u041e\u0431\u0440\u0430\u0437 " + (i + 1));
        }
    }

    @Override
    public void keyPressed(String optionId) {
        OutfitSwitch.Result result;
        long now = System.currentTimeMillis();
        if (NEXT.equals(optionId)) {
            result = OutfitSwitch.step(1, now);
        } else if (PREVIOUS.equals(optionId)) {
            result = OutfitSwitch.step(-1, now);
        } else if (optionId != null && optionId.startsWith(SLOT)) {
            int index;
            try {
                index = Integer.parseInt(optionId.substring(SLOT.length())) - 1;
            }
            catch (NumberFormatException broken) {
                return;
            }
            result = OutfitSwitch.wear(index, now);
        } else {
            return;
        }
        if (result == OutfitSwitch.Result.WORN) {
            UiSounds.equip();
        } else if (result != OutfitSwitch.Result.TOO_FAST) {
            UiSounds.error();
        }
    }
}

