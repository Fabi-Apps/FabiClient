/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.sound;

public final class SoundIds {
    public static final String NAMESPACE = "millida";
    public static final String CLICK = "ui.click";
    public static final String TAB = "ui.tab";
    public static final String TOGGLE_ON = "ui.toggle_on";
    public static final String TOGGLE_OFF = "ui.toggle_off";
    public static final String OPEN = "ui.open";
    public static final String CLOSE = "ui.close";
    public static final String ERROR = "ui.error";
    public static final String NOTICE = "notice.toast";
    public static final String MESSAGE = "notice.message";
    public static final String VOICE_JOIN = "voice.join";
    public static final String VOICE_LEAVE = "voice.leave";
    public static final String VOICE_MUTE = "voice.mute";
    public static final String VOICE_UNMUTE = "voice.unmute";
    public static final String EQUIP = "wardrobe.equip";
    public static final String HIT_CLICK = "hit.click";
    public static final String HIT_POP = "hit.pop";
    public static final String HIT_PUNCH = "hit.punch";
    public static final String HIT_COIN = "hit.coin";
    public static final String HIT_LASER = "hit.laser";
    public static final String KILL_BELL = "kill.bell";
    public static final String KILL_CHIME = "kill.chime";
    public static final String KILL_BOOM = "kill.boom";
    public static final String EMOTE_HARP = "emote.harp";
    public static final String EMOTE_BASS = "emote.bass";
    public static final String EMOTE_SNARE = "emote.snare";
    public static final String EMOTE_HAT = "emote.hat";
    public static final String EMOTE_PLING = "emote.pling";
    public static final String PHRASE_NO = "phrase.no";
    public static final String PHRASE_CAREFUL = "phrase.careful";
    public static final String PHRASE_THANKS = "phrase.thanks";
    public static final String PHRASE_FOLLOW = "phrase.follow";
    public static final String PHRASE_HELLO = "phrase.hello";
    public static final String PHRASE_YES = "phrase.yes";
    public static final String HEARTBEAT = "low_health.heartbeat";
    public static final String WEATHER_BLIZZARD = "weather.blizzard";
    public static final String WEATHER_HALLOWEEN = "weather.halloween";
    public static final String WEATHER_BATS = "weather.bats";
    public static final String WEATHER_AUTUMN = "weather.autumn";
    public static final String WEATHER_LEAVES = "weather.leaves";
    static final String[] ALL = new String[]{"ui.click", "ui.tab", "ui.toggle_on", "ui.toggle_off", "ui.open", "ui.close", "ui.error", "notice.toast", "notice.message", "voice.join", "voice.leave", "voice.mute", "voice.unmute", "wardrobe.equip", "hit.click", "hit.pop", "hit.punch", "hit.coin", "hit.laser", "kill.bell", "kill.chime", "kill.boom", "low_health.heartbeat", "emote.harp", "emote.bass", "emote.snare", "emote.hat", "emote.pling", "phrase.no", "phrase.careful", "phrase.thanks", "phrase.follow", "phrase.hello", "phrase.yes", "weather.blizzard", "weather.halloween", "weather.bats", "weather.autumn", "weather.leaves"};
    public static final String BEFORE_1_12 = "old";
    public static final String BEFORE_1_14 = "mid";
    static final String[] MISSING_BEFORE_1_12 = new String[]{"ui.click", "ui.tab", "notice.toast", "notice.message", "voice.join", "voice.leave", "kill.bell", "kill.chime"};
    static final String[] MISSING_BEFORE_1_14 = new String[]{"ui.tab"};
    public static final String MENU_MUSIC = "music.menu";

    private SoundIds() {
    }

    public static String forGame(String event, String generation) {
        String[] missing;
        for (String each : missing = BEFORE_1_12.equals(generation) ? MISSING_BEFORE_1_12 : (BEFORE_1_14.equals(generation) ? MISSING_BEFORE_1_14 : new String[]{})) {
            if (!each.equals(event)) continue;
            return generation + "." + event;
        }
        return event;
    }

    static String[] variants() {
        String[] out = new String[MISSING_BEFORE_1_12.length + MISSING_BEFORE_1_14.length + 1];
        out[out.length - 1] = MENU_MUSIC;
        int i = 0;
        for (String each : MISSING_BEFORE_1_12) {
            out[i++] = "old." + each;
        }
        for (String each : MISSING_BEFORE_1_14) {
            out[i++] = "mid." + each;
        }
        return out;
    }

    public static String[] all() {
        return (String[])ALL.clone();
    }
}

