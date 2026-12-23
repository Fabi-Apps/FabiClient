package com.fabiclient.mod.modules.impl;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import com.fabiclient.mod.modules.ModuleGroup;
import com.fabiclient.mod.modules.ModuleOption;
import com.fabiclient.mod.ui.ThemeManager;
import com.fabiclient.mod.ui.fabi.PlayerHeads;
import com.fabiclient.mod.ui.fabi.hud.HudLook;
import com.fabiclient.mod.ui.fabi.title.MenuKit;
import com.fabiclient.mod.ui.fabi.widget.FabiDraw;
import com.fabiclient.mod.waypoints.Waypoint;
import com.mojang.blaze3d.platform.InputConstants;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

public final class HudWidgets {
    private static final long SESSION_START_MS = System.currentTimeMillis();
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();
    private static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static LivingEntity lastTarget;
    private static long lastTargetAt;

    private HudWidgets() {}

    public static void recordMouseClick(int button) {
        long now = System.currentTimeMillis();
        if (button == 0) LEFT_CLICKS.addLast(now);
        else if (button == 1) RIGHT_CLICKS.addLast(now);
    }

    public static void recordTargetHit(Entity entity) {
        if (entity instanceof LivingEntity le) {
            lastTarget = le;
            lastTargetAt = System.currentTimeMillis();
        }
    }

    public static int cpsCount(boolean left) {
        long cutoff = System.currentTimeMillis() - 1000L;
        Deque<Long> q = left ? LEFT_CLICKS : RIGHT_CLICKS;
        while (!q.isEmpty() && q.peekFirst() < cutoff) q.pollFirst();
        return q.size();
    }

    /**
     * Dibuja el rostro real de cualquier entidad en coordenadas de pantalla GUI (fuera de escalados de {@code pose()}):
     * - Jugadores: cabeza real de la skin (con sombrero).
     * - Criaturas y animales: modelo 3D en vivo recortado y enfocado en la cabeza.
     * - Respaldo seguro: huevo generador o inicial con color.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void drawEntityPortrait(GuiGraphics gfx, Minecraft mc, LivingEntity entity,
                                          int sx1, int sy1, int size, String fallbackName, int accentColor) {
        int sx2 = sx1 + size;
        int sy2 = sy1 + size;
        if (size <= 0) return;

        if (entity instanceof Player player) {
            PlayerInfo pi = mc.getConnection() != null ? mc.getConnection().getPlayerInfo(player.getUUID()) : null;
            if (pi != null) {
                PlayerFaceRenderer.draw(gfx, pi.getSkin(), sx1, sy1, size);
                return;
            }
            PlayerHeads.draw(gfx, player.getUUID().toString(), player.getName().getString(), sx1, sy1, size);
            return;
        }

        if (entity != null && mc.getEntityRenderDispatcher() != null) {
            try {
                EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
                EntityRenderer renderer = dispatcher.getRenderer(entity);
                EntityRenderState state = renderer.createRenderState(entity, 1.0f);
                state.lightCoords = 0xF000F0;
                state.shadowPieces.clear();
                state.outlineColor = 0;
                if (state instanceof LivingEntityRenderState lrs) {
                    lrs.bodyRot = 180f + 16f;
                    lrs.yRot = 0f;
                    lrs.xRot = 0f;
                    lrs.walkAnimationSpeed = 0f;
                    lrs.hasRedOverlay = entity.hurtTime > 0;
                }
                float bbH = Math.max(0.35f, entity.getBbHeight());
                float bbW = Math.max(0.30f, entity.getBbWidth());
                float eye = Math.max(0.15f, Math.min(bbH * 0.94f, entity.getEyeHeight()));
                float headExtent = Math.max(0.36f, Math.min(0.90f, Math.min(bbW * 0.78f, bbH * 0.50f)));
                float scalePx = size * 0.88f / headExtent;
                float focusY = eye - Math.min(0.16f, bbH * 0.08f);
                Quaternionf worldRot = new Quaternionf().rotateZ((float) Math.PI);
                Quaternionf tilt = new Quaternionf();
                gfx.enableScissor(sx1, sy1, sx2, sy2);
                try {
                    gfx.submitEntityRenderState(state, scalePx, new Vector3f(0f, focusY, 0f), worldRot, tilt, sx1, sy1, sx2, sy2);
                } finally {
                    gfx.disableScissor();
                }
                return;
            } catch (Throwable ignored) {
                // Si una entidad concreta no puede renderizarse en GUI, cae al respaldo.
            }

            try {
                SpawnEggItem egg = SpawnEggItem.byId(entity.getType());
                if (egg != null) {
                    ItemStack eggStack = new ItemStack(egg);
                    int ix = sx1 + (size - 16) / 2;
                    int iy = sy1 + (size - 16) / 2;
                    gfx.renderItem(eggStack, ix, iy);
                    return;
                }
            } catch (Throwable ignored) {
            }
        }

        String letter = (fallbackName == null || fallbackName.isEmpty())
            ? "?" : fallbackName.substring(0, 1).toUpperCase(Locale.ROOT);
        int lw = HudLook.measure(letter);
        int lh = HudLook.lineHeight();
        HudLook.draw(gfx, letter, sx1 + (size - lw) / 2, sy1 + (size - lh) / 2, accentColor);
    }

    private static abstract class TextBadgeModule extends FabiModule {
        private static final int DEF_TEXT = 0xFFF1F5F9;
        private static final int DEF_BG = 0x9912151B;

        protected TextBadgeModule(String id, ModuleGroup group, boolean defOn, float x, float y) {
            super(id, group, defOn, true, x, y);
            addOption(new ModuleOption.Toggle("bg", "opt.hud.bg", "Fondo del panel", true));
            addOption(new ModuleOption.Color("text_color", "opt.hud.text_color", "Color del texto", DEF_TEXT));
            addOption(new ModuleOption.Color("bg_color", "opt.hud.bg_color", "Color de fondo", DEF_BG));
            addOption(new ModuleOption.Toggle("brackets", "opt.hud.brackets", "Corchetes [ ]", false));
        }

        protected abstract String computeLine(Minecraft mc, boolean preview);

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette palette, float sw, float sh, boolean preview) {
            String raw = computeLine(mc, preview);
            if (raw == null || raw.isEmpty()) return;

            boolean brackets = boolOpt("brackets", false);
            boolean drawBg = boolOpt("bg", true) && HudLook.hasBackground();
            int customBg = intOpt("bg_color", DEF_BG);
            int textCol = HudLook.own(intOpt("text_color", DEF_TEXT), DEF_TEXT, 0xFFFFFFFF);

            String[] parts = brackets ? new String[] { "[" + raw + "]", "" } : HudLook.splitStat(raw);
            int w = HudLook.statWidth(parts[0], parts[1], drawBg);
            int h = HudLook.statHeight(drawBg);
            setRenderedSize(w, h);

            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            float sc = scale();

            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(sc, sc);
            drawBadge(gfx, 0, 0, parts[0], parts[1], textCol, drawBg, customBg, DEF_BG, w, h);
            gfx.pose().popMatrix();
        }
    }

    /** Dibuja una insignia de estadística alineada con los márgenes internos del panel Velo. */
    static void drawBadge(GuiGraphics gfx, int x, int y, String val, String unit, int valColor,
                          boolean drawBg, int customBg, int defaultBg, int w, int h) {
        if (drawBg) {
            if (customBg != defaultBg) {
                HudLook.tintedPanel(gfx, x, y, w, h, HudLook.radiusFor(h), customBg, 0x24FFFFFF);
            } else {
                HudLook.stylePanel(gfx, x, y, w, h);
            }
            int tx = x + 7;
            int ty = y + 4;
            HudLook.draw(gfx, val, tx, ty, valColor);
            if (unit != null && !unit.isEmpty()) {
                HudLook.drawLabel(gfx, unit, tx + HudLook.measure(val) + 3, ty, HudLook.MUTED_TEXT);
            }
        } else {
            HudLook.draw(gfx, val, x, y, valColor);
            if (unit != null && !unit.isEmpty()) {
                HudLook.drawLabel(gfx, unit, x + HudLook.measure(val) + 3, y, HudLook.MUTED_TEXT);
            }
        }
    }

