/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.inventory.InventoryKit;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.KeySetting;
import net.millida.core.hud.setting.TextSetting;

@ModuleInfo(id="inventory_search", name="\u041f\u043e\u0438\u0441\u043a \u0432 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u0435", description="\u041f\u043e\u043b\u0435 \u043d\u0430\u0434 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u0451\u043c \u0438 \u0441\u0443\u043d\u0434\u0443\u043a\u043e\u043c, \u043a\u043b\u0438\u043a \u0438\u043b\u0438 Ctrl+F: \u043b\u0438\u0448\u043d\u0435\u0435 \u0433\u0430\u0441\u043d\u0435\u0442, \u043d\u0430\u0439\u0434\u0435\u043d\u043d\u043e\u0435 \u043f\u043e\u0434\u0441\u0432\u0435\u0447\u0438\u0432\u0430\u0435\u0442\u0441\u044f; \u0441\u0432\u043e\u0439 \u043d\u0430\u0431\u043e\u0440 \u0438 \u0447\u0435\u0433\u043e \u0432 \u043d\u0451\u043c \u043d\u0435 \u0445\u0432\u0430\u0442\u0430\u0435\u0442", category=HudCategory.INFO, group=HudGroup.UTILITIES, capability="inventory_search")
public final class ItemSearch
extends HudModule {
    final KeySetting key = this.key("key", "\u041a\u043b\u0430\u0432\u0438\u0448\u0430 \u043f\u043e\u0438\u0441\u043a\u0430 (\u043f\u043e \u0443\u043c\u043e\u043b\u0447\u0430\u043d\u0438\u044e F)");
    final BoolSetting ctrl = this.bool("ctrl", "\u0412\u043c\u0435\u0441\u0442\u0435 \u0441 Ctrl", true);
    final BoolSetting lore = this.bool("lore", "\u0418\u0441\u043a\u0430\u0442\u044c \u0432 \u0447\u0430\u0440\u0430\u0445 \u0438 \u043e\u043f\u0438\u0441\u0430\u043d\u0438\u0438", true);
    final IntSetting dim = this.slider("dim", "\u0417\u0430\u0442\u0435\u043c\u043d\u0435\u043d\u0438\u0435 \u043b\u0438\u0448\u043d\u0435\u0433\u043e", 30, 90, 5, 70, "%");
    final BoolSetting kit = this.bool("kit", "\u041c\u043e\u0439 \u043d\u0430\u0431\u043e\u0440", false);
    final KeySetting kitSave = this.key("kitSave", "\u0417\u0430\u043f\u043e\u043c\u043d\u0438\u0442\u044c \u043d\u0430\u0431\u043e\u0440");
    final TextSetting kitItems = this.text("kitItems", "\u041d\u0430\u0431\u043e\u0440", 2000);

    public ItemSearch() {
        this.kitSave.visibleWhen(() -> (Boolean)this.kit.get());
        this.kitItems.visibleWhen(() -> Boolean.FALSE);
    }

    @Override
    public void keyPressed(String optionId) {
        if (((Boolean)this.kit.get()).booleanValue() && "kitSave".equals(optionId)) {
            InventoryKit.save();
        }
    }
}

