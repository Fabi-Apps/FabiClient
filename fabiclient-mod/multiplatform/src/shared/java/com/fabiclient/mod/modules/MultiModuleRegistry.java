package com.fabiclient.mod.modules;

import com.fabiclient.mod.core.FabiConfig;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class MultiModuleRegistry {
    private final Map<String, MultiModule> byId = new LinkedHashMap<>();

    public MultiModuleRegistry(FabiConfig cfg) {
        reg(cfg, "fps", "FPS", "Muestra tus FPS actuales en pantalla.", ModuleGroup.HUD, true, true, 0.02f, 0.02f)
            .addBool("show_label", "Etiqueta FPS", true)
            .addBool("background", "Fondo cristal", true);

        reg(cfg, "cps", "CPS", "Muestra tus clics por segundo (LMB / RMB).", ModuleGroup.HUD, true, false, 0.02f, 0.06f)
            .addBool("show_right", "Mostrar clic derecho", true)
            .addBool("show_peak", "Mostrar pico CPS", false)
            .addBool("background", "Fondo cristal", true);

        reg(cfg, "ping", "Ping", "Muestra tu latencia al servidor actual.", ModuleGroup.HUD, true, false, 0.02f, 0.10f)
            .addBool("background", "Fondo cristal", true);

        reg(cfg, "coordinates", "Coordenadas", "Muestra posición XYZ y dirección cardinal.", ModuleGroup.HUD, true, true, 0.02f, 0.14f)
            .addBool("show_direction", "Mostrar dirección", true)
            .addBool("background", "Fondo cristal", true);

        reg(cfg, "keystrokes", "Keystrokes", "Teclas WASD, salto y clics en vivo.", ModuleGroup.HUD, true, false, 0.02f, 0.22f)
            .addBool("show_space", "Barra espaciadora", true)
            .addBool("show_clicks", "Botones LMB/RMB", true);

        reg(cfg, "direction", "Brújula / Dirección", "Indicador rápido de orientación cardinal.", ModuleGroup.HUD, true, false, 0.45f, 0.02f)
            .addBool("show_yaw", "Mostrar grados", true);

        reg(cfg, "clock", "Reloj IRL", "Muestra la hora local en formato limpio.", ModuleGroup.HUD, true, false, 0.86f, 0.02f)
            .addBool("seconds", "Mostrar segundos", false)
            .addBool("format_24h", "Formato 24h", true);

        reg(cfg, "server_address", "Servidor", "Muestra la IP del servidor o Un jugador.", ModuleGroup.HUD, true, false, 0.82f, 0.06f)
            .addBool("hide_ip", "Ocultar IP", false);

        reg(cfg, "session_timer", "Tiempo de sesión", "Cronómetro de tiempo jugando en la sesión.", ModuleGroup.HUD, true, false, 0.82f, 0.10f)
            .addBool("background", "Fondo cristal", true);

        reg(cfg, "toggle_sprint", "ToggleSprint", "Mantiene sprint automático y muestra estado.", ModuleGroup.PLAYER, true, true, 0.02f, 0.90f)
            .addBool("show_hud", "Mostrar indicador", true);

        reg(cfg, "zoom", "Zoom", "Acerca la cámara suavemente manteniendo la tecla C.", ModuleGroup.VISUALS, false, true, 0.50f, 0.50f)
            .addInt("factor", "Factor de zoom", 3, 2, 8, 1, "x")
            .addBool("smooth", "Transición suave", true);

        reg(cfg, "fullbright", "Fullbright", "Ilumina cuevas y zonas oscuras automáticamente.", ModuleGroup.VISUALS, false, true, 0.50f, 0.50f)
            .addChoice("strength", "Intensidad", "MAX", List.of("MEDIO", "ALTO", "MAX"));

        reg(cfg, "waypoints", "Waypoints", "Guarda marcadores de posición por mundo.", ModuleGroup.WORLD, true, true, 0.76f, 0.16f)
            .addBool("show_hud_list", "Lista en HUD", true)
            .addInt("max_shown", "Máx. mostrados", 3, 1, 8, 1, "");

        reg(cfg, "streamer_mode", "Modo Streamer", "Oculta coordenadas reales e IP en pantalla.", ModuleGroup.UTILITY, false, false, 0.50f, 0.50f)
            .addBool("mask_coords", "Ocultar XYZ", true)
            .addBool("mask_server", "Ocultar servidor", true);

        reg(cfg, "hud_background", "Estilo HUD", "Personaliza opacidad y borde de módulos.", ModuleGroup.UTILITY, false, true, 0.50f, 0.50f)
            .addInt("alpha", "Opacidad fondo", 72, 10, 100, 10, "%")
            .addBool("accent_border", "Línea de acento", true);

        reg(cfg, "memory_hud", "Memoria RAM", "Muestra el uso real de memoria JVM.", ModuleGroup.HUD, true, false, 0.82f, 0.14f)
            .addBool("show_percent", "Mostrar porcentaje", true)
            .addBool("background", "Fondo cristal", true);

        reg(cfg, "speed_hud", "Velocidad (BPS)", "Calcula tus bloques por segundo reales.", ModuleGroup.HUD, true, false, 0.02f, 0.18f)
            .addBool("background", "Fondo cristal", true);

        reg(cfg, "portal_coords", "Coords Portal", "Convierte tu posición entre Overworld y Nether.", ModuleGroup.WORLD, true, false, 0.02f, 0.56f)
            .addBool("background", "Fondo cristal", true);

        reg(cfg, "custom_crosshair", "Mira Personalizada", "Reemplaza el centro por una mira limpia.", ModuleGroup.VISUALS, false, false, 0.50f, 0.50f)
            .addChoice("style", "Estilo", "CRUZ", List.of("CRUZ", "PUNTO", "CRUZ+PUNTO"))
            .addInt("size", "Tamaño", 4, 2, 10, 1, "px")
            .addInt("gap", "Espacio", 2, 0, 6, 1, "px")
            .addBool("accent_color", "Color de acento", true);

        reg(cfg, "mouse_buttons", "Botones Ratón", "Indicador compacto LMB y RMB con estado en vivo.", ModuleGroup.HUD, true, false, 0.02f, 0.44f)
            .addBool("show_cps", "Mostrar CPS", true);

        reg(cfg, "chunk_coords", "Coords Chunk", "Muestra el chunk actual y posición interna (0-15).", ModuleGroup.WORLD, true, false, 0.02f, 0.60f)
            .addBool("show_local", "Mostrar offset local", true)
            .addBool("background", "Fondo cristal", true);

        reg(cfg, "frametime_hud", "Frametime (ms)", "Mide los milisegundos reales entre fotogramas.", ModuleGroup.HUD, true, false, 0.82f, 0.18f)
            .addBool("show_peak", "Mostrar pico ms", false)
            .addBool("background", "Fondo cristal", true);

        reg(cfg, "session_stats", "Estadísticas Sesión", "Distancia real recorrida, clics totales y pico FPS.", ModuleGroup.HUD, true, false, 0.78f, 0.28f)
            .addBool("show_distance", "Mostrar distancia", true)
            .addBool("show_clicks", "Mostrar clics", true)
            .addBool("background", "Fondo cristal", true);

        reg(cfg, "performance_hud", "Insignia FabiClient", "Muestra insignia compacta de FabiClient.", ModuleGroup.HUD, true, true, 0.02f, 0.95f)
            .addBool("show_version", "Mostrar versión MC", true);
    }

    private MultiModule reg(
            FabiConfig cfg,
            String id,
            String name,
            String desc,
            ModuleGroup group,
            boolean hud,
            boolean defEnabled,
            float defX,
            float defY) {
        FabiConfig.ModuleConfig st = cfg.moduleState(id, defEnabled, defX, defY);
        MultiModule m = new MultiModule(id, name, desc, group, hud, st);
        byId.put(id, m);
        return m;
    }

    public MultiModule get(String id) { return byId.get(id); }

    public boolean isEnabled(String id) {
        MultiModule m = byId.get(id);
        return m != null && m.isEnabled();
    }

    public Collection<MultiModule> all() {
        return Collections.unmodifiableCollection(byId.values());
    }

    public List<MultiModule> filter(String query, ModuleGroup group) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<MultiModule> out = new ArrayList<>();
        for (MultiModule m : byId.values()) {
            if (group != null && m.group() != group) continue;
            if (!q.isEmpty()) {
                boolean match = m.name().toLowerCase(Locale.ROOT).contains(q)
                    || m.description().toLowerCase(Locale.ROOT).contains(q)
                    || m.id().toLowerCase(Locale.ROOT).contains(q);
                if (!match) continue;
            }
            out.add(m);
        }
        return out;
    }
}
