package com.fabiclient.mod.modules.impl;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.combat.FightRecapTracker;
import com.fabiclient.mod.modules.FabiModule;
import com.fabiclient.mod.modules.ModuleGroup;
import com.fabiclient.mod.modules.ModuleOption;
import com.fabiclient.mod.ui.ThemeManager;
import com.fabiclient.mod.ui.UiGfx;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

/**
 * Additional real, draggable, scalable HUD modules ported for FabiClient's Right Shift menu.
 * Every displayed metric is sampled live from Minecraft / JVM (no fabricated values).
 */
public final class ExtraHudModules {

    private static final long SESSION_START_MS = System.currentTimeMillis();
    private static int sessionDeaths = 0;
    private static boolean wasDead = false;
    private static final Deque<String> ACTION_BAR_LOG = new ArrayDeque<>();
    private static final Deque<Float> FRAME_TIMES_MS = new ArrayDeque<>();
    private static long lastFrameNs = 0L;
    private static int totemPopsSelf = 0;
    private static int lastTotemCount = -1;

    private ExtraHudModules() {}

    public static void pushActionBarMessage(String msg) {
        if (msg == null || msg.isBlank()) return;
        ACTION_BAR_LOG.addFirst(msg);
        while (ACTION_BAR_LOG.size() > 5) ACTION_BAR_LOG.pollLast();
    }

    public static void tickStats(Minecraft mc) {
        if (mc == null || mc.player == null) {
            wasDead = false;
            lastTotemCount = -1;
            return;
        }
        boolean dead = !mc.player.isAlive() || mc.player.getHealth() <= 0f;
        if (dead && !wasDead) sessionDeaths++;
        wasDead = dead;

        int totems = countItem(mc.player.getInventory(), Items.TOTEM_OF_UNDYING);
        if (lastTotemCount >= 0 && totems < lastTotemCount && mc.player.getHealth() > 0f) {
            totemPopsSelf += (lastTotemCount - totems);
        }
        lastTotemCount = totems;
    }

