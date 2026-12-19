/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  com.mojang.datafixers.util.Pair
 *  io.netty.buffer.ByteBuf
 *  io.netty.buffer.Unpooled
 *  it.unimi.dsi.fastutil.ints.IntListIterator
 *  net.minecraft.class_10182
 *  net.minecraft.class_10264
 *  net.minecraft.class_10266
 *  net.minecraft.class_10268
 *  net.minecraft.class_10269
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1530
 *  net.minecraft.class_1540
 *  net.minecraft.class_155
 *  net.minecraft.class_1676
 *  net.minecraft.class_1799
 *  net.minecraft.class_1923
 *  net.minecraft.class_1934
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2540
 *  net.minecraft.class_2547
 *  net.minecraft.class_2596
 *  net.minecraft.class_2602
 *  net.minecraft.class_2604
 *  net.minecraft.class_2616
 *  net.minecraft.class_2617
 *  net.minecraft.class_2622
 *  net.minecraft.class_2626
 *  net.minecraft.class_2637
 *  net.minecraft.class_2639
 *  net.minecraft.class_2641
 *  net.minecraft.class_2649
 *  net.minecraft.class_2651
 *  net.minecraft.class_2653
 *  net.minecraft.class_2658
 *  net.minecraft.class_266
 *  net.minecraft.class_2666
 *  net.minecraft.class_2668
 *  net.minecraft.class_2670
 *  net.minecraft.class_2672
 *  net.minecraft.class_2676
 *  net.minecraft.class_2678
 *  net.minecraft.class_268
 *  net.minecraft.class_2680
 *  net.minecraft.class_269
 *  net.minecraft.class_2695
 *  net.minecraft.class_2703
 *  net.minecraft.class_2703$class_5893
 *  net.minecraft.class_2716
 *  net.minecraft.class_2724
 *  net.minecraft.class_2726
 *  net.minecraft.class_2736
 *  net.minecraft.class_2739
 *  net.minecraft.class_2744
 *  net.minecraft.class_2751
 *  net.minecraft.class_2752
 *  net.minecraft.class_2757
 *  net.minecraft.class_2761
 *  net.minecraft.class_2774
 *  net.minecraft.class_2779
 *  net.minecraft.class_2781
 *  net.minecraft.class_2788
 *  net.minecraft.class_2806
 *  net.minecraft.class_2818
 *  net.minecraft.class_2923
 *  net.minecraft.class_310
 *  net.minecraft.class_3532
 *  net.minecraft.class_4273
 *  net.minecraft.class_4282
 *  net.minecraft.class_4463
 *  net.minecraft.class_5455
 *  net.minecraft.class_5889
 *  net.minecraft.class_5900
 *  net.minecraft.class_634
 *  net.minecraft.class_6373
 *  net.minecraft.class_638
 *  net.minecraft.class_640
 *  net.minecraft.class_6682
 *  net.minecraft.class_746
 *  net.minecraft.class_7597
 *  net.minecraft.class_8042
 *  net.minecraft.class_8212
 *  net.minecraft.class_8212$class_8213
 *  net.minecraft.class_8588
 *  net.minecraft.class_8589
 *  net.minecraft.class_8646
 *  net.minecraft.class_8733
 *  net.minecraft.class_8738
 *  net.minecraft.class_8739
 *  net.minecraft.class_8824
 *  net.minecraft.class_9011
 *  net.minecraft.class_9095
 *  net.minecraft.class_9127
 *  net.minecraft.class_9129
 *  net.minecraft.class_9135
 *  net.minecraft.class_9142
 *  net.minecraft.class_9157
 *  net.minecraft.class_9178
 *  net.minecraft.class_9834
 *  net.minecraft.class_9835
 */
package net.millida.mod.rewind.replay;

