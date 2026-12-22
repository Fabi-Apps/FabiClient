package com.fabiclient.mod.modules.impl;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import com.fabiclient.mod.modules.ModuleGroup;
import com.fabiclient.mod.modules.ModuleOption;
import com.fabiclient.mod.ui.ToastOverlay;
import com.fabiclient.mod.ui.fabi.FightRecapScreen;
import com.fabiclient.mod.ui.fabi.MediaScreen;
import com.fabiclient.mod.ui.fabi.WorldMapScreen;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/**
 * Registers the remaining requested modules from Velo Client (EXCLUDING friends, party,
 * groups, hosting, voice chat, and Velo Network). All real hotkey modules execute directly;
 * modules that need external native engines are registered cleanly with real options and no fake metrics.
 */
public final class ExtraFeatureModules {

    private static boolean prevCopyDown;
    private static boolean prevReloadDown;
    private static boolean prevMapDown;
    private static boolean prevRecapDown;
    private static boolean prevClipDown;

    private ExtraFeatureModules() {}

    public static void tickHotkeys(Minecraft mc) {
        if (mc == null || mc.screen != null) {
            prevCopyDown = false;
            prevReloadDown = false;
            prevMapDown = false;
            prevRecapDown = false;
            prevClipDown = false;
            return;
        }
        var mods = FabiClientMod.modules();

        FabiModule copyMod = mods.get("copy_coordinates");
        if (copyMod != null && copyMod.isEnabled() && mc.player != null) {
            int k = copyMod.intOpt("key", GLFW.GLFW_KEY_C);
            boolean down = k > 0 && InputConstants.isKeyDown(mc.getWindow(), k);
            if (down && !prevCopyDown) {
                String coords = Math.round(mc.player.getX()) + " " + Math.round(mc.player.getY()) + " " + Math.round(mc.player.getZ());
                mc.keyboardHandler.setClipboard(coords);
                ToastOverlay.push("Coordenadas copiadas", coords, FabiClientMod.config().accentColor());
            }
            prevCopyDown = down;
        }

        FabiModule reloadMod = mods.get("resource_reload_hotkeys");
        if (reloadMod != null && reloadMod.isEnabled()) {
            int k = reloadMod.intOpt("key", GLFW.GLFW_KEY_F9);
            boolean down = k > 0 && InputConstants.isKeyDown(mc.getWindow(), k);
            if (down && !prevReloadDown) {
                mc.reloadResourcePacks();
                ToastOverlay.push("Recursos", "Recargando paquetes de recursos...", FabiClientMod.config().accentColor());
            }
            prevReloadDown = down;
        }

        FabiModule mapMod = mods.get("world_map");
        if (mapMod != null && mapMod.isEnabled()) {
            int k = mapMod.intOpt("key", GLFW.GLFW_KEY_M);
            boolean down = k > 0 && InputConstants.isKeyDown(mc.getWindow(), k);
            if (down && !prevMapDown) {
                mc.setScreen(new WorldMapScreen(null));
            }
            prevMapDown = down;
        }

        FabiModule recapMod = mods.get("fight_recap");
        if (recapMod != null && recapMod.isEnabled()) {
            int k = recapMod.intOpt("key", GLFW.GLFW_KEY_K);
            boolean down = k > 0 && InputConstants.isKeyDown(mc.getWindow(), k);
            if (down && !prevRecapDown) {
                mc.setScreen(new FightRecapScreen(null));
            }
            prevRecapDown = down;
        }

        FabiModule clipsMod = mods.get("clips");
        if (clipsMod != null && clipsMod.isEnabled()) {
            int k = clipsMod.intOpt("key", GLFW.GLFW_KEY_F8);
            boolean down = k > 0 && InputConstants.isKeyDown(mc.getWindow(), k);
            if (down && !prevClipDown) {
                FabiClientMod.rewind().toggleRecording(mc);
            }
            prevClipDown = down;
        }
    }

