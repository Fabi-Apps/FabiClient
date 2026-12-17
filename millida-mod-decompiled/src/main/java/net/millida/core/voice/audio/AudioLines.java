/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.audio;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import javax.sound.sampled.TargetDataLine;
import net.millida.core.voice.audio.AudioDevices;

public interface AudioLines {
    public static final AudioLines SYSTEM = new AudioLines(){

        @Override
        public Input openInput(String device) throws LineUnavailableException {
            final TargetDataLine line = AudioDevices.openInput(device);
            return new Input(){

                @Override
                public int read(byte[] buffer, int offset, int length) {
                    return line.read(buffer, offset, length);
                }

                @Override
                public void close() {
                    line.close();
                }
            };
        }

        @Override
        public Output openOutput(String device) throws LineUnavailableException {
            final SourceDataLine line = AudioDevices.openOutput(device);
            return new Output(){

                @Override
                public int write(byte[] buffer, int offset, int length) {
                    return line.write(buffer, offset, length);
                }

                @Override
                public void close() {
                    line.close();
                }
            };
        }
    };

    public Input openInput(String var1) throws LineUnavailableException;

    public Output openOutput(String var1) throws LineUnavailableException;

    public static interface Output {
        public int write(byte[] var1, int var2, int var3);

        public void close();
    }

    public static interface Input {
        public int read(byte[] var1, int var2, int var3);

        public void close();
    }
}

