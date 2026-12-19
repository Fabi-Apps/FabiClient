/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 */
package net.millida.mod.ui;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileAttribute;
import java.util.Map;
import java.util.TreeMap;
import net.millida.core.menu.HardwareProfile;
import net.millida.core.menu.SettingsSyncLogic;
import net.minecraft.class_310;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

final class SettingsSync {
    private static boolean started;

    private SettingsSync() {
    }

    private static boolean enabled() {
        return !"off".equalsIgnoreCase(System.getProperty("millida.sync", "on"));
    }

    private static Path sharedFile() {
        String chosen = System.getProperty("millida.sync.file");
        return chosen != null && !chosen.isEmpty() ? Paths.get(chosen, new String[0]) : Paths.get(System.getProperty("user.home", "."), ".millida", "settings-sync.txt");
    }

    static void profileApplied(HardwareProfile profile) {
        if (!SettingsSync.enabled()) {
            return;
        }
        try {
            Path file = SettingsSync.sharedFile().resolveSibling("hardware-profile.txt");
            Files.createDirectories(file.getParent(), new FileAttribute[0]);
            Files.write(file, ("profile=" + (profile.tier == 0 ? "weak" : (profile.tier == 2 ? "strong" : "middle")) + "\nheapMb=" + profile.heapMb + "\nrenderDistance=" + profile.renderDistance + "\nmaxFps=" + profile.maxFps + "\n").getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
        }
        catch (IOException | RuntimeException exception) {
            // empty catch block
        }
    }

    static void start(class_310 game) {
        if (started || !SettingsSync.enabled()) {
            return;
        }
        started = true;
        SettingsSync.sync(game, true);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> SettingsSync.sync(game, false), "FabiClient settings sync"));
    }

    private static void sync(class_310 game, boolean apply) {
        try {
            Path options = game.field_1697.toPath().resolve("options.txt");
            Path state = game.field_1697.toPath().resolve("millida-sync-state.txt");
            Path shared = SettingsSync.sharedFile();
            if (!Files.isRegularFile(options, new LinkOption[0])) {
                return;
            }
            String optionsText = new String(Files.readAllBytes(options), StandardCharsets.UTF_8);
            Map<String, String> local = SettingsSyncLogic.parseOptions(optionsText);
            TreeMap<String, String> seen = new TreeMap<String, String>();
            if (Files.isRegularFile(state, new LinkOption[0])) {
                for (Map.Entry<String, SettingsSyncLogic.Entry> each : SettingsSyncLogic.read(new String(Files.readAllBytes(state), StandardCharsets.UTF_8)).entrySet()) {
                    seen.put(each.getKey(), each.getValue().value);
                }
            }
            TreeMap<String, SettingsSyncLogic.Entry> layer = Files.isRegularFile(shared, new LinkOption[0]) ? (TreeMap<String, SettingsSyncLogic.Entry>)SettingsSyncLogic.read(new String(Files.readAllBytes(shared), StandardCharsets.UTF_8)) : new TreeMap<String, SettingsSyncLogic.Entry>();
            SettingsSyncLogic.Result result = SettingsSyncLogic.merge(local, layer, seen, System.currentTimeMillis());
            if (apply) {
                result.toApply.putAll(SettingsSyncLogic.quietChanges(local));
            }
            if (apply && !result.toApply.isEmpty()) {
                Files.write(options, SettingsSyncLogic.patchOptions(optionsText, result.toApply).getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
                game.execute(() -> game.field_1690.method_1636());
            } else if (!apply) {
                result.toApply.keySet().forEach(result.seen::remove);
            }
            Files.createDirectories(shared.getParent(), new FileAttribute[0]);
            Files.write(shared, SettingsSyncLogic.write(result.shared).getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
            TreeMap<String, SettingsSyncLogic.Entry> memory = new TreeMap<String, SettingsSyncLogic.Entry>();
            for (Map.Entry<String, String> each : result.seen.entrySet()) {
                memory.put(each.getKey(), new SettingsSyncLogic.Entry(each.getValue(), 0L));
            }
            Files.write(state, SettingsSyncLogic.write(memory).getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
        }
        catch (IOException | RuntimeException exception) {
            // empty catch block
        }
    }
}

