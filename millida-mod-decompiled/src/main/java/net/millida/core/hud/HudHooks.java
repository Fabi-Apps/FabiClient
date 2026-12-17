/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.io.File;
import java.util.concurrent.Callable;
import java.util.function.IntSupplier;
import net.millida.core.MillidaSettings;
import net.millida.core.combat.CombatFeed;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.hosting.HostingPanel;
import net.millida.core.hud.FeatureControl;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudRegistry;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.ServerPolicy;
import net.millida.core.hud.cloud.CloudConfigs;
import net.millida.core.hud.visual.scene.WorldMemory;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.party.PartyFeed;
import net.millida.core.platform.ModLogger;
import net.millida.core.zoom.Zoom;

public final class HudHooks {
    private static volatile Hud hud;
    private static volatile ModLogger logger;
    private static volatile Sources sources;
    private static volatile FeatureControl.Link featureLink;
    public static final int NO_KEY = Integer.MIN_VALUE;
    private static volatile IntSupplier menuKey;
    private static volatile Runnable menuLook;
    private static volatile Runnable chatOpener;

    public static void sources(Sources value) {
        sources = value;
    }

    public static Sources sources() {
        return sources;
    }

    public static void menuKey(IntSupplier value) {
        menuKey = value;
    }

    public static int menuKey() {
        IntSupplier source = menuKey;
        return source == null ? Integer.MIN_VALUE : source.getAsInt();
    }

    public static void menuLook(Runnable value) {
        menuLook = value;
    }

    public static Runnable menuLook() {
        return menuLook;
    }

    public static void chatOpener(Runnable value) {
        chatOpener = value;
    }

    public static boolean openChat() {
        Runnable opener = chatOpener;
        if (opener == null) {
            return false;
        }
        opener.run();
        return true;
    }

    private HudHooks() {
    }

    public static void start(MillidaSettings settings, Runnable saver, ModLogger log) {
        Hud created = new Hud(HudRegistry.builtIn(), settings.hud());
        created.saver(saver);
        logger = log;
        hud = created;
        Zoom.client().gate(new ZoomGate(created));
    }

    public static Hud hud() {
        return hud;
    }

    public static boolean started() {
        return hud != null;
    }

    public static ModLogger logger() {
        return logger;
    }

    public static boolean active(String moduleId) {
        Hud current = hud;
        return current != null && current.active(moduleId);
    }

    public static boolean partActive(String moduleId, String part) {
        Hud current = hud;
        return current != null && current.partActive(moduleId, part);
    }

    public static boolean plusFor(HudModule module) {
        Hud current = hud;
        return current != null && current.plus(module);
    }

    public static long promoLeft() {
        Hud current = hud;
        return current == null ? -1L : current.promoLeft();
    }

    public static boolean realPlus() {
        Hud current = hud;
        return current != null && current.realPlus();
    }

    public static boolean plus() {
        Hud current = hud;
        return current != null && current.plus();
    }

    public static ModuleState state(String moduleId) {
        Hud current = hud;
        return current == null ? null : current.state(moduleId);
    }

    public static int integer(String moduleId, String option, int fallback) {
        ModuleState state = HudHooks.state(moduleId);
        return state == null ? fallback : state.integer(option);
    }

    public static boolean bool(String moduleId, String option) {
        ModuleState state = HudHooks.state(moduleId);
        return state != null && state.bool(option);
    }

    public static void provide(String ... capabilities) {
        Hud current = hud;
        if (current == null) {
            return;
        }
        for (String capability : capabilities) {
            current.provide(capability);
        }
    }

    public static Callable<Boolean> whenProvided(final String capability) {
        return new Callable<Boolean>(){

            @Override
            public Boolean call() {
                Hud current = hud;
                return current != null && current.provided(capability);
            }
        };
    }

    public static void keys(String space, Hud.KeyInput input) {
        Hud current = hud;
        if (current != null) {
            current.keys(space, input);
        }
    }

    public static boolean channel(String json) {
        if (json == null) {
            return false;
        }
        JsonValue root = Json.parse(json);
        CombatFeed.server(root, System.currentTimeMillis());
        Hud current = hud;
        if (current == null) {
            return false;
        }
        boolean taken = current.policy().accept(root);
        if (taken && logger != null) {
            logger.info(HudHooks.policyLine(current.policy()));
        }
        return taken;
    }

