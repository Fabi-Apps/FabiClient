package com.fabiclient.mod.waypoints;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class WorldVisualsRenderer {
    private WorldVisualsRenderer() {}

    public static void renderAfterEntities(WorldRenderContext ctx) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        Vec3 camPos = mc.gameRenderer.getMainCamera().position();
        PoseStack pose = ctx.matrices();

        if (FabiClientMod.modules().isEnabled("chunk_borders")) {
            renderChunkBorders(mc, pose, ctx.consumers().getBuffer(RenderTypes.LINES), camPos);
        }

        FabiModule hitboxMod = FabiClientMod.modules().get("hitboxes");
        if (hitboxMod != null && hitboxMod.isEnabled()) {
            int argb = hitboxMod.intOpt("color", 0xFF5EC46D);
            renderHitboxes(mc, pose, ctx.consumers().getBuffer(RenderTypes.LINES), camPos, argb);
        }
    }

    private static void renderChunkBorders(Minecraft mc, PoseStack pose, VertexConsumer vc, Vec3 camPos) {
        int chunkX = mc.player.blockPosition().getX() >> 4;
        int chunkZ = mc.player.blockPosition().getZ() >> 4;
        double minX = (chunkX << 4) - camPos.x;
        double minZ = (chunkZ << 4) - camPos.z;
        double maxX = minX + 16.0;
        double maxZ = minZ + 16.0;
        double minY = mc.level.getMinY() - camPos.y;
        double maxY = mc.level.getMaxY() - camPos.y;

        PoseStack.Pose p = pose.last();
        // Esquinas del chunk en color acento y divisiones de subchunk cada 16 Y
        int accent = FabiClientMod.config().accentColor();
        int r = (accent >>> 16) & 0xFF;
        int g = (accent >>> 8) & 0xFF;
        int b = accent & 0xFF;

        for (int gx = 0; gx <= 16; gx += 4) {
            boolean corner = gx == 0 || gx == 16;
            int cr = corner ? r : 230;
            int cg = corner ? g : 210;
            int cb = corner ? b : 80;
            line(p, vc, (float) (minX + gx), (float) minY, (float) minZ, (float) (minX + gx), (float) maxY, (float) minZ, cr, cg, cb, 220);
            line(p, vc, (float) (minX + gx), (float) minY, (float) maxZ, (float) (minX + gx), (float) maxY, (float) maxZ, cr, cg, cb, 220);
        }
        for (int gz = 4; gz < 16; gz += 4) {
            line(p, vc, (float) minX, (float) minY, (float) (minZ + gz), (float) minX, (float) maxY, (float) (minZ + gz), 230, 210, 80, 220);
            line(p, vc, (float) maxX, (float) minY, (float) (minZ + gz), (float) maxX, (float) maxY, (float) (minZ + gz), 230, 210, 80, 220);
        }
        int baseY = Math.max(mc.level.getMinY(), ((mc.player.blockPosition().getY() >> 4) << 4) - 16);
        int topY = Math.min(mc.level.getMaxY(), baseY + 48);
        for (int wy = baseY; wy <= topY; wy += 4) {
            float ry = (float) (wy - camPos.y);
            boolean section = (wy & 15) == 0;
            int cr = section ? r : 120;
            int cg = section ? g : 190;
            int cb = section ? b : 255;
            line(p, vc, (float) minX, ry, (float) minZ, (float) maxX, ry, (float) minZ, cr, cg, cb, 200);
            line(p, vc, (float) maxX, ry, (float) minZ, (float) maxX, ry, (float) maxZ, cr, cg, cb, 200);
            line(p, vc, (float) maxX, ry, (float) maxZ, (float) minX, ry, (float) maxZ, cr, cg, cb, 200);
            line(p, vc, (float) minX, ry, (float) maxZ, (float) minX, ry, (float) minZ, cr, cg, cb, 200);
        }
    }

    private static void renderHitboxes(Minecraft mc, PoseStack pose, VertexConsumer vc, Vec3 camPos, int argb) {
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        PoseStack.Pose p = pose.last();

        AABB search = mc.player.getBoundingBox().inflate(64.0);
        for (Entity e : mc.level.getEntities(mc.player, search)) {
            if (e.isInvisible()) continue;
            AABB box = e.getBoundingBox().move(-camPos.x, -camPos.y, -camPos.z);
            drawBox(p, vc, box, r, g, b, 230);

            Vec3 eye = e.getEyePosition().subtract(camPos);
            Vec3 look = e.getViewVector(1.0f).scale(2.0);
            line(p, vc, (float) eye.x, (float) eye.y, (float) eye.z,
                (float) (eye.x + look.x), (float) (eye.y + look.y), (float) (eye.z + look.z),
                80, 170, 255, 240);
        }
    }

    private static void drawBox(PoseStack.Pose p, VertexConsumer vc, AABB box, int r, int g, int b, int a) {
        float x0 = (float) box.minX, y0 = (float) box.minY, z0 = (float) box.minZ;
        float x1 = (float) box.maxX, y1 = (float) box.maxY, z1 = (float) box.maxZ;
        line(p, vc, x0, y0, z0, x1, y0, z0, r, g, b, a);
        line(p, vc, x1, y0, z0, x1, y0, z1, r, g, b, a);
        line(p, vc, x1, y0, z1, x0, y0, z1, r, g, b, a);
        line(p, vc, x0, y0, z1, x0, y0, z0, r, g, b, a);

        line(p, vc, x0, y1, z0, x1, y1, z0, r, g, b, a);
        line(p, vc, x1, y1, z0, x1, y1, z1, r, g, b, a);
        line(p, vc, x1, y1, z1, x0, y1, z1, r, g, b, a);
        line(p, vc, x0, y1, z1, x0, y1, z0, r, g, b, a);

        line(p, vc, x0, y0, z0, x0, y1, z0, r, g, b, a);
        line(p, vc, x1, y0, z0, x1, y1, z0, r, g, b, a);
        line(p, vc, x1, y0, z1, x1, y1, z1, r, g, b, a);
        line(p, vc, x0, y0, z1, x0, y1, z1, r, g, b, a);
    }

    private static void line(PoseStack.Pose p, VertexConsumer vc, float x1, float y1, float z1, float x2, float y2, float z2, int r, int g, int b, int a) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dz = z2 - z1;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        float nx = len > 1e-4f ? dx / len : 0f;
        float ny = len > 1e-4f ? dy / len : 1f;
        float nz = len > 1e-4f ? dz / len : 0f;
        vc.addVertex(p, x1, y1, z1).setColor(r, g, b, a).setNormal(p, nx, ny, nz).setLineWidth(1.0f);
        vc.addVertex(p, x2, y2, z2).setColor(r, g, b, a).setNormal(p, nx, ny, nz).setLineWidth(1.0f);
    }
}
