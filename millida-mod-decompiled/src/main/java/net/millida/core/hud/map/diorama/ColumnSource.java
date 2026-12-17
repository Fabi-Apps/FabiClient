/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.map.diorama;

import java.util.Map;
import net.millida.core.hud.map.diorama.DioramaCapture;
import net.millida.core.hud.map.diorama.DioramaChunk;

interface ColumnSource {
    public int top(int var1, int var2);

    public int low(int var1, int var2);

    public int id(int var1, int var2, int var3);

    public static ColumnSource of(final Map<Long, DioramaChunk> chunks) {
        return new ColumnSource(){

            @Override
            public int top(int x, int z) {
                DioramaChunk chunk = this.chunk(x, z);
                return chunk == null ? Integer.MIN_VALUE : chunk.top[DioramaChunk.index(x & 0xF, z & 0xF)];
            }

            @Override
            public int low(int x, int z) {
                DioramaChunk chunk = this.chunk(x, z);
                return chunk == null ? Integer.MIN_VALUE : chunk.low[DioramaChunk.index(x & 0xF, z & 0xF)];
            }

            @Override
            public int id(int x, int y, int z) {
                DioramaChunk chunk = this.chunk(x, z);
                return chunk == null ? -1 : chunk.id(x & 0xF, y, z & 0xF);
            }

            private DioramaChunk chunk(int x, int z) {
                return (DioramaChunk)chunks.get(DioramaCapture.key(x >> 4, z >> 4));
            }
        };
    }
}

