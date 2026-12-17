/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.sound;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.core.hud.visual.scan.WorldProbe;

public final class SoundMaterial {
    public static final int NONE = 0;
    public static final int STONE = 1;
    public static final int WOOD = 2;
    public static final int GRASS = 3;
    public static final int SAND = 4;
    public static final int GRAVEL = 5;
    public static final int SNOW = 6;
    public static final int METAL = 7;
    public static final int WOOL = 8;
    public static final int GLASS = 9;
    public static final int MUD = 10;
    public static final int FOLIAGE = 11;
    public static final int LIQUID = 12;
    public static final int COUNT = 13;
    private static final String[] NAMES = new String[]{"none", "stone", "wood", "grass", "sand", "gravel", "snow", "metal", "wool", "glass", "mud", "foliage", "liquid"};
    private static final float[] REFLECT = new float[]{0.0f, 0.93f, 0.82f, 0.55f, 0.5f, 0.6f, 0.25f, 0.96f, 0.2f, 0.94f, 0.45f, 0.3f, 0.0f};
    private static final float[] BRIGHT = new float[]{1.0f, 0.85f, 0.6f, 0.35f, 0.3f, 0.4f, 0.15f, 0.95f, 0.1f, 0.95f, 0.25f, 0.25f, 1.0f};
    private static final float[] BLOCK = new float[]{0.0f, 1.0f, 0.75f, 0.9f, 0.9f, 0.9f, 0.8f, 1.0f, 0.7f, 0.55f, 0.9f, 0.15f, 0.35f};
    private static final String STEP_PREFIX = "block.";
    private static final String STEP_SUFFIX = ".step";
    private static final String[][] EXACT = new String[][]{{"nether_gold_ore", "stone"}, {"packed_mud", "stone"}, {"mud_bricks", "stone"}, {"gilded_blackstone", "stone"}, {"heavy_core", "metal"}, {"vault", "metal"}, {"trial_spawner", "metal"}, {"spawner", "metal"}, {"shroomlight", "mud"}, {"froglight", "mud"}, {"frogspawn", "mud"}, {"cobweb", "wool"}, {"creaking_heart", "wood"}, {"stem", "wood"}, {"spore_blossom", "foliage"}, {"sweet_berry_bush", "foliage"}, {"lily_pad", "foliage"}};
    private static final Object[][] KEYWORDS = new Object[][]{{10, new String[]{"mud", "slime", "honey", "sculk", "wart", "sponge", "fungus"}}, {6, new String[]{"snow"}}, {11, new String[]{"leaves", "leaf", "vine", "lichen", "roots", "sprouts", "crop", "bush", "blossom", "flower", "azalea", "plant"}}, {3, new String[]{"grass", "moss"}}, {2, new String[]{"wood", "plank", "log", "bamboo", "sign", "shelf", "ladder", "scaffold"}}, {7, new String[]{"metal", "iron", "copper", "chain", "anvil", "netherite", "lantern", "gold"}}, {9, new String[]{"glass", "amethyst", "ice", "crystal"}}, {8, new String[]{"wool", "carpet", "cloth"}}, {4, new String[]{"sand", "soul"}}, {5, new String[]{"gravel", "dirt"}}};
    private static final Map<String, Integer> KNOWN = new ConcurrentHashMap<String, Integer>();

    private SoundMaterial() {
    }

    public static String name(int material) {
        return material >= 0 && material < 13 ? NAMES[material] : NAMES[0];
    }

    public static float reflect(int material) {
        return REFLECT[SoundMaterial.index(material)];
    }

    public static float bright(int material) {
        return BRIGHT[SoundMaterial.index(material)];
    }

    public static float block(int material) {
        return BLOCK[SoundMaterial.index(material)];
    }

    public static boolean isStep(String sound) {
        String path = SoundMaterial.path(sound);
        return path.startsWith(STEP_PREFIX) && path.endsWith(STEP_SUFFIX) && path.length() > STEP_PREFIX.length() + STEP_SUFFIX.length();
    }

    public static int of(String stepSound) {
        if (stepSound == null || stepSound.isEmpty()) {
            return 0;
        }
        Integer known = KNOWN.get(stepSound);
        if (known != null) {
            return known;
        }
        int found = SoundMaterial.classify(stepSound);
        KNOWN.put(stepSound, found);
        return found;
    }

    public static int at(WorldProbe probe, int x, int y, int z) {
        int kind = probe.kind(x, y, z);
        if (kind == 0 || kind == 6) {
            return 0;
        }
        if (kind == 2 || kind == 3 || kind == 4) {
            return 12;
        }
        if (kind == 5) {
            return 11;
        }
        if (kind == 7) {
            return 3;
        }
        int material = SoundMaterial.of(probe.stepSound(x, y, z));
        return material == 0 ? 1 : material;
    }

    private static int classify(String sound) {
        String path;
        String name = path = SoundMaterial.path(sound);
        if (SoundMaterial.isStep(sound)) {
            name = path.substring(STEP_PREFIX.length(), path.length() - STEP_SUFFIX.length());
        }
        for (String[] stringArray : EXACT) {
            if (!stringArray[0].equals(name)) continue;
            return SoundMaterial.byName(stringArray[1]);
        }
        for (Object[] objectArray : KEYWORDS) {
            for (String word : (String[])objectArray[1]) {
                if (!name.contains(word)) continue;
                return (Integer)objectArray[0];
            }
        }
        return 1;
    }

    private static int byName(String name) {
        for (int i = 0; i < 13; ++i) {
            if (!NAMES[i].equals(name)) continue;
            return i;
        }
        return 1;
    }

    private static String path(String sound) {
        if (sound == null) {
            return "";
        }
        int colon = sound.indexOf(58);
        return colon < 0 ? sound : sound.substring(colon + 1);
    }

    private static int index(int material) {
        return material >= 0 && material < 13 ? material : 0;
    }
}

