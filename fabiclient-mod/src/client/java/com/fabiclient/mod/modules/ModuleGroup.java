package com.fabiclient.mod.modules;

public enum ModuleGroup {
    VISUALS("visuals", "Visuales"),
    HUD("hud", "HUD"),
    COMBAT("combat", "Combate"),
    PLAYER("player", "Jugador"),
    WORLD("world", "Mundo"),
    UTILITY("utility", "Utilidades");

    private final String id;
    private final String fallbackLabel;

    ModuleGroup(String id, String fallbackLabel) {
        this.id = id;
        this.fallbackLabel = fallbackLabel;
    }

    public String id() { return id; }
    public String fallbackLabel() { return fallbackLabel; }
}
