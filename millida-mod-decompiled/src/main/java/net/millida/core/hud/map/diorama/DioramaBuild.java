/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.map.diorama;

import java.util.Arrays;
import java.util.Map;
import net.millida.core.hud.map.diorama.ColumnSource;
import net.millida.core.hud.map.diorama.DioramaChunk;
import net.millida.core.hud.map.diorama.DioramaCull;
import net.millida.core.hud.map.diorama.DioramaPlan;
import net.millida.core.hud.visual.scene.BlockScene;
import net.millida.core.hud.visual.scene.DioramaScenes;

final class DioramaBuild {
    static final String OVERWORLD_FILLER = "minecraft:dirt";
    static final String END_FILLER = "minecraft:end_stone";
    final BlockScene scene;
    final int originX;
    final int originZ;
    final int baseY;
    final int radius;
    final boolean round;
    final int surface;

    private DioramaBuild(BlockScene scene, DioramaPlan plan) {
        this.scene = scene;
        this.originX = plan.originX;
        this.originZ = plan.originZ;
        this.baseY = plan.baseY;
        this.radius = plan.radius;
        this.round = plan.round;
        this.surface = plan.surface;
    }

    static DioramaBuild make(Map<Long, DioramaChunk> chunks, String[] names, boolean[] opaque, int dimension, float day, int centerX, int centerZ, int radius, boolean round) {
        ColumnSource source = ColumnSource.of(chunks);
        DioramaPlan plan = DioramaPlan.of(source, centerX, centerZ, radius, round);
        if (plan == null) {
            return null;
        }
        short filler = (short)names.length;
        short[] cells = DioramaCull.cells(plan, source, opaque, filler);
        String[] full = Arrays.copyOf(names, names.length + 1);
        full[names.length] = dimension == 2 ? END_FILLER : OVERWORLD_FILLER;
        String[] palette = DioramaBuild.compact(cells, full);
        BlockScene scene = DioramaScenes.build(plan.width, plan.height, plan.width, palette, cells, dimension, day);
        return new DioramaBuild(scene, plan);
    }

    static String[] compact(short[] cells, String[] names) {
        int id;
        int[] remap = new int[names.length];
        Arrays.fill(remap, -1);
        remap[0] = 0;
        int used = 1;
        for (int i = 0; i < cells.length; ++i) {
            id = cells[i];
            if (remap[id] < 0) {
                remap[id] = used++;
            }
            cells[i] = (short)remap[id];
        }
        String[] out = new String[used];
        for (id = 0; id < names.length; ++id) {
            if (remap[id] < 0) continue;
            out[remap[id]] = names[id];
        }
        return out;
    }
}

