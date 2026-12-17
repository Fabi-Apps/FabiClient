/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.net;

import net.millida.core.voice.net.VoiceConnection;
import net.millida.core.voice.net.VoiceSocket;
import net.millida.core.voice.session.VoiceSession;
import net.millida.core.voice.wire.VoicePacket;
import net.millida.core.voice.wire.VoiceProtocol;

public interface VoiceLink {
    public static final Factory UDP = new Factory(){

        @Override
        public VoiceLink open(VoiceSession session, Listener listener) {
            return this.open(session, listener, 0);
        }

        @Override
        public VoiceLink open(VoiceSession session, Listener listener, int localPort) {
            VoiceConnection connection = new VoiceConnection(session, VoiceSocket.UDP, listener, localPort);
            connection.start();
            return connection;
        }
    };

    public boolean send(VoicePacket var1);

    public boolean ready();

    public void renew(VoiceSession var1);

    public long roundTripMillis();

    public void close();

    default public int localPort() {
        return 0;
    }

    default public VoiceProtocol protocol() {
        return null;
    }

    public static interface Factory {
        public VoiceLink open(VoiceSession var1, Listener var2);

        default public VoiceLink open(VoiceSession session, Listener listener, int localPort) {
            return this.open(session, listener);
        }
    }

    public static interface Listener {
        public void connected(VoiceLink var1);

        public void sound(VoiceLink var1, VoicePacket.Sound var2);

        public void roster(VoiceLink var1, VoicePacket.Roster var2);

        public void lost(VoiceLink var1, String var2);
    }
}

