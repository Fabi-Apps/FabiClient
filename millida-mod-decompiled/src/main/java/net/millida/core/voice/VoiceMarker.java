/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice;

import java.util.UUID;
import net.millida.core.particle.EmitterSpace;
import net.millida.core.voice.VoiceHooks;
import net.millida.core.voice.VoiceState;

public final class VoiceMarker {
    public static final String SPEAKING = "textures/voice/head_speaker.png";
    public static final String VOICE_OFF = "textures/voice/head_voice_off.png";
    static final float ABOVE_MODEL_ROOT = 1.55f;
    static final float HALF_SIZE = 0.16f;
    private final float[] vertices = new float[36];
    private final double[] world = new double[3];
    private final float[] place = new float[3];

    public static String icon(UUID player) {
        VoiceState state = VoiceHooks.state();
        if (player == null || state != VoiceState.SVC && state != VoiceState.MILLIDA) {
            return null;
        }
        if (VoiceHooks.isSpeaking(player)) {
            return SPEAKING;
        }
        return VoiceHooks.isVoiceDisabled(player) ? VOICE_OFF : null;
    }

    public float[] bake(EmitterSpace space) {
        space.toWorld(0.0f, 0.0f, 0.0f, this.world);
        space.toPose(this.world[0], this.world[1] + (double)1.55f, this.world[2], this.place);
        float ax = space.rightX() * 0.16f;
        float ay = space.rightY() * 0.16f;
        float az = space.rightZ() * 0.16f;
        float bx = space.upX() * 0.16f;
        float by = space.upY() * 0.16f;
        float bz = space.upZ() * 0.16f;
        int at = 0;
        at = this.corner(at, this.place[0] - ax - bx, this.place[1] - ay - by, this.place[2] - az - bz, 0.0f, 1.0f);
        at = this.corner(at, this.place[0] + ax - bx, this.place[1] + ay - by, this.place[2] + az - bz, 1.0f, 1.0f);
        at = this.corner(at, this.place[0] + ax + bx, this.place[1] + ay + by, this.place[2] + az + bz, 1.0f, 0.0f);
        this.corner(at, this.place[0] - ax + bx, this.place[1] - ay + by, this.place[2] - az + bz, 0.0f, 0.0f);
        return this.vertices;
    }

    private int corner(int at, float x, float y, float z, float u, float v) {
        this.vertices[at] = x;
        this.vertices[at + 1] = y;
        this.vertices[at + 2] = z;
        this.vertices[at + 3] = u;
        this.vertices[at + 4] = v;
        this.vertices[at + 5] = 1.0f;
        this.vertices[at + 6] = 1.0f;
        this.vertices[at + 7] = 1.0f;
        this.vertices[at + 8] = 1.0f;
        return at + 9;
    }
}