import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.util.Pair;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.media.Rewind;
import net.millida.core.i18n.Lang;
import net.millida.core.rewind.ClipRecorder;
import net.millida.core.rewind.replay.Packed;
import net.millida.core.rewind.replay.ReplayBuffer;
import net.millida.core.rewind.replay.ReplayMeta;
import net.millida.core.rewind.replay.ReplayWriter;
import net.millida.core.rewind.replay.Replays;
import net.millida.mod.rewind.RewindCapture;
import net.millida.mod.rewind.replay.ReplayExport;
import net.millida.mod.rewind.replay.ReplaySession;
import net.minecraft.class_10182;
import net.minecraft.class_10264;
import net.minecraft.class_10266;
import net.minecraft.class_10268;
import net.minecraft.class_10269;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1530;
import net.minecraft.class_1540;
import net.minecraft.class_155;
import net.minecraft.class_1676;
import net.minecraft.class_1799;
import net.minecraft.class_1923;
import net.minecraft.class_1934;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2540;
import net.minecraft.class_2547;
import net.minecraft.class_2596;
import net.minecraft.class_2602;
import net.minecraft.class_2604;
import net.minecraft.class_2616;
import net.minecraft.class_2617;
import net.minecraft.class_2622;
import net.minecraft.class_2626;
import net.minecraft.class_2637;
import net.minecraft.class_2639;
import net.minecraft.class_2641;
import net.minecraft.class_2649;
import net.minecraft.class_2651;
import net.minecraft.class_2653;
import net.minecraft.class_2658;
import net.minecraft.class_266;
import net.minecraft.class_2666;
import net.minecraft.class_2668;
import net.minecraft.class_2670;
import net.minecraft.class_2672;
import net.minecraft.class_2676;
import net.minecraft.class_2678;
import net.minecraft.class_268;
import net.minecraft.class_2680;
import net.minecraft.class_269;
import net.minecraft.class_2695;
import net.minecraft.class_2703;
import net.minecraft.class_2716;
import net.minecraft.class_2724;
import net.minecraft.class_2726;
import net.minecraft.class_2736;
import net.minecraft.class_2739;
import net.minecraft.class_2744;
import net.minecraft.class_2751;
import net.minecraft.class_2752;
import net.minecraft.class_2757;
import net.minecraft.class_2761;
import net.minecraft.class_2774;
import net.minecraft.class_2779;
import net.minecraft.class_2781;
import net.minecraft.class_2788;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_2923;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4273;
import net.minecraft.class_4282;
import net.minecraft.class_4463;
import net.minecraft.class_5455;
import net.minecraft.class_5889;
import net.minecraft.class_5900;
import net.minecraft.class_634;
import net.minecraft.class_6373;
import net.minecraft.class_638;
import net.minecraft.class_640;
import net.minecraft.class_6682;
import net.minecraft.class_746;
import net.minecraft.class_7597;
import net.minecraft.class_8042;
import net.minecraft.class_8212;
import net.minecraft.class_8588;
import net.minecraft.class_8589;
import net.minecraft.class_8646;
import net.minecraft.class_8733;
import net.minecraft.class_8738;
import net.minecraft.class_8739;
import net.minecraft.class_8824;
import net.minecraft.class_9011;
import net.minecraft.class_9095;
import net.minecraft.class_9127;
import net.minecraft.class_9129;
import net.minecraft.class_9135;
import net.minecraft.class_9142;
import net.minecraft.class_9157;
import net.minecraft.class_9178;
import net.minecraft.class_9834;
import net.minecraft.class_9835;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_339;
import com.mojang.authlib.properties.PropertyMap;

