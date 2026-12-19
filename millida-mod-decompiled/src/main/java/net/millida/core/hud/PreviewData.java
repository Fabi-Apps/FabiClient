/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import net.millida.core.hud.HudSnapshot;
import net.millida.core.i18n.Lang;

final class PreviewData {
    private PreviewData() {
    }

    static HudSnapshot snapshot() {
        HudSnapshot sample = new HudSnapshot();
        sample.inWorld = true;
        sample.x = 128.5;
        sample.y = 64.0;
        sample.z = -342.5;
        sample.yaw = 135.0f;
        sample.biome = Lang.tr("preview.biome.plains");
        sample.ping = 42;
        sample.server = "play.fabiapps.us.ci";
        sample.dayTime = 294000L;
        sample.sprinting = true;
        sample.health = 20.0f;
        sample.maxHealth = 20.0f;
        sample.armor[0] = new HudSnapshot.Item(null, "item.minecraft.diamond_helmet", Lang.tr("preview.item.diamond_helmet"), 1, 40, 363);
        sample.armor[1] = new HudSnapshot.Item(null, "item.minecraft.diamond_chestplate", Lang.tr("preview.item.diamond_chestplate"), 1, 120, 528);
        sample.armor[2] = new HudSnapshot.Item(null, "item.minecraft.diamond_leggings", Lang.tr("preview.item.diamond_leggings"), 1, 20, 495);
        sample.armor[3] = new HudSnapshot.Item(null, "item.minecraft.diamond_boots", Lang.tr("preview.item.diamond_boots"), 1, 300, 429);
        sample.mainHand = new HudSnapshot.Item(null, "item.minecraft.diamond_sword", Lang.tr("preview.item.diamond_sword"), 1, 100, 1561);
        sample.effects.add(new HudSnapshot.Effect(Lang.tr("preview.effect.speed"), "effect.minecraft.speed", 1, 1900, false));
        sample.effects.add(new HudSnapshot.Effect(Lang.tr("preview.effect.strength"), "effect.minecraft.strength", 0, 600, false));
        sample.effects.add(new HudSnapshot.Effect(Lang.tr("preview.effect.fire_resistance"), "effect.minecraft.fire_resistance", 0, 140, false));
        sample.cooldowns.add(new HudSnapshot.Cooldown(null, "item.minecraft.ender_pearl", Lang.tr("preview.item.ender_pearl"), 0.6f));
        sample.cooldowns.add(new HudSnapshot.Cooldown(null, "item.minecraft.shield", Lang.tr("preview.item.shield"), 0.25f));
        String[][] storage = new String[][]{{"cobblestone", Lang.tr("preview.item.cobblestone"), "64"}, {"oak_planks", Lang.tr("preview.item.oak_planks"), "32"}, null, {"golden_apple", Lang.tr("preview.item.golden_apple"), "12"}, null, {"ender_pearl", Lang.tr("preview.item.ender_pearl"), "8"}, null, null, {"arrow", Lang.tr("preview.item.arrow"), "48"}, null, {"bread", Lang.tr("preview.item.bread"), "16"}, null, null, {"totem_of_undying", Lang.tr("preview.item.totem_of_undying"), "1"}, null, {"splash_potion", Lang.tr("preview.item.splash_potion"), "1"}, null, {"water_bucket", Lang.tr("preview.item.water_bucket"), "1"}, {"tnt", Lang.tr("preview.item.tnt"), "5"}, null, null, null, {"torch", Lang.tr("preview.item.torch"), "40"}, null, null, {"diamond", Lang.tr("preview.item.diamond"), "3"}, null};
        for (int i = 0; i < storage.length; ++i) {
            if (storage[i] == null) continue;
            sample.storage[i] = new HudSnapshot.Item(null, "item.minecraft." + storage[i][0], storage[i][1], Integer.parseInt(storage[i][2]), 0, 0);
        }
        sample.target = new HudSnapshot.Target("Steve", 14.0f, 20.0f, true, null, true, sample.mainHand, sample.armor).using("EAT", 20, 32, new HudSnapshot.Item(null, "item.minecraft.golden_apple", Lang.tr("preview.item.golden_apple"), 1, 0, 0));
        sample.tnt.add(new HudSnapshot.Tnt(4.2, 46));
        sample.tnt.add(new HudSnapshot.Tnt(9.8, 71));
        sample.count("item.minecraft.arrow", 48);
        sample.count("item.minecraft.ender_pearl", 8);
        sample.count("item.minecraft.totem_of_undying", 2);
        sample.count("item.minecraft.golden_apple", 12);
        sample.key(HudSnapshot.Key.FORWARD, true);
        return sample;
    }
}

