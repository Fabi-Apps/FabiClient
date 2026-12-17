/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import net.millida.core.hud.visual.scene.BlockSceneBuilder;

public final class WorldSnapshot {
    public static final int WIDTH = 64;
    public static final int HEIGHT = 36;
    public static final int DEPTH = 64;
    public static final int BELOW = 12;
    public static final int OPAQUE = 1;
    public static final int FLUID = 2;
    public static final int EMITS = 4;
    public static final int OVERWORLD = 0;
    public static final int NETHER = 1;
    public static final int END = 2;
    public static final int NO_TINT = -1;
    static final String AIR = "minecraft:air";
    static final int MAGIC = 1297567025;
    static final int VERSION = 2;
    static final int MAX_SIDE = 96;
    static final int MAX_PALETTE = 4096;
    static final int MAX_STATE_CHARS = 512;
    static final int MAX_KEY_CHARS = 256;
    static final long MAX_UNPACKED_BYTES = 0x800000L;
    private static final int FLAG_MASK = 7;
    final String key;
    final long savedAt;
    final int width;
    final int height;
    final int depth;
    final float feetX;
    final float feetY;
    final float feetZ;
    final float yaw;
    final int dimension;
    final float day;
    final String[] palette;
    final byte[] flags;
    final short[] cells;
    final int[] tints;

    WorldSnapshot(String key, long savedAt, int width, int height, int depth, float feetX, float feetY, float feetZ, float yaw, int dimension, float day, String[] palette, byte[] flags, short[] cells, int[] tints) {
        this.key = key;
        this.savedAt = savedAt;
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.feetX = feetX;
        this.feetY = feetY;
        this.feetZ = feetZ;
        this.yaw = yaw;
        this.dimension = dimension;
        this.day = day;
        this.palette = palette;
        this.flags = flags;
        this.cells = cells;
        this.tints = tints;
    }

    public String key() {
        return this.key;
    }

    public long savedAt() {
        return this.savedAt;
    }

    boolean inside(int x, int y, int z) {
        return x >= 0 && y >= 0 && z >= 0 && x < this.width && y < this.height && z < this.depth;
    }

    int cell(int x, int y, int z) {
        return this.inside(x, y, z) ? this.cells[(y * this.depth + z) * this.width + x] : 0;
    }

    boolean air(int x, int y, int z) {
        return this.cell(x, y, z) == 0;
    }

    boolean has(int id, int flag) {
        return (this.flags[id] & flag) != 0;
    }

    boolean passable(int x, int y, int z) {
        int id = this.cell(x, y, z);
        return id == 0 || !this.has(id, 1) && !this.has(id, 2) && !WorldSnapshot.leaves(this.palette[id]);
    }

    int tint(int kind, int x, int z) {
        return this.tints[(z * this.width + x) * 4 + kind];
    }

    int solidCount() {
        int found = 0;
        for (short each : this.cells) {
            if (each == 0 || !this.has(each, 1)) continue;
            ++found;
        }
        return found;
    }

    static boolean leaves(String state) {
        return BlockSceneBuilder.block(state).endsWith("_leaves");
    }

    public void write(OutputStream target) throws IOException {
        int run;
        GZIPOutputStream zip = new GZIPOutputStream(target);
        DataOutputStream out = new DataOutputStream(zip);
        out.writeInt(1297567025);
        out.writeInt(2);
        out.writeUTF(this.key);
        out.writeLong(this.savedAt);
        out.writeShort(this.width);
        out.writeShort(this.height);
        out.writeShort(this.depth);
        out.writeFloat(this.feetX);
        out.writeFloat(this.feetY);
        out.writeFloat(this.feetZ);
        out.writeFloat(this.yaw);
        out.writeByte(this.dimension);
        out.writeFloat(this.day);
        out.writeShort(this.palette.length);
        for (int i = 0; i < this.palette.length; ++i) {
            out.writeUTF(this.palette[i]);
            out.writeByte(this.flags[i]);
        }
        for (int tint : this.tints) {
            out.writeInt(tint);
        }
        for (int at = 0; at < this.cells.length; at += run) {
            short id = this.cells[at];
            run = 1;
            while (at + run < this.cells.length && this.cells[at + run] == id) {
                ++run;
            }
            out.writeShort(id);
            out.writeInt(run);
        }
        out.flush();
        zip.finish();
    }

