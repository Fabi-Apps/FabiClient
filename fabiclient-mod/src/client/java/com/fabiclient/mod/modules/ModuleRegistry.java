package com.fabiclient.mod.modules;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.modules.impl.CameraControlModules;
import com.fabiclient.mod.modules.impl.ExtraFeatureModules;
import com.fabiclient.mod.modules.impl.HudWidgets;
import com.fabiclient.mod.modules.impl.SimpleFlagModule;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class ModuleRegistry {
    private final Map<String, FabiModule> byId = new LinkedHashMap<>();
    private final List<FabiModule> ordered = new ArrayList<>();

    public final CameraControlModules.ZoomModule zoom = new CameraControlModules.ZoomModule();
    public final CameraControlModules.FreelookModule freelook = new CameraControlModules.FreelookModule();

    public ModuleRegistry(FabiConfig config) {
        // --- HUD ---
        register(new HudWidgets.FpsModule());
        register(new HudWidgets.CpsModule());
        register(new HudWidgets.PingModule());
        register(new HudWidgets.CoordinatesModule());
        register(new HudWidgets.KeystrokesModule());
        register(new HudWidgets.ArmorStatusModule());
        register(new HudWidgets.PotionsModule());
        register(new HudWidgets.TargetHudModule());
        register(new HudWidgets.DirectionModule());
        register(new HudWidgets.SpeedModule());
        register(new HudWidgets.ClockModule());
        register(new HudWidgets.MemoryModule());
        register(new HudWidgets.ServerModule());
        register(new HudWidgets.DayPlaytimeModule());
        register(new HudWidgets.InventoryHudModule());
        register(new HudWidgets.WailaModule());
        register(new HudWidgets.MinimapModule());

        // --- VISUALES & CÁMARA ---
        register(zoom);
        register(new SimpleFlagModule("fullbright", ModuleGroup.VISUALS, true, "Brillo Total (Fullbright)", "Ilumina cuevas y zonas oscuras sin antorchas.",
            b -> b.range("gamma", "Nivel de brillo", 1.0, 15.0, 0.5, 15.0, "")));
        register(new SimpleFlagModule("low_fire", ModuleGroup.VISUALS, true, "Fuego Bajo", "Reduce la altura del fuego en pantalla al quemarse.",
            b -> b.range("offset", "Bajada visual", 0.1, 0.7, 0.05, 0.42, "")));
        register(new SimpleFlagModule("low_shield", ModuleGroup.VISUALS, true, "Escudo Bajo", "Baja el escudo en primera persona para mayor visibilidad.",
            b -> b.range("offset", "Bajada", 0.05, 0.5, 0.05, 0.24, "")));
        register(new SimpleFlagModule("no_hurt_cam", ModuleGroup.VISUALS, false, "Sin Sacudida de Daño", "Elimina la inclinación brusca de cámara al recibir golpes.",
            b -> b.range("strength", "Sacudida residual", 0, 100, 5, 0, "%")));
        register(new SimpleFlagModule("no_bobbing", ModuleGroup.VISUALS, false, "Sin Balanceo de Mano", "Suprime el movimiento vertical al caminar.",
            b -> b.toggle("hand_only", "Solo mano", false)));
        register(new SimpleFlagModule("no_fluid_overlay", ModuleGroup.VISUALS, false, "Sin Niebla bajo Agua/Lava", "Mejora la visibilidad al sumergirse en agua o lava.",
            b -> b.toggle("water", "Agua", true).toggle("lava", "Lava", true)));
        register(new SimpleFlagModule("stable_fov", ModuleGroup.VISUALS, false, "FOV Estable", "Evita cambios de campo de visión al correr o usar pociones.",
            b -> b.toggle("sprint", "Ignorar sprint", true).toggle("speed", "Ignorar velocidad", true).toggle("bow", "Ignorar arco", false)));
        register(new SimpleFlagModule("fov_changer", ModuleGroup.VISUALS, false, "Ajuste de FOV", "Permite ampliar el rango FOV más allá del límite clásico.",
            b -> b.range("fov", "FOV base", 60, 130, 1, 95, "°")));
        register(new SimpleFlagModule("motion_blur", ModuleGroup.VISUALS, false, "Desenfoque de Movimiento", "Aplica efecto cinematográfico suave al girar rápido.",
            b -> b.range("strength", "Intensidad", 0.1, 1.0, 0.05, 0.45, "")));
        register(new SimpleFlagModule("menu_blur", ModuleGroup.VISUALS, true, "Desenfoque de Menús", "Activa el efecto blur detrás de menús e inventarios.",
            b -> b.range("radius", "Radio blur", 0, 20, 1, 10, " px")));
        register(new SimpleFlagModule("menu_style", ModuleGroup.VISUALS, true, "Menús FabiClient", "Usa el menú principal y de pausa personalizados con viñeta y escenas.",
            b -> b.toggle("scene_enabled", "Fondo 3D interactivo", true)
                  .toggle("scene_auto_season", "Escenario automático por temporada", false)
                  .choice("scene_style", "Tema de escena", List.of(
                      "CAVE", "MOUNTAINS", "OCEAN", "SAKURA", "NETHER", "WINTER",
                      "NIGHT_FOREST", "END", "NEW_YEAR", "HALLOWEEN", "AUTUMN", "SPRING",
                      "WORLD", "WAVES", "SNOWFALL", "DUST"
                  ), "CAVE")
                  .choice("scene_quality", "Calidad de escena", List.of("LOW", "MEDIUM", "HIGH", "ULTRA"), "MEDIUM")
                  .toggle("scene_parallax", "Efecto paralaje con ratón", true)
                  .range("scene_idle_fps", "FPS en reposo", 5, 60, 5, 15, " fps")
                  .toggle("world_servers", "Recordar mundos y servidores", true)));
        register(new SimpleFlagModule("custom_crosshair", ModuleGroup.VISUALS, false, "Mira Personalizada", "Reemplaza la mira clásica por cruz o punto personalizable.",
            b -> b.choice("shape", "Forma", List.of("CROSS", "DOT", "CIRCLE"), "CROSS")
                  .range("size", "Tamaño", 2, 12, 1, 5, " px")
                  .range("gap", "Separación", 0, 6, 1, 2, " px")
                  .color("color", "Color", 0xFF5EC46D)));
        register(new SimpleFlagModule("block_outline", ModuleGroup.VISUALS, false, "Contorno de Bloque", "Personaliza el color del resaltado sobre el bloque apuntado.",
            b -> b.color("color", "Color", 0xFF5EC46D)));
        register(new SimpleFlagModule("skin_layers_3d", ModuleGroup.VISUALS, true, "Capas 3D de Skin", "Mejora la profundidad visual de la segunda capa de skin.",
            b -> b.toggle("hat", "Sombrero", true).toggle("jacket", "Chaqueta", true).toggle("sleeves", "Mangas", true)));
        register(new SimpleFlagModule("wavey_cape", ModuleGroup.VISUALS, true, "Capa Ondulada", "Suaviza la física segmentada de la capa en movimiento.",
            b -> b.choice("style", "Física", List.of("SMOOTH", "CLASSIC"), "SMOOTH")));
        register(new SimpleFlagModule("hide_armor", ModuleGroup.VISUALS, false, "Ocultar Armadura", "Oculta visualmente la armadura para lucir tu skin y cosméticos.",
            b -> b.toggle("self_only", "Solo en mi jugador", true)));
        register(new SimpleFlagModule("animations", ModuleGroup.VISUALS, true, "Animaciones Clásicas", "Ajusta postura de manos, bloqueo visual e ítems.",
            b -> b.toggle("swing_1_8", "Golpe 1.8", true).toggle("block_hit", "Block-hit visual", true).toggle("old_rod", "Caña clásica", false)));
        register(new SimpleFlagModule("item_physics", ModuleGroup.VISUALS, false, "Física de Ítems", "Los ítems tirados en el suelo reposan planos en lugar de flotar.",
            b -> b.range("spin", "Velocidad giro", 0.0, 2.0, 0.1, 1.0, "x")));
        register(new SimpleFlagModule("hitboxes", ModuleGroup.COMBAT, false, "Hitboxes Mejoradas", "Muestra cajas de colisión limpias con línea de visión.",
            b -> b.color("color", "Color", 0xFF5EC46D)));
        register(new SimpleFlagModule("damage_tint", ModuleGroup.COMBAT, true, "Tinte de Daño", "Resalta suavemente las entidades golpeadas.",
            b -> b.color("color", "Color de golpe", 0xFFFF3E55)));
        register(new SimpleFlagModule("particles_trails", ModuleGroup.VISUALS, false, "Estelas y Partículas", "Activa estelas sutiles al saltar, correr o golpear.",
            b -> b.range("density", "Densidad", 1, 10, 1, 4, "").color("color", "Color", 0xFF5EC46D)));
        register(new SimpleFlagModule("nametag_style", ModuleGroup.PLAYER, true, "Etiquetas de Nombre", "Muestra tu propia etiqueta en 3ª persona con fondo nítido.",
            b -> b.toggle("own_nametag", "Ver propio nombre", true)));

        // --- JUGADOR, MUNDO Y UTILIDADES ---
        register(freelook);
        register(new HudWidgets.ToggleSprintModule());
        register(new SimpleFlagModule("waypoints", ModuleGroup.WORLD, true, "Waypoints (Marcadores)", "Marcadores 3D por mundo y dimensión con balizas y etiquetas.",
            b -> b.toggle("beacons", "Balizas 3D", true)
                  .toggle("labels", "Etiquetas flotantes", true)
                  .keybind("key", "Crear rápido", GLFW.GLFW_KEY_B)));
        register(new SimpleFlagModule("rewind", ModuleGroup.UTILITY, true, "Replay / Rewind", "Graba clips recientes en disco con visor integrado.",
            b -> b.toggle("indicator", "Indicador REC en HUD", true)));
        register(new SimpleFlagModule("quick_panel", ModuleGroup.UTILITY, true, "Panel Rápido (Rueda)", "Rueda radial de 6 accesos favoritos mientras mantienes la tecla.",
            b -> b.keybind("key", "Tecla del panel", GLFW.GLFW_KEY_R)));
        register(new SimpleFlagModule("chunk_borders", ModuleGroup.WORLD, false, "Bordes de Chunk", "Visualiza los límites del chunk actual.",
            b -> b.color("color", "Color", 0xFF5EC46D).color("grid_color", "Subcuadrícula", 0xFFFFFF00)));
        register(new SimpleFlagModule("weather_local", ModuleGroup.WORLD, false, "Clima Local", "Sobrescribe visualmente lluvia o cielo despejado sin afectar al servidor.",
            b -> b.choice("mode", "Clima", List.of("CLEAR", "RAIN", "THUNDER"), "CLEAR")));
        register(new SimpleFlagModule("time_changer", ModuleGroup.WORLD, false, "Hora Local", "Fija una hora visual del día en el mundo.",
            b -> b.range("hour", "Hora", 0, 24000, 500, 6000, " ticks")));
        register(new SimpleFlagModule("streamer_mode", ModuleGroup.UTILITY, false, "Modo Streamer", "Oculta la dirección IP del servidor en pantalla.",
            b -> b.toggle("hide_ip", "Ocultar IP", true).toggle("hide_coords", "Ocultar coordenadas", false)));
        register(new SimpleFlagModule("optimization", ModuleGroup.UTILITY, true, "Optimización FPS", "Reduce la carga gráfica cuando la ventana pierde foco.",
            b -> b.toggle("unfocused_cap", "Limitar FPS en segundo plano", true)));
        register(new SimpleFlagModule("leave_guard", ModuleGroup.UTILITY, false, "Protección al Salir", "Solicita confirmación rápida antes de desconectar accidentalmente.",
            b -> b.range("confirm_seconds", "Ventana confirmación", 2, 10, 1, 4, " s")));

        ExtraFeatureModules.addAll(this::register);

        for (FabiModule m : ordered) {
            m.bind(config);
        }
    }

    private void register(FabiModule module) {
        byId.put(module.id(), module);
        ordered.add(module);
    }

    public FabiModule get(String id) { return byId.get(id); }

    public boolean isEnabled(String id) {
        FabiModule m = byId.get(id);
        return m != null && m.isEnabled();
    }

    public List<FabiModule> all() { return Collections.unmodifiableList(ordered); }

    public List<FabiModule> hudModules() {
        List<FabiModule> out = new ArrayList<>();
        for (FabiModule m : ordered) {
            if (m.isHudElement()) out.add(m);
        }
        return out;
    }

    public List<FabiModule> filter(ModuleGroup group, String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<FabiModule> out = new ArrayList<>();
        for (FabiModule m : ordered) {
            if (group != null && m.group() != group) continue;
            if (!q.isEmpty()) {
                String haystack = (m.id() + " " + m.fallbackTitle() + " " + m.fallbackDescription()).toLowerCase(Locale.ROOT);
                if (!haystack.contains(q)) continue;
            }
            out.add(m);
        }
        return out;
    }

    public List<FabiModule> quickPanelItems() {
        List<FabiModule> out = new ArrayList<>();
        for (String id : FabiClientMod.config().quickPanelFavourites()) {
            FabiModule m = byId.get(id);
            if (m != null && !out.contains(m) && !"quick_panel".equals(id)) {
                out.add(m);
                if (out.size() >= 6) break;
            }
        }
        for (FabiModule m : ordered) {
            if (out.size() >= 6) break;
            if (!out.contains(m) && !"quick_panel".equals(m.id())) {
                out.add(m);
            }
        }
        return out;
    }

    public boolean isFavourite(String moduleId) {
        return FabiClientMod.config().quickPanelFavourites().contains(moduleId);
    }

    public boolean toggleFavourite(String moduleId) {
        List<String> favs = FabiClientMod.config().quickPanelFavourites();
        if (favs.contains(moduleId)) {
            favs.remove(moduleId);
            FabiClientMod.saveConfig();
            return false;
        }
        if (favs.size() >= 6) favs.remove(0);
        favs.add(moduleId);
        FabiClientMod.saveConfig();
        return true;
    }

    public void tickAll(Minecraft mc) {
        for (FabiModule m : ordered) {
            m.onClientTick(mc);
        }
    }
}
