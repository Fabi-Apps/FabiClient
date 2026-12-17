/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.wire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import net.millida.core.voice.wire.VoiceBuffer;
import net.millida.core.voice.wire.VoiceProtocol;

public abstract class VoicePacket {
    public static final int MIC = 1;
    public static final int PLAYER_SOUND = 2;
    public static final int GROUP_SOUND = 3;
    public static final int LOCATION_SOUND = 4;
    public static final int AUTHENTICATE = 5;
    public static final int AUTHENTICATE_ACK = 6;
    public static final int PING = 7;
    public static final int KEEP_ALIVE = 8;
    public static final int CONNECTION_CHECK = 9;
    public static final int CONNECTION_CHECK_ACK = 10;
    public static final int POSITION = 64;
    public static final int ROSTER = 65;
    public static final int COOKIE = 66;
    public static final int COOKIE_ECHO = 67;
    public static final int MAX_OPUS_BYTES = 1275;
    public static final int MAX_CATEGORY_CHARS = 16;
    public static final int MAX_DIMENSION_CHARS = 256;
    public static final int MAX_ROSTER = 4096;
    private static final int WHISPER_FLAG = 1;
    private static final int CATEGORY_FLAG = 2;

    public abstract int type();

    abstract void writeBody(VoiceBuffer var1, VoiceProtocol var2);

    public final byte[] encode(VoiceProtocol protocol) {
        VoiceBuffer out = new VoiceBuffer();
        out.writeByte(this.type());
        this.writeBody(out, protocol);
        return out.toBytes();
    }

    public static VoicePacket decode(byte[] plain, VoiceProtocol protocol) {
        VoiceBuffer in = new VoiceBuffer(plain);
        int type = in.readUnsignedByte();
        switch (type) {
            case 1: {
                return Mic.read(in);
            }
            case 2: {
                return PlayerSound.read(in, protocol);
            }
            case 3: {
                return GroupSound.read(in, protocol);
            }
            case 4: {
                return LocationSound.read(in, protocol);
            }
            case 5: {
                return Authenticate.read(in, protocol);
            }
            case 6: {
                return new Empty(6);
            }
            case 7: {
                return Ping.read(in);
            }
            case 8: {
                return new Empty(8);
            }
            case 9: {
                return new Empty(9);
            }
            case 10: {
                return new Empty(10);
            }
            case 64: {
                return Position.read(in);
            }
            case 65: {
                return Roster.read(in);
            }
            case 66: 
            case 67: {
                return Cookie.read(type, in);
            }
        }
        return null;
    }

    public static final class Mic
    extends VoicePacket {
        public final byte[] opus;
        public final long sequence;
        public final boolean whispering;

        public Mic(byte[] opus, long sequence, boolean whispering) {
            this.opus = opus;
            this.sequence = sequence;
            this.whispering = whispering;
        }

        @Override
        public int type() {
            return 1;
        }

        @Override
        void writeBody(VoiceBuffer out, VoiceProtocol protocol) {
            out.writeByteArray(this.opus);
            out.writeLong(this.sequence);
            out.writeBoolean(this.whispering);
        }

        static Mic read(VoiceBuffer in) {
            byte[] opus = in.readByteArray(1275);
            long sequence = in.readLong();
            return new Mic(opus, sequence, in.readBoolean());
        }
    }

    public static final class PlayerSound
    extends Sound {
        public final boolean whispering;
        public final float distance;

        public PlayerSound(UUID channel, UUID sender, byte[] opus, long sequence, boolean whispering, float distance, String category) {
            super(channel, sender, opus, sequence, category);
            this.whispering = whispering;
            this.distance = distance;
        }

        @Override
        public int type() {
            return 2;
        }

        @Override
        void writeBody(VoiceBuffer out, VoiceProtocol protocol) {
            this.writeIds(out, protocol);
            out.writeByteArray(this.opus);
            out.writeLong(this.sequence);
            out.writeFloat(this.distance);
            PlayerSound.writeFlags(out, this.whispering, this.category);
        }

        static PlayerSound read(VoiceBuffer in, VoiceProtocol protocol) {
            UUID[] ids = PlayerSound.readIds(in, protocol);
            byte[] opus = in.readByteArray(1275);
            long sequence = in.readLong();
            float distance = in.readFloat();
            int flags = in.readUnsignedByte();
            return new PlayerSound(ids[0], ids[1], opus, sequence, (flags & 1) != 0, distance, PlayerSound.readCategory(in, flags));
        }
    }

