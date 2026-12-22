package com.fabiclient.mod.ui.fabi;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.rewind.RewindClip;
import com.fabiclient.mod.rewind.RewindManager;
import com.fabiclient.mod.ui.ToastOverlay;
import com.fabiclient.mod.ui.fabi.title.MenuKit;
import com.fabiclient.mod.ui.fabi.widget.FabiDraw;
import com.fabiclient.mod.ui.fabi.widget.FabiStyle;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.zip.GZIPOutputStream;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * In-game gallery for real Rewind clips (.fcclip) and real Minecraft screenshots (*.png).
 * Supports playback scrubbing, start/end trimming to a new clip file, copying path, opening folder and deleting.
 */
public final class MediaScreen extends Screen {

    private record Hit(int x, int y, int w, int h, Runnable action) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private record Shot(String name, Path file, long sizeBytes, long modifiedAt) {}

    private static final Gson GSON = new GsonBuilder().create();
    private static final int WIN_W = 560;
    private static final int WIN_H = 380;

    private final Screen parent;
    private final List<Hit> hits = new ArrayList<>();
    private boolean showingShots = false;
    private List<RewindManager.ClipSummary> clips = List.of();
    private List<Shot> shots = List.of();
    private int selectedIdx = -1;
    private int scroll = 0;
    private int maxScroll = 0;
    private float trimStart = 0f;
    private float trimEnd = 1f;
    private String statusMsg;

