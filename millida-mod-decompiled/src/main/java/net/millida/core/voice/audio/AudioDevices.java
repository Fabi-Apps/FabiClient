/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.audio;

import java.util.ArrayList;
import java.util.List;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.Line;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.SourceDataLine;
import javax.sound.sampled.TargetDataLine;

public final class AudioDevices {
    public static final AudioFormat CAPTURE = new AudioFormat(48000.0f, 16, 1, true, false);
    public static final AudioFormat PLAYBACK = new AudioFormat(48000.0f, 16, 2, true, false);

    private AudioDevices() {
    }

    public static List<String> inputs() {
        return AudioDevices.names(new DataLine.Info(TargetDataLine.class, CAPTURE));
    }

    public static List<String> outputs() {
        return AudioDevices.names(new DataLine.Info(SourceDataLine.class, PLAYBACK));
    }

    private static List<String> names(DataLine.Info wanted) {
        ArrayList<String> out = new ArrayList<String>();
        try {
            for (Mixer.Info info : AudioSystem.getMixerInfo()) {
                try {
                    if (!AudioSystem.getMixer(info).isLineSupported(wanted) || out.contains(info.getName())) continue;
                    out.add(info.getName());
                }
                catch (RuntimeException brokenDriver) {
                    // empty catch block
                }
            }
        }
        catch (RuntimeException noSound) {
            return out;
        }
        return out;
    }

    public static TargetDataLine openInput(String name) throws LineUnavailableException {
        DataLine.Info wanted = new DataLine.Info(TargetDataLine.class, CAPTURE);
        TargetDataLine line = (TargetDataLine)AudioDevices.lineFor(name, wanted);
        line.open(CAPTURE, 7680);
        line.start();
        return line;
    }

    public static SourceDataLine openOutput(String name) throws LineUnavailableException {
        DataLine.Info wanted = new DataLine.Info(SourceDataLine.class, PLAYBACK);
        SourceDataLine line = (SourceDataLine)AudioDevices.lineFor(name, wanted);
        line.open(PLAYBACK, 15360);
        line.start();
        return line;
    }

    private static Line lineFor(String name, DataLine.Info wanted) throws LineUnavailableException {
        if (name != null && !name.isEmpty()) {
            for (Mixer.Info info : AudioSystem.getMixerInfo()) {
                Mixer mixer;
                if (!info.getName().equals(name) || !(mixer = AudioSystem.getMixer(info)).isLineSupported(wanted)) continue;
                return mixer.getLine(wanted);
            }
        }
        return AudioSystem.getLine(wanted);
    }
}

