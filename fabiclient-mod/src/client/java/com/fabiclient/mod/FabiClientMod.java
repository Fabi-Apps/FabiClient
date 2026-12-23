package com.fabiclient.mod;

import com.fabiclient.mod.core.ApiClient;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.core.FabiPaths;
import com.fabiclient.mod.core.LangManager;
import com.fabiclient.mod.core.MenuCommand;
import com.fabiclient.mod.core.LauncherBridge;
import com.fabiclient.mod.core.TextureCache;
import com.fabiclient.mod.core.WindowIconHelper;
import com.fabiclient.mod.cosmetics.CosmeticsService;
import com.fabiclient.mod.cosmetics.EmoteManager;
import com.fabiclient.mod.cosmetics.SkinCapeResolver;
import com.fabiclient.mod.combat.FightRecapTracker;
import com.fabiclient.mod.modules.FabiModule;
import com.fabiclient.mod.modules.ModuleRegistry;
import com.fabiclient.mod.modules.impl.ExtraFeatureModules;
import com.fabiclient.mod.modules.impl.ExtraHudModules;
import com.fabiclient.mod.rewind.RewindManager;
import com.fabiclient.mod.worldmap.WorldMapTracker;
import com.fabiclient.mod.ui.EmoteWheelOverlay;
import com.fabiclient.mod.ui.HudEditorScreen;
import com.fabiclient.mod.ui.fabi.compat.FabiModulesBridge;
import com.fabiclient.mod.ui.fabi.drawer.FabiDrawerScreen;
import com.fabiclient.mod.ui.fabi.scene.WorldCapture;
import com.fabiclient.mod.ui.fabi.scene.WorldMemory;
import com.fabiclient.mod.ui.QuickPanelOverlay;
import com.fabiclient.mod.ui.ThemeManager;
import com.fabiclient.mod.ui.ToastOverlay;
import com.fabiclient.mod.ui.UiAudio;
import com.fabiclient.mod.ui.UiGfx;
import com.fabiclient.mod.waypoints.QuickWaypointScreen;
import com.fabiclient.mod.waypoints.WaypointManager;
import com.fabiclient.mod.waypoints.WaypointWorldRenderer;
import com.fabiclient.mod.waypoints.WorldVisualsRenderer;
import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.Path;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FabiClientMod implements ClientModInitializer {
    public static final String MOD_ID = "fabiclient";
    public static final String BRAND_NAME = "FabiClient Mod";
    public static final Logger LOGGER = LoggerFactory.getLogger(BRAND_NAME);

    private static Path gameDir;
    private static FabiConfig config;
    private static LauncherBridge bridge;
    private static LangManager lang;
    private static ApiClient api;
    private static TextureCache textures;
    private static WaypointManager waypoints;
    private static RewindManager rewind;
    private static CosmeticsService cosmetics;
    private static SkinCapeResolver skinResolver;
    private static EmoteManager emotes;
    private static ModuleRegistry modules;

    private static boolean prevMenuDown;
    private static boolean prevQuickDown;
    private static boolean prevWaypointDown;
    private static boolean prevEmoteDown;

    @Override
    public void onInitializeClient() {
        gameDir = FabricLoader.getInstance().getGameDir();
        config = FabiConfig.load(gameDir);
        com.fabiclient.mod.ui.fabi.scene.SceneBackdrop.motion(config.menuAnimations());
        FabiPaths.init(gameDir);
        bridge = new LauncherBridge(gameDir);
        if (bridge.apiBase() != null && !bridge.apiBase().isBlank()) {
            config.apiRoot(bridge.apiBase());
        }
        lang = new LangManager();
        lang.reload(config.language());
        api = new ApiClient(gameDir, config.apiRoot(), bridge.token());
        textures = new TextureCache(api, bridge);
        waypoints = new WaypointManager(gameDir);
        rewind = new RewindManager(gameDir);
        cosmetics = new CosmeticsService(api, bridge, textures);
        skinResolver = new SkinCapeResolver(api, textures);
        emotes = new EmoteManager();
        modules = new ModuleRegistry(config);
        FabiModulesBridge.init();

        ClientLifecycleEvents.CLIENT_STARTED.register(WindowIconHelper::applyIfNeeded);
        ClientTickEvents.END_CLIENT_TICK.register(FabiClientMod::onClientTick);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "hud_overlay"), FabiClientMod::onHudRender);
        WorldRenderEvents.AFTER_ENTITIES.register(ctx -> {
            WaypointWorldRenderer.renderBeacons(ctx);
            WorldVisualsRenderer.renderAfterEntities(ctx);
        });

        cosmetics.refreshCatalogAsync();
        MenuCommand.register();
        WorldMemory.root(gameDir.resolve(WorldMemory.FOLDER));
        WorldCapture.install();
        String version = FabricLoader.getInstance()
            .getModContainer(MOD_ID)
            .map(c -> c.getMetadata().getVersion().getFriendlyString())
            .orElse("0.0.0");
        LOGGER.info("{} v{} inicializado (API: {}).", BRAND_NAME, version, config.apiRoot());
    }

    private static void onClientTick(Minecraft mc) {
        WindowIconHelper.applyIfNeeded(mc);
        modules.tickAll(mc);
        rewind.tick(mc);
        cosmetics.tickPlayers(mc);
        WorldMapTracker.tick(mc);
        FightRecapTracker.tick(mc);
        ExtraHudModules.tickStats(mc);
        ExtraFeatureModules.tickHotkeys(mc);

        if (mc.screen != null) {
            prevMenuDown = isDown(mc, config.menuKey());
            prevQuickDown = isDown(mc, modules.get("quick_panel").intOpt("key", config.quickPanelKey()));
            prevWaypointDown = isDown(mc, modules.get("waypoints").intOpt("key", config.waypointKey()));
            prevEmoteDown = isDown(mc, config.emoteWheelKey());
            return;
        }

        boolean menuDown = isDown(mc, config.menuKey());
        if (menuDown && !prevMenuDown) {
            UiAudio.open();
            mc.setScreen(new FabiDrawerScreen());
        }
        prevMenuDown = menuDown;

        int qpKey = modules.get("quick_panel").intOpt("key", config.quickPanelKey());
        boolean quickDown = isDown(mc, qpKey);
        if (quickDown && !prevQuickDown && modules.isEnabled("quick_panel")) {
            mc.setScreen(new QuickPanelOverlay(qpKey));
        }
        prevQuickDown = quickDown;

        int wpKey = modules.get("waypoints").intOpt("key", config.waypointKey());
        boolean wpDown = isDown(mc, wpKey);
        if (wpDown && !prevWaypointDown && modules.isEnabled("waypoints") && mc.player != null && mc.level != null) {
            UiAudio.open();
            mc.setScreen(new QuickWaypointScreen());
        }
        prevWaypointDown = wpDown;

        int emKey = config.emoteWheelKey();
        boolean emoteDown = isDown(mc, emKey);
        if (emoteDown && !prevEmoteDown && mc.player != null) {
            mc.setScreen(new EmoteWheelOverlay(emKey));
        }
        prevEmoteDown = emoteDown;
    }

    private static void onHudRender(GuiGraphics gfx, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null) return;
        if (config.hideInF3() && mc.gui.getDebugOverlay().showDebugScreen()) return;

        ThemeManager.Palette p = ThemeManager.current(config);
        boolean overlayScreen = mc.screen == null
            || mc.screen instanceof QuickPanelOverlay
            || mc.screen instanceof EmoteWheelOverlay;

        if (overlayScreen) {
            float sw = mc.getWindow().getGuiScaledWidth();
            float sh = mc.getWindow().getGuiScaledHeight();

            for (FabiModule mod : modules.hudModules()) {
                if (mod.isEnabled()) {
                    mod.renderHud(gfx, mc, p, sw, sh, false);
                }
            }

            if (rewind.isRecording() && modules.isEnabled("rewind") && modules.get("rewind").boolOpt("indicator", true)) {
                int bx = Math.round(sw) - 56;
                int by = 10;
                UiGfx.panel(gfx, bx, by, 46, 15, 0xCC16181D, 0xFFFF4A5E, p.pixel());
                gfx.fill(bx + 5, by + 5, bx + 10, by + 10, 0xFFFF4A5E);
                gfx.drawString(mc.font, "REC", bx + 14, by + 4, 0xFFF4F7FA, false);
            }

            WaypointWorldRenderer.renderScreenLabels(gfx, mc, p);
        }

        if (!(mc.screen instanceof HudEditorScreen)) {
            ToastOverlay.render(gfx, mc, p);
        }
    }

    private static boolean isDown(Minecraft mc, int keyCode) {
        return keyCode > 0 && InputConstants.isKeyDown(mc.getWindow(), keyCode);
    }

    public static FabiConfig config() { return config; }
    public static Path gameDir() { return gameDir; }
    public static void saveConfig() { if (config != null && gameDir != null) config.save(gameDir); }
    public static LauncherBridge bridge() { return bridge; }
    public static LangManager lang() { return lang; }
    public static ApiClient api() { return api; }
    public static TextureCache textures() { return textures; }
    public static ModuleRegistry modules() { return modules; }
    public static WaypointManager waypoints() { return waypoints; }
    public static RewindManager rewind() { return rewind; }
    public static CosmeticsService cosmetics() { return cosmetics; }
    public static SkinCapeResolver skinResolver() { return skinResolver; }
    public static EmoteManager emotes() { return emotes; }
    public static boolean isSoundsEnabled() { return config != null && config.soundsEnabled(); }

    /** Whether the ported Velo menus (title screen + pause menu) are active: the "menu_style" module gates them. */
    public static boolean menuStyleEnabled() {
        return config != null && modules != null && modules.isEnabled("menu_style");
    }
}
