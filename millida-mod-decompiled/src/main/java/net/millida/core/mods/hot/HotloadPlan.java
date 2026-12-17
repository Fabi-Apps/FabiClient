/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.mods.hot;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.millida.core.integrity.ForeignPatches;
import net.millida.core.mods.hot.Hotload;
import net.millida.core.mods.hot.JarScan;

public final class HotloadPlan {
    public static final String KEY = "menu.mods.hot.";
    public static final String UNREADABLE = "menu.mods.hot.unreadable";
    public static final String SCHEMA = "menu.mods.hot.schema";
    public static final String ENVIRONMENT = "menu.mods.hot.environment";
    public static final String LOADED = "menu.mods.hot.loaded";
    public static final String DEPENDS = "menu.mods.hot.depends";
    public static final String BREAKS = "menu.mods.hot.breaks";
    public static final String ENTRYPOINTS = "menu.mods.hot.entrypoints";
    public static final String ADAPTER = "menu.mods.hot.adapter";
    public static final String TWEAKER = "menu.mods.hot.tweaker";
    public static final String MIXIN_UNREADABLE = "menu.mods.hot.mixin_unreadable";
    public static final String MIXIN_LOADED = "menu.mods.hot.mixin_loaded";
    public static final String FOREIGN = "menu.mods.hot.foreign";
    public static final String REGISTRY = "menu.mods.hot.registry";
    public static final String STARTUP = "menu.mods.hot.startup";
    public static final String NESTED = "menu.mods.hot.nested";
    public static final String NETWORK = "menu.mods.hot.network";
    public static final String REJOIN = "menu.mods.hot.rejoin";
    public static final String UNSUPPORTED = "menu.mods.hot.unsupported";
    public static final String UNAVAILABLE = "menu.mods.hot.unavailable";
    public static final String BUSY = "menu.mods.hot.busy";
    public static final String MIXIN_FAILED = "menu.mods.hot.mixin_failed";
    public static final String PARTIAL = "menu.mods.hot.partial";
    static final Set<String> ENTRYPOINT_KEYS = new HashSet<String>(Arrays.asList("main", "client", "modmenu"));
    static final String REGISTRY_OWNER = "net/minecraft/core/Registry";
    static final String BUILT_IN_REGISTRIES = "net/minecraft/core/registries/BuiltInRegistries";
    static final Set<String> REGISTERING_OWNERS = new HashSet<String>(Arrays.asList("net/minecraft/core/Registry", "net/minecraft/world/item/Items", "net/minecraft/world/level/block/Blocks", "net/minecraft/world/entity/EntityType", "net/minecraft/world/level/block/entity/BlockEntityType", "net/minecraft/world/item/CreativeModeTabs", "net/minecraft/sounds/SoundEvents"));
    static final List<String> REGISTERING_CLASS_PREFIXES = Arrays.asList("net/neoforged/neoforge/registries/DeferredRegister", "dev/architectury/registry/registries/DeferredRegister", "dev/architectury/registry/registries/RegistrarManager", "net/fabricmc/fabric/api/object/builder/", "net/fabricmc/fabric/api/itemgroup/", "net/fabricmc/fabric/api/event/registry/FabricRegistryBuilder");
    static final String CLIENT_LIFECYCLE = "net/fabricmc/fabric/api/client/event/lifecycle/v1/ClientLifecycleEvents";
    static final String SERVER_LIFECYCLE = "net/fabricmc/fabric/api/event/lifecycle/v1/ServerLifecycleEvents";
    static final String PAYLOAD_TYPES = "net/fabricmc/fabric/api/networking/v1/PayloadTypeRegistry";

    private HotloadPlan() {
    }