    private static int countItem(Inventory inv, net.minecraft.world.item.Item target) {
        int total = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty() && s.is(target)) total += s.getCount();
        }
        return total;
    }

    public static abstract class SimpleHudBadge extends FabiModule {
        private final String title;
        private final String desc;

        protected SimpleHudBadge(String id, ModuleGroup group, boolean defOn, float x, float y, String title, String desc) {
            super(id, group, defOn, true, x, y);
            this.title = title;
            this.desc = desc;
            addOption(new ModuleOption.Toggle("bg", "opt.hud.bg", "Fondo del panel", true));
            addOption(new ModuleOption.Color("text_color", "opt.hud.text_color", "Color del texto", 0xFFF1F5F9));
            addOption(new ModuleOption.Color("bg_color", "opt.hud.bg_color", "Color de fondo", 0x9912151B));
        }

        @Override public String fallbackTitle() { return title; }
        @Override public String fallbackDescription() { return desc; }
        protected abstract String text(Minecraft mc, boolean preview);

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            String t = text(mc, preview);
            if (t == null || t.isEmpty()) return;
            int padX = 6;
            int padY = 4;
            int w = mc.font.width(t) + padX * 2;
            int h = 8 + padY * 2;
            setRenderedSize(w, h);
            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            float sc = scale();
            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(sc, sc);
            if (boolOpt("bg", true)) {
                UiGfx.panel(gfx, 0, 0, w, h, intOpt("bg_color", 0x9912151B), p.border(), p.pixel());
            }
            gfx.drawString(mc.font, t, padX, padY, intOpt("text_color", p.text()), true);
            gfx.pose().popMatrix();
        }
    }

    public static final class ComboCounterModule extends SimpleHudBadge {
        public ComboCounterModule() {
            super("combo_counter", ModuleGroup.COMBAT, false, 0.45f, 0.62f,
                "Combo Counter", "Cuenta los golpes seguidos que conectas sin recibir daño.");
        }
        @Override protected String text(Minecraft mc, boolean preview) {
            int c = FightRecapTracker.currentCombo();
            if (c == 0 && !preview) return "";
            return "Combo: " + c;
        }
    }

    public static final class ReachDisplayModule extends SimpleHudBadge {
        public ReachDisplayModule() {
            super("reach_display", ModuleGroup.COMBAT, false, 0.45f, 0.66f,
                "Reach Display", "Muestra la distancia exacta en bloques de tu último golpe.");
        }
        @Override protected String text(Minecraft mc, boolean preview) {
            double r = FightRecapTracker.lastReach();
            if (r <= 0.0 && !preview) return "";
            return String.format("%.2f bloques", r);
        }
    }

    public static final class ArrowCounterModule extends SimpleHudBadge {
        public ArrowCounterModule() {
            super("arrow_counter", ModuleGroup.COMBAT, false, 0.015f, 0.56f,
                "Arrow Counter", "Muestra cuántas flechas te quedan en el inventario.");
        }
        @Override protected String text(Minecraft mc, boolean preview) {
            if (mc.player == null) return preview ? "Flechas: 0" : "";
            int n = countItem(mc.player.getInventory(), Items.ARROW)
                + countItem(mc.player.getInventory(), Items.SPECTRAL_ARROW)
                + countItem(mc.player.getInventory(), Items.TIPPED_ARROW);
            return "Flechas: " + n;
        }
    }

    public static final class TotemCounterModule extends SimpleHudBadge {
        public TotemCounterModule() {
            super("totem_counter", ModuleGroup.COMBAT, false, 0.015f, 0.60f,
                "Totem Counter", "Cuenta cuántos Tótems de Inmortalidad llevas.");
        }
        @Override protected String text(Minecraft mc, boolean preview) {
            if (mc.player == null) return preview ? "Tótems: 0" : "";
            return "Tótems: " + countItem(mc.player.getInventory(), Items.TOTEM_OF_UNDYING);
        }
    }

    public static final class TotemPopsModule extends SimpleHudBadge {
        public TotemPopsModule() {
            super("totem_pops", ModuleGroup.COMBAT, false, 0.015f, 0.64f,
                "Totem Pop Counter", "Cuenta cuántos tótems has usado en esta sesión.");
        }
        @Override protected String text(Minecraft mc, boolean preview) {
            if (totemPopsSelf == 0 && !preview) return "";
            return "Pops: " + totemPopsSelf;
        }
    }

    public static final class PotCounterModule extends SimpleHudBadge {
        public PotCounterModule() {
            super("pot_counter", ModuleGroup.COMBAT, false, 0.015f, 0.68f,
                "Pot Counter", "Cuenta cuántas pociones arrojadizas tienes en el inventario.");
        }
        @Override protected String text(Minecraft mc, boolean preview) {
            if (mc.player == null) return preview ? "Pociones: 0" : "";
            return "Pociones: " + countItem(mc.player.getInventory(), Items.SPLASH_POTION);
        }
    }

    public static final class HeldItemModule extends SimpleHudBadge {
        public HeldItemModule() {
            super("held_item", ModuleGroup.HUD, false, 0.015f, 0.72f,
                "Held Item", "Muestra el nombre y cantidad del ítem en tu mano principal.");
        }
        @Override protected String text(Minecraft mc, boolean preview) {
            if (mc.player == null) return preview ? "Mano: —" : "";
            ItemStack st = mc.player.getMainHandItem();
            if (st.isEmpty()) return preview ? "Mano vacía" : "";
            return st.getHoverName().getString() + (st.getCount() > 1 ? " x" + st.getCount() : "");
        }
    }

    public static final class HeightLimitModule extends SimpleHudBadge {
        public HeightLimitModule() {
            super("height_limit", ModuleGroup.COMBAT, false, 0.015f, 0.76f,
                "Height Limit", "Bloques restantes hasta el límite superior de construcción y el vacío.");
        }
        @Override protected String text(Minecraft mc, boolean preview) {
            if (mc.player == null || mc.level == null) return preview ? "Techo: -- | Vacío: --" : "";
            int y = mc.player.blockPosition().getY();
            int toTop = mc.level.getMaxY() - y;
            int toVoid = y - mc.level.getMinY();
            return "Techo: " + toTop + " | Vacío: " + toVoid;
        }
    }

    public static final class SessionStatsModule extends SimpleHudBadge {
        public SessionStatsModule() {
            super("session_stats", ModuleGroup.HUD, false, 0.015f, 0.80f,
                "Session Stats", "Muestra tiempo de sesión y muertes registradas localmente.");
        }
        @Override protected String text(Minecraft mc, boolean preview) {
            long secs = (System.currentTimeMillis() - SESSION_START_MS) / 1000L;
            long h = secs / 3600L;
            long m = (secs % 3600L) / 60L;
            return String.format("%dh %02dm · %d muertes", h, m, sessionDeaths);
        }
    }

    public static final class ServerDisplayModule extends SimpleHudBadge {
        public ServerDisplayModule() {
            super("server_display", ModuleGroup.HUD, false, 0.82f, 0.015f,
                "Server Display", "Muestra la IP del servidor actual en el HUD.");
        }
        @Override protected String text(Minecraft mc, boolean preview) {
            if (FabiClientMod.modules().isEnabled("streamer_mode") || FabiClientMod.modules().isEnabled("anti_coords_leak")) {
                return "Oculto";
            }
            if (mc.getCurrentServer() != null) return mc.getCurrentServer().ip;
            return mc.isLocalServer() ? "Un jugador" : (preview ? "Sin servidor" : "");
        }
    }

    public static final class CustomTextModule extends SimpleHudBadge {
        public CustomTextModule() {
            super("custom_text", ModuleGroup.HUD, false, 0.015f, 0.84f,
                "Custom Text", "Texto propio en el HUD con placeholders: {fps}, {ping}, {combo}, {server}.");
            addOption(new ModuleOption.Choice("template", "opt.custom_text.template", "Plantilla",
                List.of("{fps} FPS | {ping} ms", "FabiClient · {fps} FPS", "Combo: {combo} | {ping} ms", "{server}"), "{fps} FPS | {ping} ms"));
        }
        @Override protected String text(Minecraft mc, boolean preview) {
            String tpl = strOpt("template", "{fps} FPS | {ping} ms");
            int ping = 0;
            if (mc.player != null && mc.getConnection() != null) {
                PlayerInfo pi = mc.getConnection().getPlayerInfo(mc.player.getUUID());
                if (pi != null) ping = pi.getLatency();
            }
            String srv = mc.getCurrentServer() != null ? mc.getCurrentServer().ip : "Local";
            if (FabiClientMod.modules().isEnabled("streamer_mode")) srv = "Oculto";
            return tpl.replace("{fps}", String.valueOf(mc.getFps()))
                .replace("{ping}", String.valueOf(ping))
                .replace("{combo}", String.valueOf(FightRecapTracker.currentCombo()))
                .replace("{server}", srv);
        }
    }

    public static final class EntityCountOverlayModule extends SimpleHudBadge {
        public EntityCountOverlayModule() {
            super("entity_count_overlay", ModuleGroup.WORLD, false, 0.80f, 0.055f,
                "Entity Count Overlay", "Cuenta las entidades reales cargadas alrededor de ti.");
        }
        @Override protected String text(Minecraft mc, boolean preview) {
            if (mc.level == null) return preview ? "Entidades: 0" : "";
            int count = 0;
            for (Entity ignored : mc.level.entitiesForRendering()) count++;
            return "Entidades: " + count;
        }
    }

    public static final class ChunkLoadProfilerModule extends SimpleHudBadge {
        public ChunkLoadProfilerModule() {
            super("chunk_load_profiler", ModuleGroup.WORLD, false, 0.80f, 0.095f,
                "Chunk Load Profiler", "Muestra los chunks cargados y distancia de renderizado real.");
        }
        @Override protected String text(Minecraft mc, boolean preview) {
            if (mc.level == null || mc.options == null) return preview ? "RD: --" : "";
            return "RD: " + mc.options.renderDistance().get() + " chunks";
        }
    }

    public static final class AttackIndicatorModule extends FabiModule {
        public AttackIndicatorModule() {
            super("attack_indicator", ModuleGroup.COMBAT, false, true, 0.47f, 0.54f);
            addOption(new ModuleOption.Color("color", "opt.attack_indicator.color", "Color de barra", 0xFF5EC46D));
        }
        @Override public String fallbackTitle() { return "Attack Indicator"; }
        @Override public String fallbackDescription() { return "Barra de recarga de ataque bajo la mira."; }
        @Override public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            float prog = mc.player == null ? (preview ? 0.7f : 0f) : mc.player.getAttackStrengthScale(0f);
            if (!preview && prog >= 0.99f) return;
            int w = 44;
            int h = 5;
            setRenderedSize(w, h);
            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            gfx.fill(x, y, x + w, y + h, 0x9912151B);
            gfx.fill(x + 1, y + 1, x + 1 + Math.round((w - 2) * Math.max(0f, Math.min(1f, prog))), y + h - 1,
                intOpt("color", p.accent()));
        }
    }

    public static final class FrameTimeGraphModule extends FabiModule {
        public FrameTimeGraphModule() {
            super("frame_time_graph", ModuleGroup.UTILITY, false, true, 0.78f, 0.80f);
            addOption(new ModuleOption.Toggle("bg", "opt.hud.bg", "Fondo del panel", true));
            addOption(new ModuleOption.Range("samples", "opt.frametime.samples", "Muestras", 20, 120, 10, 60, ""));
            addOption(new ModuleOption.Color("line_color", "opt.frametime.color", "Color de gráfica", 0xFF5EC46D));
        }
        @Override public String fallbackTitle() { return "Frame Time Graph"; }
        @Override public String fallbackDescription() { return "Gráfica en tiempo real del tiempo por fotograma (ms)."; }
        @Override public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            long now = System.nanoTime();
            if (lastFrameNs != 0L) {
                float ms = Math.min(100f, (now - lastFrameNs) / 1_000_000f);
                FRAME_TIMES_MS.addLast(ms);
                while (FRAME_TIMES_MS.size() > 60) FRAME_TIMES_MS.pollFirst();
            }
            lastFrameNs = now;

            int w = 104;
            int h = 34;
            setRenderedSize(w, h);
            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            UiGfx.panel(gfx, x, y, w, h, 0x9912151B, p.border(), p.pixel());
            int idx = 0;
            float lastMs = 0f;
            for (Float ms : FRAME_TIMES_MS) {
                lastMs = ms;
                int bh = Math.max(1, Math.min(h - 12, Math.round(ms * 0.45f)));
                int col = ms > 33f ? 0xFFFF5E6C : (ms > 16.7f ? 0xFFFFC53D : p.accent());
                gfx.fill(x + 4 + idx, y + h - 3 - bh, x + 5 + idx, y + h - 3, col);
                idx++;
                if (idx >= w - 8) break;
            }
            gfx.drawString(mc.font, String.format("%.1f ms", lastMs), x + 4, y + 3, p.text(), false);
        }
    }

    public static final class ModuleListModule extends FabiModule {
        public ModuleListModule() {
            super("module_list", ModuleGroup.HUD, false, true, 0.84f, 0.14f);
            addOption(new ModuleOption.Color("color", "opt.module_list.color", "Color del acento", 0xFF5EC46D));
        }
        @Override public String fallbackTitle() { return "Module List"; }
        @Override public String fallbackDescription() { return "Lista en pantalla de los módulos activos de FabiClient."; }
        @Override public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            List<String> names = new ArrayList<>();
            for (FabiModule m : FabiClientMod.modules().all()) {
                if (m.isEnabled() && !m.id().equals("module_list")) {
                    names.add(m.fallbackTitle());
                }
            }
            names.sort((a, b) -> Integer.compare(mc.font.width(b), mc.font.width(a)));
            int max = Math.min(12, names.size());
            if (max == 0 && !preview) return;
            int w = 96;
            int h = Math.max(14, max * 10 + 4);
            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            int acc = intOpt("color", p.accent());
            for (int i = 0; i < max; i++) {
                String n = names.get(i);
                int nw = mc.font.width(n);
                w = Math.max(w, nw + 8);
                int ly = y + i * 10;
                gfx.fill(x, ly, x + nw + 6, ly + 10, 0x88101218);
                gfx.fill(x + nw + 4, ly, x + nw + 6, ly + 10, acc);
                gfx.drawString(mc.font, n, x + 2, ly + 1, p.text(), true);
            }
            setRenderedSize(w, h);
        }
    }

    public static final class ActionBarLogModule extends FabiModule {
        public ActionBarLogModule() {
            super("actionbar_log", ModuleGroup.HUD, false, true, 0.35f, 0.78f);
            addOption(new ModuleOption.Toggle("bg", "opt.hud.bg", "Fondo del panel", true));
            addOption(new ModuleOption.Range("max_lines", "opt.actionbar.max_lines", "Máx. líneas", 1, 5, 1, 5, ""));
            addOption(new ModuleOption.Color("bg_color", "opt.hud.bg_color", "Color de fondo", 0x8812151B));
        }
        @Override public String fallbackTitle() { return "Action Bar Log"; }
        @Override public String fallbackDescription() { return "Historial corto de los últimos mensajes de la action bar."; }
        @Override public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            if (ACTION_BAR_LOG.isEmpty() && !preview) return;
            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            int w = 140;
            int h = Math.max(16, ACTION_BAR_LOG.size() * 10 + 6);
            setRenderedSize(w, h);
            if (boolOpt("bg", true)) {
                UiGfx.panel(gfx, x, y, w, h, intOpt("bg_color", 0x8812151B), p.border(), p.pixel());
            }
            if (ACTION_BAR_LOG.isEmpty()) {
                gfx.drawString(mc.font, "Sin mensajes aún", x + 5, y + 4, p.muted(), false);
            } else {
                int i = 0;
                for (String m : ACTION_BAR_LOG) {
                    gfx.drawString(mc.font, m, x + 5, y + 4 + i * 10, p.text(), false);
                    i++;
                }
            }
        }
    }

    public static final class LowHealthWarningModule extends FabiModule {
        public LowHealthWarningModule() {
            super("low_health_warning", ModuleGroup.COMBAT, false, true, 0.0f, 0.0f);
            addOption(new ModuleOption.Range("threshold", "opt.low_health.threshold", "Vida mínima", 2, 12, 1, 6, " HP"));
        }
        @Override public String fallbackTitle() { return "Low Health Warning"; }
        @Override public String fallbackDescription() { return "Muestra un borde rojo pulsante en pantalla cuando tienes poca vida."; }
        @Override public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            if (preview || mc.player == null) return;
            double th = numOpt("threshold", 6.0);
            if (mc.player.getHealth() > th) return;
            float pulse = (float) (0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 160.0));
            int alpha = Math.round(45 + pulse * 65);
            int col = (alpha << 24) | 0xFF2B3B;
            int iw = Math.round(sw);
            int ih = Math.round(sh);
            int t = 12;
            gfx.fill(0, 0, iw, t, col);
            gfx.fill(0, ih - t, iw, ih, col);
            gfx.fill(0, t, t, ih - t, col);
            gfx.fill(iw - t, t, iw, ih - t, col);
        }
    }

    public static final class CooldownsModule extends SimpleHudBadge {
        public CooldownsModule() {
            super("cooldowns", ModuleGroup.COMBAT, false, 0.015f, 0.48f,
                "Cooldowns", "Muestra el porcentaje de enfriamiento activo del ítem en mano.");
        }
        @Override protected String text(Minecraft mc, boolean preview) {
            if (mc.player == null) return preview ? "CD: 0%" : "";
            ItemStack st = mc.player.getMainHandItem();
            if (st.isEmpty()) return preview ? "CD: 0%" : "";
            float cd = mc.player.getCooldowns().getCooldownPercent(st, 0f);
            if (cd <= 0f && !preview) return "";
            return st.getHoverName().getString() + " " + Math.round(cd * 100f) + "%";
        }
    }

    public static final class ToggleSneakModule extends SimpleHudBadge {
        private boolean toggled = false;
        private boolean prevDown = false;
        public ToggleSneakModule() {
            super("toggle_sneak", ModuleGroup.PLAYER, false, 0.015f, 0.88f,
                "Toggle Sneak", "Alterna agacharse con una pulsación en lugar de mantener Shift.");
        }
        @Override public void onClientTick(Minecraft mc) {
            if (mc == null || mc.options == null || mc.screen != null) return;
            if (!isEnabled()) {
                toggled = false;
                return;
            }
            boolean down = mc.options.keyShift.isDown();
            if (down && !prevDown) {
                toggled = !toggled;
            }
            prevDown = down;
            if (toggled) mc.options.keyShift.setDown(true);
        }
        @Override protected String text(Minecraft mc, boolean preview) {
            return (toggled || preview) ? "[Agachado]" : "";
        }
    }

    public static final class MouseButtonsModule extends FabiModule {
        public MouseButtonsModule() {
            super("mouse_buttons", ModuleGroup.HUD, false, true, 0.015f, 0.72f);
            addOption(new ModuleOption.Choice("style", "opt.mouse_buttons.style", "Estilo",
                List.of("Boxes", "Text", "Mouse"), "Mouse"));
            addOption(new ModuleOption.Toggle("show_cps", "opt.mouse_buttons.show_cps", "Mostrar CPS", true));
            addOption(new ModuleOption.Toggle("show_body", "opt.mouse_buttons.show_body", "Caja inferior (Boxes)", true));
            addOption(new ModuleOption.Color("pressed_color", "opt.mouse_buttons.pressed_color", "Color pulsado", 0xFF5EC46D));
            addOption(new ModuleOption.Color("idle_color", "opt.mouse_buttons.idle_color", "Color inactivo", 0x9912151B));
            addOption(new ModuleOption.Color("text_color", "opt.mouse_buttons.text_color", "Color de texto", 0xFFF1F5F9));
        }

        @Override public String fallbackTitle() { return "Mouse Buttons"; }
        @Override public String fallbackDescription() { return "Estado en vivo de clic izquierdo, derecho y central con CPS."; }

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            if (mc == null || mc.getWindow() == null) return;
            long win = mc.getWindow().handle();
            boolean lDown = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
            boolean rDown = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
            boolean mDown = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_MIDDLE) == GLFW.GLFW_PRESS;
            int lCps = HudWidgets.cpsCount(true);
            int rCps = HudWidgets.cpsCount(false);
            String style = strOpt("style", "Mouse");
            boolean showCps = boolOpt("show_cps", true);
            boolean showBody = boolOpt("show_body", true);
            int pressedCol = intOpt("pressed_color", 0xFF5EC46D);
            int idleCol = intOpt("idle_color", 0x9912151B);
            int textCol = intOpt("text_color", 0xFFF1F5F9);

            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            float sc = scale();

            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(sc, sc);
            if ("Text".equalsIgnoreCase(style)) {
                String txt = (showCps ? "LMB " + lCps + " | RMB " + rCps : "LMB | RMB") + (mDown ? " | MMB" : "");
                int w = mc.font.width(txt) + 10;
                int h = 16;
                setRenderedSize(w, h);
                UiGfx.panel(gfx, 0, 0, w, h, (lDown || rDown || mDown) ? pressedCol : idleCol, p.border(), p.pixel());
                gfx.drawString(mc.font, txt, 5, 4, textCol, false);
            } else {
                boolean isMouse = "Mouse".equalsIgnoreCase(style);
                int w = isMouse ? 40 : 38;
                int h = isMouse ? 56 : (showBody ? 54 : 26);
                setRenderedSize(w, h);
                int split = isMouse ? 27 : 26;
                int bw = (w - 2) / 2;
                UiGfx.panel(gfx, 0, 0, bw, split, lDown ? pressedCol : idleCol, p.border(), p.pixel());
                UiGfx.panel(gfx, bw + 2, 0, w - bw - 2, split, rDown ? pressedCol : idleCol, p.border(), p.pixel());
                String lTxt = showCps ? String.valueOf(lCps) : "L";
                String rTxt = showCps ? String.valueOf(rCps) : "R";
                gfx.drawString(mc.font, lTxt, (bw - mc.font.width(lTxt)) / 2, (split - 8) / 2, textCol, false);
                gfx.drawString(mc.font, rTxt, bw + 2 + ((w - bw - 2) - mc.font.width(rTxt)) / 2, (split - 8) / 2, textCol, false);
                if (isMouse || showBody) {
                    UiGfx.panel(gfx, 0, split + 2, w, h - split - 2, idleCol, p.border(), p.pixel());
                    if (isMouse) {
                        gfx.fill(w / 2 - 2, 4, w / 2 + 2, 13, mDown ? pressedCol : 0xAA000000);
                    }
                }
            }
            gfx.pose().popMatrix();
        }
    }

    public static final class MiniPlayerModule extends FabiModule {
        private double lastX = Double.NaN;
        private double lastY;
        private double lastZ;
        private long lastMovedMs;

        public MiniPlayerModule() {
            super("mini_player", ModuleGroup.HUD, false, true, 0.02f, 0.14f);
            addOption(new ModuleOption.Choice("show", "opt.mini_player.show", "Mostrar",
                List.of("Always", "When Moving"), "Always"));
            addOption(new ModuleOption.Range("size", "opt.mini_player.size", "Tamaño", 0.6, 2.0, 0.1, 1.0, "x"));
            addOption(new ModuleOption.Toggle("bg", "opt.mini_player.bg", "Fondo", false));
        }

        @Override public String fallbackTitle() { return "Mini Player"; }
        @Override public String fallbackDescription() { return "Pequeño modelo 3D en vivo de tu jugador con armadura y cosméticos."; }

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            if (mc == null || mc.player == null) return;
            double px = mc.player.getX();
            double py = mc.player.getY();
            double pz = mc.player.getZ();
            if (!Double.isNaN(lastX)) {
                double distSq = (px - lastX) * (px - lastX) + (py - lastY) * (py - lastY) + (pz - lastZ) * (pz - lastZ);
                if (distSq > 0.0004) {
                    lastMovedMs = System.currentTimeMillis();
                }
            }
            lastX = px;
            lastY = py;
            lastZ = pz;

            if (!preview && "When Moving".equalsIgnoreCase(strOpt("show", "Always"))
                    && System.currentTimeMillis() - lastMovedMs > 1800L) {
                return;
            }

            float sz = (float) numOpt("size", 1.0) * scale();
            int boxW = Math.max(28, Math.round(44 * sz));
            int boxH = Math.max(44, Math.round(68 * sz));
            setRenderedSize(Math.round(boxW / Math.max(0.1f, scale())), Math.round(boxH / Math.max(0.1f, scale())));
            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            if (boolOpt("bg", false) || preview) {
                UiGfx.panel(gfx, x, y, boxW, boxH, 0x6612151B, p.border(), p.pixel());
            }
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                gfx,
                x + 2, y + 2,
                x + boxW - 2, y + boxH - 2,
                Math.max(14, Math.round(28 * sz)),
                0.0625f,
                x + boxW * 0.65f,
                y + boxH * 0.35f,
                mc.player
            );
        }
    }
}
