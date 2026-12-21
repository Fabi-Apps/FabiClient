package com.fabiclient.mod.modules.impl;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import com.fabiclient.mod.modules.ModuleGroup;
import com.fabiclient.mod.modules.ModuleOption;
import com.fabiclient.mod.ui.ThemeManager;
import com.fabiclient.mod.ui.UiGfx;
import com.fabiclient.mod.waypoints.Waypoint;
import com.mojang.blaze3d.platform.InputConstants;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Deque;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;

public final class HudWidgets {
    private static final long SESSION_START_MS = System.currentTimeMillis();
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();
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

    private static abstract class TextBadgeModule extends FabiModule {
        protected TextBadgeModule(String id, ModuleGroup group, boolean defOn, float x, float y) {
            super(id, group, defOn, true, x, y);
            addOption(new ModuleOption.Toggle("bg", "opt.hud.bg", "Fondo del panel", true));
            addOption(new ModuleOption.Color("text_color", "opt.hud.text_color", "Color del texto", 0xFFF1F5F9));
            addOption(new ModuleOption.Color("bg_color", "opt.hud.bg_color", "Color de fondo", 0x9912151B));
            addOption(new ModuleOption.Toggle("brackets", "opt.hud.brackets", "Corchetes [ ]", false));
        }

        protected abstract String computeLine(Minecraft mc, boolean preview);

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette palette, float sw, float sh, boolean preview) {
            String text = computeLine(mc, preview);
            if (text == null || text.isEmpty()) return;
            if (boolOpt("brackets", false)) text = "[" + text + "]";
            int padX = 6;
            int padY = 4;
            int w = mc.font.width(text) + padX * 2;
            int h = 8 + padY * 2;
            setRenderedSize(w, h);

            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            float sc = scale();

            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(sc, sc);
            if (boolOpt("bg", true)) {
                UiGfx.panel(gfx, 0, 0, w, h, intOpt("bg_color", 0x9912151B), palette.border(), palette.pixel());
            }
            gfx.drawString(mc.font, text, padX, padY, intOpt("text_color", palette.text()), true);
            gfx.pose().popMatrix();
        }
    }

    public static final class FpsModule extends TextBadgeModule {
        public FpsModule() { super("fps", ModuleGroup.HUD, true, 0.015f, 0.015f); }
        @Override public String fallbackTitle() { return "FPS"; }
        @Override public String fallbackDescription() { return "Muestra los fotogramas por segundo en tiempo real."; }
        @Override protected String computeLine(Minecraft mc, boolean preview) { return mc.getFps() + " FPS"; }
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
    }

    public static final class SpeedModule extends TextBadgeModule {
        public SpeedModule() { super("speed", ModuleGroup.HUD, false, 0.015f, 0.135f); }
        @Override public String fallbackTitle() { return "Velocidad"; }
        @Override public String fallbackDescription() { return "Velocidad de movimiento horizontal en bloques/segundo."; }
        @Override protected String computeLine(Minecraft mc, boolean preview) {
            if (mc.player == null) return "0.00 b/s";
            double dx = mc.player.getX() - mc.player.xo;
            double dz = mc.player.getZ() - mc.player.zo;
            double bps = Math.sqrt(dx * dx + dz * dz) * 20.0;
            return String.format("%.2f b/s", bps);
        }
    }

    public static final class ClockModule extends TextBadgeModule {
        public ClockModule() { super("clock", ModuleGroup.HUD, false, 0.88f, 0.015f); }
        @Override public String fallbackTitle() { return "Reloj"; }
        @Override public String fallbackDescription() { return "Hora actual del sistema."; }
        @Override protected String computeLine(Minecraft mc, boolean preview) {
            return new SimpleDateFormat("HH:mm:ss").format(new Date());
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
    }

    public static final class ServerModule extends TextBadgeModule {
        public ServerModule() { super("server", ModuleGroup.HUD, false, 0.015f, 0.175f); }
        @Override public String fallbackTitle() { return "Servidor"; }
        @Override public String fallbackDescription() { return "Dirección del servidor actual."; }
        @Override protected String computeLine(Minecraft mc, boolean preview) {
            ModuleGroup unused = ModuleGroup.HUD;
            if (FabiClientMod.modules().isEnabled("streamer_mode")) return "Servidor oculto";
            if (mc.getCurrentServer() != null) return mc.getCurrentServer().ip;
            return mc.isLocalServer() ? "Un jugador" : "Sin servidor";
        }
    }

    public static final class DayPlaytimeModule extends TextBadgeModule {
        public DayPlaytimeModule() { super("day_playtime", ModuleGroup.HUD, false, 0.015f, 0.215f); }
        @Override public String fallbackTitle() { return "Día y Sesión"; }
        @Override public String fallbackDescription() { return "Día del mundo y duración de la sesión."; }
        @Override protected String computeLine(Minecraft mc, boolean preview) {
            long sec = (System.currentTimeMillis() - SESSION_START_MS) / 1000L;
            String dur = String.format("%02d:%02d", sec / 60, sec % 60);
            long day = mc.level == null ? 0L : (mc.level.getDayTime() / 24000L);
            return "Día " + day + " · " + dur;
        }
    }

    public static final class DirectionModule extends TextBadgeModule {
        private static final String[] DIRS = { "S", "SO", "O", "NO", "N", "NE", "E", "SE" };
        public DirectionModule() { super("direction", ModuleGroup.HUD, false, 0.45f, 0.015f); }
        @Override public String fallbackTitle() { return "Dirección"; }
        @Override public String fallbackDescription() { return "Brújula con orientación cardinal y grados."; }
        @Override protected String computeLine(Minecraft mc, boolean preview) {
            if (mc.player == null) return "N (180°)";
            float yaw = ((mc.player.getYRot() % 360f) + 360f) % 360f;
            int idx = Math.round(yaw / 45f) % 8;
            return DIRS[idx] + " (" + Math.round(yaw) + "°)";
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
            String l1 = "XYZ: " + px + ", " + py + ", " + pz;
            String l2 = "";
            if (boolOpt("biome", true) && mc.level != null && mc.player != null) {
                String b = mc.level.getBiome(mc.player.blockPosition()).unwrapKey()
                    .map(k -> k.identifier().getPath().replace('_', ' ')).orElse("desconocido");
                l2 = "Bioma: " + b;
            }
            String l3 = "";
            if (boolOpt("nether", true) && mc.level != null) {
                String dim = mc.level.dimension().identifier().getPath();
                if ("overworld".equals(dim)) l3 = "Nether: " + (px >> 3) + ", " + (pz >> 3);
                else if ("the_nether".equals(dim)) l3 = "Overworld: " + (px << 3) + ", " + (pz << 3);
            }
            int lines = 1 + (l2.isEmpty() ? 0 : 1) + (l3.isEmpty() ? 0 : 1);
            int maxW = Math.max(mc.font.width(l1), Math.max(mc.font.width(l2), mc.font.width(l3)));
            int w = maxW + 12;
            int h = lines * 11 + 8;
            setRenderedSize(w, h);

            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            float sc = scale();
            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(sc, sc);
            if (boolOpt("bg", true)) UiGfx.panel(gfx, 0, 0, w, h, p.panelBg(), p.border(), p.pixel());
            int cy = 5;
            gfx.drawString(mc.font, l1, 6, cy, p.text(), true); cy += 11;
            if (!l2.isEmpty()) { gfx.drawString(mc.font, l2, 6, cy, p.accent(), true); cy += 11; }
            if (!l3.isEmpty()) { gfx.drawString(mc.font, l3, 6, cy, p.muted(), true); }
            gfx.pose().popMatrix();
        }
    }

    public static final class KeystrokesModule extends FabiModule {
        public KeystrokesModule() {
            super("keystrokes", ModuleGroup.HUD, true, true, 0.015f, 0.25f);
            addOption(new ModuleOption.Toggle("mouse", "opt.ks.mouse", "Botones LMB / RMB", true));
            addOption(new ModuleOption.Toggle("space", "opt.ks.space", "Barra espaciadora", true));
        }

        @Override public String fallbackTitle() { return "Keystrokes"; }
        @Override public String fallbackDescription() { return "Teclas WASD, Espacio y botones de ratón en vivo."; }

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            boolean showMouse = boolOpt("mouse", true);
            boolean showSpace = boolOpt("space", true);
            int cell = 22;
            int gap = 2;
            int totalW = cell * 3 + gap * 2;
            int totalH = (cell + gap) * 2 + (showMouse ? 19 + gap : 0) + (showSpace ? 15 : 0);
            setRenderedSize(totalW, totalH);

            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            float sc = scale();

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
            gfx.pose().scale(sc, sc);
            keyBox(gfx, mc, cell + gap, 0, cell, cell, "W", wDown, p);
            keyBox(gfx, mc, 0, cell + gap, cell, cell, "A", aDown, p);
            keyBox(gfx, mc, cell + gap, cell + gap, cell, cell, "S", sDown, p);
            keyBox(gfx, mc, (cell + gap) * 2, cell + gap, cell, cell, "D", dDown, p);

            int cy = (cell + gap) * 2;
            if (showMouse) {
                int mw = (totalW - gap) / 2;
                keyBox(gfx, mc, 0, cy, mw, 18, "L " + cpsCount(true), lDown, p);
                keyBox(gfx, mc, mw + gap, cy, totalW - mw - gap, 18, "R " + cpsCount(false), rDown, p);
                cy += 18 + gap;
            }
            if (showSpace) {
                keyBox(gfx, mc, 0, cy, totalW, 14, "───", spDown, p);
            }
            gfx.pose().popMatrix();
        }

        private static void keyBox(GuiGraphics gfx, Minecraft mc, int x, int y, int w, int h, String txt, boolean active, ThemeManager.Palette p) {
            int bg = active ? p.accent() : 0xAA13161D;
            int fg = active ? p.onAccent() : p.text();
            UiGfx.panel(gfx, x, y, w, h, bg, active ? p.accentEdge() : p.border(), p.pixel());
            int tw = mc.font.width(txt);
            gfx.drawString(mc.font, txt, x + (w - tw) / 2, y + (h - 8) / 2, fg, !active);
        }
    }

    public static final class ArmorStatusModule extends FabiModule {
        private static final EquipmentSlot[] SLOTS = { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };

        public ArmorStatusModule() {
            super("armor_status", ModuleGroup.HUD, true, true, 0.90f, 0.72f);
            addOption(new ModuleOption.Toggle("durability", "opt.armor.dur", "Mostrar durabilidad", true));
        }

        @Override public String fallbackTitle() { return "Estado Armadura"; }
        @Override public String fallbackDescription() { return "Muestra tus piezas de armadura con su durabilidad."; }

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            int w = boolOpt("durability", true) ? 58 : 22;
            int h = 4 * 18 + 6;
            setRenderedSize(w, h);
            if (mc.player == null && !preview) return;

            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            float sc = scale();
            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(sc, sc);
            if (preview) {
                UiGfx.panel(gfx, 0, 0, w, h, p.panelBg(), p.border(), p.pixel());
            }
            if (mc.player != null) {
                int cy = 3;
                for (EquipmentSlot slot : SLOTS) {
                    ItemStack st = mc.player.getItemBySlot(slot);
                    if (!st.isEmpty()) {
                        gfx.renderItem(st, 3, cy);
                        if (boolOpt("durability", true) && st.isDamageableItem()) {
                            int rem = Math.max(0, st.getMaxDamage() - st.getDamageValue());
                            int pct = Math.round(100f * rem / Math.max(1, st.getMaxDamage()));
                            int col = pct > 50 ? p.text() : (pct > 20 ? 0xFFFFC53D : 0xFFFF5A5A);
                            gfx.drawString(mc.font, rem + "", 22, cy + 4, col, true);
                        }
                    }
                    cy += 18;
                }
            }
            gfx.pose().popMatrix();
        }
    }

    public static final class PotionsModule extends FabiModule {
        public PotionsModule() {
            super("potions", ModuleGroup.HUD, true, true, 0.015f, 0.48f);
        }
        @Override public String fallbackTitle() { return "Efectos y Pociones"; }
        @Override public String fallbackDescription() { return "Lista limpia de efectos activos con tiempo restante."; }

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            if (mc.player == null) {
                setRenderedSize(110, 22);
                return;
            }
            var effects = mc.player.getActiveEffects();
            if (effects.isEmpty() && !preview) {
                setRenderedSize(110, 22);
                return;
            }
            int w = 132;
            int h = Math.max(22, effects.size() * 13 + 8);
            setRenderedSize(w, h);
            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);

            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(scale(), scale());
            UiGfx.panel(gfx, 0, 0, w, h, p.panelBg(), p.border(), p.pixel());
            if (effects.isEmpty()) {
                gfx.drawString(mc.font, "Pociones (vacío)", 6, 7, p.muted(), false);
            } else {
                int cy = 5;
                for (MobEffectInstance eff : effects) {
                    String name = eff.getEffect().value().getDisplayName().getString();
                    int amp = eff.getAmplifier() + 1;
                    int sec = eff.getDuration() / 20;
                    String time = eff.isInfiniteDuration() ? "∞" : String.format("%d:%02d", sec / 60, sec % 60);
                    String line = UiGfx.fitText(mc.font, name + (amp > 1 ? " " + amp : ""), 86);
                    gfx.drawString(mc.font, line, 6, cy, p.text(), true);
                    gfx.drawString(mc.font, time, w - mc.font.width(time) - 6, cy, p.accent(), true);
                    cy += 13;
                }
            }
            gfx.pose().popMatrix();
        }
    }

    public static final class InventoryHudModule extends FabiModule {
        public InventoryHudModule() { super("inventory_hud", ModuleGroup.HUD, false, true, 0.72f, 0.80f); }
        @Override public String fallbackTitle() { return "Inventario HUD"; }
        @Override public String fallbackDescription() { return "Vista compacta de las 27 ranuras de mochila."; }

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            int w = 9 * 18 + 8;
            int h = 3 * 18 + 8;
            setRenderedSize(w, h);
            if (mc.player == null && !preview) return;
            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(scale(), scale());
            UiGfx.panel(gfx, 0, 0, w, h, p.panelBg(), p.border(), p.pixel());
            if (mc.player != null) {
                var inv = mc.player.getInventory();
                for (int row = 0; row < 3; row++) {
                    for (int col = 0; col < 9; col++) {
                        ItemStack st = inv.getItem(9 + row * 9 + col);
                        if (!st.isEmpty()) {
                            int ix = 4 + col * 18;
                            int iy = 4 + row * 18;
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
        public TargetHudModule() { super("target_hud", ModuleGroup.COMBAT, true, true, 0.62f, 0.56f); }
        @Override public String fallbackTitle() { return "Target HUD"; }
        @Override public String fallbackDescription() { return "Tarjeta de vida y distancia del objetivo en combate."; }

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            LivingEntity target = resolveTarget(mc, preview);
            int w = 152;
            int h = 38;
            setRenderedSize(w, h);
            if (target == null && !preview) return;

            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(scale(), scale());
            UiGfx.panel(gfx, 0, 0, w, h, p.panelBg(), p.border(), p.pixel());

            String name = target != null ? target.getName().getString() : (mc.getUser() != null ? mc.getUser().getName() : "Objetivo");
            float hp = target != null ? target.getHealth() : 20f;
            float maxHp = target != null ? Math.max(1f, target.getMaxHealth()) : 20f;
            float ratio = Math.max(0f, Math.min(1f, hp / maxHp));

            if (target instanceof Player playerTarget && mc.getConnection() != null) {
                PlayerInfo pi = mc.getConnection().getPlayerInfo(playerTarget.getUUID());
                if (pi != null) {
                    PlayerFaceRenderer.draw(gfx, pi.getSkin(), 6, 6, 26);
                }
            } else {
                UiGfx.panel(gfx, 6, 6, 26, 26, p.cardBg(), p.border(), p.pixel());
                gfx.drawString(mc.font, name.substring(0, 1).toUpperCase(), 16, 15, p.accent(), true);
            }

            gfx.drawString(mc.font, UiGfx.fitText(mc.font, name, 108), 38, 7, p.text(), true);
            String hpTxt = String.format("%.1f / %.0f HP", hp, maxHp);
            gfx.drawString(mc.font, hpTxt, 38, 17, p.muted(), false);

            int barW = 106;
            UiGfx.panel(gfx, 38, 28, barW, 5, 0xFF1E222A, 0, true);
            gfx.fill(38, 28, 38 + Math.round(barW * ratio), 33, ratio > 0.35f ? p.accent() : 0xFFFF5A5A);
            gfx.pose().popMatrix();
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
        public WailaModule() { super("waila", ModuleGroup.WORLD, false, true, 0.42f, 0.015f); }
        @Override public String fallbackTitle() { return "Info de Bloque (WAILA)"; }
        @Override public String fallbackDescription() { return "Muestra el nombre del bloque o entidad a la que apuntas."; }

        @Override
        public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette p, float sw, float sh, boolean preview) {
            String label = null;
            ItemStack icon = ItemStack.EMPTY;
            if (mc.level != null && mc.hitResult != null) {
                if (mc.hitResult.getType() == HitResult.Type.BLOCK && mc.hitResult instanceof BlockHitResult bhr) {
                    BlockPos pos = bhr.getBlockPos();
                    BlockState st = mc.level.getBlockState(pos);
                    if (!st.isAir()) {
                        label = st.getBlock().getName().getString();
                        icon = st.getBlock().asItem().getDefaultInstance();
                    }
                } else if (mc.hitResult instanceof EntityHitResult ehr) {
                    label = ehr.getEntity().getName().getString();
                }
            } else if (preview) {
                label = "Bloque de césped";
            }
            if (label == null) {
                setRenderedSize(110, 22);
                return;
            }

            int w = mc.font.width(label) + (icon.isEmpty() ? 14 : 32);
            int h = 22;
            setRenderedSize(w, h);
            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(scale(), scale());
            UiGfx.panel(gfx, 0, 0, w, h, p.panelBg(), p.border(), p.pixel());
            int tx = 7;
            if (!icon.isEmpty()) {
                gfx.renderItem(icon, 5, 3);
                tx = 25;
            }
            gfx.drawString(mc.font, label, tx, 7, p.text(), true);
            gfx.pose().popMatrix();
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
            if (mc.player != null && mc.player.isShiftKeyDown()) return "[Agachado]";
            return toggledOn ? "[Sprint: ON]" : "[Sprint: OFF]";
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
            if (mc.level == null || mc.player == null) {
                if (!preview) return;
            }

            int x = Math.round(normX() * sw);
            int y = Math.round(normY() * sh);
            gfx.pose().pushMatrix();
            gfx.pose().translate(x, y);
            gfx.pose().scale(scale(), scale());
            UiGfx.panel(gfx, 0, 0, size, size, 0xCC11151B, p.border(), p.pixel());

            if (mc.level != null && mc.player != null) {
                int px = mc.player.blockPosition().getX();
                int pz = mc.player.blockPosition().getZ();
                int radius = (int) Math.round(numOpt("zoom", 64));
                int cx = size / 2;
                int cy = size / 2;

                Identifier canvas = MinimapCanvas.update(mc, px, pz, radius);
                if (canvas != null) {
                    // 1 texel = 1 bloque: nítido (nearest) y sin celdas gruesas
                    com.fabiclient.mod.ui.velo.title.MenuKit.texture(gfx, canvas, 2, 2, size - 4, MinimapCanvas.TEX);
                }

                // Waypoints en radar
                if (boolOpt("waypoints", true)) {
                    List<Waypoint> wps = FabiClientMod.waypoints().visibleInCurrentWorld(mc);
                    for (Waypoint wp : wps) {
                        double relX = (wp.x - px) * (size - 8) / (radius * 2.0);
                        double relZ = (wp.z - pz) * (size - 8) / (radius * 2.0);
                        if (Math.abs(relX) > (size - 10) / 2.0 || Math.abs(relZ) > (size - 10) / 2.0) continue;
                        int wx = cx + (int) Math.round(relX);
                        int wy = cy + (int) Math.round(relZ);
                        gfx.fill(wx - 2, wy - 2, wx + 2, wy + 2, wp.color);
                        gfx.fill(wx - 1, wy - 1, wx + 1, wy + 1, 0xFF0B0D10);
                    }
                }

                // Norte (N arriba = -Z)
                gfx.drawString(mc.font, "N", cx - 3, 4, 0xE0E6EF, false);

                // Flecha del jugador (apunta según el yaw)
                float yaw = mc.player.getYRot();
                double rad = Math.toRadians(yaw);
                double fx = -Math.sin(rad);
                double fz = Math.cos(rad);
                int ax = cx + (int) Math.round(fx * 6);
                int ay = cy + (int) Math.round(fz * 6);
                gfx.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFF2F4F8);
                gfx.fill(Math.min(cx, ax), Math.min(cy, ay), Math.max(cx, ax) + 1, Math.max(cy, ay) + 1, p.accent());
            } else {
                String lbl = "Radar";
                gfx.drawString(mc.font, lbl, (size - mc.font.width(lbl)) / 2, size / 2 - 4, p.muted(), false);
            }
            gfx.pose().popMatrix();
        }
    }

    /**
     * Canvas del minimapa: 1 texel = 1 bloque, colores de mapa vanilla (con luz), chunks sin
     * cargar en transparente. Se reconstruye cada ~600 ms o al moverse; el launcher usa el mismo
     * esquema de color.
     */
    final class MinimapCanvas {
        static final int TEX = 160;   // texels (bloques cubiertos = TEX, radio máx 79)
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

            int r = Math.max(8, Math.min(TEX / 2 - 1, radius));
            int half = TEX / 2;
            com.mojang.blaze3d.platform.NativeImage img = new com.mojang.blaze3d.platform.NativeImage(TEX, TEX, false);
            try {
                BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();
                BlockPos.MutableBlockPos above = new BlockPos.MutableBlockPos();
                for (int tz = 0; tz < TEX; tz++) {
                    for (int tx = 0; tx < TEX; tx++) {
                        int bx = px + (tx - half) * (radius * 2) / TEX;
                        int bz = pz + (tz - half) * (radius * 2) / TEX;
                        if (!mc.level.hasChunk(bx >> 4, bz >> 4)) {
                            continue;   // sin cargar: texel transparente
                        }
                        int wy = mc.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz) - 1;
                        if (wy < mc.level.getMinY()) continue;
                        mpos.set(bx, wy, bz);
                        above.set(bx, wy + 1, bz);
                        var st = mc.level.getBlockState(mpos);
                        int col = st.getMapColor(mc.level, mpos).col;
                        if (col == 0) continue;
                        // Sombreado como el mapa vanilla: luz máxima del bloque sobre la superficie
                        int sky = mc.level.getBrightness(net.minecraft.world.level.LightLayer.SKY, above);
                        int block = mc.level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, above);
                        float skyFactor = mc.level.dimensionType().hasSkyLight() ? 1f : 0.25f;
                        int lum = Math.max((int) (sky * skyFactor), block);
                        float shade = 0.52f + 0.48f * (lum / 15f);
                        int rr = (int) Math.min(255, ((col >> 16) & 0xFF) * shade);
                        int gg = (int) Math.min(255, ((col >> 8) & 0xFF) * shade);
                        int bb = (int) Math.min(255, (col & 0xFF) * shade);
                        img.setPixel(tx, tz, (0xFF << 24) | (rr << 16) | (gg << 8) | bb);
                    }
                }
                var textures = mc.getTextureManager();
                if (texId != null) {
                    textures.release(texId);
                    texId = null;
                }
                texId = Identifier.fromNamespaceAndPath(FabiClientMod.MOD_ID, "minimap/live");
                // DynamicTexture adopta la imagen (la libera con la textura)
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
