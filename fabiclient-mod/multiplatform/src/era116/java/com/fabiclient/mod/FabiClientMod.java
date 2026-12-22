package com.fabiclient.mod;

import com.fabiclient.mod.core.ApiClient;
import com.fabiclient.mod.core.CpsTracker;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.core.FabiPaths;
import com.fabiclient.mod.core.LangManager;
import com.fabiclient.mod.core.LauncherBridge;
import com.fabiclient.mod.modules.MultiModule;
import com.fabiclient.mod.modules.MultiModuleRegistry;
import com.fabiclient.mod.platform.EraGuiBridge;
import com.fabiclient.mod.platform.PlatformBridge;
import com.fabiclient.mod.ui.FabiDrawerScreen;
import com.fabiclient.mod.ui.MultiHudRenderer;
import com.fabiclient.mod.ui.MultiMenuView;
import com.fabiclient.mod.waypoints.MultiWaypoints;
import com.fabiclient.mod.waypoints.Waypoint;
import com.fabiclient.mod.ui.ThemeManager;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import java.nio.file.Path;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.glfw.GLFW;

public final class FabiClientMod implements ClientModInitializer {
    public static final String MOD_ID = "fabiclient";
    public static final String BRAND_NAME = "FabiClient Mod";
    public static final String VERSION = FabricLoader.getInstance()
        .getModContainer(MOD_ID)
        .map(c -> c.getMetadata().getVersion().getFriendlyString())
        .orElse("0.0.0");
    public static final Logger LOGGER = LogManager.getLogger(BRAND_NAME);

    private static Path gameDir;
    private static FabiConfig config;
    private static LauncherBridge bridge;
    private static LangManager lang;
    private static ApiClient api;
    private static MultiModuleRegistry modules;
    private static MultiWaypoints waypoints;
    private static CpsTracker cps;

    private static boolean prevMenuDown;
    private static boolean prevWaypointDown;
    private static boolean zooming;
    private static double savedFov = 70.0;
    private static boolean fullbrightApplied;
    private static double savedGamma = 1.0;

    private static int fpsFrames;
    private static int currentFps;
    private static long lastFpsSampleNs = System.nanoTime();

    @Override
    public void onInitializeClient() {
        gameDir = FabricLoader.getInstance().getGameDir();
        FabiPaths.init(gameDir);
        config = FabiConfig.load(gameDir);
        bridge = new LauncherBridge(gameDir);
        if (bridge.apiBase() != null && !bridge.apiBase().isBlank()) {
            config.apiRoot(bridge.apiBase());
        }
        lang = new LangManager();
        lang.reload(config.language());
        api = new ApiClient(gameDir, config.apiRoot(), bridge.token());
        modules = new MultiModuleRegistry(config);
        waypoints = new MultiWaypoints(gameDir);
        cps = new CpsTracker();

        ClientTickEvents.END_CLIENT_TICK.register(FabiClientMod::onClientTick);
        HudRenderCallback.EVENT.register((PoseStack poseStack, float tickDelta) -> onHudRender(poseStack));
        LOGGER.info("{} v{} (MC {}) inicializado.", BRAND_NAME, VERSION, PlatformBridge.get().minecraftVersion());
    }

