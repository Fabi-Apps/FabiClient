/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 */
package net.millida.mod.actions.settings;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.millida.mod.actions.bedrock.AnimationLookup;
import net.millida.mod.actions.molang.PackSettings;
import net.minecraft.class_2960;
import net.minecraft.class_310;

public final class Experience {
    public static final String SETTING = "experience";
    public static final String FULL = "full";
    public static final String VANILLA = "vanilla";
    public static final List<String> OPTIONS = List.of("full", "vanilla");
    private static final String DEFAULT_LAYERS = "vanilla";
    private static final String PREFIX = "experience/";
    private static final Map<class_2960, class_2960> RESOLVED = new HashMap<class_2960, class_2960>();
    private static int seenGeneration = -1;
    private static String seenExperience = "";

    private Experience() {
    }

    public static String current() {
        String v = PackSettings.value(SETTING);
        return OPTIONS.contains(v) ? v : FULL;
    }

    public static synchronized class_2960 resolve(class_2960 file) {
        String exp = Experience.current();
        int generation = AnimationLookup.generation();
        if (generation != seenGeneration || !exp.equals(seenExperience)) {
            seenGeneration = generation;
            seenExperience = exp;
            RESOLVED.clear();
        }
        return !"vanilla".equals(exp) && "ans".equals(file.method_12836()) ? RESOLVED.computeIfAbsent(file, f -> {
            class_2960 alt = f.method_45136(PREFIX + exp + "/" + f.method_12832());
            return class_310.method_1551().method_1478().method_14486(alt).isPresent() ? alt : f;
        }) : file;
    }
}

