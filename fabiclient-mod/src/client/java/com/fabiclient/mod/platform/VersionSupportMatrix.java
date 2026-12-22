package com.fabiclient.mod.platform;

import java.util.List;

/**
 * Canonical support matrix for FabiClient Mod from Minecraft 1.7.10 through 26.4.1.
 */
public final class VersionSupportMatrix {

    public enum Era {
        LEGACY,     // 1.7.10 - 1.12.2 (Java 8, LWJGL 2, essential modules)
        MODERN,     // 1.16.5 - 1.21.11 (Java 17/21, LWJGL 3, full 176 modules + 4 menus)
        ERA_26X     // 26.1 - 26.4.1 (Java 25, official Mojang mappings, full 176 modules + 4 menus)
    }

    public record Target(String mcVersion, Era era, int javaMajor, List<String> loaders, boolean fullFeatureSet) {}

    public static final List<Target> KEY_TARGETS = List.of(
        // Fase 1 — base moderna actual (Fabric/Quilt universal JAR)
        new Target("1.21.11", Era.MODERN, 21, List.of("fabric", "quilt"), true),
        new Target("1.21.4", Era.MODERN, 21, List.of("fabric", "quilt"), true),
        new Target("1.21.1", Era.MODERN, 21, List.of("fabric", "quilt"), true),
        // Fase 2 — era 26.x (Java 25)
        new Target("26.4.1", Era.ERA_26X, 25, List.of("fabric", "quilt", "neoforge"), true),
        // Fase 3 — intermedias + NeoForge / Forge
        new Target("1.20.4", Era.MODERN, 17, List.of("fabric", "quilt", "neoforge"), true),
        new Target("1.20.1", Era.MODERN, 17, List.of("fabric", "quilt", "forge"), true),
        new Target("1.19.4", Era.MODERN, 17, List.of("fabric", "quilt", "forge"), true),
        new Target("1.18.2", Era.MODERN, 17, List.of("fabric", "quilt", "forge"), true),
        new Target("1.16.5", Era.MODERN, 17, List.of("fabric", "quilt", "forge"), true),
        // Fase 4 — legacy (Java 8, módulos esenciales)
        new Target("1.12.2", Era.LEGACY, 8, List.of("legacy-fabric", "forge"), false),
        new Target("1.8.9", Era.LEGACY, 8, List.of("legacy-fabric", "forge"), false),
        new Target("1.7.10", Era.LEGACY, 8, List.of("legacy-fabric", "forge"), false)
    );

    private VersionSupportMatrix() {}
}
