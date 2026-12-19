/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  io.netty.buffer.Unpooled
 *  io.netty.channel.ChannelDuplexHandler
 *  io.netty.channel.ChannelHandler
 *  io.netty.channel.ChannelHandlerContext
 *  io.netty.channel.ChannelOutboundHandlerAdapter
 *  io.netty.channel.ChannelPromise
 *  io.netty.channel.embedded.EmbeddedChannel
 *  io.netty.util.ReferenceCountUtil
 *  net.minecraft.class_10265
 *  net.minecraft.class_10266
 *  net.minecraft.class_10268
 *  net.minecraft.class_10269
 *  net.minecraft.class_1041
 *  net.minecraft.class_10614
 *  net.minecraft.class_11173
 *  net.minecraft.class_11406
 *  net.minecraft.class_11407
 *  net.minecraft.class_11653
 *  net.minecraft.class_11751
 *  net.minecraft.class_11982
 *  net.minecraft.class_11983
 *  net.minecraft.class_11984
 *  net.minecraft.class_11985
 *  net.minecraft.class_11986
 *  net.minecraft.class_1297
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_156
 *  net.minecraft.class_1799
 *  net.minecraft.class_1934
 *  net.minecraft.class_243
 *  net.minecraft.class_2535
 *  net.minecraft.class_2547
 *  net.minecraft.class_2561
 *  net.minecraft.class_2596
 *  net.minecraft.class_2598
 *  net.minecraft.class_2617
 *  net.minecraft.class_2639
 *  net.minecraft.class_2641
 *  net.minecraft.class_2645
 *  net.minecraft.class_2648
 *  net.minecraft.class_2649
 *  net.minecraft.class_2651
 *  net.minecraft.class_2653
 *  net.minecraft.class_2656
 *  net.minecraft.class_2658
 *  net.minecraft.class_266
 *  net.minecraft.class_2661
 *  net.minecraft.class_2664
 *  net.minecraft.class_2668
 *  net.minecraft.class_2668$class_5402
 *  net.minecraft.class_2670
 *  net.minecraft.class_2678
 *  net.minecraft.class_268
 *  net.minecraft.class_269
 *  net.minecraft.class_2692
 *  net.minecraft.class_2693
 *  net.minecraft.class_2695
 *  net.minecraft.class_2696
 *  net.minecraft.class_2707
 *  net.minecraft.class_2708
 *  net.minecraft.class_2720
 *  net.minecraft.class_2724
 *  net.minecraft.class_2729
 *  net.minecraft.class_2734
 *  net.minecraft.class_2735
 *  net.minecraft.class_2748
 *  net.minecraft.class_2749
 *  net.minecraft.class_2774
 *  net.minecraft.class_2779
 *  net.minecraft.class_2788
 *  net.minecraft.class_2923
 *  net.minecraft.class_2987
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_315
 *  net.minecraft.class_3532
 *  net.minecraft.class_3675
 *  net.minecraft.class_3895
 *  net.minecraft.class_3943
 *  net.minecraft.class_3944
 *  net.minecraft.class_3966
 *  net.minecraft.class_4050
 *  net.minecraft.class_424
 *  net.minecraft.class_437
 *  net.minecraft.class_442
 *  net.minecraft.class_4463
 *  net.minecraft.class_5498
 *  net.minecraft.class_5890
 *  net.minecraft.class_5891
 *  net.minecraft.class_5892
 *  net.minecraft.class_634
 *  net.minecraft.class_6373
 *  net.minecraft.class_638
 *  net.minecraft.class_742
 *  net.minecraft.class_7438
 *  net.minecraft.class_744
 *  net.minecraft.class_746
 *  net.minecraft.class_7495
 *  net.minecraft.class_7597
 *  net.minecraft.class_7617
 *  net.minecraft.class_7701
 *  net.minecraft.class_7756
 *  net.minecraft.class_7965
 *  net.minecraft.class_7975
 *  net.minecraft.class_8042
 *  net.minecraft.class_8588
 *  net.minecraft.class_8589
 *  net.minecraft.class_8674
 *  net.minecraft.class_8675
 *  net.minecraft.class_8685
 *  net.minecraft.class_8738
 *  net.minecraft.class_8739
 *  net.minecraft.class_8913
 *  net.minecraft.class_8914
 *  net.minecraft.class_8921
 *  net.minecraft.class_9053
 *  net.minecraft.class_9088
 *  net.minecraft.class_9130$class_9131
 *  net.minecraft.class_9130$class_9133
 *  net.minecraft.class_9150
 *  net.minecraft.class_9151
 *  net.minecraft.class_9157
 *  net.minecraft.class_9178
 *  net.minecraft.class_9782
 *  net.minecraft.class_9814
 *  net.minecraft.class_9815
 *  net.minecraft.class_9834
 *  net.minecraft.class_9835
 */
package net.millida.mod.rewind.replay;

