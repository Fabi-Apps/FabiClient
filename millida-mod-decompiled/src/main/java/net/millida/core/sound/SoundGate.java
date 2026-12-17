/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.sound;

import java.util.HashMap;
import java.util.Map;

final class SoundGate {
    static final long DEFAULT_GAP_MS = 60L;
    private static final Map<String, Long> GAPS = new HashMap<String, Long>();
    private final Map<String, Long> last = new HashMap<String, Long>();

    SoundGate() {
    }

    static long gap(String event) {
        Long gap = GAPS.get(event);
        return gap == null ? 60L : gap;
    }

    synchronized boolean allow(String event, long nowMs) {
        Long before = this.last.get(event);
        if (before != null && nowMs - before < SoundGate.gap(event) && nowMs >= before) {
            return false;
        }
        this.last.put(event, nowMs);
        return true;
    }

    synchronized void reset() {
        this.last.clear();
    }

    static {
        GAPS.put("ui.click", 45L);
        GAPS.put("ui.tab", 45L);
        GAPS.put("ui.toggle_on", 60L);
        GAPS.put("ui.toggle_off", 60L);
        GAPS.put("ui.open", 150L);
        GAPS.put("ui.close", 150L);
        GAPS.put("ui.error", 250L);
        GAPS.put("notice.toast", 400L);
        GAPS.put("notice.message", 400L);
        GAPS.put("voice.join", 500L);
        GAPS.put("voice.leave", 500L);
        GAPS.put("voice.mute", 120L);
        GAPS.put("voice.unmute", 120L);
        GAPS.put("wardrobe.equip", 120L);
        GAPS.put("hit.click", 35L);
        GAPS.put("hit.pop", 35L);
        GAPS.put("hit.punch", 35L);
        GAPS.put("hit.coin", 35L);
        GAPS.put("hit.laser", 35L);
        GAPS.put("kill.bell", 250L);
        GAPS.put("kill.chime", 250L);
        GAPS.put("kill.boom", 250L);
    }
}

