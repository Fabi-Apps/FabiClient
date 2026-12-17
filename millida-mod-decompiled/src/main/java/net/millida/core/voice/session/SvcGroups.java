/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.session;

import java.util.List;
import java.util.UUID;
import net.millida.core.voice.VoiceGroup;
import net.millida.core.voice.session.SvcHandshake;
import net.millida.core.voice.wire.VoiceBuffer;
import net.millida.core.voice.wire.VoiceProtocol;

public final class SvcGroups {
    public static final String ADD = "add_group";
    public static final String REMOVE = "remove_group";
    public static final String JOINED = "joined_group";
    public static final String CREATE = "create_group";
    public static final String JOIN = "set_group";
    public static final String LEAVE = "leave_group";
    static final int MAX_NAME_CHARS = 512;
    static final int MAX_PASSWORD_CHARS = 512;

    private SvcGroups() {
    }

    public static String channel(String gameVersion, String name) {
        return SvcHandshake.namespace(gameVersion) + ":" + name;
    }

    public static VoiceGroup decodeGroup(byte[] data, VoiceProtocol protocol) {
        if (data == null || protocol == null) {
            return null;
        }
        try {
            VoiceBuffer in = new VoiceBuffer(data);
            UUID id = in.readUuid();
            String name = in.readUtf(512);
            boolean password = in.readBoolean();
            boolean persistent = in.readBoolean();
            boolean hidden = protocol.groupHiddenFlag() && in.readBoolean();
            int type = in.readUnsignedByte() << 8 | in.readUnsignedByte();
            if (in.readable() != 0) {
                return null;
            }
            return new VoiceGroup(id, name, password, persistent, hidden, (short)type);
        }
        catch (VoiceBuffer.Malformed broken) {
            return null;
        }
    }

    public static VoiceGroup decodeGroup(byte[] data, List<VoiceProtocol> candidates) {
        if (candidates == null) {
            return null;
        }
        for (VoiceProtocol protocol : candidates) {
            VoiceGroup group = SvcGroups.decodeGroup(data, protocol);
            if (group == null) continue;
            return group;
        }
        return null;
    }

    public static UUID decodeRemoved(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            VoiceBuffer in = new VoiceBuffer(data);
            UUID id = in.readUuid();
            return in.readable() == 0 ? id : null;
        }
        catch (VoiceBuffer.Malformed broken) {
            return null;
        }
    }

    public static Joined decodeJoined(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            VoiceBuffer in = new VoiceBuffer(data);
            UUID group = in.readBoolean() ? in.readUuid() : null;
            boolean wrong = in.readBoolean();
            return in.readable() == 0 ? new Joined(group, wrong) : null;
        }
        catch (VoiceBuffer.Malformed broken) {
            return null;
        }
    }

    public static byte[] create(String name, String password, int type) {
        String secret;
        String string = secret = password == null || password.isEmpty() ? null : password;
        if (!VoiceGroup.validName(name) || !VoiceGroup.validPassword(secret)) {
            return null;
        }
        int kind = type == 1 || type == 2 ? type : 0;
        VoiceBuffer out = new VoiceBuffer().writeUtf(name, 512).writeBoolean(secret != null);
        if (secret != null) {
            out.writeUtf(secret, 512);
        }
        return out.writeByte(kind >> 8).writeByte(kind).toBytes();
    }

    public static byte[] join(UUID group, String password) {
        String secret;
        String string = secret = password == null || password.isEmpty() ? null : password;
        if (group == null || secret != null && secret.length() > 512) {
            return null;
        }
        VoiceBuffer out = new VoiceBuffer().writeUuid(group).writeBoolean(secret != null);
        if (secret != null) {
            out.writeUtf(secret, 512);
        }
        return out.toBytes();
    }

    public static byte[] leave() {
        return new byte[0];
    }

    public static final class Joined {
        public final UUID group;
        public final boolean wrongPassword;

        Joined(UUID group, boolean wrongPassword) {
            this.group = group;
            this.wrongPassword = wrongPassword;
        }
    }
}

