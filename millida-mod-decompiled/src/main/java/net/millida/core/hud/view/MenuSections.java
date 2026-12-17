/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.ToIntFunction;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.i18n.Lang;

final class MenuSections {
    static final String ALL = "all";
    static final String FIGHT = "fight";
    static final String WORLD = "world";
    static final String PLAYER = "player";
    static final String CAMERA = "camera";
    static final String INFO = "info";
    static final String SCREEN = "screen";
    static final String CHAT = "chat";
    static final String GAME = "game";
    static final String SOUND = "sound";
    static final String SPEED = "speed";
    static final String WINDOW = "window";
    static final String ENTITIES = "entities";
    static final String ANARCHY = "mode:anarchy";
    static final String BEDWARS = "mode:bedwars";
    static final String SKYWARS = "mode:skywars";
    static final List<String> MODES = Collections.unmodifiableList(Arrays.asList("mode:anarchy", "mode:bedwars", "mode:skywars"));
    private static final Map<String, String> SECTION = new HashMap<String, String>();
    private static final Map<String, Set<String>> MODE = new HashMap<String, Set<String>>();

    private static void put(String section, String ... ids) {
        for (String id : ids) {
            SECTION.put(id, section);
        }
    }

    private static void mode(String mode, String ... ids) {
        MODE.put(mode, new HashSet<String>(Arrays.asList(ids)));
    }

    private MenuSections() {
    }

    static int colourOf(String moduleId) {
        String section;
        String string = section = moduleId == null ? null : SECTION.get(moduleId);
        if (section == null) {
            return 0;
        }
        switch (section) {
            case "fight": {
                return -1750963;
            }
            case "world": {
                return -10566067;
            }
            case "player": {
                return -30148;
            }
            case "camera": {
                return -11563521;
            }
            case "info": {
                return -13650520;
            }
            case "screen": {
                return -7709450;
            }
            case "chat": {
                return -12604939;
            }
            case "game": {
                return -2055640;
            }
            case "sound": {
                return -49499;
            }
            case "speed": 
            case "entities": {
                return -15091318;
            }
        }
        return 0;
    }

    static String of(HudModule module) {
        String known = SECTION.get(module.id());
        if (known != null) {
            return known;
        }
        HudCategory category = module.category();
        if (category == HudCategory.PVP) {
            return FIGHT;
        }
        if (category == HudCategory.CAMERA) {
            return CAMERA;
        }
        if (category == HudCategory.CHAT) {
            return CHAT;
        }
        if (category == HudCategory.INFO) {
            return module.group() == HudGroup.HUD ? INFO : GAME;
        }
        if (category == HudCategory.MOVEMENT) {
            return module.group() == HudGroup.HUD ? INFO : GAME;
        }
        return module.group() == HudGroup.VISUALS ? WORLD : (module.group() == HudGroup.HUD ? SCREEN : GAME);
    }

    static List<String> order(HudGroup group) {
        switch (group) {
            case VISUALS: {
                return Arrays.asList(FIGHT, WORLD, PLAYER, CAMERA);
            }
            case HUD: {
                return Arrays.asList(INFO, FIGHT, WORLD, SCREEN);
            }
            case OPTIMIZATION: {
                return Arrays.asList(SPEED, WORLD, ENTITIES, "particles", WINDOW);
            }
        }
        return Arrays.asList(GAME, CHAT, CAMERA, SOUND);
    }

    static boolean mode(String chip) {
        return chip != null && chip.startsWith("mode:");
    }

    static boolean in(String chip, HudModule module) {
        Set<String> ids = MODE.get(chip);
        return ids != null && ids.contains(module.id());
    }

    static String title(String chip) {
        return Lang.tr("menu.section." + chip.replace("mode:", "mode_"));
    }

    static String icon(String chip) {
        if (ANARCHY.equals(chip)) {
            return "mode-anarchy";
        }
        if (BEDWARS.equals(chip)) {
            return "mode-bedwars";
        }
        if (SKYWARS.equals(chip)) {
            return "mode-skywars";
        }
        if (ALL.equals(chip)) {
            return "sec-all";
        }
        if ("particles".equals(chip)) {
            return "m-particles";
        }
        return "sec-" + chip;
    }