    public static void featureControl(FeatureControl.Link link) {
        featureLink = link;
    }

    public static void featureControlTick(long now) {
        block4: {
            Hud current = hud;
            FeatureControl.Link link = featureLink;
            if (current == null || link == null) {
                return;
            }
            try {
                if (current.featureControl().tick(link, now) && logger != null) {
                    logger.info("Millida: liteapi:feature-control asked the server about " + current.featureControl().features().size() + " features");
                }
            }
            catch (RuntimeException failed) {
                ModLogger log = logger;
                if (log == null) break block4;
                log.warn("Millida: liteapi:feature-control request was not sent: " + failed);
            }
        }
    }

    public static void featureControlReceived(byte[] body) {
        Hud current = hud;
        if (current == null) {
            return;
        }
        FeatureControl.Outcome outcome = current.featureControl().received(body);
        ModLogger log = logger;
        if (log == null) {
            return;
        }
        if (outcome == FeatureControl.Outcome.BLOCKLIST) {
            log.info("Millida: liteapi:feature-control hides HUD modules: " + FeatureControl.listed(current.policy().hidden()));
        } else if (outcome == FeatureControl.Outcome.ERROR || outcome == FeatureControl.Outcome.RETRY) {
            log.warn("Millida: liteapi:feature-control refused the check: " + current.featureControl().lastError());
        } else if (outcome == FeatureControl.Outcome.MALFORMED) {
            log.warn("Millida: liteapi:feature-control sent an unreadable answer");
        } else if (outcome == FeatureControl.Outcome.STALE) {
            log.warn("Millida: liteapi:feature-control answered a request the mod no longer waits for");
        }
    }

    static String policyLine(ServerPolicy policy) {
        return "Millida: server policy for HUD modules: " + FeatureControl.listed(policy.disabled()) + (policy.disableAll() ? " (all off)" : "");
    }

    public static void leftServer() {
        WorldMemory.leaving();
        CombatFeed.reset();
        Hud current = hud;
        if (current != null) {
            current.leftServer();
        }
    }

    public static interface Sources {
        public FriendsFeed friends();

        public CloudConfigs clouds();

        default public PartyFeed party() {
            return null;
        }

        default public HostingPanel hosting() {
            return null;
        }

        default public String loaderName() {
            return null;
        }

        default public int rubies() {
            return -1;
        }

        default public int shards() {
            return -1;
        }

        default public void refreshWallet() {
        }

        default public String serverAddress() {
            return null;
        }

        default public String gameVersion() {
            return null;
        }

        default public File gameDir() {
            return null;
        }

        default public String worldFolder() {
            return null;
        }

        default public boolean quitGame() {
            return false;
        }
    }

    static final class ZoomGate
    implements Zoom.Gate {
        private final Hud hud;

        ZoomGate(Hud hud) {
            this.hud = hud;
        }

        @Override
        public boolean enabled() {
            return this.hud.active("zoom");
        }

        @Override
        public double divisor() {
            return this.hud.state("zoom").integer("divisor");
        }

        @Override
        public boolean smooth() {
            return this.hud.state("zoom").bool("smooth");
        }

        @Override
        public boolean scroll() {
            return this.hud.state("zoom").bool("scroll");
        }

        @Override
        public boolean cinematic() {
            return this.hud.state("zoom").bool("cinematic");
        }

        @Override
        public int cinematicSpeed() {
            return this.hud.state("zoom").integer("cinematicSpeed");
        }

        @Override
        public double fov() {
            return this.hud.active("fov_changer") ? (double)this.hud.state("fov_changer").integer("fov") / 100.0 : 1.0;
        }

        @Override
        public double mouse() {
            return this.hud.active("tape_mouse") ? (double)this.hud.state("tape_mouse").integer("sensitivity") / 100.0 : 1.0;
        }

        @Override
        public double fovEffects() {
            return this.hud.active("fov_dynamic") ? (double)this.hud.state("fov_dynamic").integer("strength") / 100.0 : 1.0;
        }
    }
}