    public static final class FpsModule extends TextBadgeModule {
        public FpsModule() { super("fps", ModuleGroup.HUD, true, 0.015f, 0.015f); }
        @Override public String fallbackTitle() { return "FPS"; }
        @Override public String fallbackDescription() { return "Muestra los fotogramas por segundo en tiempo real."; }
        @Override protected String computeLine(Minecraft mc, boolean preview) { return mc.getFps() + " FPS"; }

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette palette, float sw, float sh, boolean preview) {
            renderStatBadge(this, gfx, sw, sh, String.valueOf(mc.getFps()), "FPS", boolOpt("brackets", false));
        }
    }

    private static void renderStatBadge(TextBadgeModule mod, GuiGraphics gfx, float sw, float sh,
                                        String val, String unit, boolean brackets) {
        String v = brackets ? "[" + val + (unit.isEmpty() ? "" : " " + unit) + "]" : val;
        String u = brackets ? "" : unit;
        boolean drawBg = mod.boolOpt("bg", true) && HudLook.hasBackground();
        int customBg = mod.intOpt("bg_color", TextBadgeModule.DEF_BG);
        int textCol = HudLook.own(mod.intOpt("text_color", TextBadgeModule.DEF_TEXT), TextBadgeModule.DEF_TEXT, 0xFFFFFFFF);
        int w = HudLook.statWidth(v, u, drawBg);
        int h = HudLook.statHeight(drawBg);
        mod.setRenderedSize(w, h);
        int x = Math.round(mod.normX() * sw);
        int y = Math.round(mod.normY() * sh);
        gfx.pose().pushMatrix();
        gfx.pose().translate(x, y);
        gfx.pose().scale(mod.scale(), mod.scale());
        drawBadge(gfx, 0, 0, v, u, textCol, drawBg, customBg, TextBadgeModule.DEF_BG, w, h);
        gfx.pose().popMatrix();
    }

    public static final class CpsModule extends TextBadgeModule {
        public CpsModule() {
            super("cps", ModuleGroup.HUD, true, 0.015f, 0.055f);
            addOption(new ModuleOption.Toggle("rmb", "opt.cps.rmb", "Mostrar clic derecho", true));
        }
        @Override public String fallbackTitle() { return "CPS"; }
        @Override public String fallbackDescription() { return "Contador de clics por segundo (LMB / RMB)."; }
        @Override protected String computeLine(Minecraft mc, boolean preview) {
            int l = cpsCount(true);
            int r = cpsCount(false);
            return boolOpt("rmb", true) ? l + " | " + r + " CPS" : l + " CPS";
        }
        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette palette, float sw, float sh, boolean preview) {
            int l = cpsCount(true);
            int r = cpsCount(false);
            String val = boolOpt("rmb", true) ? l + " | " + r : String.valueOf(l);
            renderStatBadge(this, gfx, sw, sh, val, "CPS", boolOpt("brackets", false));
        }
    }

    public static final class PingModule extends TextBadgeModule {
        public PingModule() { super("ping", ModuleGroup.HUD, true, 0.015f, 0.095f); }
        @Override public String fallbackTitle() { return "Ping"; }
        @Override public String fallbackDescription() { return "Latencia actual de conexión en milisegundos."; }
        @Override protected String computeLine(Minecraft mc, boolean preview) {
            if (mc.player != null && mc.getConnection() != null) {
                PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
                if (info != null) return info.getLatency() + " ms";
            }
            return mc.isLocalServer() ? "Local" : "0 ms";
        }
        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette palette, float sw, float sh, boolean preview) {
            if (mc.player != null && mc.getConnection() != null) {
                PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
                if (info != null) {
                    renderStatBadge(this, gfx, sw, sh, String.valueOf(info.getLatency()), "ms", boolOpt("brackets", false));
                    return;
                }
            }
            if (mc.isLocalServer()) {
                renderStatBadge(this, gfx, sw, sh, "Local", "PING", boolOpt("brackets", false));
            } else {
                renderStatBadge(this, gfx, sw, sh, "0", "ms", boolOpt("brackets", false));
            }
        }
    }

    public static final class SpeedModule extends TextBadgeModule {
        public SpeedModule() { super("speed", ModuleGroup.HUD, false, 0.015f, 0.135f); }
        @Override public String fallbackTitle() { return "Velocidad"; }
        @Override public String fallbackDescription() { return "Velocidad de movimiento horizontal en bloques/segundo."; }
        @Override protected String computeLine(Minecraft mc, boolean preview) {
            if (mc.player == null) return "0.00 b/s";
            double dx = mc.player.getX() - mc.player.xo;
            double dz = mc.player.getZ() - mc.player.zo;
            return String.format(Locale.ROOT, "%.2f b/s", Math.sqrt(dx * dx + dz * dz) * 20.0);
        }
        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette palette, float sw, float sh, boolean preview) {
            double bps = 0.0;
            if (mc.player != null) {
                double dx = mc.player.getX() - mc.player.xo;
                double dz = mc.player.getZ() - mc.player.zo;
                bps = Math.sqrt(dx * dx + dz * dz) * 20.0;
            }
            renderStatBadge(this, gfx, sw, sh, String.format(Locale.ROOT, "%.2f", bps), "b/s", boolOpt("brackets", false));
        }
    }

    public static final class ClockModule extends TextBadgeModule {
        public ClockModule() { super("clock", ModuleGroup.HUD, false, 0.88f, 0.015f); }
        @Override public String fallbackTitle() { return "Reloj"; }
        @Override public String fallbackDescription() { return "Hora actual del sistema."; }
        @Override protected String computeLine(Minecraft mc, boolean preview) {
            return new SimpleDateFormat("HH:mm:ss").format(new Date());
        }
        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette palette, float sw, float sh, boolean preview) {
            renderStatBadge(this, gfx, sw, sh, computeLine(mc, preview), "", boolOpt("brackets", false));
        }
    }

    public static final class MemoryModule extends TextBadgeModule {
        public MemoryModule() { super("memory", ModuleGroup.HUD, false, 0.86f, 0.055f); }
        @Override public String fallbackTitle() { return "Memoria RAM"; }
        @Override public String fallbackDescription() { return "Porcentaje y MB de memoria usada por el cliente."; }
        @Override protected String computeLine(Minecraft mc, boolean preview) {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
            long max = rt.maxMemory() / (1024L * 1024L);
            return "RAM " + used + "/" + max + " MB";
        }
        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette palette, float sw, float sh, boolean preview) {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
            long max = rt.maxMemory() / (1024L * 1024L);
            renderStatBadge(this, gfx, sw, sh, used + "/" + max + " MB", "RAM", boolOpt("brackets", false));
        }
    }

    public static final class ServerModule extends TextBadgeModule {
        public ServerModule() { super("server", ModuleGroup.HUD, false, 0.015f, 0.175f); }
        @Override public String fallbackTitle() { return "Servidor"; }
        @Override public String fallbackDescription() { return "Dirección del servidor actual."; }
        @Override protected String computeLine(Minecraft mc, boolean preview) {
            if (FabiClientMod.modules().isEnabled("streamer_mode")) return "Servidor oculto";
            if (mc.getCurrentServer() != null) return mc.getCurrentServer().ip;
            return mc.isLocalServer() ? "Un jugador" : "Sin servidor";
        }
        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette palette, float sw, float sh, boolean preview) {
            renderStatBadge(this, gfx, sw, sh, computeLine(mc, preview), "", boolOpt("brackets", false));
        }
    }

    public static final class DayPlaytimeModule extends TextBadgeModule {
        public DayPlaytimeModule() { super("day_playtime", ModuleGroup.HUD, false, 0.015f, 0.215f); }
        @Override public String fallbackTitle() { return "Día y Sesión"; }
        @Override public String fallbackDescription() { return "Día del mundo y duración de la sesión."; }
        @Override protected String computeLine(Minecraft mc, boolean preview) {
            long sec = (System.currentTimeMillis() - SESSION_START_MS) / 1000L;
            String dur = String.format(Locale.ROOT, "%02d:%02d", sec / 60, sec % 60);
            long day = mc.level == null ? 0L : (mc.level.getDayTime() / 24000L);
            return "Día " + day + " · " + dur;
        }
        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette palette, float sw, float sh, boolean preview) {
            long sec = (System.currentTimeMillis() - SESSION_START_MS) / 1000L;
            String dur = String.format(Locale.ROOT, "%02d:%02d", sec / 60, sec % 60);
            long day = mc.level == null ? 0L : (mc.level.getDayTime() / 24000L);
            renderStatBadge(this, gfx, sw, sh, "Día " + day, dur, boolOpt("brackets", false));
        }
    }

    public static final class DirectionModule extends TextBadgeModule {
        private static final String[] DIRS = { "S", "SO", "O", "NO", "N", "NE", "E", "SE" };
        public DirectionModule() { super("direction", ModuleGroup.HUD, false, 0.45f, 0.015f); }
        @Override public String fallbackTitle() { return "Dirección"; }
        @Override public String fallbackDescription() { return "Brújula con orientación cardinal y grados."; }
        @Override protected String computeLine(Minecraft mc, boolean preview) {
            if (mc.player == null) return "N 180°";
            float yaw = ((mc.player.getYRot() % 360f) + 360f) % 360f;
            int idx = Math.round(yaw / 45f) % 8;
            return DIRS[idx] + " " + Math.round(yaw) + "°";
        }
        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette palette, float sw, float sh, boolean preview) {
            float yaw = mc.player == null ? 180f : ((mc.player.getYRot() % 360f) + 360f) % 360f;
            int idx = Math.round(yaw / 45f) % 8;
            renderStatBadge(this, gfx, sw, sh, DIRS[idx], Math.round(yaw) + "°", boolOpt("brackets", false));
        }
    }

    public static final class CoordinatesModule extends FabiModule {
        public CoordinatesModule() {
            super("coordinates", ModuleGroup.HUD, true, true, 0.015f, 0.145f);
            addOption(new ModuleOption.Toggle("biome", "opt.coords.biome", "Mostrar bioma", true));
            addOption(new ModuleOption.Toggle("nether", "opt.coords.nether", "Mostrar equiv. Nether", true));
            addOption(new ModuleOption.Toggle("bg", "opt.hud.bg", "Fondo del panel", true));
        }

        @Override public String fallbackTitle() { return "Coordenadas"; }
        @Override public String fallbackDescription() { return "Posición X/Y/Z, bioma actual y coordenadas Nether."; }

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            int px = mc.player == null ? 0 : mc.player.blockPosition().getX();
            int py = mc.player == null ? 64 : mc.player.blockPosition().getY();
            int pz = mc.player == null ? 0 : mc.player.blockPosition().getZ();
            String l1 = "X " + px + "  Y " + py + "  Z " + pz;
            String biome = "";
            if (boolOpt("biome", true) && mc.level != null && mc.player != null) {
                biome = mc.level.getBiome(mc.player.blockPosition()).unwrapKey()
                    .map(k -> k.identifier().getPath().replace('_', ' ')).orElse("");
            }
            String netherLabel = "";
            String netherCoords = "";
            if (boolOpt("nether", true) && mc.level != null) {
                String dim = mc.level.dimension().identifier().getPath();
                if ("overworld".equals(dim)) {
                    netherLabel = "Nether";
                    netherCoords = (px >> 3) + ", " + (pz >> 3);
                } else if ("the_nether".equals(dim)) {
                    netherLabel = "Overworld";
                    netherCoords = (px << 3) + ", " + (pz << 3);
                }
            }

            boolean drawBg = boolOpt("bg", true) && HudLook.hasBackground();
            int padX = drawBg ? 8 : 0;
            int padY = drawBg ? 6 : 0;
            int rowH = HudLook.lineHeight() + 3;

            int w1 = HudLook.measureLabel("X") + 3 + HudLook.measure(String.valueOf(px))
                   + 8 + HudLook.measureLabel("Y") + 3 + HudLook.measure(String.valueOf(py))
                   + 8 + HudLook.measureLabel("Z") + 3 + HudLook.measure(String.valueOf(pz));
            int w2 = biome.isEmpty() ? 0 : HudLook.measureLabel(biome);
            int w3 = netherCoords.isEmpty() ? 0 : HudLook.measureLabel(netherLabel) + 4 + HudLook.measure(netherCoords);
            int w = Math.max(w1, Math.max(w2, w3)) + padX * 2;
            int lines = 1 + (biome.isEmpty() ? 0 : 1) + (netherCoords.isEmpty() ? 0 : 1);
            int h = lines * rowH - 3 + padY * 2;
            setRenderedSize(w, h);

            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(scale(), scale());
            if (drawBg) {
                HudLook.stylePanel(gfx, 0, 0, w, h, 7);
            }
            int cy = padY;
            int cx = padX;
            cx = drawAxis(gfx, cx, cy, "X", String.valueOf(px));
            cx = drawAxis(gfx, cx + 8, cy, "Y", String.valueOf(py));
            drawAxis(gfx, cx + 8, cy, "Z", String.valueOf(pz));
            cy += rowH;
            if (!netherCoords.isEmpty()) {
                HudLook.drawLabel(gfx, netherLabel, padX, cy, HudLook.MUTED_TEXT);
                HudLook.draw(gfx, netherCoords, padX + HudLook.measureLabel(netherLabel) + 4, cy, HudLook.accent());
                cy += rowH;
            }
            if (!biome.isEmpty()) {
                HudLook.drawLabel(gfx, biome, padX, cy, HudLook.MUTED_TEXT);
            }
            gfx.pose().popMatrix();
        }

        private static int drawAxis(GuiGraphics gfx, int x, int y, String label, String val) {
            HudLook.drawLabel(gfx, label, x, y, HudLook.MUTED_TEXT);
            int nx = x + HudLook.measureLabel(label) + 3;
            HudLook.draw(gfx, val, nx, y, 0xFFFFFFFF);
            return nx + HudLook.measure(val);
        }
    }

    public static final class KeystrokesModule extends FabiModule {
        private static final int DEF_PRESSED = 0xFFE0262E;

        public KeystrokesModule() {
            super("keystrokes", ModuleGroup.HUD, true, true, 0.015f, 0.25f);
            addOption(new ModuleOption.Choice("style", "opt.ks.style", "Estilo", List.of("Glass", "Outline", "Solid"), "Glass"));
            addOption(new ModuleOption.Toggle("mouse", "opt.ks.mouse", "Botones LMB / RMB", true));
            addOption(new ModuleOption.Toggle("space", "opt.ks.space", "Barra espaciadora", true));
            addOption(new ModuleOption.Color("pressed_color", "opt.ks.pressed", "Color al pulsar", DEF_PRESSED));
        }

        @Override public String fallbackTitle() { return "Keystrokes"; }
        @Override public String fallbackDescription() { return "Teclas WASD, Espacio y botones de ratón en vivo."; }

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            boolean showMouse = boolOpt("mouse", true);
            boolean showSpace = boolOpt("space", true);
            String style = strOpt("style", "Glass");
            int accent = HudLook.own(intOpt("pressed_color", DEF_PRESSED), DEF_PRESSED, HudLook.accent()) | 0xFF000000;

            int cell = 22;
            int gap = 3;
            int totalW = cell * 3 + gap * 2;
            int totalH = (cell + gap) * 2 + (showMouse ? 19 + gap : 0) + (showSpace ? 13 : -gap);
            setRenderedSize(totalW, totalH);

            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);

            long win = mc.getWindow().handle();
            boolean wDown = mc.options.keyUp.isDown() || InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_W);
            boolean aDown = mc.options.keyLeft.isDown() || InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_A);
            boolean sDown = mc.options.keyDown.isDown() || InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_S);
            boolean dDown = mc.options.keyRight.isDown() || InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_D);
            boolean spDown = mc.options.keyJump.isDown() || InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_SPACE);
            boolean lDown = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
            boolean rDown = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;

            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(scale(), scale());
            keyBox(gfx, cell + gap, 0, cell, cell, "W", null, wDown, accent, style);
            keyBox(gfx, 0, cell + gap, cell, cell, "A", null, aDown, accent, style);
            keyBox(gfx, cell + gap, cell + gap, cell, cell, "S", null, sDown, accent, style);
            keyBox(gfx, (cell + gap) * 2, cell + gap, cell, cell, "D", null, dDown, accent, style);

            int cy = (cell + gap) * 2;
            if (showMouse) {
                int mw = (totalW - gap) / 2;
                keyBox(gfx, 0, cy, mw, 19, "LMB", cpsCount(true) + " CPS", lDown, accent, style);
                keyBox(gfx, mw + gap, cy, totalW - mw - gap, 19, "RMB", cpsCount(false) + " CPS", rDown, accent, style);
                cy += 19 + gap;
            }
            if (showSpace) {
                keyBox(gfx, 0, cy, totalW, 13, "SPACE", null, spDown, accent, style);
            }
            gfx.pose().popMatrix();
        }

        private static void keyBox(GuiGraphics gfx, int x, int y, int w, int h, String txt, String sub,
                                   boolean active, int accent, String style) {
            int radius = HudLook.rounded() ? Math.min(6, h / 2) : 2;
            if ("Outline".equalsIgnoreCase(style)) {
                if (active) {
                    FabiDraw.fillRounded(gfx, x, y, w, h, radius, (accent & 0xFFFFFF) | 0x55000000);
                }
                FabiDraw.strokeRounded(gfx, x, y, w, h, radius, active ? accent : 0x80FFFFFF);
            } else if (active) {
                if (HudLook.dropShadow()) {
                    FabiDraw.shadow(gfx, x, y, w, h, radius, 6, 1, (accent & 0xFFFFFF) | 0x80000000);
                }
                FabiDraw.fillRounded(gfx, x, y, w, h, radius, accent);
                FabiDraw.strokeRounded(gfx, x, y, w, h, radius, 0x44FFFFFF);
            } else if ("Solid".equalsIgnoreCase(style)) {
                HudLook.tintedPanel(gfx, x, y, w, h, radius, 0xEE141418, 0x22FFFFFF);
            } else {
                HudLook.stylePanel(gfx, x, y, w, h, radius);
            }

            if (sub != null && h >= 18) {
                int tw = HudLook.measure(txt);
                HudLook.draw(gfx, txt, x + (w - tw) / 2, y + 2, 0xFFFFFFFF);
                String numOnly = sub.replace(" CPS", "");
                int sw = HudLook.measureLabel(numOnly);
                HudLook.drawLabel(gfx, numOnly, x + (w - sw) / 2, y + 10, active ? 0xFFF2F2F7 : HudLook.MUTED_TEXT);
                return;
            }
            if ("SPACE".equals(txt) && h <= 14) {
                int bw = Math.max(16, w - 26);
                FabiDraw.fillRounded(gfx, x + (w - bw) / 2, y + h / 2 - 1, bw, 2, 1, active ? 0xFFFFFFFF : 0xAAFFFFFF);
                return;
            }
            int tw = HudLook.measure(txt);
            int lh = HudLook.lineHeight();
            HudLook.draw(gfx, txt, x + (w - tw) / 2, y + (h - lh) / 2, 0xFFFFFFFF);
        }
    }

    public static final class ArmorStatusModule extends FabiModule {
        public ArmorStatusModule() {
            super("armor_status", ModuleGroup.HUD, true, true, 0.90f, 0.72f);
            addOption(new ModuleOption.Toggle("durability", "opt.armor.dur", "Mostrar durabilidad", true));
            addOption(new ModuleOption.Toggle("bg", "opt.hud.bg", "Fondo del panel", true));
        }

        @Override public String fallbackTitle() { return "Estado Armadura"; }
        @Override public String fallbackDescription() { return "Muestra tus piezas de armadura con su durabilidad."; }

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            boolean showDur = boolOpt("durability", true);
            boolean drawBg = boolOpt("bg", true) && HudLook.hasBackground();
            int nonEmpty = 0;
            if (mc.player != null) {
                for (EquipmentSlot slot : ARMOR_SLOTS) {
                    if (!mc.player.getItemBySlot(slot).isEmpty()) nonEmpty++;
                }
            }
            if (nonEmpty == 0 && !preview) {
                setRenderedSize(showDur ? 60 : 26, 22);
                return;
            }

            int rows = Math.max(1, nonEmpty == 0 ? 4 : nonEmpty);
            int w = showDur ? 58 : 26;
            int h = rows * 18 + (drawBg ? 8 : 0);
            setRenderedSize(w, h);

            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(scale(), scale());
            if (drawBg) {
                HudLook.stylePanel(gfx, 0, 0, w, h, 7);
            }
            int cy = drawBg ? 4 : 0;
            if (mc.player != null && nonEmpty > 0) {
                for (EquipmentSlot slot : ARMOR_SLOTS) {
                    ItemStack st = mc.player.getItemBySlot(slot);
                    if (st.isEmpty()) continue;
                    gfx.renderItem(st, drawBg ? 4 : 0, cy);
                    if (showDur && st.isDamageableItem()) {
                        int rem = Math.max(0, st.getMaxDamage() - st.getDamageValue());
                        int pct = Math.round(100f * rem / Math.max(1, st.getMaxDamage()));
                        int col = pct > 50 ? 0xFFFFFFFF : (pct > 20 ? 0xFFFFC53D : 0xFFFF5A5A);
                        HudLook.draw(gfx, String.valueOf(rem), (drawBg ? 24 : 20), cy + 4, col);
                    }
                    cy += 18;
                }
            } else if (preview) {
                HudLook.drawLabel(gfx, "Armadura", drawBg ? 8 : 2, h / 2 - 4, HudLook.MUTED_TEXT);
            }
            gfx.pose().popMatrix();
        }
    }

    public static final class PotionsModule extends FabiModule {
        private static final int DEF_TEXT = 0xFFF1F5F9;

        public PotionsModule() {
            super("potions", ModuleGroup.HUD, true, true, 0.015f, 0.48f);
            addOption(new ModuleOption.Toggle("bg", "opt.hud.bg", "Fondo del panel", true));
            addOption(new ModuleOption.Toggle("show_time", "opt.potions.show_time", "Mostrar duración", true));
            addOption(new ModuleOption.Color("text_color", "opt.hud.text_color", "Color del texto", DEF_TEXT));
        }

        @Override public String fallbackTitle() { return "Efectos y Pociones"; }
        @Override public String fallbackDescription() { return "Lista limpia de efectos activos con tiempo restante."; }

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            if (mc.player == null) {
                setRenderedSize(118, 22);
                return;
            }
            var effects = mc.player.getActiveEffects();
            if (effects.isEmpty() && !preview) {
                setRenderedSize(118, 22);
                return;
            }

            boolean drawBg = boolOpt("bg", true) && HudLook.hasBackground();
            boolean showTime = boolOpt("show_time", true);
            int textCol = HudLook.own(intOpt("text_color", DEF_TEXT), DEF_TEXT, 0xFFFFFFFF);
            int rowH = HudLook.lineHeight() + 6;
            int padX = drawBg ? 8 : 0;
            int padY = drawBg ? 5 : 0;
            int w = 138;
            int h = effects.isEmpty() ? rowH + padY * 2 : effects.size() * rowH + padY * 2 - 2;
            setRenderedSize(w, h);

            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(scale(), scale());
            if (drawBg) {
                HudLook.stylePanel(gfx, 0, 0, w, h, 7);
            }
            if (effects.isEmpty()) {
                HudLook.drawLabel(gfx, "Pociones (vacío)", padX, padY + 2, HudLook.MUTED_TEXT);
            } else {
                int cy = padY + 2;
                for (MobEffectInstance eff : effects) {
                    int effCol = eff.getEffect().value().getColor() | 0xFF000000;
                    FabiDraw.fillCircle(gfx, padX + 3, cy + 4, 2.5f, effCol);
                    String name = eff.getEffect().value().getDisplayName().getString();
                    int amp = eff.getAmplifier() + 1;
                    int sec = eff.getDuration() / 20;
                    String time = eff.isInfiniteDuration() ? "∞" : String.format(Locale.ROOT, "%d:%02d", sec / 60, sec % 60);
                    int timeW = showTime ? HudLook.measureLabel(time) + 8 : 0;
                    String fitted = HudLook.fit(name + (amp > 1 ? " " + amp : ""), w - padX * 2 - 10 - timeW);
                    HudLook.draw(gfx, fitted, padX + 9, cy, textCol);
                    if (showTime) {
                        HudLook.drawLabel(gfx, time, w - padX - HudLook.measureLabel(time), cy, HudLook.MUTED_TEXT);
                    }
                    cy += rowH;
                }
            }
            gfx.pose().popMatrix();
        }
    }

    public static final class InventoryHudModule extends FabiModule {
        private static final int DEF_BG = 0x9912151B;

        public InventoryHudModule() {
            super("inventory_hud", ModuleGroup.HUD, false, true, 0.72f, 0.80f);
            addOption(new ModuleOption.Toggle("bg", "opt.hud.bg", "Fondo del panel", true));
            addOption(new ModuleOption.Color("bg_color", "opt.hud.bg_color", "Color de fondo", DEF_BG));
            addOption(new ModuleOption.Toggle("show_empty", "opt.inv.show_empty", "Mostrar ranuras vacías", true));
        }

        @Override public String fallbackTitle() { return "Inventario HUD"; }
        @Override public String fallbackDescription() { return "Vista compacta de las 27 ranuras de mochila."; }

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            int w = 9 * 18 + 10;
            int h = 3 * 18 + 10;
            setRenderedSize(w, h);
            if (mc.player == null && !preview) return;

            boolean drawBg = boolOpt("bg", true) && HudLook.hasBackground();
            int customBg = intOpt("bg_color", DEF_BG);
            boolean showEmpty = boolOpt("show_empty", true);
            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);

            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(scale(), scale());
            if (drawBg) {
                if (customBg != DEF_BG) {
                    HudLook.tintedPanel(gfx, 0, 0, w, h, 8, customBg, 0x24FFFFFF);
                } else {
                    HudLook.stylePanel(gfx, 0, 0, w, h, 8);
                }
            }
            if (mc.player != null) {
                var inv = mc.player.getInventory();
                for (int row = 0; row < 3; row++) {
                    for (int col = 0; col < 9; col++) {
                        int ix = 5 + col * 18;
                        int iy = 5 + row * 18;
                        if (showEmpty) {
                            FabiDraw.fillRounded(gfx, ix, iy, 16, 16, 3, 0x16FFFFFF);
                        }
                        ItemStack st = inv.getItem(9 + row * 9 + col);
                        if (!st.isEmpty()) {
                            gfx.renderItem(st, ix, iy);
                            gfx.renderItemDecorations(mc.font, st, ix, iy);
                        }
                    }
                }
            }
            gfx.pose().popMatrix();
        }
    }

    public static final class TargetHudModule extends FabiModule {
        private static final int CARD_W = 156;
        private static final int CARD_H = 46;
        private static final int PORTRAIT = 34;
        private static final int DEF_BAR_COLOR = 0xFF6FE39A;

        private float shownHealth = -1f;
        private int shownId = Integer.MIN_VALUE;

        public TargetHudModule() {
            super("target_hud", ModuleGroup.COMBAT, true, true, 0.62f, 0.56f);
            addOption(new ModuleOption.Toggle("bg", "opt.hud.bg", "Fondo del panel", true));
            addOption(new ModuleOption.Toggle("show_distance", "opt.target.distance", "Mostrar distancia", true));
            addOption(new ModuleOption.Toggle("show_winning", "opt.target.winning", "Mostrar ventaja", true));
            addOption(new ModuleOption.Toggle("show_armor", "opt.target.armor", "Armadura y objeto", true));
            addOption(new ModuleOption.Color("bar_color", "opt.target.bar_color", "Color de vida", DEF_BAR_COLOR));
        }

        @Override public String fallbackTitle() { return "Target HUD"; }
        @Override public String fallbackDescription() { return "Tarjeta estilo Velo con rostro real, vida y estado del objetivo."; }

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            LivingEntity target = resolveTarget(mc, preview);
            boolean showArmor = boolOpt("show_armor", true);
            boolean hasArmor = false;
            boolean hasHeld = false;
            if (showArmor && target != null) {
                for (EquipmentSlot slot : ARMOR_SLOTS) {
                    if (!target.getItemBySlot(slot).isEmpty()) {
                        hasArmor = true;
                        break;
                    }
                }
                hasHeld = !target.getMainHandItem().isEmpty();
            }
            int extraW = hasHeld ? 36 : (hasArmor ? 20 : 0);
            setRenderedSize(CARD_W + extraW, CARD_H);
            if (target == null && !preview) {
                shownId = Integer.MIN_VALUE;
                return;
            }

            String name = target != null ? target.getName().getString() : (mc.getUser() != null ? mc.getUser().getName() : "Objetivo");
            float health = target != null ? Math.max(0f, target.getHealth()) : 16f;
            float max = target != null ? Math.max(1f, target.getMaxHealth()) : 20f;
            float absorption = target != null ? Math.max(0f, target.getAbsorptionAmount()) : 0f;
            int id = target == null ? -1 : target.getId();
            if (id != shownId) {
                shownId = id;
                shownHealth = health;
            }
            shownHealth += (health - shownHealth) * 0.18f;

            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            float sc = scale();

            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(sc, sc);

            if (boolOpt("bg", true)) {
                HudLook.stylePanel(gfx, 0, 0, CARD_W, CARD_H, 8);
            }
            // Marco del retrato
            FabiDraw.fillRounded(gfx, 6, 6, PORTRAIT, PORTRAIT, 6, 0x45000000);
            FabiDraw.strokeRounded(gfx, 6, 6, PORTRAIT, PORTRAIT, 6, 0x20FFFFFF);

            int textX = 46;
            int distW = 0;
            if (boolOpt("show_distance", true) && mc.player != null) {
                double dist = target == null ? 3.1 : mc.player.distanceTo(target);
                String distTxt = String.format(Locale.ROOT, "%.1fm", dist);
                distW = HudLook.measureLabel(distTxt) + 6;
                HudLook.drawLabel(gfx, distTxt, CARD_W - 7 - HudLook.measureLabel(distTxt), 7, HudLook.MUTED_TEXT);
            }
            HudLook.draw(gfx, HudLook.fit(name, CARD_W - textX - 7 - distW), textX, 7, 0xFFFFFFFF);

            // Barra de vida suavizada con absorción
            int barX = textX;
            int barY = 20;
            int barW = CARD_W - textX - 7;
            float ratio = Math.max(0f, Math.min(1f, shownHealth / max));
            int customBar = intOpt("bar_color", DEF_BAR_COLOR);
            int dynamicBar = ratio > 0.6f ? 0xFF6FE39A : (ratio > 0.3f ? 0xFFFFC53D : 0xFFFF5555);
            int barColor = customBar != DEF_BAR_COLOR ? customBar : dynamicBar;

            FabiDraw.fillRounded(gfx, barX, barY, barW, 6, 3, 0x55000000);
            if (ratio > 0f) {
                FabiDraw.fillRounded(gfx, barX, barY, Math.max(6, Math.round(barW * ratio)), 6, 3, barColor);
            }
            if (absorption > 0f) {
                float absRatio = Math.min(1f, absorption / max);
                FabiDraw.fillRounded(gfx, barX, barY + 7, Math.max(4, Math.round(barW * absRatio)), 2, 1, 0xFFFFD84A);
            }

            // Lectura de vida y veredicto frente al jugador
            String hp = String.format(Locale.ROOT, "%.1f / %.0f", health, max)
                + (absorption > 0f ? String.format(Locale.ROOT, " +%.0f", absorption) : "");
            HudLook.draw(gfx, hp, textX, 31, 0xFFFFFFFF);

            if (boolOpt("show_winning", true) && mc.player != null && target != mc.player) {
                float mine = mc.player.getHealth() + mc.player.getAbsorptionAmount();
                float theirs = health + absorption;
                String verdict = mine > theirs + 0.5f ? "Ganando" : (mine + 0.5f < theirs ? "Perdiendo" : "Empate");
                int vCol = verdict.equals("Ganando") ? 0xFF6FE39A : (verdict.equals("Perdiendo") ? 0xFFFF5555 : 0xFFFFC53D);
                int vw = HudLook.measureLabel(verdict);
                HudLook.drawLabel(gfx, verdict, CARD_W - 7 - vw, 31, vCol);
            }

            if (showArmor && target != null) {
                int ix = CARD_W + 4;
                int iy = 0;
                for (EquipmentSlot slot : ARMOR_SLOTS) {
                    ItemStack piece = target.getItemBySlot(slot);
                    if (!piece.isEmpty()) {
                        gfx.renderItem(piece, ix, iy);
                    }
                    iy += 11;
                }
                ItemStack held = target.getMainHandItem();
                if (!held.isEmpty()) {
                    gfx.renderItem(held, ix + 16, 15);
                }
            }
            gfx.pose().popMatrix();

            // Dibuja el rostro real fuera del pose escalado para que enableScissor y el render 3D coincidan 1:1.
            int px = x + Math.round(7 * sc);
            int py = y + Math.round(7 * sc);
            int pSize = Math.max(12, Math.round((PORTRAIT - 2) * sc));
            drawEntityPortrait(gfx, mc, target, px, py, pSize, name, barColor);
        }

        private static LivingEntity resolveTarget(Minecraft mc, boolean preview) {
            if (mc.hitResult instanceof EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity le && le.isAlive()) {
                return le;
            }
            if (lastTarget != null && lastTarget.isAlive() && System.currentTimeMillis() - lastTargetAt < 5000L) {
                return lastTarget;
            }
            return preview ? mc.player : null;
        }
    }

    public static final class WailaModule extends FabiModule {
        private static final int DEF_TEXT = 0xFFF1F5F9;

        public WailaModule() {
            super("waila", ModuleGroup.WORLD, false, true, 0.42f, 0.015f);
            addOption(new ModuleOption.Toggle("bg", "opt.hud.bg", "Fondo del panel", true));
            addOption(new ModuleOption.Toggle("show_icon", "opt.waila.icon", "Mostrar icono", true));
            addOption(new ModuleOption.Toggle("show_entities", "opt.waila.entities", "Incluir entidades", true));
            addOption(new ModuleOption.Color("text_color", "opt.hud.text_color", "Color del texto", DEF_TEXT));
        }

        @Override public String fallbackTitle() { return "Info de Bloque (WAILA)"; }
        @Override public String fallbackDescription() { return "Muestra el nombre del bloque o entidad a la que apuntas."; }

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            String label = null;
            ItemStack icon = ItemStack.EMPTY;
            LivingEntity entityTarget = null;
            boolean showIcon = boolOpt("show_icon", true);
            boolean showEntities = boolOpt("show_entities", true);

            if (mc.level != null && mc.hitResult != null) {
                if (mc.hitResult.getType() == HitResult.Type.BLOCK && mc.hitResult instanceof BlockHitResult bhr) {
                    BlockPos pos = bhr.getBlockPos();
                    BlockState st = mc.level.getBlockState(pos);
                    if (!st.isAir()) {
                        label = st.getBlock().getName().getString();
                        if (showIcon) icon = st.getBlock().asItem().getDefaultInstance();
                    }
                } else if (showEntities && mc.hitResult instanceof EntityHitResult ehr) {
                    label = ehr.getEntity().getName().getString();
                    if (showIcon && ehr.getEntity() instanceof LivingEntity le) {
                        entityTarget = le;
                    }
                }
            } else if (preview) {
                label = "Bloque de césped";
            }
            if (label == null) {
                setRenderedSize(110, 24);
                return;
            }

            boolean hasVisual = !icon.isEmpty() || entityTarget != null;
            int w = HudLook.measure(label) + (hasVisual ? 34 : 16);
            int h = 24;
            setRenderedSize(w, h);
            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            float sc = scale();
            int textCol = HudLook.own(intOpt("text_color", DEF_TEXT), DEF_TEXT, 0xFFFFFFFF);

            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(sc, sc);
            if (boolOpt("bg", true)) {
                HudLook.stylePanel(gfx, 0, 0, w, h, 8);
            }
            int tx = 8;
            if (!icon.isEmpty()) {
                gfx.renderItem(icon, 5, 4);
                tx = 25;
            } else if (entityTarget != null) {
                FabiDraw.fillRounded(gfx, 5, 4, 16, 16, 4, 0x45000000);
                tx = 25;
            }
            HudLook.draw(gfx, label, tx, 8, textCol);
            gfx.pose().popMatrix();

            if (entityTarget != null) {
                int px = x + Math.round(5 * sc);
                int py = y + Math.round(4 * sc);
                drawEntityPortrait(gfx, mc, entityTarget, px, py, Math.max(10, Math.round(16 * sc)), label, HudLook.accent());
            }
        }
    }

    public static final class ToggleSprintModule extends TextBadgeModule {
        private boolean toggledOn = true;

        public ToggleSprintModule() {
            super("toggle_sprint", ModuleGroup.PLAYER, true, 0.015f, 0.92f);
            addOption(new ModuleOption.Keybind("key", "opt.ts.key", "Tecla de Sprint", -1));
            addOption(new ModuleOption.Toggle("hud", "opt.ts.hud", "Mostrar aviso en HUD", true));
        }

        @Override public String fallbackTitle() { return "Toggle Sprint"; }
        @Override public String fallbackDescription() { return "Mantiene el sprint automáticamente al avanzar."; }

        @Override
        public void onClientTick(Minecraft mc) {
            if (!isEnabled() || mc.player == null || mc.screen != null) return;
            int k = intOpt("key", -1);
            if (k > 0 && InputConstants.isKeyDown(mc.getWindow(), k)) {
                toggledOn = !toggledOn;
            }
            if (toggledOn && mc.options.keyUp.isDown() && !mc.player.isShiftKeyDown() && !mc.player.isUsingItem()) {
                mc.player.setSprinting(true);
            }
        }

        @Override
        protected String computeLine(Minecraft mc, boolean preview) {
            if (!boolOpt("hud", true) && !preview) return "";
            if (mc.player != null && mc.player.isShiftKeyDown()) return "Agachado";
            return toggledOn ? "Sprint ON" : "Sprint OFF";
        }

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette palette, float sw, float sh, boolean preview) {
            if (!boolOpt("hud", true) && !preview) return;
            if (mc.player != null && mc.player.isShiftKeyDown()) {
                renderStatBadge(this, gfx, sw, sh, "Agachado", "", boolOpt("brackets", false));
            } else {
                renderStatBadge(this, gfx, sw, sh, toggledOn ? "Sprint" : "Sprint", toggledOn ? "ON" : "OFF", boolOpt("brackets", false));
            }
        }
    }

    public static final class MinimapModule extends FabiModule {
        public MinimapModule() {
            super("minimap", ModuleGroup.WORLD, false, true, 0.86f, 0.04f);
            addOption(new ModuleOption.Range("size", "opt.map.size", "Tamaño del radar", 64, 140, 8, 96, " px"));
            addOption(new ModuleOption.Range("zoom", "opt.map.zoom", "Zoom del mapa", 16, 79, 1, 64, " bloques"));
            addOption(new ModuleOption.Toggle("waypoints", "opt.map.wp", "Mostrar waypoints", true));
        }

        @Override public String fallbackTitle() { return "Minimapa"; }
        @Override public String fallbackDescription() { return "Mapa superior en tiempo real del terreno y marcadores cercanos."; }

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            int size = (int) Math.round(numOpt("size", 96));
            setRenderedSize(size, size);
            if ((mc.level == null || mc.player == null) && !preview) return;

            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            int accent = HudLook.accent();
            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(scale(), scale());
            HudLook.stylePanel(gfx, 0, 0, size, size, 9);

            if (mc.level != null && mc.player != null) {
                int px = mc.player.blockPosition().getX();
                int pz = mc.player.blockPosition().getZ();
                int radius = (int) Math.round(numOpt("zoom", 64));
                int cx = size / 2;
                int cy = size / 2;

                Identifier canvas = MinimapCanvas.update(mc, px, pz, radius);
                if (canvas != null) {
                    MenuKit.texture(gfx, canvas, 3, 3, size - 6, MinimapCanvas.TEX);
                }

                if (boolOpt("waypoints", true)) {
                    List<Waypoint> wps = FabiClientMod.waypoints().visibleInCurrentWorld(mc);
                    for (Waypoint wp : wps) {
                        double relX = (wp.x - px) * (size - 10) / (radius * 2.0);
                        double relZ = (wp.z - pz) * (size - 10) / (radius * 2.0);
                        if (Math.abs(relX) > (size - 12) / 2.0 || Math.abs(relZ) > (size - 12) / 2.0) continue;
                        int wx = cx + (int) Math.round(relX);
                        int wy = cy + (int) Math.round(relZ);
                        FabiDraw.fillCircle(gfx, wx, wy, 2.5f, wp.color);
                        FabiDraw.strokeRounded(gfx, wx - 2.5f, wy - 2.5f, 5f, 5f, 2.5f, 1f, 0xFF0B0D10);
                    }
                }

                int nw = HudLook.measure("N");
                FabiDraw.fillRounded(gfx, cx - nw / 2 - 3, 4, nw + 6, 10, 4, 0xAA0E1016);
                HudLook.draw(gfx, "N", cx - nw / 2, 5, 0xFFFFFFFF);
                drawPlayerArrow(gfx, cx, cy, mc.player.getYRot(), accent);
            } else {
                String lbl = "Radar";
                HudLook.drawLabel(gfx, lbl, (size - HudLook.measureLabel(lbl)) / 2, size / 2 - 4, HudLook.MUTED_TEXT);
            }
            gfx.pose().popMatrix();
        }

        private static void drawPlayerArrow(GuiGraphics gfx, int cx, int cy, float yaw, int accent) {
            double rad = Math.toRadians(yaw);
            double fx = -Math.sin(rad);
            double fz = Math.cos(rad);
            double rx = -fz;
            double rz = fx;

            final double tip = 5.4;
            final double base = -3.8;
            final double span = tip - base;
            final double maxHalfW = 4.0;
            final double notch = 1.9;
            final int outlineColor = 0xEE0B0E14;
            final int bodyColor = 0xFFF7F9FC;

            for (int oy = -7; oy <= 7; oy++) {
                for (int ox = -7; ox <= 7; ox++) {
                    double v = ox * fx + oy * fz;
                    double u = Math.abs(ox * rx + oy * rz);
                    if (inArrow(u, v, tip + 0.9, base - 0.9, span + 1.8, maxHalfW + 0.95, notch * 0.75)) {
                        gfx.fill(cx + ox, cy + oy, cx + ox + 1, cy + oy + 1, outlineColor);
                    }
                }
            }
            for (int oy = -6; oy <= 6; oy++) {
                for (int ox = -6; ox <= 6; ox++) {
                    double v = ox * fx + oy * fz;
                    double u = Math.abs(ox * rx + oy * rz);
                    if (inArrow(u, v, tip, base, span, maxHalfW, notch)) {
                        int col = v >= 1.8 ? (accent | 0xFF000000) : bodyColor;
                        gfx.fill(cx + ox, cy + oy, cx + ox + 1, cy + oy + 1, col);
                    }
                }
            }
        }

        private static boolean inArrow(double absU, double v, double tip, double base, double span, double maxHalfW, double notch) {
            if (v > tip || v < base) return false;
            double t = (tip - v) / span;
            double halfW = t * maxHalfW;
            if (absU > halfW) return false;
            double tailY = base + (1.0 - Math.min(1.0, absU / maxHalfW)) * notch;
            return v >= tailY;
        }
    }

    /**
     * Canvas del minimapa: 1 texel = 1 bloque, colores de mapa vanilla (con sombreado por altura),
     * chunks sin cargar en transparente. Se reconstruye cada ~600 ms o al moverse.
     */
    final class MinimapCanvas {
        static final int TEX = 160;
        private static Identifier texId;
        private static String lastKey = "";
        private static long lastBuild;

        static Identifier update(Minecraft mc, int px, int pz, int radius) {
            if (mc.level == null || mc.player == null) return texId;
            String key = mc.level.dimension().identifier() + "|" + (px >> 3) + "|" + (pz >> 3) + "|" + radius;
            long now = System.currentTimeMillis();
            if (key.equals(lastKey) && now - lastBuild < 600) return texId;
            lastKey = key;
            lastBuild = now;

            int half = TEX / 2;
            com.mojang.blaze3d.platform.NativeImage img = new com.mojang.blaze3d.platform.NativeImage(TEX, TEX, true);
            try {
                BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();
                BlockPos.MutableBlockPos above = new BlockPos.MutableBlockPos();
                int[] prevRowY = new int[TEX];
                java.util.Arrays.fill(prevRowY, Integer.MIN_VALUE);
                for (int tz = 0; tz < TEX; tz++) {
                    for (int tx = 0; tx < TEX; tx++) {
                        int bx = px + (tx - half) * (radius * 2) / TEX;
                        int bz = pz + (tz - half) * (radius * 2) / TEX;
                        if (!mc.level.hasChunk(bx >> 4, bz >> 4)) {
                            prevRowY[tx] = Integer.MIN_VALUE;
                            continue;
                        }
                        int wy = mc.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz) - 1;
                        if (wy < mc.level.getMinY()) {
                            prevRowY[tx] = Integer.MIN_VALUE;
                            continue;
                        }
                        mpos.set(bx, wy, bz);
                        above.set(bx, wy + 1, bz);
                        var st = mc.level.getBlockState(mpos);
                        int col = st.getMapColor(mc.level, mpos).col;
                        if (col == 0) {
                            prevRowY[tx] = wy;
                            continue;
                        }
                        int sky = mc.level.getBrightness(net.minecraft.world.level.LightLayer.SKY, above);
                        int block = mc.level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, above);
                        float skyFactor = mc.level.dimensionType().hasSkyLight() ? 1f : 0.35f;
                        int lum = Math.max((int) (sky * skyFactor), block);
                        float lightShade = 0.62f + 0.38f * (lum / 15f);
                        float heightShade = 1.0f;
                        int northY = prevRowY[tx];
                        if (northY != Integer.MIN_VALUE) {
                            if (wy > northY) heightShade = 1.12f;
                            else if (wy < northY) heightShade = 0.84f;
                        }
                        prevRowY[tx] = wy;
                        float shade = lightShade * heightShade;
                        int rr = Math.min(255, Math.max(0, Math.round(((col >> 16) & 0xFF) * shade)));
                        int gg = Math.min(255, Math.max(0, Math.round(((col >> 8) & 0xFF) * shade)));
                        int bb = Math.min(255, Math.max(0, Math.round((col & 0xFF) * shade)));
                        img.setPixel(tx, tz, (0xFF << 24) | (rr << 16) | (gg << 8) | bb);
                    }
                }
                var textures = mc.getTextureManager();
                if (texId != null) {
                    textures.release(texId);
                    texId = null;
                }
                texId = Identifier.fromNamespaceAndPath(FabiClientMod.MOD_ID, "minimap/live");
                textures.register(texId, new net.minecraft.client.renderer.texture.DynamicTexture(
                    () -> "fabiclient minimap", img));
                return texId;
            } catch (Exception e) {
                img.close();
                FabiClientMod.LOGGER.debug("Minimapa no pudo refrescarse", e);
                return texId;
            }
        }
    }
}
