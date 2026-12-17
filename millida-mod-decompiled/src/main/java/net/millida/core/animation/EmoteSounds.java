/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.millida.core.animation.AnimationClip;
import net.millida.core.animation.EmoteController;
import net.millida.core.animation.EmoteTune;
import net.millida.core.cosmetics.CosmeticVisibility;
import net.millida.core.duo.DuoHooks;
import net.millida.core.duo.DuoService;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.sound.NoteSounds;

public final class EmoteSounds {
    public static final String OWN_OPTION = "emoteOwn";
    public static final String OTHERS_OPTION = "emoteOthers";
    public static final int OWN_DEFAULT = 80;
    public static final int OTHERS_DEFAULT = 60;
    public static final double HEARING_RANGE = 16.0;
    static final float UNKNOWN_DISTANCE_SHARE = 0.5f;
    static final int MAX_CATCH_UP_STEPS = 4;
    private static final List<WeakReference<EmoteController>> WATCHED = new ArrayList<WeakReference<EmoteController>>();
    private static final Map<UUID, Heard> HEARD = new HashMap<UUID, Heard>();
    private static volatile Hearing hearing;

    private EmoteSounds() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void watch(EmoteController controller) {
        if (controller == null) {
            return;
        }
        List<WeakReference<EmoteController>> list = WATCHED;
        synchronized (list) {
            Iterator<WeakReference<EmoteController>> each = WATCHED.iterator();
            while (each.hasNext()) {
                EmoteController known = (EmoteController)each.next().get();
                if (known == null) {
                    each.remove();
                    continue;
                }
                if (known != controller) continue;
                return;
            }
            WATCHED.add(new WeakReference<EmoteController>(controller));
        }
    }

