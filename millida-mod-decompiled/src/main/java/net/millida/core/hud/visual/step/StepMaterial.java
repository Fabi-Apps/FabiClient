/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.step;

public final class StepMaterial {
    public static final int NONE = 0;
    public static final int STONE = 1;
    public static final int DIRT = 2;
    public static final int SAND = 3;
    public static final int SNOW = 4;
    public static final int GRASS = 5;
    public static final int WOOD = 6;
    public static final int METAL = 7;
    public static final int SOFT = 8;
    public static final int NETHER = 9;
    public static final int COUNT = 10;
    static final int[] COLOR = new int[]{0, 0x9A9A9A, 7032374, 14206353, 0xF4F8FF, 6989903, 9136958, 13225684, 13682872, 7221039};

    private StepMaterial() {
    }

    public static int of(String stepSound) {
        String id;
        if (stepSound == null || stepSound.isEmpty()) {
            return 0;
        }
        String string = id = stepSound.startsWith("minecraft:") ? stepSound.substring("minecraft:".length()) : stepSound;
        if (StepMaterial.has(id, "block.snow", "powder_snow")) {
            return 4;
        }
        if (StepMaterial.has(id, "block.sand", "block.suspicious_sand")) {
            return 3;
        }
        if (StepMaterial.has(id, "block.gravel", "block.mud", "block.soul_sand", "block.soul_soil", "block.rooted_dirt", "block.coarse_dirt", "block.dirt", "block.clay", "block.mycelium", "block.podzol", "block.farmland", "block.path")) {
            return 2;
        }
        if (StepMaterial.has(id, "block.grass", "block.moss", "block.azalea", "block.vine", "block.leaf", "block.bush", "block.roots", "block.fern", "block.lily", "block.sweet_berry", "block.flower")) {
            return 5;
        }
        if (StepMaterial.has(id, "block.wood", "block.bamboo", "block.cherry_wood", "block.chiseled_bookshelf", "block.ladder", "block.hanging_sign")) {
            return 6;
        }
        if (StepMaterial.has(id, "block.metal", "block.copper", "block.chain", "block.anvil", "block.iron", "block.lantern", "block.netherite", "block.heavy_core", "block.vault")) {
            return 7;
        }
        if (StepMaterial.has(id, "block.wool", "block.cloth", "block.carpet", "block.sponge", "block.slime", "block.honey", "block.cobweb", "block.candle")) {
            return 8;
        }
        if (StepMaterial.has(id, "block.nether", "block.netherrack", "block.basalt", "block.crimson", "block.warped", "block.shroomlight", "block.bone_block")) {
            return 9;
        }
        if (StepMaterial.has(id, "block.stone", "block.deepslate", "block.tuff", "block.calcite", "block.dripstone", "block.amethyst", "block.glass", "block.coral", "block.ancient_debris", "block.polished", "block.tile", "block.brick", "block.packed_mud", "block.trial_spawner", "block.stem")) {
            return 1;
        }
        return 0;
    }

    public static int color(int material) {
        return material <= 0 || material >= 10 ? 0 : COLOR[material];
    }

    public static boolean sparks(int material) {
        return material == 7 || material == 1;
    }

    public static boolean puffs(int material) {
        return material == 3 || material == 4 || material == 2 || material == 8;
    }

    private static boolean has(String id, String ... parts) {
        for (String part : parts) {
            if (!id.contains(part)) continue;
            return true;
        }
        return false;
    }
}