    public static final class GroupSound
    extends Sound {
        public GroupSound(UUID channel, UUID sender, byte[] opus, long sequence, String category) {
            super(channel, sender, opus, sequence, category);
        }

        @Override
        public int type() {
            return 3;
        }

        @Override
        void writeBody(VoiceBuffer out, VoiceProtocol protocol) {
            this.writeIds(out, protocol);
            out.writeByteArray(this.opus);
            out.writeLong(this.sequence);
            GroupSound.writeFlags(out, false, this.category);
        }

        static GroupSound read(VoiceBuffer in, VoiceProtocol protocol) {
            UUID[] ids = GroupSound.readIds(in, protocol);
            byte[] opus = in.readByteArray(1275);
            long sequence = in.readLong();
            int flags = in.readUnsignedByte();
            return new GroupSound(ids[0], ids[1], opus, sequence, GroupSound.readCategory(in, flags));
        }
    }

    public static final class LocationSound
    extends Sound {
        public final double x;
        public final double y;
        public final double z;
        public final float distance;

        public LocationSound(UUID channel, UUID sender, double x, double y, double z, byte[] opus, long sequence, float distance, String category) {
            super(channel, sender, opus, sequence, category);
            this.x = x;
            this.y = y;
            this.z = z;
            this.distance = distance;
        }

        @Override
        public int type() {
            return 4;
        }

        @Override
        void writeBody(VoiceBuffer out, VoiceProtocol protocol) {
            this.writeIds(out, protocol);
            out.writeDouble(this.x);
            out.writeDouble(this.y);
            out.writeDouble(this.z);
            out.writeByteArray(this.opus);
            out.writeLong(this.sequence);
            out.writeFloat(this.distance);
            LocationSound.writeFlags(out, false, this.category);
        }

        static LocationSound read(VoiceBuffer in, VoiceProtocol protocol) {
            UUID[] ids = LocationSound.readIds(in, protocol);
            double x = in.readDouble();
            double y = in.readDouble();
            double z = in.readDouble();
            byte[] opus = in.readByteArray(1275);
            long sequence = in.readLong();
            float distance = in.readFloat();
            int flags = in.readUnsignedByte();
            return new LocationSound(ids[0], ids[1], x, y, z, opus, sequence, distance, LocationSound.readCategory(in, flags));
        }
    }

    public static final class Authenticate
    extends VoicePacket {
        public final UUID player;
        public final byte[] secret;

        public Authenticate(UUID player, byte[] secret) {
            this.player = player;
            this.secret = secret;
        }

        @Override
        public int type() {
            return 5;
        }

        @Override
        void writeBody(VoiceBuffer out, VoiceProtocol protocol) {
            out.writeUuid(this.player);
            out.writeBytes(this.secret);
        }

        static Authenticate read(VoiceBuffer in, VoiceProtocol protocol) {
            UUID player = in.readUuid();
            return new Authenticate(player, in.readBytes(protocol.secretBytes()));
        }
    }

    public static final class Empty
    extends VoicePacket {
        private final int type;

        public Empty(int type) {
            this.type = type;
        }

        @Override
        public int type() {
            return this.type;
        }

        @Override
        void writeBody(VoiceBuffer out, VoiceProtocol protocol) {
        }
    }

    public static final class Ping
    extends VoicePacket {
        public final UUID id;
        public final long timestamp;

        public Ping(UUID id, long timestamp) {
            this.id = id;
            this.timestamp = timestamp;
        }

        @Override
        public int type() {
            return 7;
        }

        @Override
        void writeBody(VoiceBuffer out, VoiceProtocol protocol) {
            out.writeUuid(this.id);
            out.writeLong(this.timestamp);
        }

        static Ping read(VoiceBuffer in) {
            UUID id = in.readUuid();
            return new Ping(id, in.readLong());
        }
    }

