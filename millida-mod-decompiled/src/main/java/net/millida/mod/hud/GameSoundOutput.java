/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1109
 *  net.minecraft.class_1113
 *  net.minecraft.class_2338
 *  net.minecraft.class_2498
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3414
 *  net.minecraft.class_3417
 *  net.minecraft.class_3419
 *  net.minecraft.class_638
 */
package net.millida.mod.hud;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.millida.core.sound.AmbientSounds;
import net.millida.core.sound.GameSounds;
import net.millida.core.sound.StepSounds;
import net.millida.mod.compat.Compat;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_2338;
import net.minecraft.class_2498;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_638;

public final class GameSoundOutput
implements GameSounds.Output,
StepSounds.Output,
AmbientSounds.Output {
    private static final int KEPT_IDS = 2048;
    private static final Map<class_3414, String> IDS = new IdentityHashMap<class_3414, String>();
    private final Map<String, class_3414> events = new HashMap<String, class_3414>();

    private GameSoundOutput() {
    }

    public static void install() {
        GameSoundOutput output = new GameSoundOutput();
        GameSounds.output(output);
        StepSounds.output(output);
        AmbientSounds.output(output);
    }

    @Override
    public void play(String event, float volume, float pitch) {
        class_310 client = class_310.method_1551();
        if (client == null || client.method_1483() == null) {
            return;
        }
        class_3414 sound = this.events.get(event);
        if (sound == null) {
            sound = class_3414.method_47908((class_2960)Compat.id("millida", event));
            this.events.put(event, sound);
        }
        client.method_1483().method_4873((class_1113)class_1109.method_4757((class_3414)sound, (float)pitch, (float)volume));
    }

    @Override
    public void play(String id, double x, double y, double z, float volume, float pitch) {
        String path;
        class_638 level = class_310.method_1551().field_1687;
        if (level == null) {
            return;
        }
        int colon = id.indexOf(58);
        String space = colon < 0 ? "minecraft" : id.substring(0, colon);
        String key = space + ":" + (path = colon < 0 ? id : id.substring(colon + 1));
        class_3414 sound = this.events.get(key);
        if (sound == null) {
            sound = class_3414.method_47908((class_2960)Compat.id(space, path));
            this.events.put(key, sound);
        }
        level.method_8486(x, y, z, sound, class_3419.field_15256, volume, pitch, false);
    }

    public static String id(class_3414 sound) {
        String id = IDS.get(sound);
        if (id == null) {
            id = sound.comp_3319().toString();
            if (IDS.size() < 2048) {
                IDS.put(sound, id);
            }
        }
        return id;
    }

    @Override
    public void step(int part, int blockX, int blockY, int blockZ, double x, double y, double z, float volume, float pitch, boolean own) {
        class_3414 sound;
        class_638 level = class_310.method_1551().field_1687;
        if (level == null) {
            return;
        }
        float loud = volume;
        float tone = pitch;
        if (part == 3) {
            sound = class_3417.field_14998;
        } else {
            class_2498 type = level.method_8320(new class_2338(blockX, blockY, blockZ)).method_26231();
            class_3414 class_34142 = part == 2 ? type.method_10593() : (part == 1 ? type.method_10596() : (sound = part == 4 ? type.method_10598() : type.method_10594()));
            if (own) {
                loud *= type.method_10597();
                tone *= type.method_10599();
            }
        }
        level.method_8486(x, y, z, sound, class_3419.field_15248, loud, tone, false);
    }
}