    static {
        MenuSections.put(FIGHT, "hit_color", "damage_tint", "low_fire", "low_shield", "old_animations", "particle_changer", "hit_particles", "hit_sounds", "kill_effect", "target_marker", "hitboxes", "totem_animation", "skin_totem", "custom_hand", "hand_shaders", "weapon_models", "crosshair", "block_outline", "hit_stop", "swing_trail", "crit_ring");
        MenuSections.put(WORLD, "fullbright", "weather", "atmosphere", "sky", "cave_dust", "falling_leaves", "fireflies", "world_particles", "effect_particles", "water_splashes", "dynamic_light", "light_level", "chunk_borders", "sonar", "color_saturation", "item_physics", "pickup_burst", "explosions", "block_animations", "footprints", "clouds_fog", "sun_rays", "graphics", "end_crystals", "voxel_particles", "chunk_fade", "step_effects", "rare_flare", "drop_labels", "film_look", "color_filter");
        MenuSections.put(PLAYER, "own_nametag", "nametag_style", "aura", "trails", "jump_circles", "eating_animation", "body_glow", "baby_mode", "skin_layers_3d", "wavey_cape", "third_person_anims", "living_animations", "custom_glint", "live_cosmetics", "hide_armor", "graffiti", "quick_outfits", "elytra_effects");
        MenuSections.put(CAMERA, "fov_changer", "fov_dynamic", "no_bobbing", "no_hurt_cam", "motion_blur", "aspect_ratio", "menu_blur", "menu_scene", "menu_style", "loading_screen", "animations", "no_fluid_overlay", "first_person_body", "freelook", "zoom", "tape_mouse", "custom_font", "cinematic_transitions", "camera_tilt", "killcam", "cinema_mode", "photo_mode", "death_moments", "session_card", "shoulder_camera");
        MenuSections.put(FIGHT, "trajectory");
        MenuSections.put(INFO, "fps", "ping", "coordinates", "direction", "clock", "memory", "server_address", "day_counter", "playtime", "pack_display", SPEED, "dynamic_island");
        MenuSections.put(FIGHT, "armor_status", "armor_alert", "attack_cooldown", "combo", "item_cooldowns", "cps", "item_counter", "keystrokes", "potion_effects", "potion_counter", "reach_display", "target_hud", "tnt_timer", "totem_tracker", "saturation", "hit_markers", "damage_direction", "attack_indicator", "damage_numbers", "kill_feed", "kill_streak");
        MenuSections.put(WORLD, "minimap", "waila", "death_point", "pickup_log", "new_item_mark", "inventory_hud", "hotkeys");
        MenuSections.put(SCREEN, "action_bar", "boss_bar", "titles", "scoreboard", "scoreboard_look", "better_f1", "autohide_hud", "hotbar_keys", "xp_color");
        MenuSections.put(CHAT, "millida_chat", "speech_bubbles", "autotext", CHAT, "chat_heads", "chat_history", "command_safe", "streamer_mode");
        MenuSections.put(GAME, "auto_reconnect", "auto_respawn", "toggle_sprint", "lock_slot", "container_preview", "tooltip_info", "waypoints", "rarity_slots", "inventory_search", "live_inventory", "ping_marks", "tooltip_frame", "slot_sweep", "inventory_sort");
        MenuSections.put(SOUND, "sound_controller", "ui_sounds", "sound_physics", "footsteps", "ambient_sounds");
        MenuSections.put(SPEED, "optimization", "frame_generation", "upscaling");
        MenuSections.put(ENTITIES, "culling", "light_entities");
        MenuSections.put(WINDOW, "windowed_fullscreen", "unfocused_fps");
        MenuSections.put(FIGHT, "fall_damage", "arrow_tags");
        MenuSections.put(PLAYER, "armor_color");
        MenuSections.mode(ANARCHY, "coordinates", "direction", "minimap", "waila", "death_point", "armor_status", "armor_alert", "potion_effects", "totem_tracker", "inventory_hud", "pickup_log", "saturation", "clock", "day_counter", "fullbright", "light_level", "chunk_borders", "weather", "freelook", "zoom", "auto_reconnect", "auto_respawn", "container_preview", "tooltip_info", "lock_slot", "waypoints", "toggle_sprint", "chat_history", "command_safe", "skin_totem", "totem_animation", "no_hurt_cam", "low_fire", "low_shield", "dynamic_light", "optimization", "culling", "light_entities");
        MenuSections.mode(BEDWARS, "fps", "ping", "cps", "keystrokes", "armor_status", "potion_effects", "item_counter", "tnt_timer", "combo", "reach_display", "target_hud", "hit_color", "low_fire", "old_animations", "no_hurt_cam", "no_bobbing", "fov_changer", "crosshair", "block_outline", "hitboxes", "toggle_sprint", "zoom", "freelook", "particle_changer", "hit_particles", "kill_effect", "target_marker", "weather", "fullbright", "optimization", "auto_reconnect");
        MenuSections.mode(SKYWARS, "fps", "ping", "cps", "keystrokes", "armor_status", "armor_alert", "potion_effects", "potion_counter", "item_counter", "combo", "reach_display", "target_hud", "item_cooldowns", "hit_color", "low_fire", "low_shield", "old_animations", "no_hurt_cam", "crosshair", "block_outline", "hitboxes", "toggle_sprint", "zoom", "kill_effect", "target_marker", "fullbright", "weather", "optimization", "auto_reconnect");
        PxArt.moduleTints(new ToIntFunction<String>(){

            @Override
            public int applyAsInt(String moduleId) {
                return MenuSections.colourOf(moduleId);
            }
        });
    }
}

