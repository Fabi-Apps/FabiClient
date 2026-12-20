package com.fabiclient.mod.rewind;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.ui.ToastOverlay;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Deque;
import java.util.List;
import java.util.UUID;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

public final class RewindManager {
    private static final Gson GSON = new GsonBuilder().create();
    private static final int MAX_BUFFER_FRAMES = 20 * 60; // Últimos 60s a 20 TPS

    public record ClipSummary(String id, String name, String worldScope, long createdAt, long durationMs, int frameCount, Path file) {}

    private final Path replaysDir;
    private final Deque<RewindClip.Frame> ringBuffer = new ArrayDeque<>(MAX_BUFFER_FRAMES);
    private boolean recording = false;
    private long recStartedAt = 0L;
    private long lastSampleAt = 0L;

    // Estado de reproducción en visor integrado
    private RewindClip activePlayback;
    private int playbackIndex;
    private boolean playbackPlaying;
    private float playbackSpeed = 1.0f;
    private long lastStepAt;

    public RewindManager(Path gameDir) {
        this.replaysDir = gameDir.resolve("fabiclient").resolve("replays");
        try {
            Files.createDirectories(replaysDir);
        } catch (IOException ignored) {
        }
    }

    public synchronized boolean isRecording() { return recording; }

    public synchronized void toggleRecording(Minecraft mc) {
        if (recording) {
            saveCurrentClip(mc, null);
            recording = false;
        } else {
            ringBuffer.clear();
            recording = true;
            recStartedAt = System.currentTimeMillis();
            lastSampleAt = 0L;
            ToastOverlay.push("Rewind", "Grabación iniciada", FabiClientMod.config().accentColor());
        }
    }

    public synchronized void tick(Minecraft mc) {
        long now = System.currentTimeMillis();
        if (recording && mc.level != null && mc.player != null && now - lastSampleAt >= 50L) {
            lastSampleAt = now;
            RewindClip.Frame f = new RewindClip.Frame();
            f.tMs = now - recStartedAt;
            f.x = mc.player.getX();
            f.y = mc.player.getY();
            f.z = mc.player.getZ();
            f.yaw = mc.player.getYRot();
            f.pitch = mc.player.getXRot();
            f.health = mc.player.getHealth();
            f.sprinting = mc.player.isSprinting();
            f.sneaking = mc.player.isShiftKeyDown();

            AABB box = mc.player.getBoundingBox().inflate(24.0);
            List<Entity> near = mc.level.getEntities(mc.player, box, e -> e instanceof LivingEntity);
            int limit = Math.min(16, near.size());
            for (int i = 0; i < limit; i++) {
                Entity e = near.get(i);
                RewindClip.EntitySample s = new RewindClip.EntitySample();
                s.name = e.getName().getString();
                s.type = e.getType().toShortString();
                s.x = e.getX();
                s.y = e.getY();
                s.z = e.getZ();
                s.yaw = e.getYRot();
                s.pitch = e.getXRot();
                f.nearby.add(s);
            }
            if (ringBuffer.size() >= MAX_BUFFER_FRAMES) {
                ringBuffer.pollFirst();
            }
            ringBuffer.addLast(f);
        }

        if (activePlayback != null && playbackPlaying && !activePlayback.frames.isEmpty()) {
            long stepMs = Math.round(50f / Math.max(0.25f, playbackSpeed));
            if (now - lastStepAt >= stepMs) {
                lastStepAt = now;
                playbackIndex++;
                if (playbackIndex >= activePlayback.frames.size()) {
                    playbackIndex = activePlayback.frames.size() - 1;
                    playbackPlaying = false;
                }
            }
        }
    }