    public MediaScreen(Screen parent) {
        super(Component.literal("Clips y Capturas"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        refresh();
    }

    private void refresh() {
        clips = FabiClientMod.rewind().listClips();
        shots = loadScreenshots();
        int count = showingShots ? shots.size() : clips.size();
        if (count == 0) selectedIdx = -1;
        else if (selectedIdx < 0 || selectedIdx >= count) selectedIdx = 0;
    }

    private List<Shot> loadScreenshots() {
        Path dir = FabiClientMod.gameDir().resolve("screenshots");
        if (!Files.isDirectory(dir)) return List.of();
        List<Shot> out = new ArrayList<>();
        try (var s = Files.list(dir)) {
            for (Path p : s.toList()) {
                String n = p.getFileName().toString();
                if (!n.toLowerCase().endsWith(".png")) continue;
                try {
                    out.add(new Shot(n, p, Files.size(p), Files.getLastModifiedTime(p).toMillis()));
                } catch (IOException ignored) {
                }
            }
        } catch (IOException ignored) {
        }
        out.sort(Comparator.comparingLong(Shot::modifiedAt).reversed());
        return out;
    }

    private void trimActiveClip(RewindManager.ClipSummary summary) {
        RewindClip full = FabiClientMod.rewind().readClip(summary.file());
        if (full == null || full.frames == null || full.frames.size() < 2) {
            statusMsg = "No se pudo leer el clip.";
            return;
        }
        int sIdx = Math.max(0, Math.min(full.frames.size() - 2, Math.round(trimStart * (full.frames.size() - 1))));
        int eIdx = Math.max(sIdx + 1, Math.min(full.frames.size() - 1, Math.round(trimEnd * (full.frames.size() - 1))));
        RewindClip trimmed = new RewindClip();
        trimmed.id = UUID.randomUUID().toString();
        trimmed.name = summary.name() + " (recorte)";
        trimmed.worldScope = full.worldScope;
        trimmed.dimension = full.dimension;
        trimmed.createdAt = System.currentTimeMillis();
        trimmed.frames = new ArrayList<>(full.frames.subList(sIdx, eIdx + 1));
        long t0 = trimmed.frames.get(0).tMs;
        for (RewindClip.Frame f : trimmed.frames) f.tMs -= t0;
        trimmed.durationMs = trimmed.frames.get(trimmed.frames.size() - 1).tMs;

        Path out = summary.file().resolveSibling(trimmed.id + ".fcclip");
        try {
            byte[] json = GSON.toJson(trimmed).getBytes(StandardCharsets.UTF_8);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (GZIPOutputStream gz = new GZIPOutputStream(baos)) {
                gz.write(json);
            }
            Files.write(out, baos.toByteArray());
            ToastOverlay.push("Clip recortado", trimmed.name, MenuKit.accent());
            statusMsg = "Guardado recorte con " + trimmed.frames.size() + " frames.";
            refresh();
        } catch (IOException e) {
            statusMsg = "Error al guardar el recorte.";
        }
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        super.render(gfx, mouseX, mouseY, delta);
        hits.clear();

        int wx = (this.width - WIN_W) / 2;
        int wy = (this.height - WIN_H) / 2;
        int accent = MenuKit.accent();

        gfx.fill(0, 0, this.width, this.height, 0x66000000);
        FabiDraw.shadow(gfx, wx, wy, WIN_W, WIN_H, FabiStyle.RADIUS_WINDOW, 18, 6, 0x80000000);
        FabiDraw.fillRounded(gfx, wx, wy, WIN_W, WIN_H, FabiStyle.RADIUS_WINDOW, FabiStyle.window());
        FabiDraw.strokeRounded(gfx, wx, wy, WIN_W, WIN_H, FabiStyle.RADIUS_WINDOW, 1f, FabiStyle.border());

        int pad = 16;
        MenuKit.icon(gfx, "clips", wx + pad, wy + 15, 14, accent);
        MenuKit.text(gfx, this.font, MenuKit.uiBold("Clips y Capturas"), wx + pad + 20, wy + 16, MenuKit.TEXT);

        // Pestañas
        drawTab(gfx, wx + 170, wy + 13, 66, 20, "Clips (" + clips.size() + ")", !showingShots, mouseX, mouseY, accent, () -> {
            showingShots = false;
            scroll = 0;
            selectedIdx = clips.isEmpty() ? -1 : 0;
        });
        drawTab(gfx, wx + 242, wy + 13, 86, 20, "Capturas (" + shots.size() + ")", showingShots, mouseX, mouseY, accent, () -> {
            showingShots = true;
            scroll = 0;
            selectedIdx = shots.isEmpty() ? -1 : 0;
        });

        // Botón Grabar / Detener
        boolean rec = FabiClientMod.rewind().isRecording();
        int recW = 92;
        int recX = wx + WIN_W - pad - 28 - recW;
        boolean recHover = MenuKit.inside(mouseX, mouseY, recX, wy + 13, recW, 20);
        FabiDraw.fillRounded(gfx, recX, wy + 13, recW, 20, 6, rec ? 0xCCFF4A5E : (recHover ? 0x2CFFFFFF : 0x16FFFFFF));
        MenuKit.text(gfx, this.font, MenuKit.small(rec ? "Detener REC" : "Grabar clip"), recX + 12, wy + 19, MenuKit.TEXT);
        hits.add(new Hit(recX, wy + 13, recW, 20, () -> {
            FabiClientMod.rewind().toggleRecording(this.minecraft);
            refresh();
        }));

        // Cerrar
        int closeX = wx + WIN_W - pad - 22;
        boolean cHover = MenuKit.inside(mouseX, mouseY, closeX, wy + 13, 22, 22);
        FabiDraw.fillRounded(gfx, closeX, wy + 13, 22, 22, 6, cHover ? 0x28FFFFFF : 0x12FFFFFF);
        MenuKit.icon(gfx, "close", closeX + 6, wy + 19, 10, cHover ? MenuKit.TEXT : MenuKit.TEXT_2);
        hits.add(new Hit(closeX, wy + 13, 22, 22, this::onClose));

        gfx.fill(wx + pad, wy + 44, wx + WIN_W - pad, wy + 45, 0x18FFFFFF);

        // Panel izquierdo: lista
        int listX = wx + pad;
        int listY = wy + 54;
        int listW = 205;
        int listH = WIN_H - 96;
        int rowH = 38;
        int gap = 5;
        int total = showingShots ? shots.size() : clips.size();
        maxScroll = Math.max(0, total * (rowH + gap) - listH);
        scroll = Math.max(0, Math.min(maxScroll, scroll));

        if (total == 0) {
            MenuKit.text(gfx, this.font, MenuKit.small(showingShots ? "Sin capturas en /screenshots." : "Sin clips Rewind guardados."),
                listX + 6, listY + 14, MenuKit.TEXT_2);
        } else {
            gfx.enableScissor(listX, listY, listX + listW, listY + listH);
            int ry = listY - scroll;
            for (int i = 0; i < total; i++) {
                boolean sel = i == selectedIdx;
                boolean hover = MenuKit.inside(mouseX, mouseY, listX, ry, listW, rowH);
                FabiDraw.fillRounded(gfx, listX, ry, listW, rowH, 7, sel ? 0x26FFFFFF : (hover ? 0x1AFFFFFF : 0x10FFFFFF));
                FabiDraw.strokeRounded(gfx, listX, ry, listW, rowH, 7, sel ? 1.2f : 1f, sel ? accent : 0x16FFFFFF);
                String title = showingShots ? shots.get(i).name() : clips.get(i).name();
                String sub = showingShots
                    ? formatSize(shots.get(i).sizeBytes())
                    : formatDuration(clips.get(i).durationMs()) + " · " + clips.get(i).frameCount() + "f";
                MenuKit.text(gfx, this.font, MenuKit.fit(this.font, MenuKit.uiBold(title), listW - 16), listX + 8, ry + 8, MenuKit.TEXT);
                MenuKit.text(gfx, this.font, MenuKit.small(sub), listX + 8, ry + 21, MenuKit.TEXT_2);
                int idx = i;
                if (MenuKit.inside(mouseX, mouseY, listX, listY, listW, listH)) {
                    hits.add(new Hit(listX, ry, listW, rowH, () -> {
                        selectedIdx = idx;
                        trimStart = 0f;
                        trimEnd = 1f;
                    }));
                }
                ry += rowH + gap;
            }
            gfx.disableScissor();
        }

        // Panel derecho: detalle / reproductor / recorte
        int detX = listX + listW + 14;
        int detW = wx + WIN_W - pad - detX;
        int detY = listY;
        int detH = listH;
        FabiDraw.fillRounded(gfx, detX, detY, detW, detH, 9, 0x12FFFFFF);
        FabiDraw.strokeRounded(gfx, detX, detY, detW, detH, 9, 1f, 0x18FFFFFF);

        if (selectedIdx < 0 || selectedIdx >= total) {
            MenuKit.text(gfx, this.font, MenuKit.small("Selecciona un elemento para ver sus detalles."),
                detX + 16, detY + detH / 2 - 4, MenuKit.TEXT_2);
        } else if (showingShots) {
            Shot s = shots.get(selectedIdx);
            MenuKit.text(gfx, this.font, MenuKit.fit(this.font, MenuKit.uiBold(s.name()), detW - 24), detX + 12, detY + 14, MenuKit.TEXT);
            MenuKit.text(gfx, this.font, MenuKit.small("Tamaño: " + formatSize(s.sizeBytes())), detX + 12, detY + 34, MenuKit.TEXT_2);
            MenuKit.text(gfx, this.font, MenuKit.small("Fecha: " + formatDate(s.modifiedAt())), detX + 12, detY + 48, MenuKit.TEXT_2);
            MenuKit.text(gfx, this.font, MenuKit.fit(this.font, MenuKit.small("Ruta: " + s.file().toString()), detW - 24), detX + 12, detY + 62, MenuKit.TEXT_2);

            drawBtn(gfx, detX + 12, detY + detH - 36, 92, 24, "Copiar ruta", false, mouseX, mouseY, accent, () -> {
                if (this.minecraft != null) this.minecraft.keyboardHandler.setClipboard(s.file().toAbsolutePath().toString());
                statusMsg = "Ruta copiada al portapapeles.";
            });
            drawBtn(gfx, detX + 112, detY + detH - 36, 86, 24, "Eliminar", true, mouseX, mouseY, accent, () -> {
                try {
                    Files.deleteIfExists(s.file());
                    statusMsg = "Captura eliminada.";
                    refresh();
                } catch (IOException e) {
                    statusMsg = "No se pudo eliminar.";
                }
            });
        } else {
            RewindManager.ClipSummary clip = clips.get(selectedIdx);
            MenuKit.text(gfx, this.font, MenuKit.fit(this.font, MenuKit.uiBold(clip.name()), detW - 24), detX + 12, detY + 14, MenuKit.TEXT);
            MenuKit.text(gfx, this.font, MenuKit.small("Mundo: " + clip.worldScope()), detX + 12, detY + 34, MenuKit.TEXT_2);
            MenuKit.text(gfx, this.font, MenuKit.small("Duración: " + formatDuration(clip.durationMs()) + " (" + clip.frameCount() + " fotogramas)"), detX + 12, detY + 48, MenuKit.TEXT_2);
            MenuKit.text(gfx, this.font, MenuKit.small("Fecha: " + formatDate(clip.createdAt())), detX + 12, detY + 62, MenuKit.TEXT_2);

            // Línea de tiempo + handles de recorte
            int tlX = detX + 12;
            int tlY = detY + 96;
            int tlW = detW - 24;
            int tlH = 18;
            MenuKit.text(gfx, this.font, MenuKit.small("Línea de tiempo (recorte: " + Math.round(trimStart * 100) + "% - " + Math.round(trimEnd * 100) + "%)"),
                tlX, tlY - 14, MenuKit.TEXT_2);
            FabiDraw.fillRounded(gfx, tlX, tlY, tlW, tlH, 5, 0x22FFFFFF);
            int selX1 = tlX + Math.round(trimStart * tlW);
            int selX2 = tlX + Math.round(trimEnd * tlW);
            FabiDraw.fillRounded(gfx, selX1, tlY, Math.max(4, selX2 - selX1), tlH, 5, accent & 0xAAFFFFFF);

            RewindClip active = FabiClientMod.rewind().activePlayback();
            if (active != null && active.id.equals(clip.id()) && !active.frames.isEmpty()) {
                float p = FabiClientMod.rewind().playbackIndex() / (float) Math.max(1, active.frames.size() - 1);
                int px = tlX + Math.round(p * tlW);
                gfx.fill(px - 1, tlY - 2, px + 1, tlY + tlH + 2, 0xFFFFFFFF);
            }

            // Controles de recorte
            int ctlY = tlY + 28;
            drawBtn(gfx, tlX, ctlY, 52, 20, "Inicio -", false, mouseX, mouseY, accent, () -> trimStart = Math.max(0f, trimStart - 0.05f));
            drawBtn(gfx, tlX + 56, ctlY, 52, 20, "Inicio +", false, mouseX, mouseY, accent, () -> trimStart = Math.min(trimEnd - 0.05f, trimStart + 0.05f));
            drawBtn(gfx, tlX + 118, ctlY, 48, 20, "Fin -", false, mouseX, mouseY, accent, () -> trimEnd = Math.max(trimStart + 0.05f, trimEnd - 0.05f));
            drawBtn(gfx, tlX + 170, ctlY, 48, 20, "Fin +", false, mouseX, mouseY, accent, () -> trimEnd = Math.min(1f, trimEnd + 0.05f));

            // Reproducir / pausar / velocidad
            int playY = ctlY + 30;
            boolean isPlayingThis = active != null && active.id.equals(clip.id()) && FabiClientMod.rewind().isPlaybackPlaying();
            drawBtn(gfx, tlX, playY, 92, 22, isPlayingThis ? "Pausar" : "Reproducir", false, mouseX, mouseY, accent, () -> {
                if (active == null || !active.id.equals(clip.id())) {
                    FabiClientMod.rewind().openPlayback(clip.file());
                } else {
                    FabiClientMod.rewind().togglePlaybackPause();
                }
            });
            drawBtn(gfx, tlX + 98, playY, 108, 22, "Guardar recorte", false, mouseX, mouseY, accent, () -> trimActiveClip(clip));

            drawBtn(gfx, tlX, detY + detH - 36, 92, 24, "Copiar ruta", false, mouseX, mouseY, accent, () -> {
                if (this.minecraft != null) this.minecraft.keyboardHandler.setClipboard(clip.file().toAbsolutePath().toString());
                statusMsg = "Ruta del clip copiada.";
            });
            drawBtn(gfx, tlX + 98, detY + detH - 36, 78, 24, "Eliminar", true, mouseX, mouseY, accent, () -> {
                if (FabiClientMod.rewind().deleteClip(clip.file())) {
                    statusMsg = "Clip eliminado.";
                    refresh();
                }
            });
        }

        // Pie de ventana
        int footY = wy + WIN_H - 30;
        drawBtn(gfx, listX, footY, 106, 20, "Abrir carpeta", false, mouseX, mouseY, accent, () -> {
            Path target = showingShots
                ? FabiClientMod.gameDir().resolve("screenshots")
                : FabiClientMod.gameDir().resolve("fabiclient").resolve("replays");
            FileManagerOpener.open(target.toFile(), s -> statusMsg = s);
        });
        if (statusMsg != null) {
            MenuKit.text(gfx, this.font, MenuKit.fit(this.font, MenuKit.small(statusMsg), WIN_W - 150),
                listX + 116, footY + 6, accent);
        }
    }

    private void drawTab(GuiGraphics gfx, int x, int y, int w, int h, String label, boolean active, int mx, int my, int accent, Runnable action) {
        boolean hover = MenuKit.inside(mx, my, x, y, w, h);
        FabiDraw.fillRounded(gfx, x, y, w, h, 6, active ? accent : (hover ? 0x22FFFFFF : 0x10FFFFFF));
        Component c = MenuKit.small(label);
        MenuKit.text(gfx, this.font, c, x + (w - MenuKit.width(this.font, c)) / 2, y + 6, active ? MenuKit.onAccent() : MenuKit.TEXT);
        hits.add(new Hit(x, y, w, h, action));
    }

    private void drawBtn(GuiGraphics gfx, int x, int y, int w, int h, String label, boolean danger, int mx, int my, int accent, Runnable action) {
        boolean hover = MenuKit.inside(mx, my, x, y, w, h);
        int bg = danger ? (hover ? 0x99FF4A5E : 0x33FF4A5E) : (hover ? accent : 0x20FFFFFF);
        FabiDraw.fillRounded(gfx, x, y, w, h, 6, bg);
        Component c = MenuKit.small(label);
        MenuKit.text(gfx, this.font, c, x + (w - MenuKit.width(this.font, c)) / 2, y + (h - 8) / 2,
            !danger && hover ? MenuKit.onAccent() : MenuKit.TEXT);
        hits.add(new Hit(x, y, w, h, action));
    }

    private static String formatDuration(long ms) {
        long s = Math.max(0L, ms / 1000L);
        return String.format("%d:%02d", s / 60L, s % 60L);
    }

    private static String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
    }

    private static String formatDate(long ms) {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date(ms));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (h.contains(event.x(), event.y())) {
                h.action().run();
                return true;
            }
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int) (sy * 24)));
        return true;
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