    public static WorldSnapshot read(InputStream source) throws IOException {
        int run;
        DataInputStream in = new DataInputStream(new Capped(new GZIPInputStream(source), 0x800000L));
        if (in.readInt() != 1297567025) {
            throw new IOException("not a world snapshot");
        }
        int version = in.readInt();
        if (version != 2) {
            throw new IOException("world snapshot version " + version + " is not supported");
        }
        String key = in.readUTF();
        if (key.isEmpty() || key.length() > 256) {
            throw new IOException("world snapshot name is out of range");
        }
        long savedAt = in.readLong();
        int width = WorldSnapshot.side(in.readUnsignedShort());
        int height = WorldSnapshot.side(in.readUnsignedShort());
        int depth = WorldSnapshot.side(in.readUnsignedShort());
        float feetX = WorldSnapshot.within(in.readFloat(), width);
        float feetY = WorldSnapshot.within(in.readFloat(), height);
        float feetZ = WorldSnapshot.within(in.readFloat(), depth);
        float yaw = WorldSnapshot.finite(in.readFloat());
        int dimension = in.readUnsignedByte();
        if (dimension > 2) {
            throw new IOException("world snapshot dimension " + dimension + " is unknown");
        }
        float day = WorldSnapshot.finite(in.readFloat());
        day -= (float)Math.floor(day);
        int count = in.readUnsignedShort();
        if (count < 1 || count > 4096) {
            throw new IOException("world snapshot palette size " + count + " is out of range");
        }
        String[] palette = new String[count];
        byte[] flags = new byte[count];
        for (int i = 0; i < count; ++i) {
            String state = in.readUTF();
            if (state.isEmpty() || state.length() > 512) {
                throw new IOException("world snapshot block " + i + " has a broken name");
            }
            palette[i] = state;
            flags[i] = (byte)(in.readUnsignedByte() & 7);
        }
        if (!AIR.equals(palette[0])) {
            throw new IOException("world snapshot palette does not start with air");
        }
        int[] tints = new int[width * depth * 4];
        for (int i = 0; i < tints.length; ++i) {
            int tint = in.readInt();
            tints[i] = tint < 0 ? -1 : tint & 0xFFFFFF;
        }
        short[] cells = new short[width * height * depth];
        for (int at = 0; at < cells.length; at += run) {
            int id = in.readUnsignedShort();
            run = in.readInt();
            if (id >= count || run <= 0 || run > cells.length - at) {
                throw new IOException("world snapshot blocks are broken at cell " + at);
            }
            for (int i = 0; i < run; ++i) {
                cells[at + i] = (short)id;
            }
        }
        return new WorldSnapshot(key, savedAt, width, height, depth, feetX, feetY, feetZ, yaw, dimension, day, palette, flags, cells, tints);
    }

    private static int side(int value) throws IOException {
        if (value < 1 || value > 96) {
            throw new IOException("world snapshot side " + value + " is out of range");
        }
        return value;
    }

    private static float within(float value, int limit) throws IOException {
        if (!(value >= 0.0f) || !(value < (float)limit)) {
            throw new IOException("world snapshot position " + value + " is outside the cut");
        }
        return value;
    }

    private static float finite(float value) throws IOException {
        if (Float.isNaN(value) || Float.isInfinite(value)) {
            throw new IOException("world snapshot holds a broken number");
        }
        return value;
    }

    private static final class Capped
    extends FilterInputStream {
        private final long limit;
        private long count;

        Capped(InputStream in, long limit) {
            super(in);
            this.limit = limit;
        }

        @Override
        public int read() throws IOException {
            int value = super.read();
            if (value >= 0) {
                this.grow(1L);
            }
            return value;
        }

        @Override
        public int read(byte[] buffer, int offset, int length) throws IOException {
            int read = super.read(buffer, offset, length);
            if (read > 0) {
                this.grow(read);
            }
            return read;
        }

        private void grow(long read) throws IOException {
            this.count += read;
            if (this.count > this.limit) {
                throw new IOException("world snapshot unpacks to more than " + this.limit + " bytes");
            }
        }
    }
}