import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.util.ReferenceCountUtil;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.millida.core.i18n.Lang;
import net.millida.core.rewind.MontageInbox;
import net.millida.core.rewind.replay.CameraPath;
import net.millida.core.rewind.replay.ReplayControls;
import net.millida.core.rewind.replay.ReplayFile;
import net.millida.core.rewind.replay.ReplayMeta;
import net.millida.core.rewind.replay.Replays;
import net.millida.mod.rewind.replay.ReplayExport;
import net.millida.mod.rewind.replay.ReplayRecorder;
import net.millida.mod.ui.HudScreen;
import net.minecraft.class_10265;
import net.minecraft.class_10266;
import net.minecraft.class_10268;
import net.minecraft.class_10269;
import net.minecraft.class_1041;
import net.minecraft.class_10614;
import net.minecraft.class_11173;
import net.minecraft.class_11406;
import net.minecraft.class_11407;
import net.minecraft.class_11653;
import net.minecraft.class_11751;
import net.minecraft.class_11982;
import net.minecraft.class_11983;
import net.minecraft.class_11984;
import net.minecraft.class_11985;
import net.minecraft.class_11986;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_156;
import net.minecraft.class_1799;
import net.minecraft.class_1934;
import net.minecraft.class_243;
import net.minecraft.class_2535;
import net.minecraft.class_2547;
import net.minecraft.class_2561;
import net.minecraft.class_2596;
import net.minecraft.class_2598;
import net.minecraft.class_2617;
import net.minecraft.class_2639;
import net.minecraft.class_2641;
import net.minecraft.class_2645;
import net.minecraft.class_2648;
import net.minecraft.class_2649;
import net.minecraft.class_2651;
import net.minecraft.class_2653;
import net.minecraft.class_2656;
import net.minecraft.class_2658;
import net.minecraft.class_266;
import net.minecraft.class_2661;
import net.minecraft.class_2664;
import net.minecraft.class_2668;
import net.minecraft.class_2670;
import net.minecraft.class_2678;
import net.minecraft.class_268;
import net.minecraft.class_269;
import net.minecraft.class_2692;
import net.minecraft.class_2693;
import net.minecraft.class_2695;
import net.minecraft.class_2696;
import net.minecraft.class_2707;
import net.minecraft.class_2708;
import net.minecraft.class_2720;
import net.minecraft.class_2724;
import net.minecraft.class_2729;
import net.minecraft.class_2734;
import net.minecraft.class_2735;
import net.minecraft.class_2748;
import net.minecraft.class_2749;
import net.minecraft.class_2774;
import net.minecraft.class_2779;
import net.minecraft.class_2788;
import net.minecraft.class_2923;
import net.minecraft.class_2987;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_3532;
import net.minecraft.class_3675;
import net.minecraft.class_3895;
import net.minecraft.class_3943;
import net.minecraft.class_3944;
import net.minecraft.class_3966;
import net.minecraft.class_4050;
import net.minecraft.class_424;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_4463;
import net.minecraft.class_5498;
import net.minecraft.class_5890;
import net.minecraft.class_5891;
import net.minecraft.class_5892;
import net.minecraft.class_634;
import net.minecraft.class_6373;
import net.minecraft.class_638;
import net.minecraft.class_742;
import net.minecraft.class_7438;
import net.minecraft.class_744;
import net.minecraft.class_746;
import net.minecraft.class_7495;
import net.minecraft.class_7597;
import net.minecraft.class_7617;
import net.minecraft.class_7701;
import net.minecraft.class_7756;
import net.minecraft.class_7965;
import net.minecraft.class_7975;
import net.minecraft.class_8042;
import net.minecraft.class_8588;
import net.minecraft.class_8589;
import net.minecraft.class_8674;
import net.minecraft.class_8675;
import net.minecraft.class_8685;
import net.minecraft.class_8738;
import net.minecraft.class_8739;
import net.minecraft.class_8913;
import net.minecraft.class_8914;
import net.minecraft.class_8921;
import net.minecraft.class_9053;
import net.minecraft.class_9088;
import net.minecraft.class_9130;
import net.minecraft.class_9150;
import net.minecraft.class_9151;
import net.minecraft.class_9157;
import net.minecraft.class_9178;
import net.minecraft.class_9782;
import net.minecraft.class_9814;
import net.minecraft.class_9815;
import net.minecraft.class_9834;
import net.minecraft.class_9835;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class ReplaySession
implements ReplayControls {
    static final int CAMERA_ID = -5065036;
    static final UUID CAMERA_UUID = UUID.fromString("6d696c6c-6964-4100-8000-63616d657261");
    static final long GAP_MILLIS = 1500L;
    static final long MAX_STEP_MILLIS = 250L;
    static final float[] SPEEDS = new float[]{0.25f, 0.5f, 1.0f, 2.0f, 4.0f};
    private static volatile ReplaySession current;
    private static volatile boolean opening;
    private static volatile boolean filmNext;
    final ReplayFile file;
    final ReplayMeta meta;
    private class_2535 connection;
    private EmbeddedChannel channel;
    private long time;
    private boolean playing;
    private float speed = 1.0f;
    private int segment;
    private int index;
    private long lastReal;
    private boolean resetting;
    private int camera = 0;
    private int followId = -1;
    final CameraPath path = new CameraPath();
    private boolean pathOn = true;
    private long markIn = -1L;
    private long markOut = -1L;
    private ReplayExport export;
    private boolean started;
    private int problems;
    private final boolean[] keysHeld = new boolean[8];
    private String note;
    private long noteAt;
    private boolean forMontage;
    private boolean montageStarted;
    private final class_5498 cameraBefore;
    private static long clockShift;
    private static boolean filming;
    private static long filmedAt;
    private int hiddenId = -1;
    private boolean puppet;
    private class_744 savedInput;

    private ReplaySession(ReplayFile file) {
        this.file = file;
        this.meta = file.meta;
        this.cameraBefore = class_310.method_1551().field_1690.method_31044();
        this.forMontage = filmNext;
        filmNext = false;
    }

    private void restoreView() {
        class_310.method_1551().field_1690.method_31043(this.cameraBefore);
    }

    public static boolean active() {
        return current != null || opening;
    }

    public static ReplaySession current() {
        return current;
    }

    public boolean ready() {
        return this.started;
    }

    public static boolean resetting() {
        ReplaySession session = current;
        return session != null && (session.resetting || !session.started);
    }

    public static void install() {
        Replays.viewer(new Replays.Viewer(){

            @Override
            public boolean open(File file) {
                return ReplaySession.open(file);
            }

            @Override
            public boolean active() {
                return ReplaySession.active();
            }

            @Override
            public boolean film(File file) {
                return ReplaySession.openToFilm(file);
            }
        });
    }

    public static boolean openToFilm(File file) {
        filmNext = true;
        if (ReplaySession.open(file)) {
            return true;
        }
        filmNext = false;
        return false;
    }

    static void backToMontage() {
        ReplaySession session = current;
        if (session == null || !session.forMontage) {
            return;
        }
        session.close();
        class_310.method_1551().method_1507((class_437)HudScreen.rewind());
    }

    public static boolean open(File file) {
        class_310 minecraft = class_310.method_1551();
        if (opening || file == null || !file.isFile()) {
            return false;
        }
        ReplaySession was = current;
        if (was != null) {
            was.close();
        }
        opening = true;
        if (minecraft.field_1687 != null) {
            minecraft.method_73360((class_2561)class_2561.method_43471((String)"menu.disconnect"));
        }
        minecraft.method_1507((class_437)new class_424((class_2561)class_2561.method_43470((String)Lang.tr("replay.opening"))));
        Thread loader = new Thread(() -> {
            try {
                ReplayFile read = ReplayFile.load(file);
                minecraft.execute(() -> ReplaySession.start(read));
            }
            catch (Throwable failed) {
                minecraft.execute(() -> {
                    opening = false;
                    boolean montage = filmNext;
                    filmNext = false;
                    if (montage) {
                        MontageInbox.back();
                    }
                    minecraft.method_1507((class_437)(montage ? HudScreen.rewind() : new class_442()));
                    ReplayRecorder.notice(Lang.tr("replay.notice.broken"), String.valueOf(failed.getMessage()), false);
                });
            }
        }, "millida-replay-load");
        loader.setDaemon(true);
        loader.start();
        return true;
    }

    private static void start(ReplayFile read) {
        ReplaySession session;
        class_310 minecraft = class_310.method_1551();
        current = session = new ReplaySession(read);
        opening = false;
        try {
            session.boot();
        }
        catch (Throwable failed) {
            failed.printStackTrace();
            session.close();
            ReplayRecorder.notice(Lang.tr("replay.notice.broken"), String.valueOf(failed.getMessage()), false);
            minecraft.method_1507((class_437)new class_442());
        }
    }

    private void boot() throws Exception {
        class_310 minecraft = class_310.method_1551();
        this.connection = new class_2535(class_2598.field_11942);
        this.channel = new EmbeddedChannel(false, false, new ChannelHandler[0]);
        this.channel.pipeline().addLast("millida_sink", (ChannelHandler)new Sink()).addLast("inbound_config", (ChannelHandler)new class_9130.class_9131()).addLast("outbound_config", (ChannelHandler)new class_9130.class_9133()).addLast("millida_replay", (ChannelHandler)new Feed()).addLast("packet_handler", (ChannelHandler)this.connection);
        this.channel.register();
        GameProfile profile = new GameProfile(CAMERA_UUID, "Camera");
        class_8675 cookie = new class_8675(new class_11653(), profile, new class_7975(class_7965.field_41434, false, null, null), class_7756.method_45738().method_45926(), class_7701.field_40183, null, null, (class_437)new class_442(), new HashMap(), null, Map.of(), class_9782.field_51977, new HashMap(), true);
        this.connection.method_56330(class_9157.field_48699, new class_8674(minecraft, this.connection, cookie));
        this.connection.method_56329(class_9157.field_48698);
        for (byte[] packet : this.file.config) {
            this.feed(packet);
        }
        if (!(this.connection.method_10744() instanceof class_634)) {
            throw new IllegalStateException("the replay has no world settings");
        }
        this.reset(this.file.snapshotBefore(this.meta.start));
        this.feedTo(this.meta.start);
        this.time = Math.max(this.time, this.meta.start);
        this.started = true;
        this.placeCamera();
        this.playing = true;
        this.lastReal = class_156.method_658();
        minecraft.method_1507(null);
    }

    public void close() {
        class_310 minecraft = class_310.method_1551();
        this.endExportAndMontage();
        ReplaySession was = current;
        try {
            if (minecraft.method_1562() != null && minecraft.method_1562().method_48296() == this.connection) {
                minecraft.method_76795((class_437)new class_442(), false);
            }
        }
        finally {
            if (was == this) {
                current = null;
            }
            if (this.channel != null) {
                this.channel.close();
            }
            this.restoreView();
        }
    }

    private void endExportAndMontage() {
        if (this.export != null) {
            this.export.cancel();
            this.export = null;
        }
        if (this.forMontage) {
            this.forMontage = false;
            MontageInbox.back();
        }
    }

    private void feed(byte[] packet) {
        this.channel.writeInbound(new Object[]{Unpooled.wrappedBuffer((byte[])packet)});
    }

    private void feedTo(long to) {
        while (this.segment < this.file.segments.size()) {
            ReplayFile.Segment open = this.file.segments.get(this.segment);
            while (this.index < open.times.length && open.times[this.index] <= to) {
                this.feed(open.packets[this.index]);
                ++this.index;
            }
            if (this.index < open.times.length || this.segment + 1 >= this.file.segments.size()) {
                return;
            }
            ReplayFile.Segment next = this.file.segments.get(this.segment + 1);
            if (next.start > to) {
                return;
            }
            if (next.start > open.end + 1500L && next.snapshot != null) {
                this.reset(this.segment + 1);
                continue;
            }
            ++this.segment;
            this.index = 0;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void reset(int number) {
        class_310 minecraft = class_310.method_1551();
        ReplayFile.Segment from = this.file.segments.get(number);
        if (from.snapshot == null) {
            throw new IllegalStateException("no snapshot in stretch " + number);
        }
        class_746 player = minecraft.field_1724;
        class_243 position = player == null ? null : player.method_73189();
        float yaw = player == null ? 0.0f : player.method_36454();
        float pitch = player == null ? 0.0f : player.method_36455();
        this.resetting = true;
        try {
            class_634 listener = minecraft.method_1562();
            if (listener != null) {
                class_269 board = listener.method_55823();
                for (Object objectiveIter : new ArrayList(board.method_1151())) {
                    class_266 objective = (class_266)objectiveIter;
                    board.method_1194(objective);
                }
                for (Object teamIter : new ArrayList(board.method_1159())) {
                    class_268 team = (class_268)teamIter;
                    board.method_1191(team);
                }
                minecraft.field_1705.method_1740().method_1801();
                minecraft.field_1713.method_48015();
                minecraft.method_1483().method_4881();
            }
            for (byte[] packet : from.snapshot) {
                this.feed(packet);
            }
        }
        finally {
            this.resetting = false;
        }
        this.segment = number;
        this.index = 0;
        this.time = from.start;
        class_746 after = minecraft.field_1724;
        if (after != null && position != null) {
            after.method_5808(position.field_1352, position.field_1351, position.field_1350, yaw, pitch);
            after.method_22862();
        }
        this.follow();
    }

    class_2596<?> adjust(class_2596<?> packet) {
        if (packet instanceof class_8042) {
            ArrayList kept = new ArrayList();
            for (class_2596 inner : ((class_8042)packet).method_48324()) {
                class_2596<?> changed = this.adjust(inner);
                if (changed == null) continue;
                kept.add(changed);
            }
            return new class_8042(kept);
        }
        if (packet instanceof class_2678) {
            class_2678 login = (class_2678)packet;
            return new class_2678(-5065036, false, login.comp_92(), login.comp_97(), login.comp_98(), login.comp_169(), false, false, false, ReplaySession.spectator(login.comp_1727()), false);
        }
        if (packet instanceof class_2724) {
            return new class_2724(ReplaySession.spectator(((class_2724)packet).comp_1728()), (byte)3);
        }
        if (packet instanceof class_2668) {
            class_2668.class_5402 type = ((class_2668)packet).method_11491();
            if (type == class_2668.field_25648 || type == class_2668.field_25649 || type == class_2668.field_25650 || type == class_2668.field_25655 || type == class_2668.field_25656 || type == class_2668.field_46189 || type == class_2668.field_25645) {
                return null;
            }
            return packet;
        }
        if (packet instanceof class_2664) {
            class_2664 boom = (class_2664)packet;
            return new class_2664(boom.comp_2883(), boom.comp_4594(), boom.comp_4595(), Optional.empty(), boom.comp_2885(), boom.comp_2886(), boom.comp_4596());
        }
        return ReplaySession.dropped(packet) ? null : packet;
    }

    private static class_8589 spectator(class_8589 info) {
        return new class_8589(info.comp_1553(), info.comp_1554(), info.comp_1555(), class_1934.field_9219, null, info.comp_1558(), info.comp_1559(), Optional.empty(), 0, info.comp_2893());
    }

    private static boolean dropped(class_2596<?> packet) {
        return packet instanceof class_2708 || packet instanceof class_10265 || packet instanceof class_2707 || packet instanceof class_2734 || packet instanceof class_2749 || packet instanceof class_2748 || packet instanceof class_2735 || packet instanceof class_2696 || packet instanceof class_5892 || packet instanceof class_5891 || packet instanceof class_5890 || packet instanceof class_3944 || packet instanceof class_3895 || packet instanceof class_2693 || packet instanceof class_2648 || packet instanceof class_3943 || packet instanceof class_2645 || packet instanceof class_2649 || packet instanceof class_2653 || packet instanceof class_2651 || packet instanceof class_2656 || packet instanceof class_9834 || packet instanceof class_9835 || packet instanceof class_4463 || packet instanceof class_2692 || packet instanceof class_8913 || packet instanceof class_8914 || packet instanceof class_8588 || packet instanceof class_7438 || packet instanceof class_7617 || packet instanceof class_7495 || packet instanceof class_7597 || packet instanceof class_2641 || packet instanceof class_2639 || packet instanceof class_2774 || packet instanceof class_2779 || packet instanceof class_2729 || packet instanceof class_2617 || packet instanceof class_10266 || packet instanceof class_10268 || packet instanceof class_10269 || packet instanceof class_2788 || packet instanceof class_2695 || packet instanceof class_11173 || packet instanceof class_8739 || packet instanceof class_8738 || packet instanceof class_9178 || packet instanceof class_11982 || packet instanceof class_11983 || packet instanceof class_11984 || packet instanceof class_11985 || packet instanceof class_11986 || packet instanceof class_10614 || packet instanceof class_2720 || packet instanceof class_9053 || packet instanceof class_2670 || packet instanceof class_6373 || packet instanceof class_2923 || packet instanceof class_2661 || packet instanceof class_9151 || packet instanceof class_2658 || packet instanceof class_11407 || packet instanceof class_11406 || packet instanceof class_9815 || packet instanceof class_9814 || packet instanceof class_9150 || packet instanceof class_9088 || packet instanceof class_11751;
    }

    private void handle(class_2596<?> raw) {
        block4: {
            class_2596<?> packet = this.adjust(raw);
            class_2547 listener = this.connection.method_10744();
            if (packet == null || listener == null) {
                return;
            }
            try {
                ((class_2596)packet).method_65081(listener);
            }
            catch (class_2987 class_29872) {
            }
            catch (RuntimeException failed) {
                if (this.problems++ >= 20) break block4;
                System.err.println("FabiClient Replays: skipped " + packet.getClass().getSimpleName() + ": " + String.valueOf(failed));
            }
        }
    }

    public static void frame() {
        ReplaySession session = current;
        if (session == null || !session.started) {
            return;
        }
        class_310 minecraft = class_310.method_1551();
        if (minecraft.method_1562() == null || minecraft.method_1562().method_48296() != session.connection) {
            current = null;
            session.endExportAndMontage();
            if (session.channel != null) {
                session.channel.close();
            }
            session.restoreView();
            return;
        }
        try {
            session.step(minecraft);
        }
        catch (Throwable failed) {
            failed.printStackTrace();
            session.close();
            ReplayRecorder.notice(Lang.tr("replay.notice.broken"), String.valueOf(failed.getMessage()), false);
        }
    }

    private void step(class_310 minecraft) {
        class_638 level;
        class_1297 target;
        long real = this.export != null ? this.export.clock() : class_156.method_658();
        long delta = Math.max(0L, Math.min(250L, real - this.lastReal));
        if (this.export != null) {
            delta = real - this.lastReal;
        }
        this.lastReal = real;
        if (this.forMontage && !this.montageStarted && this.export == null && minecraft.field_1724 != null && minecraft.field_1687 != null) {
            this.montageStarted = true;
            this.camera(1);
            if (!this.export(minecraft.method_22683().method_4506() >= 1080 ? 1080 : 720, 30)) {
                ReplaySession.backToMontage();
                return;
            }
            delta = 0L;
        }
        if (this.export == null) {
            this.keys(minecraft);
        } else if (this.pressed(minecraft.method_22683(), 7, 256) && minecraft.method_1569()) {
            this.cancelExport();
            this.say(Lang.tr("replay.export.cancelled"));
            ReplaySession.backToMontage();
            return;
        }
        if (this.playing) {
            long stop;
            this.time += (long)Math.round((float)delta * this.speed);
            long l = stop = this.export != null ? this.export.to : this.meta.end;
            if (this.time >= stop) {
                this.time = stop;
                if (this.export == null) {
                    this.playing = false;
                }
            }
        }
        this.feedTo(this.time);
        if (this.puppet && minecraft.field_1687 != null && (target = minecraft.field_1687.method_8469(this.hiddenId)) != null) {
            this.startPuppet(target);
        }
        if ((level = minecraft.field_1687) != null) {
            class_8921 rate = level.method_54719();
            if (rate.method_54754() == this.playing) {
                rate.method_54675(!this.playing);
            }
            float tickRate = 20.0f * this.speed;
            if (Math.abs(rate.method_54748() - tickRate) > 0.01f) {
                rate.method_54671(tickRate);
            }
        }
        if (this.export != null && this.export.finishedAt(this.time)) {
            this.export.finish();
            this.export = null;
            this.playing = false;
        }
    }

    static long timerNow() {
        return class_156.method_658() + clockShift;
    }

    public static long clock(long real) {
        ReplayExport running;
        ReplaySession session = current;
        ReplayExport replayExport = running = session == null ? null : session.export;
        if (running != null) {
            filming = true;
            filmedAt = running.clock();
            return filmedAt;
        }
        if (filming) {
            filming = false;
            clockShift = filmedAt - real;
        }
        return real + clockShift;
    }

    public static void worldDrawn() {
        ReplayExport running;
        ReplayRecorder.INSTANCE.worldDrawn();
        ReplaySession session = current;
        ReplayExport replayExport = running = session == null ? null : session.export;
        if (running != null) {
            running.captured();
        }
    }

    public static void beforeRender(float partialTick) {
        ReplaySession session = current;
        if (session == null || !session.started) {
            return;
        }
        class_310 minecraft = class_310.method_1551();
        class_746 player = minecraft.field_1724;
        if (player != null && session.puppet) {
            session.wearPuppet(player, partialTick);
            return;
        }
        if (player == null || !session.pathOn || !session.path.active() || session.camera != 0) {
            return;
        }
        CameraPath.Pose pose = session.path.at(session.time);
        if (pose == null) {
            return;
        }
        player.method_5808(pose.x, pose.y, pose.z, pose.yaw, pose.pitch);
        player.method_22862();
        player.method_18799(class_243.field_1353);
        player.method_5847(pose.yaw);
    }

    private void keys(class_310 minecraft) {
        if (minecraft.field_1755 != null) {
            return;
        }
        class_1041 window = minecraft.method_22683();
        if (this.pressed(window, 0, 80)) {
            this.play(!this.playing);
        }
        if (this.pressed(window, 1, 263)) {
            this.seek(this.time - 5000L);
        }
        if (this.pressed(window, 2, 262)) {
            this.seek(this.time + 5000L);
        }
        if (this.pressed(window, 3, 265)) {
            this.stepSpeed(1);
        }
        if (this.pressed(window, 4, 264)) {
            this.stepSpeed(-1);
        }
        if (this.pressed(window, 5, 75)) {
            this.addKey();
        }
        if (this.pressed(window, 6, 67)) {
            this.camera((this.camera + 1) % 3);
        }
        if (this.camera != 0 && minecraft.field_1690.field_1832.method_1434()) {
            this.camera(0);
        }
    }

    public static void swallowGameKeys() {
        class_304[] keys;
        class_315 options = class_310.method_1551().field_1690;
        for (class_304 key : keys = new class_304[]{options.field_26845, options.field_1890, options.field_1845, options.field_1822, options.field_1869, options.field_1831, options.field_1844}) {
            while (key.method_1436()) {
            }
        }
    }

    private boolean pressed(class_1041 window, int slot, int key) {
        boolean down = class_3675.method_15987((class_1041)window, (int)key);
        boolean edge = down && !this.keysHeld[slot];
        this.keysHeld[slot] = down;
        return edge;
    }

    private void stepSpeed(int direction) {
        int at = 2;
        for (int i = 0; i < SPEEDS.length; ++i) {
            if (!(Math.abs(SPEEDS[i] - this.speed) < 0.01f)) continue;
            at = i;
        }
        this.speed(SPEEDS[Math.max(0, Math.min(SPEEDS.length - 1, at + direction))]);
    }

    public static boolean attack() {
        ReplaySession session = current;
        if (session == null) {
            return false;
        }
        class_310 minecraft = class_310.method_1551();
        if (minecraft.field_1765 instanceof class_3966) {
            class_1297 target = ((class_3966)minecraft.field_1765).method_17782();
            session.followId = target.method_5628();
            session.camera(1);
        }
        return true;
    }

    private void placeCamera() {
        class_310 minecraft = class_310.method_1551();
        class_746 player = minecraft.field_1724;
        if (player == null || minecraft.field_1687 == null) {
            return;
        }
        class_1297 target = minecraft.field_1687.method_8469(this.meta.entity);
        if (target == null) {
            return;
        }
        class_243 eyes = target.method_33571();
        class_243 look = class_243.method_1030((float)0.0f, (float)target.method_36454());
        class_243 at = eyes.method_1020(look.method_1021(3.2)).method_1031(0.0, 1.2, 0.0);
        class_243 to = eyes.method_1020(at);
        float yaw = (float)Math.toDegrees(Math.atan2(-to.field_1352, to.field_1350));
        float pitch = (float)(-Math.toDegrees(Math.atan2(to.field_1351, Math.sqrt(to.field_1352 * to.field_1352 + to.field_1350 * to.field_1350))));
        player.method_5808(at.field_1352, at.field_1351, at.field_1350, yaw, pitch);
        player.method_22862();
        this.followId = this.meta.entity;
    }

    private void follow() {
        class_310 minecraft = class_310.method_1551();
        if (minecraft.field_1724 == null || minecraft.field_1687 == null) {
            return;
        }
        if (this.camera == 0) {
            this.stopPuppet();
            if (minecraft.method_1560() != minecraft.field_1724) {
                minecraft.method_1504((class_1297)minecraft.field_1724);
            }
            minecraft.field_1690.method_31043(class_5498.field_26664);
            return;
        }
        class_1297 target = minecraft.field_1687.method_8469(this.followId != -1 ? this.followId : this.meta.entity);
        if (target == null) {
            target = minecraft.field_1687.method_8469(this.meta.entity);
        }
        if (target == null) {
            this.stopPuppet();
            minecraft.method_1504((class_1297)minecraft.field_1724);
            return;
        }
        if (this.camera == 1 && target instanceof class_742 && target != minecraft.field_1724) {
            this.startPuppet(target);
            return;
        }
        this.stopPuppet();
        minecraft.method_1504(target);
        minecraft.field_1690.method_31043(this.camera == 1 ? class_5498.field_26664 : class_5498.field_26665);
    }

    private void startPuppet(class_1297 target) {
        class_310 minecraft = class_310.method_1551();
        class_746 player = minecraft.field_1724;
        this.hiddenId = target.method_5628();
        this.puppet = true;
        if (minecraft.field_1761.method_2920() != class_1934.field_9216) {
            minecraft.field_1761.method_2907(class_1934.field_9216);
        }
        if (!player.method_5740()) {
            player.method_5875(true);
        }
        if (player.field_3913.getClass() != class_744.class) {
            this.savedInput = player.field_3913;
            player.field_3913 = new class_744();
        }
        if (minecraft.method_1560() != player) {
            minecraft.method_1504((class_1297)player);
        }
        if (minecraft.field_1690.method_31044() != class_5498.field_26664) {
            minecraft.field_1690.method_31043(class_5498.field_26664);
        }
    }

    private void stopPuppet() {
        if (!this.puppet) {
            return;
        }
        this.puppet = false;
        this.hiddenId = -1;
        class_310 minecraft = class_310.method_1551();
        class_746 player = minecraft.field_1724;
        if (minecraft.field_1761 != null) {
            minecraft.field_1761.method_2907(class_1934.field_9219);
        }
        if (player != null) {
            player.method_5875(false);
            if (this.savedInput != null) {
                player.field_3913 = this.savedInput;
            }
            player.method_5673(class_1304.field_6173, class_1799.field_8037);
            player.method_5673(class_1304.field_6171, class_1799.field_8037);
            player.method_18380(class_4050.field_18076);
        }
        this.savedInput = null;
    }

    private void wearPuppet(class_746 player, float partialTick) {
        class_1297 found;
        class_310 minecraft = class_310.method_1551();
        class_1297 class_12972 = found = minecraft.field_1687 == null ? null : minecraft.field_1687.method_8469(this.hiddenId);
        if (!(found instanceof class_1309)) {
            return;
        }
        class_1309 target = (class_1309)found;
        class_243 at = target.method_30950(partialTick);
        float yaw = class_3532.method_17821((float)partialTick, (float)target.field_6259, (float)target.field_6241);
        float pitch = target.method_61414(partialTick);
        if (player.method_18376() != target.method_18376()) {
            player.method_18380(target.method_18376());
        }
        player.method_5808(at.field_1352, at.field_1351, at.field_1350, yaw, pitch);
        player.method_22862();
        player.method_18799(class_243.field_1353);
        player.method_5847(yaw);
        player.field_6259 = yaw;
        player.method_5636(yaw);
        player.field_3916 = pitch;
        player.field_3914 = pitch;
        player.field_3932 = yaw;
        player.field_3931 = yaw;
        player.field_6251 = target.field_6251;
        player.field_6229 = target.field_6229;
        player.field_6252 = target.field_6252;
        player.field_6279 = target.field_6279;
        player.field_6266 = target.field_6266;
        class_1799 main = target.method_6047();
        if (!class_1799.method_7973((class_1799)player.method_6047(), (class_1799)main)) {
            player.method_5673(class_1304.field_6173, main.method_7972());
        }
        class_1799 off = target.method_6079();
        if (!class_1799.method_7973((class_1799)player.method_6079(), (class_1799)off)) {
            player.method_5673(class_1304.field_6171, off.method_7972());
        }
    }

    public static boolean hidden(class_1297 entity) {
        ReplaySession session = current;
        return session != null && session.puppet && entity.method_5628() == session.hiddenId && entity != class_310.method_1551().field_1724;
    }

    public static class_8685 puppetSkin(class_1297 entity) {
        ReplaySession session = current;
        class_310 minecraft = class_310.method_1551();
        if (session == null || !session.puppet || entity != minecraft.field_1724 || minecraft.field_1687 == null) {
            return null;
        }
        class_1297 target = minecraft.field_1687.method_8469(session.hiddenId);
        return target instanceof class_742 ? ((class_742)target).method_52814() : null;
    }

    @Override
    public String title() {
        return Replays.title(this.file.file);
    }

    @Override
    public String server() {
        return this.meta.server;
    }

    @Override
    public long start() {
        return this.meta.start;
    }

    @Override
    public long end() {
        return this.meta.end;
    }

    @Override
    public long time() {
        return this.time;
    }

    @Override
    public boolean playing() {
        return this.playing;
    }

    @Override
    public void play(boolean on) {
        if (on && this.time >= this.meta.end - 50L) {
            this.seek(this.meta.start);
        }
        this.playing = on;
        this.lastReal = class_156.method_658();
    }

    @Override
    public void seek(long target) {
        long to = Math.max(this.meta.start, Math.min(this.meta.end, target));
        int nearest = this.file.snapshotBefore(to);
        if (to < this.time || nearest > this.segment && this.file.segments.get((int)nearest).start > this.time + 20000L) {
            this.reset(nearest);
        }
        this.feedTo(to);
        this.time = to;
        this.lastReal = class_156.method_658();
    }

    @Override
    public float speed() {
        return this.speed;
    }

    @Override
    public void speed(float value) {
        this.speed = Math.max(0.1f, Math.min(8.0f, value));
    }

    @Override
    public float[] speeds() {
        return (float[])SPEEDS.clone();
    }

    @Override
    public int camera() {
        return this.camera;
    }

    @Override
    public void camera(int mode) {
        this.camera = Math.max(0, Math.min(2, mode));
        if (this.camera != 0 && this.followId == -1) {
            this.followId = this.meta.entity;
        }
        this.follow();
        this.say(this.camera == 0 ? Lang.tr("replay.camera.free_note") : (this.camera == 1 ? Lang.tr("replay.camera.eyes_note") : Lang.tr("replay.camera.behind_note")));
    }

    @Override
    public String followed() {
        class_310 minecraft = class_310.method_1551();
        if (this.camera == 0 || minecraft.field_1687 == null) {
            return null;
        }
        class_1297 entity = this.puppet ? minecraft.field_1687.method_8469(this.hiddenId) : minecraft.method_1560();
        return entity == null ? null : entity.method_5477().getString();
    }

    @Override
    public List<Long> markers() {
        return Collections.unmodifiableList(this.meta.markers);
    }

    @Override
    public CameraPath path() {
        return this.path;
    }

    @Override
    public boolean pathOn() {
        return this.pathOn;
    }

    @Override
    public void pathOn(boolean on) {
        this.pathOn = on;
    }

    @Override
    public void addKey() {
        class_746 player = class_310.method_1551().field_1724;
        if (player == null) {
            return;
        }
        if (this.camera != 0) {
            this.camera(0);
        }
        this.path.put(new CameraPath.Key(this.time, player.method_23317(), player.method_23318(), player.method_23321(), player.method_36454(), player.method_36455()));
        this.say(Lang.tr("replay.path.added", this.path.size()));
    }

    @Override
    public void removeKey() {
        if (this.path.removeNear(this.time, 1500L)) {
            this.say(Lang.tr("replay.path.removed"));
        }
    }

    @Override
    public long markIn() {
        return this.markIn;
    }

    @Override
    public long markOut() {
        return this.markOut;
    }

    @Override
    public void marks(long in, long out) {
        this.markIn = in < 0L ? -1L : Math.max(this.meta.start, Math.min(this.meta.end, in));
        long l = this.markOut = out < 0L ? -1L : Math.max(this.meta.start, Math.min(this.meta.end, out));
        if (this.markIn >= 0L && this.markOut >= 0L && this.markOut < this.markIn) {
            long swap = this.markIn;
            this.markIn = this.markOut;
            this.markOut = swap;
        }
    }

    @Override
    public boolean exporting() {
        return this.export != null;
    }

    @Override
    public float exportProgress() {
        ReplayExport running = this.export;
        return running == null ? 0.0f : running.progress(this.time);
    }

    @Override
    public boolean export(int height, int fps) {
        long to;
        if (this.export != null) {
            return false;
        }
        long from = this.markIn >= 0L ? this.markIn : this.meta.start;
        long l = to = this.markOut >= 0L ? this.markOut : this.meta.end;
        if (to - from < 500L) {
            return false;
        }
        ReplayExport next = null;
        try {
            next = new ReplayExport(this, from, to, height, fps);
            this.seek(from);
            this.export = next;
            this.lastReal = next.clock();
            this.playing = true;
            class_310.method_1551().method_1507(null);
            return true;
        }
        catch (Exception failed) {
            if (next != null) {
                next.cancel();
            }
            ReplayRecorder.notice(Lang.tr("replay.export.failed"), String.valueOf(failed.getMessage()), false);
            return false;
        }
    }

    @Override
    public void cancelExport() {
        if (this.export != null) {
            this.export.cancel();
            this.export = null;
            this.playing = false;
        }
    }

    ReplayExport exportRunning() {
        return this.export;
    }

    @Override
    public void exit() {
        this.close();
    }

    @Override
    public String note(long now) {
        return this.note != null && now - this.noteAt < 2500L ? this.note : null;
    }

    void say(String text) {
        this.note = text;
        this.noteAt = System.currentTimeMillis();
    }

    private static final class Sink
    extends ChannelOutboundHandlerAdapter {
        private Sink() {
        }

        public void write(ChannelHandlerContext context, Object message, ChannelPromise promise) {
            ReferenceCountUtil.release((Object)message);
            promise.trySuccess();
        }
    }

    private final class Feed
    extends ChannelDuplexHandler {
        private Feed() {
        }

        public void channelRead(ChannelHandlerContext context, Object message) {
            if (message instanceof class_2596) {
                ReplaySession.this.handle((class_2596)message);
            } else {
                ReferenceCountUtil.release((Object)message);
            }
        }

        public void exceptionCaught(ChannelHandlerContext context, Throwable cause) {
            if (ReplaySession.this.problems++ < 20) {
                System.err.println("FabiClient Replays: unreadable packet: " + String.valueOf(cause));
            }
        }
    }
}