    public static final class Position
    extends VoicePacket {
        public static final int FLAG_DISABLED = 1;
        public final String dimension;
        public final double x;
        public final double y;
        public final double z;
        public final int flags;

        public Position(String dimension, double x, double y, double z, int flags) {
            this.dimension = dimension;
            this.x = x;
            this.y = y;
            this.z = z;
            this.flags = flags;
        }

        public boolean disabled() {
            return (this.flags & 1) != 0;
        }

        @Override
        public int type() {
            return 64;
        }

        @Override
        void writeBody(VoiceBuffer out, VoiceProtocol protocol) {
            out.writeUtf(this.dimension, 256);
            out.writeDouble(this.x);
            out.writeDouble(this.y);
            out.writeDouble(this.z);
            out.writeByte(this.flags);
        }

        static Position read(VoiceBuffer in) {
            String dimension = in.readUtf(256);
            double x = in.readDouble();
            double y = in.readDouble();
            double z = in.readDouble();
            int flags = in.readable() > 0 ? in.readUnsignedByte() : 0;
            return new Position(dimension, x, y, z, flags);
        }
    }

    public static final class Roster
    extends VoicePacket {
        public final List<Entry> entries;

        public Roster(List<Entry> entries) {
            this.entries = Collections.unmodifiableList(new ArrayList<Entry>(entries));
        }

        @Override
        public int type() {
            return 65;
        }

        @Override
        void writeBody(VoiceBuffer out, VoiceProtocol protocol) {
            out.writeVarInt(this.entries.size());
            for (Entry entry : this.entries) {
                out.writeUuid(entry.player);
                out.writeBoolean(entry.disabled);
            }
        }

        static Roster read(VoiceBuffer in) {
            int count = in.readVarInt();
            if (count < 0 || count > 4096) {
                throw new VoiceBuffer.Malformed("roster of " + count);
            }
            ArrayList<Entry> entries = new ArrayList<Entry>(count);
            for (int i = 0; i < count; ++i) {
                UUID player = in.readUuid();
                entries.add(new Entry(player, in.readBoolean()));
            }
            return new Roster(entries);
        }

        public static final class Entry {
            public final UUID player;
            public final boolean disabled;

            public Entry(UUID player, boolean disabled) {
                this.player = player;
                this.disabled = disabled;
            }
        }
    }

    public static final class Cookie
    extends VoicePacket {
        public static final int BYTES = 8;
        private final int type;
        private final byte[] value;

        public Cookie(int type, byte[] value) {
            if (type != 66 && type != 67) {
                throw new IllegalArgumentException("not a cookie type: " + type);
            }
            if (value == null || value.length != 8) {
                throw new IllegalArgumentException("a cookie is 8 bytes");
            }
            this.type = type;
            this.value = (byte[])value.clone();
        }

        public byte[] value() {
            return (byte[])this.value.clone();
        }

        @Override
        public int type() {
            return this.type;
        }

        @Override
        void writeBody(VoiceBuffer out, VoiceProtocol protocol) {
            out.writeBytes(this.value);
        }

        static Cookie read(int type, VoiceBuffer in) {
            byte[] value = in.readBytes(8);
            if (in.readable() != 0) {
                throw new VoiceBuffer.Malformed("cookie longer than 8");
            }
            return new Cookie(type, value);
        }
    }

    public static abstract class Sound
    extends VoicePacket {
        public final UUID channel;
        public final UUID sender;
        public final byte[] opus;
        public final long sequence;
        public final String category;

        Sound(UUID channel, UUID sender, byte[] opus, long sequence, String category) {
            this.channel = channel;
            this.sender = sender;
            this.opus = opus;
            this.sequence = sequence;
            this.category = category;
        }

        public boolean endOfStream() {
            return this.opus.length == 0;
        }

        void writeIds(VoiceBuffer out, VoiceProtocol protocol) {
            if (protocol.soundChannel()) {
                out.writeUuid(this.channel);
            }
            out.writeUuid(this.sender);
        }

        static UUID[] readIds(VoiceBuffer in, VoiceProtocol protocol) {
            UUID channel = protocol.soundChannel() ? in.readUuid() : null;
            UUID sender = in.readUuid();
            return new UUID[]{channel == null ? sender : channel, sender};
        }

        static void writeFlags(VoiceBuffer out, boolean whispering, String category) {
            int flags = (whispering ? 1 : 0) | (category != null ? 2 : 0);
            out.writeByte(flags);
            if (category != null) {
                out.writeUtf(category, 16);
            }
        }

        static String readCategory(VoiceBuffer in, int flags) {
            return (flags & 2) != 0 ? in.readUtf(16) : null;
        }
    }
}

