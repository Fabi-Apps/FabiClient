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

@ModuleInfo(id="voxel_particles", name="\u041e\u0431\u044a\u0451\u043c\u043d\u044b\u0435 \u0447\u0430\u0441\u0442\u0438\u0446\u044b", description="\u0421\u043b\u043e\u043c\u0430\u043d\u043d\u044b\u0439 \u0431\u043b\u043e\u043a \u0440\u0430\u0437\u043b\u0435\u0442\u0430\u0435\u0442\u0441\u044f \u043e\u0431\u044a\u0451\u043c\u043d\u044b\u043c\u0438 \u043a\u0443\u0441\u043e\u0447\u043a\u0430\u043c\u0438 \u0438\u0437 \u043f\u0438\u043a\u0441\u0435\u043b\u0435\u0439 \u0441\u0432\u043e\u0435\u0439 \u0442\u0435\u043a\u0441\u0442\u0443\u0440\u044b", category=HudCategory.VISUAL, group=HudGroup.VISUALS, premium=true, capability="visual.block_events")
public final class VoxelParticles
extends Visual {
    final IntSetting amount = this.slider("amount", "\u041a\u043e\u043b\u0438\u0447\u0435\u0441\u0442\u0432\u043e", 1, 10, 1, 5, "");
    final BoolSetting replace = this.bool("replace", "\u0412\u043c\u0435\u0441\u0442\u043e \u043e\u0431\u044b\u0447\u043d\u044b\u0445 \u0447\u0430\u0441\u0442\u0438\u0446", true);
}

