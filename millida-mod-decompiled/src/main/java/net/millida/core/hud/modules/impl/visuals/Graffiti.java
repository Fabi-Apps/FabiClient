/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.KeyBinding;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.KeySetting;
import net.millida.core.social.graffiti.SprayActions;
import net.millida.core.social.graffiti.SprayArt;
import net.millida.core.sound.UiSounds;

@ModuleInfo(id="graffiti", name="\u0413\u0440\u0430\u0444\u0444\u0438\u0442\u0438", description="\u0421\u043f\u0440\u0435\u0439 \u043d\u0430 \u0441\u0442\u0435\u043d\u0443 \u0438\u043b\u0438 \u043f\u043e\u043b \u043f\u043e \u043a\u043b\u0430\u0432\u0438\u0448\u0435 \u0438\u043b\u0438 \u0438\u0437 \u043a\u043e\u043b\u0435\u0441\u0430 \u044d\u043c\u043e\u0446\u0438\u0439; \u0432\u0438\u0434\u044f\u0442 \u0438\u0433\u0440\u043e\u043a\u0438 \u0441 \u043c\u043e\u0434\u043e\u043c", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.particles")
public final class Graffiti
extends Visual {
    static final String SPRAY_KEY = "spray";
    static final String NEXT_KEY = "next";
    final ChoiceSetting art = this.choice("art", "\u0421\u043f\u0440\u0435\u0439", "millida", Graffiti.choices()).plus(Graffiti.plusArts());
    final KeySetting spray = this.key("spray", "\u041d\u0430\u043d\u0435\u0441\u0442\u0438", KeyBinding.of("glfw", 71));
    final KeySetting next = this.key("next", "\u0421\u043b\u0435\u0434\u0443\u044e\u0449\u0438\u0439 \u0441\u043f\u0440\u0435\u0439");
    final BoolSetting others = this.bool("others", "\u041f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0442\u044c \u0441\u043f\u0440\u0435\u0438 \u0434\u0440\u0443\u0433\u0438\u0445", true);

    static String[] choices() {
        ArrayList<String> pairs = new ArrayList<String>();
        for (SprayArt each : SprayArt.builtIns()) {
            pairs.add(each.id());
            pairs.add(each.name());
        }
        return pairs.toArray(new String[0]);
    }

    static String[] plusArts() {
        ArrayList<String> ids = new ArrayList<String>();
        for (SprayArt each : SprayArt.builtIns()) {
            if (!each.plus()) continue;
            ids.add(each.id());
        }
        return ids.toArray(new String[0]);
    }

    @Override
    public void keyPressed(String optionId) {
        if (SPRAY_KEY.equals(optionId)) {
            this.place();
        } else if (NEXT_KEY.equals(optionId)) {
            this.cycle();
        }
    }

    private void place() {
        SprayActions.Result result = SprayActions.spray((String)this.art.get(), false);
        if (result == SprayActions.Result.SPRAYED) {
            UiSounds.equip();
        } else if (result != SprayActions.Result.TOO_FAST) {
            UiSounds.error();
        }
    }

    private void cycle() {
        ModuleState state = HudHooks.state("graffiti");
        if (state == null) {
            return;
        }
        List<SprayArt> all = SprayArt.builtIns();
        String current = (String)this.art.get();
        int at = 0;
        for (int i = 0; i < all.size(); ++i) {
            if (!all.get(i).id().equals(current)) continue;
            at = i;
        }
        boolean plus = HudHooks.plus();
        for (int step = 1; step <= all.size(); ++step) {
            SprayArt candidate = all.get((at + step) % all.size());
            if (!plus && candidate.plus()) continue;
            state.set("art", candidate.id());
            return;
        }
    }
}