    public synchronized ClipSummary saveCurrentClip(Minecraft mc, String customName) {
        if (ringBuffer.isEmpty()) {
            ToastOverlay.push("Rewind", "Sin fotogramas para guardar", 0xFFFF7A45);
            return null;
        }
        RewindClip clip = new RewindClip();
        clip.id = UUID.randomUUID().toString();
        String stamp = new SimpleDateFormat("dd-MM HH:mm:ss").format(new Date());
        clip.name = (customName == null || customName.isBlank()) ? "Clip " + stamp : customName.trim();
        clip.worldScope = FabiClientMod.waypoints().currentScope(mc);
        clip.dimension = FabiClientMod.waypoints().currentDimension(mc);
        clip.createdAt = System.currentTimeMillis();
        clip.frames = new ArrayList<>(ringBuffer);
        long t0 = clip.frames.get(0).tMs;
        for (RewindClip.Frame f : clip.frames) f.tMs -= t0;
        clip.durationMs = clip.frames.get(clip.frames.size() - 1).tMs;

        Path out = replaysDir.resolve(clip.id + ".fcclip");
        try {
            byte[] json = GSON.toJson(clip).getBytes(StandardCharsets.UTF_8);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (GZIPOutputStream gz = new GZIPOutputStream(baos)) {
                gz.write(json);
            }
            Files.write(out, baos.toByteArray());
            ToastOverlay.push("Rewind guardado", clip.name + " (" + clip.frames.size() + " frames)", FabiClientMod.config().accentColor());
            return new ClipSummary(clip.id, clip.name, clip.worldScope, clip.createdAt, clip.durationMs, clip.frames.size(), out);
        } catch (IOException e) {
            FabiClientMod.LOGGER.warn("No se pudo guardar clip Rewind", e);
            return null;
        }
    }

    public synchronized List<ClipSummary> listClips() {
        if (!Files.isDirectory(replaysDir)) return Collections.emptyList();
        List<ClipSummary> out = new ArrayList<>();
        try (var stream = Files.list(replaysDir)) {
            for (Path p : stream.toList()) {
                if (!p.getFileName().toString().endsWith(".fcclip")) continue;
                RewindClip clip = readClip(p);
                if (clip != null) {
                    out.add(new ClipSummary(
                        clip.id,
                        clip.name == null ? "Clip" : clip.name,
                        clip.worldScope == null ? "Sesión" : clip.worldScope,
                        clip.createdAt,
                        clip.durationMs,
                        clip.frames == null ? 0 : clip.frames.size(),
                        p
                    ));
                }
            }
        } catch (IOException ignored) {
        }
        out.sort(Comparator.comparingLong(ClipSummary::createdAt).reversed());
        return out;
    }

    public RewindClip readClip(Path file) {
        try {
            byte[] raw = Files.readAllBytes(file);
            try (GZIPInputStream gz = new GZIPInputStream(new ByteArrayInputStream(raw))) {
                String json = new String(gz.readAllBytes(), StandardCharsets.UTF_8);
                return GSON.fromJson(json, RewindClip.class);
            }
        } catch (Exception e) {
            return null;
        }
    }

    public synchronized boolean deleteClip(Path file) {
        try {
            if (activePlayback != null && Files.exists(file)) {
                RewindClip loaded = readClip(file);
                if (loaded != null && loaded.id != null && loaded.id.equals(activePlayback.id)) {
                    activePlayback = null;
                }
            }
            return Files.deleteIfExists(file);
        } catch (IOException ignored) {
            return false;
        }
    }

    public synchronized void openPlayback(Path file) {
        RewindClip loaded = readClip(file);
        if (loaded != null && loaded.frames != null && !loaded.frames.isEmpty()) {
            this.activePlayback = loaded;
            this.playbackIndex = 0;
            this.playbackPlaying = true;
            this.lastStepAt = System.currentTimeMillis();
        }
    }

    public synchronized RewindClip activePlayback() { return activePlayback; }
    public synchronized int playbackIndex() { return playbackIndex; }
    public synchronized void setPlaybackIndex(int idx) {
        if (activePlayback == null || activePlayback.frames.isEmpty()) return;
        this.playbackIndex = Math.max(0, Math.min(activePlayback.frames.size() - 1, idx));
    }
    public synchronized boolean isPlaybackPlaying() { return playbackPlaying; }
    public synchronized void togglePlaybackPause() { playbackPlaying = !playbackPlaying; }
    public synchronized float playbackSpeed() { return playbackSpeed; }
    public synchronized void cyclePlaybackSpeed() {
        if (playbackSpeed < 0.9f) playbackSpeed = 1.0f;
        else if (playbackSpeed < 1.9f) playbackSpeed = 2.0f;
        else if (playbackSpeed < 3.9f) playbackSpeed = 4.0f;
        else playbackSpeed = 0.5f;
    }
}