    public static void hearing(Hearing value) {
        hearing = value;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void tick(long now) {
        if (!HudHooks.active("live_cosmetics")) {
            Map<UUID, Heard> map = HEARD;
            synchronized (map) {
                HEARD.clear();
            }
            return;
        }
        ArrayList<EmoteController> controllers = new ArrayList<EmoteController>();
        List<WeakReference<EmoteController>> list = WATCHED;
        synchronized (list) {
            Iterator<WeakReference<EmoteController>> each = WATCHED.iterator();
            while (each.hasNext()) {
                EmoteController known = (EmoteController)each.next().get();
                if (known == null) {
                    each.remove();
                    continue;
                }
                controllers.add(known);
            }
        }
        Hearing ears = EmoteSounds.ears();
        HashSet<UUID> heardNow = new HashSet<UUID>();
        Map<UUID, Heard> map = HEARD;
        synchronized (map) {
            for (EmoteController controller : controllers) {
                for (UUID player : controller.players()) {
                    EmoteController.Playing playing = controller.current(player);
                    if (playing == null) continue;
                    heardNow.add(player);
                    EmoteSounds.hear(player, playing, EmoteSounds.volume(player, ears), now);
                }
            }
            HEARD.keySet().retainAll(heardNow);
        }
    }

    static void hear(UUID player, EmoteController.Playing playing, float volume, long now) {
        Heard heard = HEARD.get(player);
        if (heard == null || heard.startedAt != playing.startedAt) {
            heard = new Heard();
            heard.startedAt = playing.startedAt;
            heard.tune = EmoteSounds.tuneOf(playing);
            HEARD.put(player, heard);
        }
        float seconds = playing.seconds(now);
        if (heard.tune != null) {
            int from;
            int step = heard.tune.stepAt(seconds);
            for (int at = from = Math.max(heard.tuneStep + 1, step - 4 + 1); at <= step; ++at) {
                EmoteSounds.playStep(heard.tune, at, volume, now);
            }
            heard.tuneStep = Math.max(heard.tuneStep, step);
        }
        AnimationClip clip = playing.clipAt(now);
        float time = playing.timeAt(now);
        if (clip == null) {
            return;
        }
        float since = clip == heard.clip && time >= heard.clipTime ? heard.clipTime : -1.0f;
        for (AnimationClip.ParticleEvent event : clip.soundEvents()) {
            EmoteTune.Note note;
            if (!(event.time() > since) || !(event.time() <= time) || (note = EmoteSounds.noteOf(event.effect())) == null || !(volume > 0.0f)) continue;
            NoteSounds.play(note.instrument, note.semitone, volume, now);
        }
        heard.clip = clip;
        heard.clipTime = time;
    }

    static void playStep(EmoteTune tune, int absoluteStep, float volume, long now) {
        if (absoluteStep < 0 || !(volume > 0.0f)) {
            return;
        }
        int step = absoluteStep % tune.steps();
        for (EmoteTune.Note note : tune.notes()) {
            if (note.step != step) continue;
            NoteSounds.play(note.instrument, note.semitone, volume, now);
        }
    }

    static EmoteTune tuneOf(EmoteController.Playing playing) {
        EmoteTune byItem = EmoteTune.forEmote(playing.itemId());
        if (byItem != null) {
            return byItem;
        }
        AnimationClip first = playing.clip();
        if (first == null) {
            return null;
        }
        for (AnimationClip.ParticleEvent event : first.soundEvents()) {
            EmoteTune named = EmoteTune.named(event.effect());
            if (named == null) continue;
            return named;
        }
        return null;
    }

    static EmoteTune.Note noteOf(String effect) {
        if (effect == null) {
            return null;
        }
        String text = effect.trim().toLowerCase(Locale.ROOT);
        if (text.startsWith("tune.")) {
            return null;
        }
        int colon = text.lastIndexOf(58);
        if (colon > 0) {
            String name = text.substring(0, colon);
            int dot = name.lastIndexOf(46);
            name = dot < 0 ? name : name.substring(dot + 1);
            char instrument = EmoteSounds.instrumentOf(name);
            return instrument == '\u0000' ? null : EmoteTune.note(0, instrument + text.substring(colon + 1));
        }
        return EmoteTune.note(0, text);
    }

    static char instrumentOf(String name) {
        if (name.equals("harp")) {
            return 'h';
        }
        if (name.equals("bass")) {
            return 'b';
        }
        if (name.equals("snare")) {
            return 's';
        }
        if (name.equals("hat")) {
            return 't';
        }
        if (name.equals("pling")) {
            return 'p';
        }
        return '\u0000';
    }

    static float volume(UUID player, Hearing ears) {
        UUID self;
        UUID uUID = self = ears != null && ears.self() != null ? ears.self() : CosmeticVisibility.get().self();
        if (player.equals(self)) {
            return EmoteSounds.gain(OWN_OPTION, 80);
        }
        float gain = EmoteSounds.gain(OTHERS_OPTION, 60);
        if (!(gain > 0.0f)) {
            return 0.0f;
        }
        return gain * EmoteSounds.falloff(ears, self, player);
    }

    static float falloff(Hearing ears, UUID self, UUID player) {
        if (ears == null || self == null) {
            return 0.5f;
        }
        double[] me = ears.locate(self);
        double[] them = ears.locate(player);
        if (me == null || them == null || me.length < 3 || them.length < 3) {
            return 0.5f;
        }
        double dx = me[0] - them[0];
        double dy = me[1] - them[1];
        double dz = me[2] - them[2];
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return distance >= 16.0 ? 0.0f : (float)(1.0 - distance / 16.0);
    }

    static float gain(String option, int fallback) {
        ModuleState state = HudHooks.state("live_cosmetics");
        Object value = state == null ? null : state.get(option);
        int percent = value instanceof Integer ? (Integer)value : fallback;
        return (float)Math.max(0, Math.min(100, percent)) / 100.0f;
    }

    private static Hearing ears() {
        DuoService.World world;
        Hearing explicit = hearing;
        if (explicit != null) {
            return explicit;
        }
        DuoService service = DuoHooks.service();
        DuoService.World world2 = world = service == null ? null : service.world();
        if (world == null) {
            return null;
        }
        return new Hearing(){

            @Override
            public UUID self() {
                return world.self();
            }

            @Override
            public double[] locate(UUID player) {
                return world.locate(player);
            }
        };
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void resetForTest() {
        Object object = WATCHED;
        synchronized (object) {
            WATCHED.clear();
        }
        object = HEARD;
        synchronized (object) {
            HEARD.clear();
        }
        hearing = null;
    }

    public static interface Hearing {
        public UUID self();

        public double[] locate(UUID var1);
    }

    static final class Heard {
        long startedAt;
        EmoteTune tune;
        int tuneStep = -1;
        AnimationClip clip;
        float clipTime = -1.0f;

        Heard() {
        }
    }
}

