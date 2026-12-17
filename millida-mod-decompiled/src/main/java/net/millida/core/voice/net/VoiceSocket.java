/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.net;

import java.io.Closeable;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.net.SocketTimeoutException;

public interface VoiceSocket
extends Closeable {
    public static final Factory UDP = new Factory(){

        @Override
        public VoiceSocket open(InetSocketAddress remote, int localPort) throws IOException {
            return new Udp(remote, localPort);
        }
    };

    public void send(byte[] var1) throws IOException;

    public int receive(byte[] var1, int var2) throws IOException;

    public int localPort();

    @Override
    public void close();

    public static interface Factory {
        public VoiceSocket open(InetSocketAddress var1, int var2) throws IOException;
    }

    public static final class Udp
    implements VoiceSocket {
        private final DatagramSocket socket;

        Udp(InetSocketAddress remote, int localPort) throws IOException {
            this.socket = Udp.bind(localPort);
            try {
                this.socket.connect(remote);
            }
            catch (SocketException refused) {
                this.socket.close();
                throw refused;
            }
            catch (RuntimeException refused) {
                this.socket.close();
                throw refused;
            }
        }

        private static DatagramSocket bind(int localPort) throws SocketException {
            if (localPort > 0 && localPort <= 65535) {
                try {
                    return new DatagramSocket(localPort);
                }
                catch (SocketException busy) {
                    return new DatagramSocket();
                }
            }
            return new DatagramSocket();
        }

        @Override
        public void send(byte[] datagram) throws IOException {
            this.socket.send(new DatagramPacket(datagram, datagram.length));
        }

        @Override
        public int receive(byte[] buffer, int timeoutMillis) throws IOException {
            this.socket.setSoTimeout(Math.max(1, timeoutMillis));
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            try {
                this.socket.receive(packet);
                return packet.getLength();
            }
            catch (SocketTimeoutException quiet) {
                return -1;
            }
        }

        @Override
        public int localPort() {
            return this.socket.getLocalPort();
        }

        @Override
        public void close() {
            this.socket.close();
        }
    }
}

