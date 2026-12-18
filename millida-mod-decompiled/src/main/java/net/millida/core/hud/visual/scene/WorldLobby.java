/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import java.util.HashSet;
import net.millida.core.hud.visual.scene.BlockScene;
import net.millida.core.hud.visual.scene.BlockSceneBuilder;
import net.millida.core.hud.visual.scene.Lobby;
import net.millida.core.hud.visual.scene.SceneShot;
import net.millida.core.hud.visual.scene.SceneSupport;
import net.millida.core.hud.visual.scene.WorldShots;
import net.millida.core.hud.visual.scene.WorldSnapshot;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

final class WorldLobby
extends Lobby {
    static final float SWAY = 0.25f;
    static final float DRIFT_SPEED = 0.05f;
    static final float FOG_START = 30.0f;
    static final float FOG_END = 62.0f;
    static final float FAR = 160.0f;
    private static final String[][] LIGHTS = new String[][]{{"minecraft:lava", "FF8A3D", "1"}, {"minecraft:magma_block", "FF6A2A", "1"}, {"minecraft:torch", "FFB56B", "1"}, {"minecraft:wall_torch", "FFB56B", "1"}, {"minecraft:lantern", "FFB56B", "1"}, {"minecraft:campfire", "FFA860", "1"}, {"minecraft:soul_torch", "5FE6FF", "1.3"}, {"minecraft:soul_wall_torch", "5FE6FF", "1.3"}, {"minecraft:soul_lantern", "5FE6FF", "1.3"}, {"minecraft:soul_campfire", "5FE6FF", "1.3"}, {"minecraft:soul_fire", "5FE6FF", "1.3"}, {"minecraft:glowstone", "FFD9A0", "1"}, {"minecraft:shroomlight", "FFB060", "1.2"}, {"minecraft:sea_lantern", "C8F0FF", "1"}, {"minecraft:end_rod", "F0E8FF", "1"}, {"minecraft:redstone_torch", "FF3020", "1"}, {"minecraft:redstone_wall_torch", "FF3020", "1"}, {"minecraft:crying_obsidian", "A040FF", "1.3"}, {"minecraft:nether_portal", "A050FF", "1"}, {"minecraft:glow_lichen", "6FF0C0", "1.6"}, {"minecraft:amethyst_cluster", "B070FF", "3"}, {"minecraft:sea_pickle", "9FE8D0", "1"}, {"minecraft:jack_o_lantern", "FFB060", "1"}, {"minecraft:ochre_froglight", "F0E0B0", "1"}};
    private static final String[] GRASSES = new String[]{"short_grass", "grass", "tall_grass", "fern", "large_fern", "dead_bush", "seagrass", "tall_seagrass", "kelp", "kelp_plant", "bush", "firefly_bush", "short_dry_grass", "tall_dry_grass"};
    private static final String[] FLOWERS = new String[]{"dandelion", "poppy", "blue_orchid", "allium", "azure_bluet", "red_tulip", "orange_tulip", "white_tulip", "pink_tulip", "oxeye_daisy", "cornflower", "lily_of_the_valley", "sunflower", "lilac", "rose_bush", "peony", "wither_rose", "torchflower"};
    private static final String[] HANGERS = new String[]{"vine", "weeping_vines", "weeping_vines_plant", "twisting_vines", "twisting_vines_plant", "cave_vines", "cave_vines_plant", "hanging_roots", "pale_hanging_moss"};
    static final float LEAF_SWAY = 0.12f;
    static final float GRASS_SWAY = 0.45f;
    static final float FLOWER_SWAY = 0.35f;
    static final float HANGING_SWAY = 0.3f;
    static final float CANE_SWAY = 0.15f;
    private final WorldShots shots;

    private WorldLobby(BlockScene scene, WorldShots shots) {
        super(scene);
        this.shots = shots;
    }

    static Lobby of(WorldSnapshot world) {
        if (world == null || world.solidCount() < 200) {
            return null;
        }
        WorldShots found = WorldShots.find(world);
        if (found == null) {
            return null;
        }
        return new WorldLobby(WorldLobby.scene(world), found);
    }

    /*
     * WARNING - void declaration
     */
    static BlockScene scene(WorldSnapshot world) {
        int var5_14 = 0;
        BlockSceneBuilder b = new BlockSceneBuilder(world.width, world.height, world.depth);
        for (String[] stringArray : LIGHTS) {
            b.light(stringArray[0], Integer.parseInt(stringArray[1], 16), Float.parseFloat(stringArray[2]));
        }
        for (String paletteId : world.palette) {
            float amount = WorldLobby.sway(paletteId);
            if (!(amount > 0.0f)) continue;
            b.sway(BlockSceneBuilder.block(paletteId), amount);
        }
        for (int y = 0; y < world.height; ++y) {
            for (int z = 0; z < world.depth; ++z) {
                for (int x = 0; x < world.width; ++x) {
                    int n = world.cell(x, y, z);
                    if (n == 0) continue;
                    b.set(x, y, z, world.palette[n]);
                }
            }
        }
        BlockScene scene = b.build(WorldLobby.look(world));
        scene.tints((int[])world.tints.clone());
        HashSet<String> fluids = new HashSet<String>();
        for (int id = 1; id < world.palette.length; ++id) {
            if (!world.has(id, 2)) continue;
            fluids.add(world.palette[id]);
        }
        boolean[] wet = new boolean[scene.paletteSize()];
        boolean bl = false;
        while (var5_14 < wet.length) {
            wet[var5_14] = fluids.contains(scene.state((int)var5_14));
            ++var5_14;
        }
        scene.wet(wet);
        return scene;
    }

    static float sway(String state) {
        String name = SceneSupport.name(state);
        if (name.endsWith("_leaves")) {
            return 0.12f;
        }
        if (name.equals("sugar_cane") || name.equals("bamboo")) {
            return 0.15f;
        }
        if (WorldLobby.contains(GRASSES, name)) {
            return 0.45f;
        }
        if (WorldLobby.contains(FLOWERS, name)) {
            return 0.35f;
        }
        return WorldLobby.contains(HANGERS, name) ? 0.3f : 0.0f;
    }

    private static boolean contains(String[] names, String name) {
        for (String each : names) {
            if (!each.equals(name)) continue;
            return true;
        }
        return false;
    }

    static BlockScene.Look look(WorldSnapshot world) {
        BlockScene.Look look = new BlockScene.Look();
        look.fogStart = 30.0f;
        look.fogEnd = 62.0f;
        look.far = 160.0f;
        if (world.dimension == 1) {
            look.ambient = new float[]{0.24f, 0.1f, 0.08f};
            look.skyGradient = true;
            look.skyTop = 1573896;
            look.skyHorizon = 6034956;
            look.fogColor = 3803911;
            look.flicker = 0.08f;
            look.bloomThreshold = 0.55f;
            look.bloomStrength = 0.95f;
            look.vignette = 0.45f;
            return look;
        }
        if (world.dimension == 2) {
            look.ambient = new float[]{0.14f, 0.11f, 0.18f};
            look.skyGradient = true;
            look.skyTop = 657426;
            look.skyHorizon = 2760760;
            look.fogColor = 1709092;
            look.stars = 0.6f;
            look.bloomThreshold = 0.6f;
            look.bloomStrength = 0.8f;
            look.vignette = 0.42f;
            return look;
        }
        float angle = world.day * ((float)Math.PI * 2);
        float height = (float)Math.sin(angle);
        float daylight = Math.max(0.0f, Math.min(1.0f, height * 2.0f + 0.35f));
        float dusk = Math.max(0.0f, 1.0f - Math.abs(height) * 4.0f);
        look.openSky = true;
        look.ambient = new float[]{WorldLobby.mix(0.11f, 0.22f, daylight), WorldLobby.mix(0.12f, 0.23f, daylight), WorldLobby.mix(0.18f, 0.28f, daylight)};
        look.skyLight = new float[]{WorldLobby.mix(0.32f, 1.05f, daylight), WorldLobby.mix(0.36f, 0.95f, daylight), WorldLobby.mix(0.52f, 0.85f, daylight)};
        look.skyGradient = true;
        look.skyTop = WorldLobby.blend(725030, 3963080, daylight);
        look.fogColor = look.skyHorizon = WorldLobby.blend(WorldLobby.blend(1712696, 11061488, daylight), 16756858, dusk * 0.8f);
        look.sun = new float[]{(float)Math.cos(angle), Math.max(0.08f, Math.abs(height)), -0.3f};
        look.sunStrength = daylight;
        look.clouds = 0.3f + 0.6f * daylight;
        look.stars = 1.0f - daylight;
        look.flicker = 0.04f;
        look.bloomThreshold = 0.7f;
        look.bloomStrength = WorldLobby.mix(0.85f, 0.55f, daylight);
        look.vignette = 0.32f;
        return look;
    }

    @Override
    float[] frame(SceneShot shot, float seconds) {
        switch (shot) {
            case WORLDS: {
                return WorldLobby.sway(WorldShots.frame(this.shots.shots[0], this.shots.target, 56.0f), seconds, 0.25f);
            }
            case SERVERS: {
                return WorldLobby.sway(WorldShots.frame(this.shots.shots[1], this.shots.target, 56.0f), seconds, 0.25f);
            }
            case OPTIONS: {
                return WorldLobby.sway(WorldShots.frame(this.shots.shots[2], this.shots.target, 56.0f), seconds, 0.25f);
            }
        }
        float[] eye = WorldShots.orbit(this.shots.target, this.shots.title, this.shots.drift * (float)Math.sin(seconds * 0.05f));
        return WorldLobby.sway(WorldShots.frame(eye, this.shots.target, 64.0f), seconds, 0.15f);
    }

    @Override
    float[] intro() {
        return WorldShots.frame(this.shots.intro, this.shots.target, 70.0f);
    }

    @Override
    float[] hub() {
        return (float[])this.shots.hub.clone();
    }

    private static float mix(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static int blend(int a, int b, float t) {
        int r = Math.round(WorldLobby.mix(a >> 16 & 0xFF, b >> 16 & 0xFF, t));
        int g = Math.round(WorldLobby.mix(a >> 8 & 0xFF, b >> 8 & 0xFF, t));
        int bl = Math.round(WorldLobby.mix(a & 0xFF, b & 0xFF, t));
        return r << 16 | g << 8 | bl;
    }
}