    private static void onClientTick(Minecraft mc) {
        if (mc == null || mc.options == null) return;

        long win = mc.getWindow().getWindow();
        boolean leftDown = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean rightDown = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        cps.updateButtons(leftDown, rightDown);

        // Fullbright
        MultiModule fb = modules.get("fullbright");
        if (fb != null && fb.isEnabled()) {
            if (!fullbrightApplied) {
                savedGamma = mc.options.gamma;
                fullbrightApplied = true;
            }
            String s = fb.strOpt("strength", "MAX");
            double targetGamma = "MEDIO".equals(s) ? 3.5 : ("ALTO".equals(s) ? 7.0 : 12.0);
            mc.options.gamma = targetGamma;
        } else if (fullbrightApplied) {
            mc.options.gamma = savedGamma;
            fullbrightApplied = false;
        }

        // ToggleSprint
        if (modules.isEnabled("toggle_sprint") && mc.player != null && mc.screen == null) {
            if (mc.options.keyUp.isDown() && !mc.options.keyShift.isDown() && !mc.player.horizontalCollision) {
                mc.player.setSprinting(true);
            }
        }

        // Zoom
        MultiModule zoomMod = modules.get("zoom");
        boolean wantZoom = mc.screen == null && zoomMod != null && zoomMod.isEnabled() && isDown(win, config.zoomKey());
        if (wantZoom) {
            if (!zooming) {
                savedFov = mc.options.fov;
                zooming = true;
            }
            int factor = Math.max(2, Math.min(8, zoomMod.intOpt("factor", 3)));
            double target = Math.max(10.0, savedFov / factor);
            if (zoomMod.boolOpt("smooth", true)) {
                mc.options.fov = mc.options.fov + (target - mc.options.fov) * 0.35;
            } else {
                mc.options.fov = target;
            }
        } else if (zooming) {
            mc.options.fov = savedFov;
            zooming = false;
        }

        if (mc.screen != null) {
            prevMenuDown = isDown(win, config.menuKey());
            prevWaypointDown = isDown(win, config.waypointKey());
            return;
        }

        boolean menuDown = isDown(win, config.menuKey());
        if (menuDown && !prevMenuDown) {
            MultiMenuView view = new MultiMenuView(
                config,
                modules,
                waypoints,
                FabiClientMod::saveConfig,
                PlatformBridge.get().minecraftVersion(),
                mc.player != null && mc.level != null,
                mc.player != null ? mc.player.getX() : 0.0,
                mc.player != null ? mc.player.getY() : 64.0,
                mc.player != null ? mc.player.getZ() : 0.0,
                currentScope(mc),
                currentDim(mc)
            );
            mc.setScreen(new FabiDrawerScreen(view));
        }
        prevMenuDown = menuDown;

        boolean wpDown = isDown(win, config.waypointKey());
        if (wpDown && !prevWaypointDown && modules.isEnabled("waypoints") && mc.player != null && mc.level != null) {
            String scope = currentScope(mc);
            String dim = currentDim(mc);
            int idx = waypoints.matching(scope, dim).size() + 1;
            int col = ThemeManager.ACCENTS[idx % ThemeManager.ACCENTS.length];
            waypoints.add(new Waypoint("Punto #" + idx, scope, dim, mc.player.getX(), mc.player.getY(), mc.player.getZ(), col));
        }
        prevWaypointDown = wpDown;
    }

    private static void onHudRender(PoseStack poseStack) {
        fpsFrames++;
        long now = System.nanoTime();
        if (now - lastFpsSampleNs >= 1_000_000_000L) {
            currentFps = fpsFrames;
            fpsFrames = 0;
            lastFpsSampleNs = now;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null || mc.screen != null) return;
        if (config.hideInF3() && mc.options.renderDebug) return;

        long win = mc.getWindow().getWindow();
        int ping = -1;
        if (mc.getConnection() != null && mc.player != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) ping = info.getLatency();
        }
        ServerData srv = mc.getCurrentServer();
        String serverAddr = srv != null ? srv.ip : "Un jugador";

        MultiHudRenderer.HudSnapshot snap = new MultiHudRenderer.HudSnapshot(
            currentFps,
            ping,
            mc.player != null && mc.level != null,
            mc.player != null ? mc.player.getX() : 0.0,
            mc.player != null ? mc.player.getY() : 0.0,
            mc.player != null ? mc.player.getZ() : 0.0,
            mc.player != null ? mc.player.getYRot() : 0.0f,
            serverAddr,
            currentScope(mc),
            currentDim(mc),
            mc.player != null && mc.player.isSprinting(),
            mc.options.keyUp.isDown(),
            mc.options.keyLeft.isDown(),
            mc.options.keyDown.isDown(),
            mc.options.keyRight.isDown(),
            mc.options.keyJump.isDown(),
            GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS,
            GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS,
            PlatformBridge.get().minecraftVersion()
        );

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        MultiHudRenderer.render(new EraGuiBridge(poseStack, mc.font), config, modules, cps, waypoints, snap, sw, sh);
    }

    private static boolean isDown(long window, int keyCode) {
        return keyCode > 0 && InputConstants.isKeyDown(window, keyCode);
    }

    private static String currentScope(Minecraft mc) {
        ServerData srv = mc.getCurrentServer();
        if (srv != null && srv.ip != null && !srv.ip.isBlank()) {
            return "server:" + srv.ip;
        }
        if (mc.getSingleplayerServer() != null) {
            return "local:" + mc.getSingleplayerServer().getWorldData().getLevelName();
        }
        return "local:default";
    }

    private static String currentDim(Minecraft mc) {
        return mc.level != null ? String.valueOf(mc.level.dimension()) : "overworld";
    }

    public static FabiConfig config() { return config; }
    public static Path gameDir() { return gameDir; }
    public static void saveConfig() { if (config != null && gameDir != null) config.save(gameDir); }
    public static LauncherBridge bridge() { return bridge; }
    public static LangManager lang() { return lang; }
    public static ApiClient api() { return api; }
    public static MultiModuleRegistry modules() { return modules; }
    public static MultiWaypoints waypoints() { return waypoints; }
    public static CpsTracker cps() { return cps; }
}