    public static void addAll(java.util.function.Consumer<FabiModule> reg) {
        // --- HUD adicionales ---
        reg.accept(new ExtraHudModules.ActionBarLogModule());
        reg.accept(new SimpleFlagModule("armor_bar", ModuleGroup.HUD, false, "Armor Bar", "Personaliza color e icono de la barra de armadura.",
            b -> b.color("color", "Color de armadura", 0xFF5EC46D)));
        reg.accept(new SimpleFlagModule("better_tab_list", ModuleGroup.HUD, false, "Better Tab List", "Ping numérico con color, cabezas y más filas en la lista Tab."));
        reg.accept(new SimpleFlagModule("block_break_progress", ModuleGroup.HUD, false, "Block Break Progress", "Muestra progreso porcentual al picar un bloque."));
        reg.accept(new SimpleFlagModule("boss_bar", ModuleGroup.HUD, false, "Boss Bar", "Permite mover, escalar u ocultar las barras de jefe.",
            b -> b.toggle("hide", "Ocultar boss bar", false).range("scale", "Escala", 0.5, 2.0, 0.1, 1.0, "x")));
        reg.accept(new SimpleFlagModule("chat_heads", ModuleGroup.HUD, false, "Chat Heads", "Muestra la cabeza del jugador delante de cada mensaje."));
        reg.accept(new SimpleFlagModule("chat_layout", ModuleGroup.HUD, false, "Chat Layout", "Ajusta escala, posición y fondo del chat.",
            b -> b.range("scale", "Escala", 0.5, 1.5, 0.05, 1.0, "x")));
        reg.accept(new SimpleFlagModule("custom_image", ModuleGroup.HUD, false, "Custom Image", "Imagen PNG, JPG o GIF configurable sobre el HUD."));
        reg.accept(new ExtraHudModules.CustomTextModule());
        reg.accept(new SimpleFlagModule("hearts", ModuleGroup.HUD, false, "Hearts", "Recolorea o personaliza los iconos de corazones.",
            b -> b.color("color", "Color", 0xFFFF4A5E)));
        reg.accept(new ExtraHudModules.HeldItemModule());
        reg.accept(new SimpleFlagModule("hotbar", ModuleGroup.HUD, false, "Hotbar Colors", "Colorea las casillas y borde del slot seleccionado.",
            b -> b.color("color", "Color de borde", 0xFF5EC46D)));
        reg.accept(new SimpleFlagModule("hotbar_layout", ModuleGroup.HUD, false, "Hotbar Layout", "Permite escalar y desplazar la hotbar.",
            b -> b.range("scale", "Escala", 0.6, 1.5, 0.05, 1.0, "x")));
        reg.accept(new SimpleFlagModule("hunger", ModuleGroup.HUD, false, "Hunger & Saturation", "Contorno de saturación y color en la barra de comida."));
        reg.accept(new SimpleFlagModule("media_player", ModuleGroup.HUD, false, "Media Player", "Controles multimedia del sistema en el HUD."));
        reg.accept(new ExtraHudModules.ModuleListModule());
        reg.accept(new SimpleFlagModule("player_levels", ModuleGroup.HUD, false, "Player Levels", "Ordena jugadores según nivel o estrellas detectadas en Tab."));
        reg.accept(new SimpleFlagModule("scoreboard_hud", ModuleGroup.HUD, false, "Scoreboard", "Mueve, escala u oculta la barra lateral de puntuación.",
            b -> b.toggle("hide", "Ocultar scoreboard", false).range("scale", "Escala", 0.5, 1.5, 0.05, 1.0, "x")));
        reg.accept(new ExtraHudModules.ServerDisplayModule());
        reg.accept(new SimpleFlagModule("server_overlays", ModuleGroup.HUD, false, "Server Overlays", "Temporizadores y contadores adaptados a minijuegos."));
        reg.accept(new ExtraHudModules.SessionStatsModule());
        reg.accept(new SimpleFlagModule("xp_bar", ModuleGroup.HUD, false, "XP & Locator Bar", "Personaliza el color de la barra de experiencia y nivel.",
            b -> b.color("color", "Color XP", 0xFF5EC46D)));

        // --- PvP / Combate adicionales ---
        reg.accept(new ExtraHudModules.ArrowCounterModule());
        reg.accept(new ExtraHudModules.AttackIndicatorModule());
        reg.accept(new SimpleFlagModule("auto_gg", ModuleGroup.COMBAT, false, "Auto GG", "Envía GG automáticamente al finalizar una partida."));
        reg.accept(new ExtraHudModules.ComboCounterModule());
        reg.accept(new ExtraHudModules.CooldownsModule());
        reg.accept(new SimpleFlagModule("damage_numbers", ModuleGroup.COMBAT, false, "Damage Numbers", "Muestra el daño y curación sobre las entidades."));
        reg.accept(new SimpleFlagModule("enemy_effects", ModuleGroup.COMBAT, false, "Enemy Effects", "Muestra pociones activas sobre la cabeza del rival."));
        reg.accept(new SimpleFlagModule("enemy_hunger", ModuleGroup.COMBAT, false, "Enemy Hunger", "Estima hambre y saturación del jugador rival."));
        reg.accept(new SimpleFlagModule("input_sampler", ModuleGroup.COMBAT, false, "Fast Crystal / Input Sampler", "Lee entradas justo antes del tick para menor latencia."));
        reg.accept(new SimpleFlagModule("fight_recap", ModuleGroup.COMBAT, true, "Fight Recap", "Registra tus combates PvP y abre el resumen con K.",
            b -> b.keybind("key", "Abrir resumen", GLFW.GLFW_KEY_K)));
        reg.accept(new SimpleFlagModule("health_indicator", ModuleGroup.COMBAT, false, "Health Indicator", "Muestra los corazones de otros jugadores sobre su cabeza."));
        reg.accept(new ExtraHudModules.HeightLimitModule());
        reg.accept(new SimpleFlagModule("hit_particles", ModuleGroup.COMBAT, false, "Hit Particles", "Añade partículas extra en golpes y críticos."));
        reg.accept(new SimpleFlagModule("hit_sounds", ModuleGroup.COMBAT, false, "Hit Sounds", "Reproduce sonidos locales al acertar golpes o críticos."));
        reg.accept(new ExtraHudModules.LowHealthWarningModule());
        reg.accept(new SimpleFlagModule("no_totem_pop", ModuleGroup.COMBAT, false, "No Totem Pop", "Reduce u oculta la animación a pantalla completa del tótem."));
        reg.accept(new SimpleFlagModule("opponent_armor", ModuleGroup.COMBAT, false, "Opponent Armor", "Tinta la armadura enemiga según su durabilidad."));
        reg.accept(new ExtraHudModules.PotCounterModule());
        reg.accept(new ExtraHudModules.ReachDisplayModule());
        reg.accept(new SimpleFlagModule("shield_indicator", ModuleGroup.COMBAT, false, "Shield Indicator", "Indica visualmente si un escudo está activo o deshabilitado."));
        reg.accept(new SimpleFlagModule("tier_tagger", ModuleGroup.COMBAT, false, "Tier Tagger", "Muestra rangos PvP junto al nombre del jugador."));
        reg.accept(new ExtraHudModules.TotemCounterModule());
        reg.accept(new ExtraHudModules.TotemPopsModule());

        // --- QoL / Utilidad (SIN Friends, Party, Voice Chat, Hosting) ---
        reg.accept(new SimpleFlagModule("anti_coords_leak", ModuleGroup.UTILITY, false, "Anti Coords Leak", "Oculta coordenadas e IP en pantalla para directos."));
        reg.accept(new SimpleFlagModule("centered_inventory", ModuleGroup.UTILITY, false, "Centered Inventory", "Mantiene el inventario centrado al abrir el libro de recetas."));
        reg.accept(new SimpleFlagModule("chat_tweaks", ModuleGroup.UTILITY, false, "Chat Tweaks", "Agrupa mensajes repetidos, timestamps y filtros de spam."));
        reg.accept(new SimpleFlagModule("clips", ModuleGroup.UTILITY, true, "Clips", "Graba clips Rewind locales con F8 y ábrelos en la galería.",
            b -> b.keybind("key", "Grabar / Detener", GLFW.GLFW_KEY_F8)));
        reg.accept(new SimpleFlagModule("color_codes", ModuleGroup.UTILITY, false, "Color Codes", "Selector y copiador de colores hex, MiniMessage y gradientes."));
        reg.accept(new SimpleFlagModule("command_keybinds", ModuleGroup.UTILITY, false, "Command Keybinds", "Asigna teclas para ejecutar comandos rápidos."));
        reg.accept(new SimpleFlagModule("copy_coordinates", ModuleGroup.UTILITY, true, "Copy Coordinates", "Copia tus coordenadas X/Y/Z al portapapeles con una tecla.",
            b -> b.keybind("key", "Copiar coords", GLFW.GLFW_KEY_C)));
        reg.accept(new SimpleFlagModule("emoji_chat", ModuleGroup.UTILITY, false, "Emoji Chat", "Convierte :shortcodes: y muestra emojis en el chat."));
        reg.accept(new SimpleFlagModule("fast_grow", ModuleGroup.WORLD, false, "Fast Grow", "Un jugador: acelera el crecimiento de cultivos."));
        reg.accept(new SimpleFlagModule("fly_speed", ModuleGroup.PLAYER, false, "Fly Speed", "Aumenta la velocidad de vuelo en creativo o espectador.",
            b -> b.range("speed", "Multiplicador", 1.0, 5.0, 0.5, 1.5, "x")));
        reg.accept(new SimpleFlagModule("hopper_speed", ModuleGroup.WORLD, false, "Hopper Speed", "Un jugador: ajusta la velocidad de transferencia de tolvas."));
        reg.accept(new SimpleFlagModule("inventory_scale", ModuleGroup.UTILITY, false, "Inventory Size", "Cambia la escala de inventarios y contenedores.",
            b -> b.range("scale", "Escala", 0.6, 1.4, 0.05, 1.0, "x")));
        reg.accept(new SimpleFlagModule("numbered_inventories", ModuleGroup.UTILITY, false, "Numbered Inventories", "Numera cada casilla desde 0 para configurar plugins."));
        reg.accept(new SimpleFlagModule("phantom", ModuleGroup.PLAYER, false, "Phantom", "Un jugador: ajustes de colisión y activación de redstone."));
        reg.accept(new SimpleFlagModule("rideable_opacity", ModuleGroup.PLAYER, false, "Rideable Opacity", "Vuelve semitransparente la montura en primera persona.",
            b -> b.range("opacity", "Opacidad", 0.2, 1.0, 0.05, 0.55, "")));
        reg.accept(new SimpleFlagModule("shulker_preview", ModuleGroup.UTILITY, true, "Shulker Preview", "Muestra una vista previa del contenido de cajas shulker."));
        reg.accept(new SimpleFlagModule("small_caps", ModuleGroup.UTILITY, false, "Small Caps", "Convierte texto del chat a versalitas."));
        reg.accept(new SimpleFlagModule("sound_volume", ModuleGroup.UTILITY, false, "Sound Volume", "Control individual de volumen por categoría de sonido."));
        reg.accept(new SimpleFlagModule("storage_memory", ModuleGroup.UTILITY, false, "Storage Memory", "Recuerda localmente el contenido de cofres y shulkers."));
        reg.accept(new ExtraHudModules.ToggleSneakModule());
        reg.accept(new SimpleFlagModule("fabi_loading_screen", ModuleGroup.VISUALS, false, "Loading Screen", "Pantalla de carga personalizada de FabiClient."));
        reg.accept(new SimpleFlagModule("world_map", ModuleGroup.WORLD, true, "World Map", "Mapa completo explorado con capas y waypoints (tecla M).",
            b -> b.keybind("key", "Abrir mapa", GLFW.GLFW_KEY_M)));
        reg.accept(new SimpleFlagModule("world_notes", ModuleGroup.WORLD, false, "World Notes", "Notas rápidas y listas por mundo."));
        reg.accept(new SimpleFlagModule("youtube", ModuleGroup.UTILITY, false, "Video Player", "Integración multimedia en ventana flotante."));

        // --- Renderizado / Visuales adicionales ---
        reg.accept(new SimpleFlagModule("anti_deepslate", ModuleGroup.VISUALS, false, "Anti Deepslate", "Altera la visualización de pizarra profunda."));
        reg.accept(new SimpleFlagModule("chunk_animator", ModuleGroup.VISUALS, false, "Chunk Animator", "Anima suavemente la aparición de chunks nuevos."));
        reg.accept(new SimpleFlagModule("container_animations", ModuleGroup.VISUALS, false, "Container Animations", "Anima la apertura y cierre de cofres e inventarios."));
        reg.accept(new SimpleFlagModule("custom_skybox", ModuleGroup.VISUALS, false, "Custom Skybox", "Permite sustituir el cielo por panoramas personalizados."));
        reg.accept(new SimpleFlagModule("glint_colorizer", ModuleGroup.VISUALS, false, "Glint Colorizer", "Cambia el color del brillo de encantamientos.",
            b -> b.color("color", "Color del brillo", 0xFF8B5CF6).toggle("rainbow", "Modo arcoíris", false)));
        reg.accept(new SimpleFlagModule("hide_foliage", ModuleGroup.VISUALS, false, "Hide Foliage", "Oculta hierba alta, helechos y flores decorativas."));
        reg.accept(new SimpleFlagModule("hold_up_items", ModuleGroup.VISUALS, false, "Hold Up Items", "Sostiene los ítems al frente en tercera persona."));
        reg.accept(new SimpleFlagModule("no_break_particles", ModuleGroup.VISUALS, false, "No Break Particles", "Oculta las partículas al romper bloques."));
        reg.accept(new SimpleFlagModule("particle_size", ModuleGroup.VISUALS, false, "Particle Size", "Ajusta el tamaño de las partículas.",
            b -> b.range("scale", "Escala", 0.2, 2.0, 0.1, 0.7, "x")));
        reg.accept(new SimpleFlagModule("screen_stretch", ModuleGroup.VISUALS, false, "Screen Stretch", "Ajusta la relación de aspecto visual.",
            b -> b.range("factor", "Estiramiento", 0.75, 1.5, 0.05, 1.0, "x")));
        reg.accept(new SimpleFlagModule("tnt_timer", ModuleGroup.VISUALS, false, "TNT Timer", "Muestra una cuenta regresiva sobre la TNT encendida."));
        reg.accept(new SimpleFlagModule("fabi_shaders", ModuleGroup.VISUALS, false, "Shaders", "Configuración de shaders gráficos compatibles."));
        reg.accept(new SimpleFlagModule("fabi_shaders_info", ModuleGroup.VISUALS, false, "Shaders Info", "Estado y diagnóstico de shaders activos."));

        // --- Rendimiento adicionales ---
        reg.accept(new SimpleFlagModule("alternate_current", ModuleGroup.WORLD, false, "Alternate Current", "Optimización de lógica redstone en un jugador."));
        reg.accept(new SimpleFlagModule("anti_farm_lag", ModuleGroup.UTILITY, false, "Anti Farm Lag", "Reduce el coste visual cerca de granjas densas."));
        reg.accept(new SimpleFlagModule("c2me", ModuleGroup.WORLD, false, "C2ME", "Opciones experimentales de carga multinúcleo."));
        reg.accept(new SimpleFlagModule("cosmetics_quality", ModuleGroup.VISUALS, false, "Cosmetics Quality", "Calidad de renderizado de cosméticos.",
            b -> b.choice("quality", "Calidad", List.of("ALTA", "MEDIA", "BAJA"), "MEDIA")));
        reg.accept(new SimpleFlagModule("distant_detail", ModuleGroup.VISUALS, false, "Distant Detail", "Reduce detalle en terreno y entidades lejanas."));
        reg.accept(new SimpleFlagModule("entity_detail", ModuleGroup.VISUALS, false, "Entity Detail Distance", "Simplifica armadura e ítems de entidades distantes."));
        reg.accept(new ExtraHudModules.FrameTimeGraphModule());
        reg.accept(new SimpleFlagModule("gpu_utilization", ModuleGroup.UTILITY, false, "GPU Utilization", "Indicador de carga de renderizado."));
        reg.accept(new SimpleFlagModule("gpu_item_meshes", ModuleGroup.UTILITY, false, "GPU Item Meshes", "Optimización de mallas de ítems en GPU."));
        reg.accept(new SimpleFlagModule("low_latency", ModuleGroup.UTILITY, false, "Low Latency Mode", "Reduce la latencia entre fotogramas y entrada."));
        reg.accept(new SimpleFlagModule("no_light", ModuleGroup.VISUALS, false, "No Light", "Omite sombreado suave de iluminación para más FPS."));
        reg.accept(new SimpleFlagModule("no_texture", ModuleGroup.VISUALS, false, "No Texture", "Renderizado plano por color promedio para equipos modestos."));
        reg.accept(new SimpleFlagModule("particle_limiter", ModuleGroup.UTILITY, false, "Particle Limiter", "Limita la densidad máxima de partículas."));
        reg.accept(new SimpleFlagModule("render_culling", ModuleGroup.UTILITY, false, "Render Culling", "Omite renderizado de entidades y bloques lejanos."));
        reg.accept(new SimpleFlagModule("seamless_reload", ModuleGroup.UTILITY, false, "Seamless Resource Reload", "Recarga packs sin bloquear toda la pantalla."));
        reg.accept(new SimpleFlagModule("shader_cache", ModuleGroup.UTILITY, false, "Shader Cache", "Caché de shaders compilados en disco."));
        reg.accept(new SimpleFlagModule("tnt_optimizer", ModuleGroup.UTILITY, false, "TNT Optimizer", "Agrupa efectos de explosiones múltiples."));

        // --- Cosméticos adicionales (SIN Velo Network) ---
        reg.accept(new SimpleFlagModule("aura_cosmetics", ModuleGroup.VISUALS, true, "Auras", "Muestra u oculta auras cosméticas.",
            b -> b.toggle("self", "Ver mi aura", true).toggle("others", "Ver auras ajenas", true)));
        reg.accept(new SimpleFlagModule("emotes", ModuleGroup.PLAYER, true, "Emotes", "Rueda radial de emotes de FabiClient."));
        reg.accept(new SimpleFlagModule("kill_effects", ModuleGroup.COMBAT, false, "Kill Effects", "Efectos visuales locales al derrotar a un enemigo."));
        reg.accept(new SimpleFlagModule("pets", ModuleGroup.PLAYER, false, "Pets", "Mascota cosmética acompañante."));
        reg.accept(new SimpleFlagModule("wings_cosmetics", ModuleGroup.VISUALS, true, "Wings", "Muestra u oculta alas 3D cosméticas.",
            b -> b.toggle("flap", "Animar aleteo", true)));

        // --- Herramientas de servidor / Debug adicionales ---
        reg.accept(new ExtraHudModules.ChunkLoadProfilerModule());
        reg.accept(new SimpleFlagModule("client_log_viewer", ModuleGroup.UTILITY, false, "Client Log Viewer", "Acceso rápido al visor de registros del cliente."));
        reg.accept(new ExtraHudModules.EntityCountOverlayModule());
        reg.accept(new SimpleFlagModule("mode_presets", ModuleGroup.UTILITY, false, "Game Mode Presets", "Cambia de perfil según el modo de juego."));
        reg.accept(new SimpleFlagModule("keybind_conflict_checker", ModuleGroup.UTILITY, false, "Keybind Conflict Checker", "Detecta teclas duplicadas en los ajustes."));
        reg.accept(new SimpleFlagModule("light_level_overlay", ModuleGroup.WORLD, false, "Light Level Overlay", "Resalta bloques donde pueden aparecer mobs hostiles."));
        reg.accept(new SimpleFlagModule("module_profiler", ModuleGroup.UTILITY, false, "Module Profiler", "Mide el coste de ejecución por módulo."));
        reg.accept(new SimpleFlagModule("packet_traffic_monitor", ModuleGroup.UTILITY, false, "Packet Traffic Monitor", "Diagnóstico de tráfico de paquetes de red."));
        reg.accept(new SimpleFlagModule("particle_debug_overlay", ModuleGroup.UTILITY, false, "Particle Debug Overlay", "Conteo y tipo de partículas activas."));
        reg.accept(new SimpleFlagModule("resource_reload_hotkeys", ModuleGroup.UTILITY, true, "Resource Reload Hotkeys", "Atajo rápido para recargar paquetes de recursos.",
            b -> b.keybind("key", "Recargar recursos", GLFW.GLFW_KEY_F9)));
        reg.accept(new SimpleFlagModule("simulation_distance", ModuleGroup.WORLD, false, "Simulation Distance", "Ajustes de distancia de simulación local."));
        reg.accept(new SimpleFlagModule("spawn_radius", ModuleGroup.WORLD, false, "Spawn Radius", "Visualizador de radio de aparición."));
        reg.accept(new SimpleFlagModule("tps_tick_graph", ModuleGroup.UTILITY, false, "TPS & Tick Graph", "Gráfica de rendimiento de ticks del servidor."));
        reg.accept(new SimpleFlagModule("world_border_visualizer", ModuleGroup.WORLD, false, "World Border Visualizer", "Resalta en 3D los límites del borde del mundo."));
        reg.accept(new SimpleFlagModule("better_f3", ModuleGroup.UTILITY, false, "Better F3", "Organiza y limpia la pantalla de depuración F3."));

        // --- Otros (SIN Friends/Party/Hosting) ---
        reg.accept(new SimpleFlagModule("auto_reconnect", ModuleGroup.UTILITY, false, "Auto Reconnect", "Reconexión automática tras una desconexión.",
            b -> b.range("delay", "Espera", 2, 30, 1, 5, " s")));
        reg.accept(new SimpleFlagModule("session_auto_fixer", ModuleGroup.UTILITY, false, "Session Auto Fixer", "Revalida automáticamente la sesión al expirar."));
        reg.accept(new SimpleFlagModule("background_queue", ModuleGroup.UTILITY, false, "Background Queue", "Gestión de espera en colas de servidores."));
        reg.accept(new SimpleFlagModule("discord_presence", ModuleGroup.UTILITY, false, "Discord Presence", "Estado enriquecido en Discord mientras juegas."));
        reg.accept(new SimpleFlagModule("lyrics", ModuleGroup.HUD, false, "Lyrics", "Visualizador de letras de canción en el HUD."));
        reg.accept(new SimpleFlagModule("browser", ModuleGroup.UTILITY, false, "Browser", "Panel de navegador dentro del juego."));

        // --- Módulos faltantes de Velo Client (SIN Friends, Party, Groups, Hosting, Voice Chat, Velo Network) ---
        reg.accept(new ExtraHudModules.MouseButtonsModule());
        reg.accept(new ExtraHudModules.MiniPlayerModule());
        reg.accept(new SimpleFlagModule("hud_style", ModuleGroup.HUD, false, "HUD Style", "Fuente, fondo y color de acento global para el HUD.",
            b -> b.choice("font", "Fuente", List.of("Inter", "Sora", "Space Grotesk", "Poppins", "IBM Plex Sans", "JetBrains Mono", "Audiowide", "Minecraft"), "Inter")
                  .choice("background", "Fondo", List.of("None", "Glass", "Solid"), "None")
                  .color("accent", "Acento", 0xFFE0262E)
                  .toggle("shadow", "Sombra de texto", true)
                  .toggle("rounded", "Esquinas redondeadas", true)));
        reg.accept(new SimpleFlagModule("clear_liquids", ModuleGroup.VISUALS, false, "Clear Water & Lava", "Reduce la niebla bajo agua, lava o nieve en polvo.",
            b -> b.toggle("water", "Agua", true)
                  .toggle("lava", "Lava", true)
                  .toggle("powder_snow", "Nieve en polvo", true)
                  .range("clearness", "Claridad", 10, 100, 5, 100, "%")));
        reg.accept(new SimpleFlagModule("cape_cosmetics", ModuleGroup.VISUALS, true, "Cosmetic Cloaks", "Estilo de capa cosmética cliente (física de tela, clásica u ondulada).",
            b -> b.choice("style", "Estilo de capa", List.of("Cloth physics", "Classic", "Wavey Capes"), "Wavey Capes")));
        reg.accept(new SimpleFlagModule("item_position", ModuleGroup.COMBAT, false, "Item Position", "Ajusta posición, escala y manos de los ítems en primera persona.",
            b -> b.toggle("swap_hands", "Intercambiar manos (visual)", false)
                  .choice("item_type", "Tipo de ítem", List.of("All Items", "Empty Hand", "Swords", "Axes", "Maces", "Pickaxes & Tools"), "All Items")
                  .range("scale", "Escala mano principal", 0.1, 3.0, 0.05, 1.0, "x")
                  .toggle("mirror_offhand", "Espejar mano secundaria", true)
                  .range("offhand_scale", "Escala mano secundaria", 0.1, 3.0, 0.05, 1.0, "x")
                  .range("shield_lower", "Bajar escudo", 0.0, 0.8, 0.05, 0.0, "")));
        reg.accept(new SimpleFlagModule("nick_hider", ModuleGroup.UTILITY, false, "Nick Hider", "Oculta las etiquetas de nombre de otros jugadores sobre sus cabezas."));
        reg.accept(new SimpleFlagModule("color_grading", ModuleGroup.VISUALS, false, "Color Grading", "Postprocesado de color: saturación, vibrancia, contraste, calidez y viñeta.",
            b -> b.choice("preset", "Preset", List.of("Custom", "Vivid", "Cinematic", "Warm", "Cold", "Black & White", "Crisp PvP"), "Custom")
                  .range("saturation", "Saturación", 0.0, 2.0, 0.05, 1.0, "x")
                  .range("vibrance", "Vibrancia", -1.0, 1.0, 0.05, 0.0, "")
                  .range("contrast", "Contraste", 0.5, 2.0, 0.05, 1.0, "x")
                  .range("brightness", "Brillo", -0.5, 0.5, 0.05, 0.0, "")
                  .range("warmth", "Calidez", -1.0, 1.0, 0.05, 0.0, "")
                  .range("vignette", "Viñeta", 0.0, 1.0, 0.05, 0.0, "")));
        reg.accept(new SimpleFlagModule("performance_boost", ModuleGroup.UTILITY, false, "Performance Boost", "Presets y ajustes individuales para maximizar FPS.",
            b -> b.choice("preset", "Preset", List.of("Balanced", "Quality", "Max FPS", "Auto"), "Balanced")
                  .range("auto_target_fps", "FPS objetivo (Auto)", 30, 300, 10, 120, " FPS")
                  .range("max_fps", "Max FPS", 10, 260, 10, 120, " FPS")
                  .choice("vsync", "Modo VSync", List.of("Off", "On", "Adaptive"), "Off")
                  .toggle("dynamic_fps", "Dynamic FPS (sin foco)", true)
                  .range("view_distance", "Distancia de visión", 2, 32, 1, 12, " ch")
                  .range("sim_distance", "Distancia de simulación", 5, 32, 1, 8, " ch")
                  .choice("particles", "Partículas", List.of("Minimal", "Decreased", "All"), "All")
                  .toggle("entity_shadows", "Sombras de entidades", true)
                  .toggle("clouds", "Nubes", true)
                  .toggle("smooth_lighting", "Iluminación suave", true)
                  .range("biome_blend", "Mezcla de biomas", 0, 7, 1, 2, "")
                  .range("mipmaps", "Niveles Mipmap", 0, 4, 1, 4, "")));
    }
}