    public static Hotload.Verdict decide(JarScan scan, Game game) {
        if (scan == null || !scan.readable || scan.classUnreadable) {
            return Hotload.Verdict.no(UNREADABLE);
        }
        if (scan.schemaVersion != 1) {
            return Hotload.Verdict.no(SCHEMA);
        }
        if (!"client".equals(scan.environment)) {
            return Hotload.Verdict.no(ENVIRONMENT);
        }
        if (game.modLoaded(scan.id) || HotloadPlan.anyLoaded(scan.provides, game)) {
            return Hotload.Verdict.no(LOADED);
        }
        for (Map.Entry<String, List<String>> dependency : scan.depends.entrySet()) {
            if (game.satisfies(dependency.getKey(), dependency.getValue())) continue;
            return Hotload.Verdict.no(DEPENDS);
        }
        for (Map.Entry<String, List<String>> broken : scan.breaks.entrySet()) {
            if (!game.modLoaded(broken.getKey()) || !game.satisfies(broken.getKey(), broken.getValue())) continue;
            return Hotload.Verdict.no(BREAKS);
        }
        if (game.refusedByLoaded(scan.id, scan.version)) {
            return Hotload.Verdict.no(BREAKS);
        }
        if (!ENTRYPOINT_KEYS.containsAll(scan.entrypoints.keySet())) {
            return Hotload.Verdict.no(ENTRYPOINTS);
        }
        if (!scan.languageAdapters.isEmpty() || !HotloadPlan.adaptersPresent(scan, game)) {
            return Hotload.Verdict.no(ADAPTER);
        }
        if (scan.classTweaker) {
            return Hotload.Verdict.no(TWEAKER);
        }
        if (scan.mixinUnreadable) {
            return Hotload.Verdict.no(MIXIN_UNREADABLE);
        }
        if (!ForeignPatches.touched(scan.mixinTargets).isEmpty()) {
            return Hotload.Verdict.no(FOREIGN);
        }
        for (String target : scan.mixinTargets) {
            if (!game.classLoaded(target)) continue;
            return Hotload.Verdict.no(MIXIN_LOADED);
        }
        if (HotloadPlan.registers(scan)) {
            return Hotload.Verdict.no(REGISTRY);
        }
        if (scan.fields.contains("net/fabricmc/fabric/api/client/event/lifecycle/v1/ClientLifecycleEvents.CLIENT_STARTED")) {
            return Hotload.Verdict.no(STARTUP);
        }
        for (JarScan.Nested jar : scan.nested) {
            if (HotloadPlan.nestedFits(jar, game)) continue;
            return Hotload.Verdict.no(NESTED);
        }
        if (scan.classes.contains(PAYLOAD_TYPES) && game.place() == Place.SERVER) {
            return Hotload.Verdict.no(NETWORK);
        }
        if (scan.classes.contains(SERVER_LIFECYCLE) && game.place() == Place.SINGLEPLAYER) {
            return new Hotload.Verdict(true, REJOIN);
        }
        return Hotload.Verdict.yes();
    }

    public static List<String> foreignTargets(JarScan scan) {
        return scan == null ? Collections.emptyList() : ForeignPatches.touched(scan.mixinTargets);
    }

    private static boolean anyLoaded(List<String> ids, Game game) {
        for (String id : ids) {
            if (!game.modLoaded(id)) continue;
            return true;
        }
        return false;
    }

    private static boolean adaptersPresent(JarScan scan, Game game) {
        for (Set<String> adapters : scan.entrypoints.values()) {
            for (String adapter : adapters) {
                if (game.adapter(adapter)) continue;
                return false;
            }
        }
        return true;
    }

    static boolean registers(JarScan scan) {
        for (String method : scan.methods) {
            int dot;
            if (!method.startsWith("register", (dot = method.lastIndexOf(46)) + 1) || !REGISTERING_OWNERS.contains(method.substring(0, dot))) continue;
            return true;
        }
        for (String type : scan.classes) {
            for (String prefix : REGISTERING_CLASS_PREFIXES) {
                if (!type.startsWith(prefix)) continue;
                return true;
            }
        }
        return scan.dataBeyondTags;
    }

    private static boolean nestedFits(JarScan.Nested jar, Game game) {
        if (jar.id == null) {
            return !jar.active;
        }
        if (game.modLoaded(jar.id)) {
            String present = game.version(jar.id);
            return present != null && present.equals(jar.version);
        }
        return !jar.active;
    }

    public static interface Game {
        public boolean modLoaded(String var1);

        public boolean satisfies(String var1, List<String> var2);

        public String version(String var1);

        public boolean refusedByLoaded(String var1, String var2);

        public boolean adapter(String var1);

        public boolean classLoaded(String var1);

        public Place place();
    }

    public static enum Place {
        MENU,
        SINGLEPLAYER,
        SERVER;

    }
}

