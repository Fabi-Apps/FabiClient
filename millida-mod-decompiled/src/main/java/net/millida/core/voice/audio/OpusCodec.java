/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.audio;

import net.millida.vendor.concentus.OpusApplication;
import net.millida.vendor.concentus.OpusDecoder;
import net.millida.vendor.concentus.OpusEncoder;
import net.millida.vendor.concentus.OpusException;

public final class OpusCodec {
    public static final int SAMPLE_RATE = 48000;
    public static final int FRAME_SAMPLES = 960;
    public static final int MAX_PAYLOAD = 1275;

    private OpusCodec() {
    }

    static OpusApplication application(int codec) {
        if (codec == 1) {
            return OpusApplication.OPUS_APPLICATION_AUDIO;
        }
        if (codec == 2) {
            return OpusApplication.OPUS_APPLICATION_RESTRICTED_LOWDELAY;
        }
        return OpusApplication.OPUS_APPLICATION_VOIP;
    }

    public static final class Decoder {
        private final OpusDecoder decoder;

        public Decoder() {
            try {
                this.decoder = new OpusDecoder(48000, 1);
            }
            catch (OpusException impossible) {
                throw new IllegalStateException("opus decoder unavailable", impossible);
            }
        }

        public short[] decode(byte[] packet) {
            short[] pcm = new short[960];
            try {
                if (packet == null || packet.length == 0) {
                    this.decoder.decode(null, 0, 0, pcm, 0, 960, false);
                } else {
                    this.decoder.decode(packet, 0, packet.length, pcm, 0, 960, false);
                }
            }
            catch (OpusException broken) {
                return new short[960];
            }
            catch (RuntimeException broken) {
                return new short[960];
            }
            return pcm;
        }

        public void reset() {
            this.decoder.resetState();
        }
    }

    public static final class Encoder {
        private final OpusEncoder encoder;
        private final byte[] out;
        private final int maxBytes;

        public Encoder(int codec, int maxBytes) {
            this.maxBytes = Math.max(16, Math.min(1275, maxBytes));
            this.out = new byte[1275];
            try {
                this.encoder = new OpusEncoder(48000, 1, OpusCodec.application(codec));
            }
            catch (OpusException impossible) {
                throw new IllegalStateException("opus encoder unavailable", impossible);
            }
        }

        public byte[] encode(short[] pcm) {
            try {
                int length = this.encoder.encode(pcm, 0, 960, this.out, 0, this.maxBytes);
                byte[] packet = new byte[Math.max(0, length)];
                System.arraycopy(this.out, 0, packet, 0, packet.length);
                return packet;
            }
            catch (OpusException broken) {
                return null;
            }
        }

        public void reset() {
            this.encoder.resetState();
        }
    }
}

