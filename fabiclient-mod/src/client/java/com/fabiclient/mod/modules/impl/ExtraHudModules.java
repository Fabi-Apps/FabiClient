package com.fabiclient.mod.modules.impl;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.combat.FightRecapTracker;
import com.fabiclient.mod.modules.FabiModule;
import com.fabiclient.mod.modules.ModuleGroup;
import com.fabiclient.mod.modules.ModuleOption;
import com.fabiclient.mod.ui.ThemeManager;
import com.fabiclient.mod.ui.fabi.hud.HudLook;
import com.fabiclient.mod.ui.fabi.widget.FabiDraw;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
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
 * Módulos HUD adicionales de FabiClient rediseñados al estilo visual de Velo Client.
 * Todas las métricas se leen en tiempo real de Minecraft / JVM.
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
        private static final int DEF_TEXT = 0xFFF1F5F9;
        private static final int DEF_BG = 0x9912151B;
        private final String title;
        private final String desc;

        protected SimpleHudBadge(String id, ModuleGroup group, boolean defOn, float x, float y, String title, String desc) {
            super(id, group, defOn, true, x, y);
            this.title = title;
            this.desc = desc;
            addOption(new ModuleOption.Toggle("bg", "opt.hud.bg", "Fondo del panel", true));
            addOption(new ModuleOption.Color("text_color", "opt.hud.text_color", "Color del texto", DEF_TEXT));
            addOption(new ModuleOption.Color("bg_color", "opt.hud.bg_color", "Color de fondo", DEF_BG));
        }

        @Override public String fallbackTitle() { return title; }
        @Override public String fallbackDescription() { return desc; }
        protected abstract String text(Minecraft mc, boolean preview);

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            String raw = text(mc, preview);
            if (raw == null || raw.isEmpty()) return;

            String[] parts = HudLook.splitStat(raw);
            boolean drawBg = boolOpt("bg", true) && HudLook.hasBackground();
            int customBg = intOpt("bg_color", DEF_BG);
            int textCol = HudLook.own(intOpt("text_color", DEF_TEXT), DEF_TEXT, 0xFFFFFFFF);
            int w = HudLook.statWidth(parts[0], parts[1], drawBg);
            int h = HudLook.statHeight(drawBg);
            setRenderedSize(w, h);

            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(scale(), scale());
            HudWidgets.drawBadge(gfx, 0, 0, parts[0], parts[1], textCol, drawBg, customBg, DEF_BG, w, h);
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
            return String.format(Locale.ROOT, "%.2f b", r);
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
            if (mc.player == null || mc.level == null) return preview ? "Techo -- | Vacío --" : "";
            int y = mc.player.blockPosition().getY();
            int toTop = mc.level.getMaxY() - y;
            int toVoid = y - mc.level.getMinY();
            return "Techo " + toTop + " | Vacío " + toVoid;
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
            return String.format(Locale.ROOT, "%dh %02dm · %d muertes", h, m, sessionDeaths);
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
            return "RD: " + mc.options.renderDistance().get() + " ch";
        }
    }

    public static final class AttackIndicatorModule extends FabiModule {
        private static final int DEF_COLOR = 0xFF6FE39A;

        public AttackIndicatorModule() {
            super("attack_indicator", ModuleGroup.COMBAT, false, true, 0.47f, 0.54f);
            addOption(new ModuleOption.Color("color", "opt.attack_indicator.color", "Color de barra", DEF_COLOR));
        }
        @Override public String fallbackTitle() { return "Attack Indicator"; }
        @Override public String fallbackDescription() { return "Barra de recarga de ataque bajo la mira."; }
        @Override public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            float prog = mc.player == null ? (preview ? 0.72f : 0f) : mc.player.getAttackStrengthScale(0f);
            if (!preview && prog >= 0.99f) return;
            int w = 48;
            int h = 6;
            setRenderedSize(w, h);
            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            int col = HudLook.own(intOpt("color", DEF_COLOR), DEF_COLOR, HudLook.accent()) | 0xFF000000;
            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(scale(), scale());
            FabiDraw.fillRounded(gfx, 0, 0, w, h, 3, 0x800E1016);
            FabiDraw.strokeRounded(gfx, 0, 0, w, h, 3, 0x26FFFFFF);
            int fillW = Math.round((w - 2) * Math.max(0f, Math.min(1f, prog)));
            if (fillW > 0) {
                FabiDraw.fillRounded(gfx, 1, 1, Math.max(4, fillW), h - 2, 2, col);
            }
            gfx.pose().popMatrix();
        }
    }

    public static final class FrameTimeGraphModule extends FabiModule {
        private static final int DEF_COLOR = 0xFF6FE39A;

        public FrameTimeGraphModule() {
            super("frame_time_graph", ModuleGroup.UTILITY, false, true, 0.78f, 0.80f);
            addOption(new ModuleOption.Toggle("bg", "opt.hud.bg", "Fondo del panel", true));
            addOption(new ModuleOption.Range("samples", "opt.frametime.samples", "Muestras", 20, 120, 10, 60, ""));
            addOption(new ModuleOption.Color("line_color", "opt.frametime.color", "Color de gráfica", DEF_COLOR));
        }
        @Override public String fallbackTitle() { return "Frame Time Graph"; }
        @Override public String fallbackDescription() { return "Gráfica en tiempo real del tiempo por fotograma (ms)."; }
        @Override public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            long now = System.nanoTime();
            int maxSamples = Math.max(20, Math.min(120, (int) Math.round(numOpt("samples", 60))));
            if (lastFrameNs != 0L) {
                float ms = Math.min(100f, (now - lastFrameNs) / 1_000_000f);
                FRAME_TIMES_MS.addLast(ms);
                while (FRAME_TIMES_MS.size() > maxSamples) FRAME_TIMES_MS.pollFirst();
            }
            lastFrameNs = now;

            int w = 112;
            int h = 40;
            setRenderedSize(w, h);
            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            int okCol = HudLook.own(intOpt("line_color", DEF_COLOR), DEF_COLOR, HudLook.accent()) | 0xFF000000;

            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(scale(), scale());
            if (boolOpt("bg", true)) {
                HudLook.stylePanel(gfx, 0, 0, w, h, 8);
            }
            int idx = 0;
            float lastMs = 0f;
            int barArea = w - 12;
            for (Float ms : FRAME_TIMES_MS) {
                lastMs = ms;
                int bh = Math.max(1, Math.min(h - 16, Math.round(ms * 0.50f)));
                int col = ms > 33f ? 0xFFFF5E6C : (ms > 16.7f ? 0xFFFFC53D : okCol);
                gfx.fill(6 + idx, h - 4 - bh, 7 + idx, h - 4, col);
                idx++;
                if (idx >= barArea) break;
            }
            String num = String.format(Locale.ROOT, "%.1f", lastMs);
            HudLook.draw(gfx, num, 7, 5, 0xFFFFFFFF);
            HudLook.drawLabel(gfx, "ms", 7 + HudLook.measure(num) + 3, 5, HudLook.MUTED_TEXT);
            gfx.pose().popMatrix();
        }
    }

    public static final class ModuleListModule extends FabiModule {
        private static final int DEF_COLOR = 0xFFE0262E;

        public ModuleListModule() {
            super("module_list", ModuleGroup.HUD, false, true, 0.84f, 0.14f);
            addOption(new ModuleOption.Color("color", "opt.module_list.color", "Color del acento", DEF_COLOR));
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
            names.sort((a, b) -> Integer.compare(HudLook.measure(b), HudLook.measure(a)));
            int max = Math.min(12, names.size());
            if (max == 0 && !preview) return;
            if (max == 0) names.add("FabiClient");
            max = Math.min(12, names.size());

            int rowH = HudLook.lineHeight() + 5;
            int gap = 2;
            int maxW = 60;
            for (int i = 0; i < max; i++) {
                maxW = Math.max(maxW, HudLook.measure(names.get(i)) + 15);
            }
            int totalH = max * (rowH + gap) - gap;
            setRenderedSize(maxW, totalH);

            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            int acc = HudLook.own(intOpt("color", DEF_COLOR), DEF_COLOR, HudLook.accent()) | 0xFF000000;

            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(scale(), scale());
            for (int i = 0; i < max; i++) {
                String n = names.get(i);
                int nw = HudLook.measure(n) + 15;
                int lx = maxW - nw;
                int ly = i * (rowH + gap);
                HudLook.stylePanel(gfx, lx, ly, nw, rowH, 5);
                FabiDraw.fillRounded(gfx, maxW - 3, ly + 2, 2, rowH - 4, 1, acc);
                HudLook.draw(gfx, n, lx + 6, ly + 2, 0xFFFFFFFF);
            }
            gfx.pose().popMatrix();
        }
    }

    public static final class ActionBarLogModule extends FabiModule {
        private static final int DEF_BG = 0x8812151B;

        public ActionBarLogModule() {
            super("actionbar_log", ModuleGroup.HUD, false, true, 0.35f, 0.78f);
            addOption(new ModuleOption.Toggle("bg", "opt.hud.bg", "Fondo del panel", true));
            addOption(new ModuleOption.Range("max_lines", "opt.actionbar.max_lines", "Máx. líneas", 1, 5, 1, 5, ""));
            addOption(new ModuleOption.Color("bg_color", "opt.hud.bg_color", "Color de fondo", DEF_BG));
        }
        @Override public String fallbackTitle() { return "Action Bar Log"; }
        @Override public String fallbackDescription() { return "Historial corto de los últimos mensajes de la action bar."; }
        @Override public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            if (ACTION_BAR_LOG.isEmpty() && !preview) return;
            int maxLines = Math.max(1, Math.min(5, (int) Math.round(numOpt("max_lines", 5))));
            List<String> lines = new ArrayList<>();
            for (String m : ACTION_BAR_LOG) {
                lines.add(m);
                if (lines.size() >= maxLines) break;
            }
            int rowH = HudLook.lineHeight() + 3;
            int w = 132;
            for (String s : lines) {
                w = Math.max(w, Math.min(260, HudLook.measureLabel(s) + 16));
            }
            int h = Math.max(rowH + 10, lines.size() * rowH + 10);
            setRenderedSize(w, h);

            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            boolean drawBg = boolOpt("bg", true) && HudLook.hasBackground();
            int customBg = intOpt("bg_color", DEF_BG);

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
            if (lines.isEmpty()) {
                HudLook.drawLabel(gfx, "Sin mensajes aún", 8, 5, HudLook.MUTED_TEXT);
            } else {
                for (int i = 0; i < lines.size(); i++) {
                    String fitted = HudLook.fit(lines.get(i), w - 16);
                    HudLook.drawLabel(gfx, fitted, 8, 5 + i * rowH, i == 0 ? 0xFFFFFFFF : HudLook.MUTED_TEXT);
                }
            }
            gfx.pose().popMatrix();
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
            return (toggled || preview) ? "Agachado" : "";
        }
    }

    public static final class MouseButtonsModule extends FabiModule {
        private static final int DEF_PRESSED = 0xFFE0262E;
        private static final int DEF_IDLE = 0x9912151B;
        private static final int DEF_TEXT = 0xFFF1F5F9;

        public MouseButtonsModule() {
            super("mouse_buttons", ModuleGroup.HUD, false, true, 0.015f, 0.72f);
            addOption(new ModuleOption.Choice("style", "opt.mouse_buttons.style", "Estilo",
                List.of("Mouse", "Boxes", "Text"), "Mouse"));
            addOption(new ModuleOption.Toggle("show_cps", "opt.mouse_buttons.show_cps", "Mostrar CPS", true));
            addOption(new ModuleOption.Toggle("show_body", "opt.mouse_buttons.show_body", "Caja inferior (Boxes)", false));
            addOption(new ModuleOption.Color("pressed_color", "opt.mouse_buttons.pressed_color", "Color pulsado", DEF_PRESSED));
            addOption(new ModuleOption.Color("idle_color", "opt.mouse_buttons.idle_color", "Color inactivo", DEF_IDLE));
            addOption(new ModuleOption.Color("text_color", "opt.mouse_buttons.text_color", "Color de texto", DEF_TEXT));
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
            boolean showBody = boolOpt("show_body", false);
            int pressedCol = HudLook.own(intOpt("pressed_color", DEF_PRESSED), DEF_PRESSED, HudLook.accent()) | 0xFF000000;
            int idleCol = intOpt("idle_color", DEF_IDLE);
            boolean customIdle = idleCol != DEF_IDLE;
            int textCol = HudLook.own(intOpt("text_color", DEF_TEXT), DEF_TEXT, 0xFFFFFFFF);

            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            float sc = scale();

            if ("Text".equalsIgnoreCase(style)) {
                String val = lCps + " | " + rCps;
                String unit = showCps ? "CPS" : "";
                if (!showCps) val = "LMB | RMB";
                int w = HudLook.statWidth(val, unit, true);
                int h = HudLook.statHeight(true);
                setRenderedSize(w, h);
                gfx.pose().pushMatrix();
                gfx.pose().translate(x, y);
                gfx.pose().scale(sc, sc);
                HudWidgets.drawBadge(gfx, 0, 0, val, unit, (lDown || rDown || mDown) ? pressedCol : textCol,
                    true, customIdle ? idleCol : 0x9912151B, 0x9912151B, w, h);
                gfx.pose().popMatrix();
                return;
            }

            if ("Mouse".equalsIgnoreCase(style)) {
                int w = 42;
                int h = 58;
                int split = 28;
                int half = w / 2;
                int radius = HudLook.rounded() ? (w / 2 - 2) : 3;
                setRenderedSize(w, h);

                gfx.pose().pushMatrix();
                gfx.pose().translate(x, y);
                gfx.pose().scale(sc, sc);
                if (customIdle) {
                    HudLook.tintedPanel(gfx, 0, 0, w, h, radius, idleCol, 0x26FFFFFF);
                } else {
                    HudLook.stylePanel(gfx, 0, 0, w, h, radius);
                }
                gfx.pose().popMatrix();

                // Recorte en coordenadas de pantalla para iluminar cada mitad redondeada sin desbordarse.
                if (lDown) {
                    gfx.enableScissor(x, y, x + Math.round(half * sc), y + Math.round(split * sc));
                    try {
                        gfx.pose().pushMatrix();
                        gfx.pose().translate(x, y);
                        gfx.pose().scale(sc, sc);
                        FabiDraw.fillRounded(gfx, 0, 0, w, h, radius, pressedCol);
                        gfx.pose().popMatrix();
                    } finally {
                        gfx.disableScissor();
                    }
                }
                if (rDown) {
                    gfx.enableScissor(x + Math.round(half * sc), y, x + Math.round(w * sc), y + Math.round(split * sc));
                    try {
                        gfx.pose().pushMatrix();
                        gfx.pose().translate(x, y);
                        gfx.pose().scale(sc, sc);
                        FabiDraw.fillRounded(gfx, 0, 0, w, h, radius, pressedCol);
                        gfx.pose().popMatrix();
                    } finally {
                        gfx.disableScissor();
                    }
                }

                gfx.pose().pushMatrix();
                gfx.pose().translate(x, y);
                gfx.pose().scale(sc, sc);
                gfx.fill(half, 2, half + 1, split, 0x44FFFFFF);
                gfx.fill(2, split, w - 2, split + 1, 0x44FFFFFF);
                FabiDraw.strokeRounded(gfx, 0, 0, w, h, radius, 0x30FFFFFF);

                int wheelW = 5;
                int wheelH = 10;
                int wheelX = half - 2;
                int wheelY = 5;
                FabiDraw.fillRounded(gfx, wheelX - 1, wheelY - 1, wheelW + 2, wheelH + 2, 3, 0x77000000);
                FabiDraw.fillRounded(gfx, wheelX, wheelY, wheelW, wheelH, 2, mDown ? pressedCol : 0xDDFFFFFF);

                if (showCps) {
                    String lTxt = String.valueOf(lCps);
                    String rTxt = String.valueOf(rCps);
                    int ty = split - HudLook.lineHeight() - 3;
                    HudLook.draw(gfx, lTxt, (half - 2 - HudLook.measure(lTxt)) / 2, ty, textCol);
                    HudLook.draw(gfx, rTxt, half + 2 + (half - 2 - HudLook.measure(rTxt)) / 2, ty, textCol);
                    String lbl = "CPS";
                    HudLook.drawLabel(gfx, lbl, half - HudLook.measureLabel(lbl) / 2,
                        split + (h - split - HudLook.lineHeight()) / 2, HudLook.MUTED_TEXT);
                }
                gfx.pose().popMatrix();
                return;
            }

            // Estilo Boxes (Velo)
            int w = 40;
            int split = 25;
            int h = showBody ? 52 : split;
            int bw = (w - 3) / 2;
            int r = HudLook.rounded() ? 6 : 2;
            setRenderedSize(w, h);

            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(sc, sc);
            if (lDown) {
                FabiDraw.fillRounded(gfx, 0, 0, bw, split, r, pressedCol);
            } else if (customIdle) {
                HudLook.tintedPanel(gfx, 0, 0, bw, split, r, idleCol, 0x24FFFFFF);
            } else {
                HudLook.stylePanel(gfx, 0, 0, bw, split, r);
            }
            if (rDown) {
                FabiDraw.fillRounded(gfx, bw + 3, 0, w - bw - 3, split, r, pressedCol);
            } else if (customIdle) {
                HudLook.tintedPanel(gfx, bw + 3, 0, w - bw - 3, split, r, idleCol, 0x24FFFFFF);
            } else {
                HudLook.stylePanel(gfx, bw + 3, 0, w - bw - 3, split, r);
            }
            String lTxt = showCps ? String.valueOf(lCps) : "L";
            String rTxt = showCps ? String.valueOf(rCps) : "R";
            int ty = (split - HudLook.lineHeight()) / 2;
            HudLook.draw(gfx, lTxt, (bw - HudLook.measure(lTxt)) / 2, ty, textCol);
            HudLook.draw(gfx, rTxt, bw + 3 + (w - bw - 3 - HudLook.measure(rTxt)) / 2, ty, textCol);
            if (showBody) {
                if (customIdle) {
                    HudLook.tintedPanel(gfx, 0, split + 3, w, h - split - 3, r, idleCol, 0x24FFFFFF);
                } else {
                    HudLook.stylePanel(gfx, 0, split + 3, w, h - split - 3, r);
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
                HudLook.stylePanel(gfx, x, y, boxW, boxH, 8);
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
