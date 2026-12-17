/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.view.SpeedPresets;
import net.millida.core.i18n.Lang;

final class SpeedOptions {
    static final String PARTICLES = "particles";
    static final List<Item> ALL = Collections.unmodifiableList(Arrays.asList(new Item("world", "optimization", "hideFoliage", "m-leaves"), new Item("world", "optimization", "smoothChunks", "m-chunks"), new Item("world", "optimization", "staticTextures", "m-splashes"), new Item("world", "optimization", "limitBlockEntities", "m-chest"), new Item("world", "optimization", "hidePortals", "dim-end"), new Item("world", "optimization", "hideSkulls", "m-kill"), new Item("world", "optimization", "noFog", "m-atmosphere"), new Item("entities", "culling", "entities", "mod-culling"), new Item("entities", "culling", "blockEntities", "m-outline"), new Item("entities", "optimization", "limitEntities", "sec-entities"), new Item("entities", "light_entities", "mobNames", "m-nametag-style"), new Item("entities", "light_entities", "items", "m-items"), new Item("entities", "optimization", "singleItems", "m-item-physics"), new Item("entities", "optimization", "simplifyFarMobs", "sec-entities"), new Item("entities", "optimization", "simplifyFarPlayers", "sec-player"), new Item("entities", "optimization", "restingItems", "m-items"), new Item("entities", "optimization", "cullHolograms", "m-nametag-style"), new Item("entities", "optimization", "hideSpawnerMobs", "m-kill"), new Item("entities", "light_entities", "frames", "m-better-f1"), new Item("entities", "light_entities", "armorStands", "sec-player"), new Item("entities", "light_entities", "orbs", "pf-pearl"), new Item("entities", "light_entities", "falling", "dim-end"), new Item("entities", "light_entities", "arrows", "pf-bow"), new Item("entities", "light_entities", "bodyArrows", "pf-bow"), new Item("particles", "optimization", "noBreakParticles", "m-particles"), new Item("particles", "optimization", "simpleParticles", "m-hit-particles"), new Item("particles", "optimization", "thinFarParticles", "m-particles"), new Item("window", "unfocused_fps", "menus", "mod-sleep")));

    private SpeedOptions() {
    }

    static List<Item> in(Hud hud, String section) {
        ArrayList<Item> out = new ArrayList<Item>();
        for (Item item : ALL) {
            if (section != null && !item.section.equals(section) || !SpeedOptions.usable(hud, item)) continue;
            out.add(item);
        }
        return out;
    }

    static boolean usable(Hud hud, Item item) {
        HudModule module = hud.registry().get(item.module);
        if (module == null || !hud.listed(module) || !hud.available(module) || hud.blockedByServer(module)) {
            return false;
        }
        for (HudOption option : module.allOptions()) {
            if (!option.id.equals(item.option)) continue;
            return option.visible();
        }
        return false;
    }

    static void flip(Hud hud, Item item) {
        boolean on;
        ModuleState state = hud.state(item.module);
        if (state == null) {
            return;
        }
        boolean bl = on = !item.on(hud);
        if (on && !state.enabled()) {
            for (Item sibling : ALL) {
                if (!sibling.module.equals(item.module) || sibling.option.equals(item.option)) continue;
                state.set(sibling.option, Boolean.FALSE);
            }
            state.enabled(true);
        }
        state.set(item.option, on);
        SpeedPresets.markCustom(hud);
    }

    static final class Item {
        final String section;
        final String module;
        final String option;
        final String icon;

        Item(String section, String module, String option, String icon) {
            this.section = section;
            this.module = module;
            this.option = option;
            this.icon = icon;
        }

        String key() {
            return this.module + ":" + this.option;
        }

        String label() {
            return Lang.tr("menu.speedopt." + this.module + "." + this.option);
        }

        boolean on(Hud hud) {
            ModuleState state = hud.state(this.module);
            return state != null && hud.active(this.module) && state.bool(this.option);
        }
    }
}

