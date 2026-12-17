/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import java.util.concurrent.Callable;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="item_physics", name="\u0424\u0438\u0437\u0438\u043a\u0430 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u043e\u0432", description="\u0412\u044b\u043f\u0430\u0432\u0448\u0438\u0435 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u044b \u043b\u0435\u0436\u0430\u0442 \u043d\u0430 \u0437\u0435\u043c\u043b\u0435 \u043f\u043b\u0430\u0448\u043c\u044f, \u043d\u0430\u0434 \u0440\u0435\u0434\u043a\u0438\u043c\u0438 \u0441\u0432\u0435\u0442\u0438\u0442\u0441\u044f \u043b\u0443\u0447 \u0438\u0445 \u0440\u0435\u0434\u043a\u043e\u0441\u0442\u0438", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.item_physics")
public final class ItemPhysics
extends Visual {
    final BoolSetting spin = this.bool("spin", "\u0412\u0440\u0430\u0449\u0430\u044e\u0442\u0441\u044f", false);
    final BoolSetting beam = this.bool("beam", "\u041b\u0443\u0447 \u0440\u0435\u0434\u043a\u043e\u0441\u0442\u0438", false);
    final ChoiceSetting beamTier = this.choice("beamTier", "\u041b\u0443\u0447 \u043d\u0430\u0447\u0438\u043d\u0430\u044f \u0441", "rare", "uncommon", "\u041d\u0435\u043e\u0431\u044b\u0447\u043d\u044b\u0445", "rare", "\u0420\u0435\u0434\u043a\u0438\u0445", "epic", "\u042d\u043f\u0438\u0447\u0435\u0441\u043a\u0438\u0445");
    final BoolSetting flash = this.bool("flash", "\u0412\u0441\u043f\u044b\u0448\u043a\u0430 \u0443 \u0440\u0435\u0434\u043a\u043e\u0433\u043e", true);
    final ChoiceSetting beamColor = this.choice("beamColor", "\u0426\u0432\u0435\u0442 \u043b\u0443\u0447\u0430", "rarity", "rarity", "\u041f\u043e \u0440\u0435\u0434\u043a\u043e\u0441\u0442\u0438", "own", "\u0421\u0432\u043e\u0439").plus("own");
    final ChoiceSetting colorMode = this.colorMode("gradient");
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -10566401);
    final ColorSetting color2 = this.tint("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -4748033);
    final IntSetting glow = this.slider("glow", "\u0421\u0432\u0435\u0447\u0435\u043d\u0438\u0435", 0, 100, 10, 60, "%");

    public ItemPhysics() {
        Callable<Boolean> drawn = HudHooks.whenProvided("visual.world");
        Callable<Boolean> beams = () -> (Boolean)drawn.call() != false && (Boolean)this.beam.get() != false;
        Callable<Boolean> own = () -> (Boolean)beams.call() != false && "own".equals(this.beamColor.get());
        this.beam.visibleWhen(drawn);
        this.beamTier.visibleWhen(beams);
        this.flash.visibleWhen(beams);
        this.beamColor.visibleWhen(beams);
        this.glow.visibleWhen(beams);
        this.colorMode.visibleWhen(own);
        this.color.visibleWhen(own);
        this.color2.visibleWhen(own);
    }
}

