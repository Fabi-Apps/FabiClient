package com.fabiclient.mod.waypoints;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import com.fabiclient.mod.ui.ThemeManager;
import com.fabiclient.mod.ui.UiGfx;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class WaypointWorldRenderer {
    private static final Identifier BEAM_TEX = Identifier.withDefaultNamespace("textures/entity/beacon_beam.png");

    private WaypointWorldRenderer() {}

    public static void renderBeacons(WorldRenderContext ctx) {
        FabiModule mod = FabiClientMod.modules().get("waypoints");
        if (mod == null || !mod.isEnabled() || !mod.boolOpt("beacons", true)) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        List<Waypoint> visible = FabiClientMod.waypoints().visibleInCurrentWorld(mc);
        if (visible.isEmpty()) return;

        Camera cam = mc.gameRenderer.getMainCamera();
        Vec3 camPos = cam.position();
        PoseStack pose = ctx.matrices();
        VertexConsumer vc = ctx.consumers().getBuffer(RenderTypes.beaconBeam(BEAM_TEX, true));

        for (Waypoint wp : visible) {
            double dx = wp.x - camPos.x;
            double dy = wp.y - camPos.y;
            double dz = wp.z - camPos.z;
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist < 1.5) continue;

            pose.pushPose();
            pose.translate(dx, -camPos.y, dz);
            drawBeam(pose, vc, wp.color, (float) dy);
            pose.popPose();
        }
    }

    private static void drawBeam(PoseStack pose, VertexConsumer vc, int argb, float baseY) {
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        int a = 115;

        float minY = Math.max(-64f, baseY);
        float maxY = 320f;
        float half = 0.16f;
        PoseStack.Pose p = pose.last();

        quad(p, vc, -half, minY, -half, half, maxY, -half, r, g, b, a);
        quad(p, vc, half, minY, half, -half, maxY, half, r, g, b, a);
        quad(p, vc, half, minY, -half, half, maxY, half, r, g, b, a);
        quad(p, vc, -half, minY, half, -half, maxY, -half, r, g, b, a);
    }

    private static void quad(PoseStack.Pose p, VertexConsumer vc, float x1, float y1, float z1, float x2, float y2, float z2, int r, int g, int b, int a) {
        vc.addVertex(p, x1, y1, z1).setColor(r, g, b, a).setUv(0f, 0f).setOverlay(0x0000A000).setLight(0xF000F0).setNormal(p, 0f, 1f, 0f);
        vc.addVertex(p, x1, y2, z1).setColor(r, g, b, a).setUv(0f, 1f).setOverlay(0x0000A000).setLight(0xF000F0).setNormal(p, 0f, 1f, 0f);
        vc.addVertex(p, x2, y2, z2).setColor(r, g, b, a).setUv(1f, 1f).setOverlay(0x0000A000).setLight(0xF000F0).setNormal(p, 0f, 1f, 0f);
        vc.addVertex(p, x2, y1, z2).setColor(r, g, b, a).setUv(1f, 0f).setOverlay(0x0000A000).setLight(0xF000F0).setNormal(p, 0f, 1f, 0f);
    }

    public static void renderScreenLabels(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette palette) {
        FabiModule mod = FabiClientMod.modules().get("waypoints");
        if (mod == null || !mod.isEnabled() || !mod.boolOpt("labels", true)) return;
        if (mc.level == null || mc.player == null || mc.screen != null) return;

        List<Waypoint> visible = FabiClientMod.waypoints().visibleInCurrentWorld(mc);
        if (visible.isEmpty()) return;

        Camera cam = mc.gameRenderer.getMainCamera();
        Vec3 camPos = cam.position();
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();

        // Proyección 3D -> 2D usando rotación de cámara y FOV actual
        var rot = cam.rotation().conjugate(new org.joml.Quaternionf());
        double fov = mc.options.fov().get();
        float aspect = (float) sw / Math.max(1f, (float) sh);
        Matrix4f proj = new Matrix4f().perspective((float) Math.toRadians(fov), aspect, 0.05f, 1024f);

        for (Waypoint wp : visible) {
            double dist = wp.distanceTo(mc.player.getX(), mc.player.getY(), mc.player.getZ());
            Vector3f rel = new Vector3f((float) (wp.x - camPos.x), (float) (wp.y + 1.8 - camPos.y), (float) (wp.z - camPos.z));
            rot.transform(rel);
            if (rel.z >= -0.2f) continue; // Detrás de cámara

            Vector4f clip = new Vector4f(rel.x, rel.y, rel.z, 1f).mul(proj);
            if (clip.w <= 0.001f) continue;
            float ndcX = clip.x / clip.w;
            float ndcY = clip.y / clip.w;
            if (Math.abs(ndcX) > 1.15f || Math.abs(ndcY) > 1.15f) continue;

            int sx = Math.round((ndcX * 0.5f + 0.5f) * sw);
            int sy = Math.round((-ndcY * 0.5f + 0.5f) * sh);

            String label = wp.name + " [" + Math.round(dist) + "m]";
            int lw = mc.font.width(label) + 10;
            int bx = sx - lw / 2;
            int by = sy - 8;
            UiGfx.panel(gfx, bx, by, lw, 14, 0xBB101318, wp.color, palette.pixel());
            gfx.fill(bx + 2, by + 3, bx + 5, by + 11, wp.color);
            gfx.drawString(mc.font, label, bx + 8, by + 3, 0xFFF4F7FA, false);
        }
    }
}
