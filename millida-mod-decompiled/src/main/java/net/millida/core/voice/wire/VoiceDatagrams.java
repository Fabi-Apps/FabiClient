/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.wire;

import java.security.GeneralSecurityException;
import java.util.UUID;
import net.millida.core.voice.wire.VoiceBuffer;
import net.millida.core.voice.wire.VoiceCipher;
import net.millida.core.voice.wire.VoicePacket;
import net.millida.core.voice.wire.VoiceProtocol;

public final class VoiceDatagrams {
    public static final int MAGIC = 255;
    public static final int TICKET_MAGIC = 254;
    public static final int MAX_PAYLOAD = 2048;
    public static final int MAX_TICKET = 1024;
    public static final int RECEIVE_BUFFER = 4096;

    private VoiceDatagrams() {
    }

    public static byte[] client(UUID player, VoicePacket packet, VoiceProtocol protocol, VoiceCipher cipher) throws GeneralSecurityException {
        return new VoiceBuffer().writeByte(255).writeUuid(player).writeByteArray(cipher.encrypt(packet.encode(protocol))).toBytes();
    }

    public static byte[] server(VoicePacket packet, VoiceProtocol protocol, VoiceCipher cipher) throws GeneralSecurityException {
        return new VoiceBuffer().writeByte(255).writeByteArray(cipher.encrypt(packet.encode(protocol))).toBytes();
    }

    public static byte[] ticket(byte[] ticket) {
        if (ticket == null || ticket.length == 0 || ticket.length > 1024) {
            throw new IllegalArgumentException("ticket must be 1..1024 bytes");
        }
        return new VoiceBuffer().writeByte(254).writeBytes(ticket).toBytes();
    }

    public static VoicePacket fromServer(byte[] data, int length, VoiceProtocol protocol, VoiceCipher cipher) {
        try {
            VoiceBuffer in = new VoiceBuffer(data, 0, length);
            if (in.readUnsignedByte() != 255) {
                return null;
            }
            byte[] sealed = in.readByteArray(2048);
            return VoicePacket.decode(cipher.decrypt(sealed), protocol);
        }
        catch (VoiceBuffer.Malformed broken) {
            return null;
        }
        catch (GeneralSecurityException foreign) {
            return null;
        }
    }

    public static ClientFrame fromClient(byte[] data, int length, VoiceProtocol protocol, VoiceCipher cipher) {
        try {
            VoiceBuffer in = new VoiceBuffer(data, 0, length);
            if (in.readUnsignedByte() != 255) {
                return null;
            }
            UUID player = in.readUuid();
            byte[] sealed = in.readByteArray(2048);
            return new ClientFrame(player, VoicePacket.decode(cipher.decrypt(sealed), protocol));
        }
        catch (VoiceBuffer.Malformed broken) {
            return null;
        }
        catch (GeneralSecurityException foreign) {
            return null;
        }
    }

    public static final class ClientFrame {
        public final UUID player;
        public final VoicePacket packet;

        ClientFrame(UUID player, VoicePacket packet) {
            this.player = player;
            this.packet = packet;
        }
    }
}

