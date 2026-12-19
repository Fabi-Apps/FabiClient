/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 */
package net.millida.mod.actions;

import java.io.File;
import java.util.Collections;
import java.util.Map;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.actions.ActionsOptions;
import net.millida.core.hud.visual.actions.ActionsPackStore;
import net.millida.core.i18n.Lang;
import net.millida.mod.actions.compat.Client;
import net.millida.mod.actions.compat.Mc;
import net.millida.mod.actions.molang.PackSettings;
import net.millida.mod.actions.viewmodel.config.ConfigManager;
import net.minecraft.class_2561;
import net.minecraft.class_310;

public final class ActionsSwitch {
    private static final int REPORT_TICKS = 10;
    private static ActionsPackStore store;
    private static volatile boolean live;
    private static boolean decided;
    private static boolean wantedBefore;
    private static ActionsPackStore.State reported;
    private static int reportClock;
    private static volatile Map<String, String> values;
    private static String experience;
    private static boolean reloadWanted;

    private ActionsSwitch() {
    }

    public static boolean live() {
        ActionsSwitch.decide();
        return live;
    }

    public static Map<String, String> values() {
        return values;
    }

    static synchronized ActionsPackStore store() {
        if (store == null) {
            store = new ActionsPackStore(new File(new File(class_310.method_1551().field_1697, "millida"), "actions"), "FabiClient-Mod");
        }
        return store;
    }

    private static boolean wanted() {
        return HudHooks.active("living_animations");
    }

    private static synchronized void decide() {
        if (!decided && HudHooks.started()) {
            decided = true;
            wantedBefore = live = ActionsSwitch.wanted() && ActionsSwitch.store().ready();
            ActionsSwitch.sync();
        }
    }

    public static void tick(class_310 client) {
        boolean next;
        ActionsSwitch.decide();
        boolean wanted = ActionsSwitch.wanted();
        ActionsPackStore pack = ActionsSwitch.store();
        if (wanted && !wantedBefore) {
            pack.request();
        }
        wantedBefore = wanted;
        boolean bl = next = wanted && pack.ready();
        if (wanted) {
            ActionsSwitch.report(client, pack);
        }
        if ((next != live || (reloadWanted |= ActionsSwitch.sync() && live)) && !Client.loading(client)) {
            live = next;
            reloadWanted = false;
            PackSettings.invalidate();
            client.method_1521();
        }
    }

    private static boolean sync() {
        ModuleState state = HudHooks.state("living_animations");
        if (state == null) {
            return false;
        }
        Map<String, String> fresh = ActionsOptions.packValues(state);
        if (!fresh.equals(values)) {
            values = Collections.unmodifiableMap(fresh);
            for (Map.Entry<String, String> entry : fresh.entrySet()) {
                PackSettings.set(entry.getKey(), entry.getValue());
            }
        }
        ConfigManager.apply(ActionsOptions.handValues(state));
        String now = fresh.get("experience");
        boolean changed = !experience.isEmpty() && !experience.equals(now);
        experience = now == null ? "" : now;
        return changed;
    }

    private static void report(class_310 client, ActionsPackStore pack) {
        ActionsPackStore.State state = pack.state();
        if (client.field_1724 == null) {
            return;
        }
        if (state == ActionsPackStore.State.DOWNLOADING) {
            if (reportClock++ % 10 == 0) {
                Mc.overlay(client.field_1724, (class_2561)class_2561.method_43470((String)Lang.tr("actions.downloading", Math.round(pack.progress() * 100.0f))));
            }
        } else if (state != reported && reported == ActionsPackStore.State.DOWNLOADING) {
            Mc.overlay(client.field_1724, (class_2561)class_2561.method_43470((String)Lang.tr(state == ActionsPackStore.State.READY ? "actions.ready" : "actions.failed")));
        }
        reported = state;
    }

    static {
        values = Collections.emptyMap();
        experience = "";
    }
}

