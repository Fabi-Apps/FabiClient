/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.exceptions.CommandSyntaxException
 *  net.minecraft.class_2246
 *  net.minecraft.class_2259
 *  net.minecraft.class_2680
 *  net.minecraft.class_310
 *  net.minecraft.class_7225
 *  net.minecraft.class_7923
 */
package net.millida.mod.ui;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.scene.BlockScene;
import net.millida.core.platform.ModLogger;
import net.millida.mod.ui.SceneMesher;
import net.minecraft.class_2246;
import net.minecraft.class_2259;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_7225;
import net.minecraft.class_7923;

final class SceneJob {
    final BlockScene scene;
    final Object key;
    private volatile boolean done;
    private volatile Throwable error;
    private volatile SceneMesher.Meshes meshes;

    private SceneJob(BlockScene scene, Object key) {
        this.scene = scene;
        this.key = key;
    }

    static Object modelKey() {
        return class_310.method_1551().method_1541().method_3349(class_2246.field_10340.method_9564());
    }

    static SceneJob start(BlockScene scene, Object key) {
        SceneJob job = new SceneJob(scene, key);
        Thread thread = new Thread(job::run, "FabiClient menu scene mesher");
        thread.setDaemon(true);
        thread.setPriority(Math.max(1, 3));
        thread.start();
        return job;
    }

    boolean done() {
        return this.done;
    }

    Throwable error() {
        return this.error;
    }

    SceneMesher.Meshes meshes() {
        return this.meshes;
    }

    private void run() {
        try {
            this.meshes = SceneMesher.build(this.scene, SceneJob.resolve(this.scene));
        }
        catch (Throwable broken) {
            this.error = broken;
        }
        finally {
            this.done = true;
        }
    }

    static class_2680[] resolve(BlockScene scene) {
        class_2680[] states = new class_2680[scene.paletteSize()];
        ArrayList<String> missing = new ArrayList<String>();
        for (int i = 0; i < states.length; ++i) {
            String state = scene.state(i);
            try {
                states[i] = class_2259.method_41957((class_7225)class_7923.field_41175, (String)state, (boolean)false).comp_622();
                continue;
            }
            catch (CommandSyntaxException unknown) {
                states[i] = class_2246.field_10124.method_9564();
                missing.add(state);
            }
        }
        ModLogger log = HudHooks.logger();
        if (!missing.isEmpty() && log != null) {
            log.warn("Menu block scene left out blocks this game version does not know: " + String.valueOf(missing));
        }
        return states;
    }
}

