/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.blocks.BlockKind;

@ModuleInfo(id="block_animations", name="\u0410\u043d\u0438\u043c\u0430\u0446\u0438\u0438 \u0431\u043b\u043e\u043a\u043e\u0432", description="\u0414\u0432\u0435\u0440\u0438, \u043b\u044e\u043a\u0438 \u0438 \u043a\u0430\u043b\u0438\u0442\u043a\u0438 \u043e\u0442\u043a\u0440\u044b\u0432\u0430\u044e\u0442\u0441\u044f \u043f\u043b\u0430\u0432\u043d\u043e, \u0440\u044b\u0447\u0430\u0433\u0438 \u0438 \u043a\u043d\u043e\u043f\u043a\u0438 \u0434\u0432\u0438\u0433\u0430\u044e\u0442\u0441\u044f, \u0444\u043e\u043d\u0430\u0440\u0438 \u043a\u0430\u0447\u0430\u044e\u0442\u0441\u044f", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.block_anims")
public final class BlockAnimationsModule
extends Visual {
    final BoolSetting doors = this.bool(BlockKind.DOOR.option(), "\u0414\u0432\u0435\u0440\u0438", true);
    final BoolSetting trapdoors = this.bool(BlockKind.TRAPDOOR.option(), "\u041b\u044e\u043a\u0438", true);
    final BoolSetting gates = this.bool(BlockKind.GATE.option(), "\u041a\u0430\u043b\u0438\u0442\u043a\u0438", true);
    final BoolSetting levers = this.bool(BlockKind.LEVER.option(), "\u0420\u044b\u0447\u0430\u0433\u0438", true);
    final BoolSetting buttons = this.bool(BlockKind.BUTTON.option(), "\u041a\u043d\u043e\u043f\u043a\u0438", true);
    final BoolSetting barrels = this.bool(BlockKind.BARREL.option(), "\u0411\u043e\u0447\u043a\u0438", true);
    final BoolSetting shulkers = this.bool("shulkers", "\u041f\u043b\u0430\u0432\u043d\u044b\u0435 \u0448\u0430\u043b\u043a\u0435\u0440\u044b", true);
    final BoolSetting lanterns = this.bool("lanterns", "\u041a\u0430\u0447\u0430\u043d\u0438\u0435 \u0444\u043e\u043d\u0430\u0440\u0435\u0439 \u0438 \u0446\u0435\u043f\u0435\u0439", true);
    final IntSetting sway = this.slider("sway", "\u0421\u0438\u043b\u0430 \u043a\u0430\u0447\u0430\u043d\u0438\u044f", 10, 100, 10, 50, "%");
    final BoolSetting place = this.bool(BlockKind.PLACE.option(), "\u0423\u0441\u0442\u0430\u043d\u043e\u0432\u043a\u0430 \u0431\u043b\u043e\u043a\u0430", true);
    final BoolSetting breaking = this.bool(BlockKind.BREAK.option(), "\u0420\u0430\u0437\u0440\u0443\u0448\u0435\u043d\u0438\u0435 \u0431\u043b\u043e\u043a\u0430", false);
    final IntSetting speed = this.slider("speed", "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c", 50, 200, 10, 100, "%");
    final IntSetting radius = this.slider("radius", "\u0420\u0430\u0434\u0438\u0443\u0441", 8, 24, 4, 16, " \u0431\u043b.");
}