public final class ReplayRecorder
implements Replays.Recorder {
    public static final ReplayRecorder INSTANCE = new ReplayRecorder();
    static final int SEED_PER_TICK = 8;
    static final int REBASE_PER_TICK = 4;
    static final int MAX_UPDATES = 48;
    static final int MAX_UPDATE_BYTES = 49152;
    static final int FULL_SNAPSHOT_EVERY = 4;
    static final int THUMB_HEIGHT = 360;
    static final int SCRATCH_KEEP = 0x100000;
    private final long origin = System.currentTimeMillis();
    private final ExecutorService writer = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "millida-replay-write");
        thread.setDaemon(true);
        return thread;
    });
    private final ExecutorService packer = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "millida-replay-pack");
        thread.setDaemon(true);
        thread.setPriority(1);
        return thread;
    });
    private ByteBuf scratch;
    private ReplayBuffer rolling = ReplayBuffer.rolling(ReplayRecorder.keepMillis());
    private int rollingSeconds = Replays.seconds();
    private final List<byte[]> configCollecting = new ArrayList<byte[]>();
    private Object configListener;
    private volatile List<byte[]> config = Collections.emptyList();
    private class_634 listener;
    private class_9127<class_2602> codec;
    private class_2678 login;
    private class_8589 spawn;
    private int chunkRadius = 8;
    private int simulationDistance = 8;
    private int centerX;
    private int centerZ;
    private boolean tickDayTime = true;
    private final Map<Long, ChunkEntry> chunks = new LinkedHashMap<Long, ChunkEntry>();
    private final Set<Long> rebase = new HashSet<Long>();
    private final Map<Integer, Integer> entityData = new HashMap<Integer, Integer>();
    private boolean tracking;
    private boolean seeded;
    private ArrayDeque<Long> seedQueue;
    private final List<Long> markers = new ArrayList<Long>();
    private class_746 spawnedFor;
    private class_638 spawnedIn;
    private class_10182 lastPosition;
    private boolean lastGround;
    private float lastHead;
    private final Map<class_1304, class_1799> sentEquipment = new EnumMap<class_1304, class_1799>(class_1304.class);
    private ReplayBuffer full;
    private ReplayWriter fullWriter;
    private File fullFile;
    private long fullStart;
    private long fullPausedMillis;
    private long fullPausedAt = -1L;
    private boolean fullResume;
    private boolean broken;
    private Consumer<byte[]> thumbWanted;
    private long thumbAskedAt;

    private ReplayRecorder() {
    }

    public static void install() {
        Replays.recorder(INSTANCE);
    }

    private static long keepMillis() {
        return (long)Replays.seconds() * 1000L + 15000L;
    }

    long clock() {
        return System.currentTimeMillis() - this.origin;
    }

    private boolean wanted() {
        return !this.broken && !ReplaySession.active() && (Replays.enabled() || this.full != null);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void configPacket(class_2547 packetListener, class_2596<?> packet) {
        if (this.broken || ReplaySession.active()) {
            return;
        }
        try {
            ByteBuf buf = Unpooled.buffer((int)256);
            try {
                ReplayRecorder.encodeConfig(buf, packet);
                byte[] bytes = new byte[buf.readableBytes()];
                buf.readBytes(bytes);
                List<byte[]> list = this.configCollecting;
                synchronized (list) {
                    if (this.configListener != packetListener) {
                        this.configListener = packetListener;
                        this.configCollecting.clear();
                    }
                    this.configCollecting.add(bytes);
                    if (packet instanceof class_8733) {
                        this.config = Collections.unmodifiableList(new ArrayList<byte[]>(this.configCollecting));
                    }
                }
            }
            finally {
                buf.release();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void encodeConfig(ByteBuf buf, class_2596<?> packet) {
        class_9157.field_48699.comp_2236().encode((ByteBuf)((Object)buf), (class_2596)packet);
    }

    public void handled(class_2547 packetListener, class_2596<?> packet) {
        if (this.broken || !(packetListener instanceof class_634) || ReplaySession.active()) {
            return;
        }
        try {
            this.one((class_634)packetListener, packet);
        }
        catch (Throwable failed) {
            this.fail(failed);
        }
    }

    private void one(class_634 from, class_2596<?> packet) {
        if (packet instanceof class_8042) {
            for (class_2596 inner : ((class_8042)packet).method_48324()) {
                this.one(from, inner);
            }
            return;
        }
        if (packet instanceof class_2678) {
            this.begin(from, (class_2678)packet);
            return;
        }
        if (from != this.listener) {
            return;
        }
        if (packet instanceof class_8588) {
            this.end();
            return;
        }
        if (ReplayRecorder.skip(packet)) {
            return;
        }
        this.follow(packet);
        if (!this.wanted()) {
            this.tracking = false;
            return;
        }
        if (!this.tracking) {
            return;
        }
        byte[] bytes = this.encode(packet);
        if (bytes == null) {
            return;
        }
        this.keep(packet, bytes);
        this.record(bytes);
    }

    private void record(byte[] bytes) {
        long now = this.clock();
        this.rolling.record(now, bytes);
        if (this.full != null && this.fullPausedAt < 0L) {
            this.full.record(now, bytes);
        }
    }

    private static boolean skip(class_2596<?> packet) {
        return packet instanceof class_2670 || packet instanceof class_6373 || packet instanceof class_2923 || packet instanceof class_2658 || packet instanceof class_8739 || packet instanceof class_8738 || packet instanceof class_2641 || packet instanceof class_2639 || packet instanceof class_2788 || packet instanceof class_2779 || packet instanceof class_2617 || packet instanceof class_10266 || packet instanceof class_10268 || packet instanceof class_10269 || packet instanceof class_2695 || packet instanceof class_2774 || packet instanceof class_9178 || packet instanceof class_2649 || packet instanceof class_2653 || packet instanceof class_2651 || packet instanceof class_9835 || packet instanceof class_9834 || packet instanceof class_7597 || packet instanceof class_4463;
    }

    private void follow(class_2596<?> packet) {
        if (packet instanceof class_2724) {
            class_8589 next = ((class_2724)packet).comp_1728();
            if (this.spawn == null || next.comp_1554() != this.spawn.comp_1554()) {
                this.chunks.clear();
                this.rebase.clear();
                this.entityData.clear();
                this.seedQueue = null;
                this.seeded = true;
            }
            this.spawn = next;
            this.spawnedFor = null;
        } else if (packet instanceof class_4273) {
            this.chunkRadius = ((class_4273)packet).method_20206();
        } else if (packet instanceof class_6682) {
            this.simulationDistance = ((class_6682)packet).comp_170();
        } else if (packet instanceof class_4282) {
            this.centerX = ((class_4282)packet).method_20322();
            this.centerZ = ((class_4282)packet).method_20323();
        } else if (packet instanceof class_2761) {
            this.tickDayTime = ((class_2761)packet).comp_3221();
        } else if (packet instanceof class_2604) {
            this.entityData.put(((class_2604)packet).method_11167(), ((class_2604)packet).method_11166());
        } else if (packet instanceof class_2716) {
            IntListIterator intListIterator = ((class_2716)packet).method_36548().iterator();
            while (intListIterator.hasNext()) {
                int id = (Integer)intListIterator.next();
                this.entityData.remove(id);
            }
        }
    }

    private void keep(class_2596<?> packet, byte[] bytes) {
        if (packet instanceof class_2672) {
            class_2672 chunk = (class_2672)packet;
            long key = ReplayRecorder.key(chunk.method_11523(), chunk.method_11524());
            this.chunks.put(key, this.chunkEntry(bytes));
            this.rebase.remove(key);
            if (this.seedQueue != null) {
                this.seedQueue.remove(key);
            }
        } else if (packet instanceof class_2666) {
            long key = ((class_2666)packet).comp_1726().method_8324();
            this.chunks.remove(key);
            this.rebase.remove(key);
        } else if (packet instanceof class_2626) {
            this.update(((class_2626)packet).method_11309(), bytes);
        } else if (packet instanceof class_2622) {
            this.update(((class_2622)packet).method_11293(), bytes);
        } else if (packet instanceof class_2637) {
            class_2338[] first = new class_2338[1];
            ((class_2637)packet).method_30621((pos, state) -> {
                if (first[0] == null) {
                    first[0] = pos.method_10062();
                }
            });
            if (first[0] != null) {
                this.update(first[0], bytes);
            }
        } else if (packet instanceof class_2676) {
            class_2676 light = (class_2676)packet;
            this.update(ReplayRecorder.key(light.method_11558(), light.method_11554()), bytes);
        } else if (packet instanceof class_8212) {
            for (class_8212.class_8213 data : ((class_8212)packet).comp_1313()) {
                this.update(data.comp_1314().method_8324(), bytes);
            }
        }
    }

    private ChunkEntry chunkEntry(byte[] raw) {
        ChunkEntry entry = new ChunkEntry();
        entry.base = raw;
        this.packer.execute(() -> {
            entry.base = Packed.pack(raw);
        });
        return entry;
    }

    private void update(class_2338 pos, byte[] bytes) {
        this.update(ReplayRecorder.key(pos.method_10263() >> 4, pos.method_10260() >> 4), bytes);
    }

    private void update(long key, byte[] bytes) {
        ChunkEntry entry = this.chunks.get(key);
        if (entry == null) {
            return;
        }
        entry.updates.add(bytes);
        entry.updateBytes += bytes.length;
        if (entry.updates.size() > 48 || entry.updateBytes > 49152) {
            this.rebase.add(key);
        }
    }

    static long key(int x, int z) {
        return class_1923.method_8331((int)x, (int)z);
    }

    private void begin(class_634 from, class_2678 packet) {
        this.end();
        this.listener = from;
        this.codec = class_9095.field_48173.method_68874(class_9129.method_56350((class_5455)from.method_29091()));
        this.login = packet;
        this.spawn = packet.comp_1727();
        this.chunkRadius = packet.comp_98();
        this.simulationDistance = packet.comp_169();
        this.tracking = this.wanted();
        this.seeded = true;
        this.seedQueue = null;
        this.rolling.config(this.config);
    }

    private void end() {
        if (this.full != null) {
            this.stopFull();
        }
        this.listener = null;
        this.codec = null;
        this.login = null;
        this.chunks.clear();
        this.rebase.clear();
        this.entityData.clear();
        this.markers.clear();
        this.seedQueue = null;
        this.spawnedFor = null;
        this.spawnedIn = null;
        this.rolling.clear();
        this.tracking = false;
    }

    private void fail(Throwable failed) {
        this.broken = true;
        System.err.println("FabiClient Replays: recording stopped: " + String.valueOf(failed));
        failed.printStackTrace();
        try {
            if (this.full != null) {
                this.full = null;
                if (this.fullWriter != null) {
                    this.fullWriter.abandon();
                }
            }
            this.rolling.clear();
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }

    private byte[] encode(class_2596<?> packet) {
        if (this.codec == null) {
            return null;
        }
        ByteBuf buf = this.scratch();
        try {
            this.encodeWith(buf, packet);
            byte[] bytes = new byte[buf.readableBytes()];
            buf.readBytes(bytes);
            return bytes;
        }
        catch (RuntimeException unwritable) {
            return null;
        }
    }

    private ByteBuf scratch() {
        if (this.scratch == null || this.scratch.capacity() > 0x100000) {
            if (this.scratch != null) {
                this.scratch.release();
            }
            this.scratch = Unpooled.buffer((int)65536);
        }
        this.scratch.clear();
        return this.scratch;
    }

    private void encodeWith(ByteBuf buf, class_2596<?> packet) {
        this.codec.comp_2236().encode((ByteBuf)((Object)buf), (class_2596)packet);
    }

    public void tick() {
        this.thumbTimeout();
        if (this.broken) {
            return;
        }
        try {
            this.tickSafely();
        }
        catch (Throwable failed) {
            this.fail(failed);
        }
    }

    private void tickSafely() {
        boolean fullWants;
        class_310 minecraft = class_310.method_1551();
        if (this.listener != null && minecraft.method_1562() != this.listener) {
            this.end();
            return;
        }
        if (this.rollingSeconds != Replays.seconds()) {
            this.rollingSeconds = Replays.seconds();
            ReplayBuffer next = ReplayBuffer.rolling(ReplayRecorder.keepMillis());
            next.config(this.config);
            this.rolling = next;
        }
        if (this.listener == null || minecraft.field_1687 == null || minecraft.field_1724 == null || ReplaySession.active()) {
            return;
        }
        if (!this.wanted()) {
            if (this.tracking) {
                this.tracking = false;
                this.rolling.clear();
            }
            return;
        }
        if (!this.tracking) {
            this.tracking = true;
            this.startSeeding(minecraft.field_1687, minecraft.field_1724);
        }
        if (!this.seeded) {
            this.seedSome(minecraft.field_1687);
            return;
        }
        this.rebaseSome(minecraft.field_1687);
        long now = this.clock();
        if (!Replays.enabled() && this.rolling.started()) {
            this.rolling.clear();
        }
        boolean rollingWants = Replays.enabled() && this.rolling.wantsSegment(now);
        boolean bl = fullWants = this.full != null && this.fullPausedAt < 0L && (this.full.wantsSegment(now) || this.fullResume);
        if (rollingWants || fullWants) {
            List<byte[]> snapshot;
            if (this.fullResume && this.full != null) {
                this.full.forceSnapshot();
            }
            boolean need = rollingWants && this.rolling.wantsSnapshot() || fullWants && this.full.wantsSnapshot();
            List<byte[]> list = snapshot = need ? this.snapshot(minecraft.field_1687, minecraft.field_1724) : null;
            if (rollingWants) {
                this.rolling.config(this.config);
                this.rolling.segment(now, snapshot);
            }
            if (fullWants) {
                this.full.segment(now, snapshot);
                this.fullResume = false;
            }
            if (snapshot != null) {
                this.markSpawned(minecraft.field_1724, minecraft.field_1687);
            }
        }
        if (this.rolling.started() || this.full != null && this.full.started()) {
            this.self(minecraft.field_1724, minecraft.field_1687);
        }
    }

    private void startSeeding(class_638 level, class_746 player) {
        this.chunks.clear();
        this.rebase.clear();
        this.seedQueue = new ArrayDeque();
        int cx = player.method_31477() >> 4;
        int cz = player.method_31479() >> 4;
        int radius = Math.max(2, this.chunkRadius + 1);
        for (int r = 0; r <= radius; ++r) {
            for (int x = cx - r; x <= cx + r; ++x) {
                for (int z = cz - r; z <= cz + r; ++z) {
                    if (Math.max(Math.abs(x - cx), Math.abs(z - cz)) != r) continue;
                    this.seedQueue.add(ReplayRecorder.key(x, z));
                }
            }
        }
        this.seeded = false;
        this.rolling.clear();
    }

    private void seedSome(class_638 level) {
        int done = 0;
        while (this.seedQueue != null && !this.seedQueue.isEmpty() && done < 8) {
            byte[] bytes;
            long key = this.seedQueue.poll();
            if (this.chunks.containsKey(key) || (bytes = this.encodeChunk(level, class_1923.method_8325((long)key), class_1923.method_8332((long)key))) == null) continue;
            this.chunks.put(key, this.chunkEntry(bytes));
            ++done;
        }
        if (this.seedQueue == null || this.seedQueue.isEmpty()) {
            this.seedQueue = null;
            this.seeded = true;
        }
    }

    private void rebaseSome(class_638 level) {
        Iterator<Long> it = this.rebase.iterator();
        for (int done = 0; it.hasNext() && done < 4; ++done) {
            long key = it.next();
            it.remove();
            byte[] bytes = this.encodeChunk(level, class_1923.method_8325((long)key), class_1923.method_8332((long)key));
            if (bytes == null || !this.chunks.containsKey(key)) continue;
            this.chunks.put(key, this.chunkEntry(bytes));
        }
    }

    private byte[] encodeChunk(class_638 level, int x, int z) {
        class_2818 chunk = level.method_2935().method_2857(x, z, class_2806.field_12803, false);
        if (chunk == null || chunk.method_12223()) {
            return null;
        }
        return this.encode((class_2596<?>)new class_2672(chunk, level.method_22336(), null, null));
    }

    private List<byte[]> snapshot(class_638 level, class_746 player) {
        ArrayList<byte[]> out = new ArrayList<byte[]>();
        class_8589 info = new class_8589(level.method_40134(), level.method_27983(), this.spawn.comp_1555(), class_1934.field_9219, null, this.spawn.comp_1558(), this.spawn.comp_1559(), Optional.empty(), 0, this.spawn.comp_2893());
        this.add((List<byte[]>)out, (class_2596<?>)new class_2678(player.method_5628(), this.login.comp_89(), this.login.comp_92(), this.login.comp_97(), this.chunkRadius, this.simulationDistance, false, false, false, info, false));
        this.add((List<byte[]>)out, (class_2596<?>)new class_2668(class_2668.field_46637, 0.0f));
        this.add((List<byte[]>)out, (class_2596<?>)new class_4273(this.chunkRadius));
        this.add((List<byte[]>)out, (class_2596<?>)new class_6682(this.simulationDistance));
        this.add((List<byte[]>)out, (class_2596<?>)new class_4282(this.centerX, this.centerZ));
        this.add((List<byte[]>)out, (class_2596<?>)new class_2761(level.method_75260(), level.method_8532(), this.tickDayTime));
        if (level.method_8419()) {
            this.add((List<byte[]>)out, (class_2596<?>)new class_2668(class_2668.field_25646, 0.0f));
            this.add((List<byte[]>)out, (class_2596<?>)new class_2668(class_2668.field_25652, level.method_8430(1.0f)));
            this.add((List<byte[]>)out, (class_2596<?>)new class_2668(class_2668.field_25653, level.method_8478(1.0f)));
        }
        this.add((List<byte[]>)out, (class_2596<?>)new class_5889(level.method_8621()));
        byte[] infos = this.playerInfos(this.listener.method_2880(), this.listener.method_45732());
        if (infos != null) {
            out.add(infos);
        }
        this.scoreboard(out, level.method_8428());
        Iterator<Map.Entry<Long, ChunkEntry>> stored = this.chunks.entrySet().iterator();
        while (stored.hasNext()) {
            Map.Entry<Long, ChunkEntry> entry = stored.next();
            long key = entry.getKey();
            if (!level.method_8393(class_1923.method_8325((long)key), class_1923.method_8332((long)key))) {
                stored.remove();
                this.rebase.remove(key);
                continue;
            }
            out.add(entry.getValue().base);
            out.addAll(entry.getValue().updates);
        }
        ArrayList<class_1297> riders = new ArrayList<class_1297>();
        for (class_1297 entity : level.method_18112()) {
            if (entity == player || entity.method_31481()) continue;
            this.spawnEntity(out, entity, this.entityData.containsKey(entity.method_5628()) ? this.entityData.get(entity.method_5628()) : ReplayRecorder.guessData(entity));
            if (entity.method_5685().isEmpty()) continue;
            riders.add(entity);
        }
        this.spawnEntity(out, (class_1297)player, 0);
        for (class_1297 vehicle : riders) {
            this.add((List<byte[]>)out, (class_2596<?>)new class_2752(vehicle));
        }
        if (player.method_5854() != null) {
            this.add((List<byte[]>)out, (class_2596<?>)new class_2752(player.method_5854()));
        }
        return out;
    }

    private void add(List<byte[]> out, class_2596<?> packet) {
        byte[] bytes = this.encode(packet);
        if (bytes != null) {
            out.add(bytes);
        }
    }

    private void spawnEntity(List<byte[]> out, class_1297 entity, int data) {
        float headYaw = entity instanceof class_1309 ? ((class_1309)entity).method_5791() : entity.method_36454();
        this.add(out, (class_2596<?>)new class_2604(entity.method_5628(), entity.method_5667(), entity.method_23317(), entity.method_23318(), entity.method_23321(), entity.method_36455(), entity.method_36454(), entity.method_5864(), data, entity.method_18798(), (double)headYaw));
        List values = entity.method_5841().method_46357();
        if (values != null && !values.isEmpty()) {
            this.add(out, (class_2596<?>)new class_2739(entity.method_5628(), values));
        }
        if (entity instanceof class_1309) {
            Collection attributes;
            class_1309 living = (class_1309)entity;
            ArrayList<Pair> slots = new ArrayList<Pair>();
            for (class_1304 slot : class_1304.field_54086) {
                class_1799 stack = living.method_6118(slot);
                if (stack.method_7960()) continue;
                slots.add(Pair.of((Object)slot, (Object)stack.method_7972()));
            }
            if (!slots.isEmpty()) {
                this.add(out, (class_2596<?>)new class_2744(entity.method_5628(), ((List)slots)));
            }
            if (!(attributes = living.method_6127().method_26851()).isEmpty()) {
                this.add(out, (class_2596<?>)new class_2781(entity.method_5628(), attributes));
            }
        }
    }

    private static int guessData(class_1297 entity) {
        if (entity instanceof class_1540) {
            return class_2248.method_9507((class_2680)((class_1540)entity).method_6962());
        }
        if (entity instanceof class_1676) {
            class_1297 owner = ((class_1676)entity).method_24921();
            return owner == null ? 0 : owner.method_5628();
        }
        if (entity instanceof class_1530) {
            return ((class_1530)entity).method_5735().method_10146();
        }
        return 0;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private byte[] playerInfos(Collection<class_640> all, Collection<class_640> listed) {
        if (all.isEmpty() || this.codec == null) {
            return null;
        }
        class_9129 buf = new class_9129(Unpooled.buffer((int)1024), (class_5455)this.listener.method_29091());
        try {
            EnumSet actions = EnumSet.of(class_2703.class_5893.field_29136, new class_2703.class_5893[]{class_2703.class_5893.field_29137, class_2703.class_5893.field_40700, class_2703.class_5893.field_29138, class_2703.class_5893.field_29139, class_2703.class_5893.field_52324, class_2703.class_5893.field_54981});
            buf.method_46253(actions, class_2703.class_5893.class);
            buf.method_10804(all.size());
            for (class_640 info : all) {
                GameProfile profile = info.method_2966();
                buf.method_10797(profile.id());
                class_9135.field_62276.encode((ByteBuf)((Object)buf), (String)((Object)profile.name()));
                class_9135.field_49678.encode((ByteBuf)((Object)buf), profile.properties());
                buf.method_10804(info.method_2958().method_8379());
                buf.method_52964(listed.contains(info));
                buf.method_10804(info.method_2959());
                class_2540.method_56892((ByteBuf)buf, (Object)info.method_2971(), (class_9142)class_8824.field_49666);
                buf.method_10804(info.method_62154());
                buf.method_52964(info.method_65195());
            }
            class_2703 packet = (class_2703)class_2703.field_47955.decode((class_9129)((Object)buf));
            byte[] byArray = this.encode((class_2596<?>)packet);
            return byArray;
        }
        catch (RuntimeException unwritable) {
            byte[] byArray = null;
            return byArray;
        }
        finally {
            buf.release();
        }
    }

    private void scoreboard(List<byte[]> out, class_269 board) {
        for (class_268 team : board.method_1159()) {
            this.add(out, (class_2596<?>)class_5900.method_34172((class_268)team, (boolean)true));
        }
        for (class_266 objective : board.method_1151()) {
            this.add(out, (class_2596<?>)new class_2751(objective, 0));
            for (class_9011 entry : board.method_1184(objective)) {
                this.add(out, (class_2596<?>)new class_2757(entry.comp_2127(), objective.method_1113(), entry.comp_2128(), Optional.ofNullable(entry.comp_2129()), Optional.ofNullable(entry.comp_2130())));
            }
        }
        for (class_8646 slot : class_8646.values()) {
            class_266 shown = board.method_1189(slot);
            if (shown == null) continue;
            this.add(out, (class_2596<?>)new class_2736(slot, shown));
        }
    }

    private void markSpawned(class_746 player, class_638 level) {
        this.spawnedFor = player;
        this.spawnedIn = level;
        this.lastPosition = class_10182.method_63638((class_1297)player);
        this.lastGround = player.method_24828();
        this.lastHead = player.method_5791();
        this.sentEquipment.clear();
        for (class_1304 slot : class_1304.field_54086) {
            this.sentEquipment.put(slot, player.method_6118(slot).method_7972());
        }
    }

    private void self(class_746 player, class_638 level) {
        byte[] bytes;
        class_1297 vehicle;
        byte[] bytes2;
        float head;
        if (this.spawnedFor != player || this.spawnedIn != level) {
            ArrayList<byte[]> spawnPackets = new ArrayList<byte[]>();
            this.add((List<byte[]>)spawnPackets, (class_2596<?>)new class_2716(new int[]{player.method_5628()}));
            this.spawnEntity(spawnPackets, (class_1297)player, 0);
            for (byte[] bytes3 : spawnPackets) {
                this.record(bytes3);
            }
            this.markSpawned(player, level);
            return;
        }
        class_10182 now = class_10182.method_63638((class_1297)player);
        boolean ground = player.method_24828();
        if (!now.equals((Object)this.lastPosition) || ground != this.lastGround) {
            byte[] bytes4 = this.encode((class_2596<?>)new class_10264(player.method_5628(), now, ground));
            if (bytes4 != null) {
                this.record(bytes4);
            }
            this.lastPosition = now;
            this.lastGround = ground;
        }
        if (Math.abs(class_3532.method_15393((float)((head = player.method_5791()) - this.lastHead))) > 0.7f) {
            byte[] bytes5 = this.encode((class_2596<?>)new class_2726((class_1297)player, class_3532.method_62995((float)head)));
            if (bytes5 != null) {
                this.record(bytes5);
            }
            this.lastHead = head;
        }
        ArrayList<Pair> changed = null;
        for (class_1304 slot : class_1304.field_54086) {
            class_1799 stack = player.method_6118(slot);
            class_1799 sent = this.sentEquipment.get(slot);
            if (sent != null && class_1799.method_7973((class_1799)sent, (class_1799)stack)) continue;
            if (changed == null) {
                changed = new ArrayList<Pair>();
            }
            changed.add(Pair.of((Object)slot, (Object)stack.method_7972()));
            this.sentEquipment.put(slot, stack.method_7972());
        }
        if (changed != null && (bytes2 = this.encode((class_2596<?>)new class_2744(player.method_5628(), ((List)changed)))) != null) {
            this.record(bytes2);
        }
        if ((vehicle = player.method_5854()) != null && vehicle.method_66247() && (bytes = this.encode((class_2596<?>)new class_10264(vehicle.method_5628(), class_10182.method_63638((class_1297)vehicle), vehicle.method_24828()))) != null) {
            this.record(bytes);
        }
    }

    public void swing(class_746 player, class_1268 hand) {
        if (this.broken || !this.tracking || ReplaySession.active() || this.spawnedFor != player) {
            return;
        }
        try {
            byte[] bytes = this.encode((class_2596<?>)new class_2616((class_1297)player, hand == class_1268.field_5808 ? 0 : 3));
            if (bytes != null) {
                this.record(bytes);
            }
        }
        catch (Throwable failed) {
            this.fail(failed);
        }
    }

    @Override
    public boolean inWorld() {
        class_310 minecraft = class_310.method_1551();
        return this.listener != null && minecraft.field_1687 != null && !ReplaySession.active();
    }

    @Override
    public long kept() {
        return this.rolling.covered(this.clock());
    }

    @Override
    public boolean save(int seconds) {
        if (!this.inWorld() || !this.rolling.started()) {
            ReplayRecorder.notice(Lang.tr("replay.notice.not_saved"), Lang.tr("replay.notice.empty"), false);
            return false;
        }
        long now = this.clock();
        long from = now - (long)seconds * 1000L;
        List<ReplayBuffer.Segment> segments = this.rolling.take(from);
        if (segments.isEmpty()) {
            return false;
        }
        ReplayMeta meta = this.meta(Math.max(from, segments.get((int)0).start), now);
        List<byte[]> configCopy = this.rolling.config();
        List<ReplayBuffer.Segment> copy = segments;
        File file = Replays.fresh(ReplayRecorder.label());
        ReplayRecorder.video().save(Replays.videoOf(file), (made, why) -> Rewind.refreshClips(true));
        this.thumb(jpeg -> this.writer.execute(() -> {
            try {
                ReplayWriter.write(file, meta, configCopy, copy, jpeg);
                ReplayRecorder.notice(Lang.tr("replay.notice.saved"), Lang.tr("replay.notice.saved_detail", Math.round((double)meta.duration() / 1000.0)), true);
                Replays.saved(file);
            }
            catch (Exception failed) {
                ReplayRecorder.notice(Lang.tr("replay.notice.not_saved"), String.valueOf(failed.getMessage()), false);
            }
        }));
        return true;
    }

    private ReplayMeta meta(long start, long end) {
        class_310 minecraft = class_310.method_1551();
        ReplayMeta meta = new ReplayMeta();
        meta.game = class_155.method_16673().comp_4025();
        meta.protocol = class_155.method_16673().comp_4027();
        meta.server = ReplayRecorder.label();
        GameProfile profile = minecraft.method_53462();
        meta.player = profile.name();
        meta.uuid = profile.id().toString();
        meta.entity = minecraft.field_1724 == null ? 0 : minecraft.field_1724.method_5628();
        meta.created = System.currentTimeMillis();
        meta.start = start;
        meta.end = end;
        for (Long marker : this.markers) {
            if (marker < start || marker > end) continue;
            meta.markers.add(marker);
        }
        return meta;
    }

    private static String label() {
        class_310 minecraft = class_310.method_1551();
        if (minecraft.method_1576() != null) {
            return minecraft.method_1576().method_27728().method_150();
        }
        if (minecraft.method_1558() != null) {
            String ip = minecraft.method_1558().field_3761;
            return ip == null || ip.isEmpty() ? minecraft.method_1558().field_3752 : ip;
        }
        return "Minecraft";
    }

    private void thumb(Consumer<byte[]> done) {
        Consumer<byte[]> waiting = this.thumbWanted;
        this.thumbWanted = done;
        this.thumbAskedAt = System.currentTimeMillis();
        if (waiting != null) {
            waiting.accept(null);
        }
    }

    public void worldDrawn() {
        Consumer<byte[]> done = this.thumbWanted;
        if (done == null) {
            return;
        }
        this.thumbWanted = null;
        byte[] jpeg = null;
        try {
            int[] size = new int[2];
            int[] pixels = RewindCapture.grab(360, size);
            jpeg = pixels == null ? null : ReplayExport.jpeg(pixels, size[0], size[1]);
        }
        catch (Throwable unreadable) {
            jpeg = null;
        }
        done.accept(jpeg);
    }

    private void thumbTimeout() {
        Consumer<byte[]> done = this.thumbWanted;
        if (done != null && System.currentTimeMillis() - this.thumbAskedAt > 1500L) {
            this.thumbWanted = null;
            done.accept(null);
        }
    }

    @Override
    public boolean full(boolean on) {
        if (on) {
            if (this.full != null || !this.inWorld()) {
                return false;
            }
            try {
                this.fullFile = Replays.fresh(ReplayRecorder.label());
                ReplayRecorder.video().startFull(Replays.videoOf(this.fullFile));
                ReplayWriter target = this.fullWriter = new ReplayWriter(this.fullFile);
                List<byte[]> configCopy = this.config;
                this.writer.execute(() -> {
                    try {
                        target.config(configCopy);
                    }
                    catch (Exception failed) {
                        target.abandon();
                    }
                });
                this.full = ReplayBuffer.full(4, segment -> this.writer.execute(() -> {
                    try {
                        target.segment(segment, segment.snapshot != null);
                    }
                    catch (Exception failed) {
                        target.abandon();
                    }
                }));
                this.fullStart = this.clock();
                this.fullPausedAt = -1L;
                this.fullPausedMillis = 0L;
                this.fullResume = false;
                ReplayRecorder.notice(Lang.tr("rewind.notice.rec_on"), Lang.tr("rewind.notice.rec_on_detail", "F9"), true);
                return true;
            }
            catch (Exception failed) {
                this.full = null;
                ReplayRecorder.notice(Lang.tr("replay.notice.not_saved"), String.valueOf(failed.getMessage()), false);
                return false;
            }
        }
        if (this.full == null) {
            return false;
        }
        this.stopFull();
        return true;
    }

    private static ClipRecorder video() {
        return ClipRecorder.get();
    }

    private void stopFull() {
        ReplayBuffer finished = this.full;
        ReplayWriter target = this.fullWriter;
        long now = this.clock();
        this.full = null;
        this.fullWriter = null;
        ReplayRecorder.video().stopFull((made, why) -> Rewind.refreshClips(true));
        if (finished == null || target == null) {
            return;
        }
        if (!finished.started()) {
            target.abandon();
            return;
        }
        finished.close(now);
        ReplayMeta meta = this.meta(this.fullStart, now);
        meta.full = true;
        this.thumb(jpeg -> this.writer.execute(() -> {
            try {
                File file = target.finish(meta, (byte[])jpeg);
                ReplayRecorder.notice(Lang.tr("rewind.notice.rec_saved"), Replays.title(file), true);
                Replays.saved(file);
            }
            catch (Exception failed) {
                target.abandon();
                ReplayRecorder.notice(Lang.tr("replay.notice.not_saved"), String.valueOf(failed.getMessage()), false);
            }
        }));
    }

    @Override
    public boolean fullOn() {
        return this.full != null;
    }

    @Override
    public long fullMillis() {
        if (this.full == null) {
            return 0L;
        }
        long end = this.fullPausedAt >= 0L ? this.fullPausedAt : this.clock();
        return Math.max(0L, end - this.fullStart - this.fullPausedMillis);
    }

    @Override
    public boolean fullPaused() {
        return this.full != null && this.fullPausedAt >= 0L;
    }

    @Override
    public void pause(boolean paused) {
        if (this.full == null) {
            return;
        }
        ReplayRecorder.video().pauseFull(paused);
        if (paused && this.fullPausedAt < 0L) {
            this.fullPausedAt = this.clock();
        } else if (!paused && this.fullPausedAt >= 0L) {
            this.fullPausedMillis += this.clock() - this.fullPausedAt;
            this.fullPausedAt = -1L;
            this.fullResume = true;
        }
        ReplayRecorder.notice(paused ? Lang.tr("rewind.notice.paused") : Lang.tr("rewind.notice.resumed"), "", true);
    }

    @Override
    public boolean marker() {
        if (!this.inWorld()) {
            return false;
        }
        this.markers.add(this.clock());
        ReplayRecorder.video().marker();
        while (this.markers.size() > 200) {
            this.markers.remove(0);
        }
        ReplayRecorder.notice(Lang.tr("rewind.notice.marker"), "", true);
        return true;
    }

    static void notice(String title, String detail, boolean positive) {
        if (HudHooks.hud() != null) {
            HudHooks.hud().feed().post(57633, title, detail, positive);
        }
    }

    static final class ChunkEntry {
        volatile byte[] base;
        final ArrayList<byte[]> updates = new ArrayList();
        int updateBytes;

        ChunkEntry() {
        }
    }
}

