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
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="block_outline", name="\u041a\u043e\u043d\u0442\u0443\u0440 \u0431\u043b\u043e\u043a\u0430", description="\u0426\u0432\u0435\u0442 \u0438 \u0442\u043e\u043b\u0449\u0438\u043d\u0430 \u0440\u0430\u043c\u043a\u0438 \u0432\u044b\u0431\u0440\u0430\u043d\u043d\u043e\u0433\u043e \u0431\u043b\u043e\u043a\u0430", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="block_outline")
public final class BlockOutline
extends HudModule {
    final ColorSetting color = this.color("color", "\u0426\u0432\u0435\u0442", 0x66000000, -10566067, -1183762, -38050, -10566401, -11170);
    final IntSetting thickness = this.slider("thickness", "\u0422\u043e\u043b\u0449\u0438\u043d\u0430", 1, 5, 1, 2, "px");
    final BoolSetting fill = this.bool("fill", "\u0417\u0430\u043b\u0438\u0432\u043a\u0430", false);
    final ColorSetting fillColor = this.color("fillColor", "\u0426\u0432\u0435\u0442 \u0437\u0430\u043b\u0438\u0432\u043a\u0438", 1079952973, 1089335278, 1090480990, 1079952639, 1090507870, 0x40000000);

    public BlockOutline() {
        this.fill.visibleWhen(HudHooks.whenProvided("block_outline.fill"));
        this.fillColor.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() throws Exception {
                return BlockOutline.this.fill.option().visible() && (Boolean)BlockOutline.this.fill.get() != false;
            }
        });
    }
}

