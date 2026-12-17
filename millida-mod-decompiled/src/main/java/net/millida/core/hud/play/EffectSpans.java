/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.play;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.millida.core.hud.HudSnapshot;

public final class EffectSpans {
    private final Map<String, Span> spans = new HashMap<String, Span>();

    public void observe(List<HudSnapshot.Effect> effects) {
        HashMap<String, Span> live = new HashMap<String, Span>();
        for (HudSnapshot.Effect effect : effects) {
            if (effect.duration < 0) continue;
            String key = EffectSpans.key(effect);
            Span span = this.spans.get(key);
            if (span == null || span.amplifier != effect.amplifier || effect.duration > span.longest) {
                span = new Span();
                span.amplifier = effect.amplifier;
                span.longest = effect.duration;
            }
            live.put(key, span);
        }
        this.spans.clear();
        this.spans.putAll(live);
    }

    public float fraction(HudSnapshot.Effect effect) {
        if (effect.duration < 0) {
            return 1.0f;
        }
        Span span = this.spans.get(EffectSpans.key(effect));
        if (span == null || span.amplifier != effect.amplifier || span.longest <= 0) {
            return 1.0f;
        }
        return Math.max(0.0f, Math.min(1.0f, (float)effect.duration / (float)span.longest));
    }

    public static List<HudSnapshot.Effect> within(List<HudSnapshot.Effect> effects, int limitTicks) {
        ArrayList<HudSnapshot.Effect> out = new ArrayList<HudSnapshot.Effect>(effects);
        Iterator each = out.iterator();
        while (each.hasNext()) {
            HudSnapshot.Effect effect = (HudSnapshot.Effect)each.next();
            if (effect.duration >= 0 && effect.duration <= limitTicks) continue;
            each.remove();
        }
        return out;
    }

    private static String key(HudSnapshot.Effect effect) {
        return effect.id.isEmpty() ? effect.name : effect.id;
    }

    private static final class Span {
        int amplifier;
        int longest;

        private Span() {
        }
    }
}

