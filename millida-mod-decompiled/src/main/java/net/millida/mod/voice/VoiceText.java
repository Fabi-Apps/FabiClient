/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1074
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 */
package net.millida.mod.voice;

import java.util.List;
import net.millida.core.voice.MicCheck;
import net.millida.core.voice.VoiceHooks;
import net.millida.core.voice.VoiceState;
import net.millida.mod.voice.VoiceMc;
import net.minecraft.class_1074;
import net.minecraft.class_304;
import net.minecraft.class_310;

public final class VoiceText {
    public static final String KEY_TALK = "key.millida.voice_talk";
    public static final String KEY_WHISPER = "key.millida.voice_whisper";
    public static final String KEY_MUTE = "key.millida.voice_mute";
    public static final String KEY_DEAFEN = "key.millida.voice_deafen";
    public static final String KEY_SETTINGS = "key.millida.voice_settings";
    public static final String KEY_MUTE_PLAYER = "key.millida.voice_mute_player";
    private static final String MIC_SILENT = "\u041c\u0438\u043a\u0440\u043e\u0444\u043e\u043d \u043f\u0435\u0440\u0435\u0434\u0430\u0451\u0442 \u0442\u043e\u043b\u044c\u043a\u043e \u0442\u0438\u0448\u0438\u043d\u0443: \u043f\u043e\u0445\u043e\u0436\u0435, \u0441\u0438\u0441\u0442\u0435\u043c\u0430 \u043d\u0435 \u0434\u0430\u0451\u0442 \u043a \u043d\u0435\u043c\u0443 \u0434\u043e\u0441\u0442\u0443\u043f";

    private VoiceText() {
    }

    public static String keyName(String id, String fallback) {
        for (class_304 key : class_310.method_1551().field_1690.field_1839) {
            if (!id.equals(key.method_1431())) continue;
            String name = VoiceMc.keyName(key);
            return name == null || name.isEmpty() ? fallback : name;
        }
        return fallback;
    }

    public static String setupHint() {
        return VoiceText.t("millida.voice.setup.hint", "\u0413\u043e\u043b\u043e\u0441\u043e\u0432\u043e\u0439 \u0447\u0430\u0442 \u0433\u043e\u0442\u043e\u0432 \u2014 \u043d\u0430\u0436\u043c\u0438 %s, \u0447\u0442\u043e\u0431\u044b \u043d\u0430\u0441\u0442\u0440\u043e\u0438\u0442\u044c", VoiceText.keyName(KEY_SETTINGS, "J"));
    }

    public static String partySpeaking(List<String> names) {
        return VoiceText.t("millida.voice.party.speaking", "\u0433\u043e\u0432\u043e\u0440\u0438\u0442: %s", String.join((CharSequence)", ", names));
    }

    public static String t(String key, String fallback, Object ... args) {
        String said = class_1074.method_4662((String)key, (Object[])args);
        if (!said.equals(key)) {
            return said;
        }
        return args.length == 0 ? fallback : String.format(fallback, args);
    }

    public static String state(VoiceState state) {
        switch (state) {
            case CONNECTING: {
                return VoiceText.t("millida.voice.state.connecting", "\u041f\u043e\u0434\u043a\u043b\u044e\u0447\u0435\u043d\u0438\u0435 \u043a \u0433\u043e\u043b\u043e\u0441\u043e\u0432\u043e\u043c\u0443 \u0447\u0430\u0442\u0443...", new Object[0]);
            }
            case SVC: {
                return VoiceText.t("millida.voice.state.svc", "\u0413\u043e\u043b\u043e\u0441: Simple Voice Chat \u0441\u0435\u0440\u0432\u0435\u0440\u0430", new Object[0]);
            }
            case MILLIDA: {
                return VoiceText.t("millida.voice.state.millida", "\u0413\u043e\u043b\u043e\u0441: FabiClient", new Object[0]);
            }
            case FAILED: {
                return VoiceText.t("millida.voice.state.failed", "\u0413\u043e\u043b\u043e\u0441\u043e\u0432\u043e\u0439 \u0447\u0430\u0442 \u043d\u0435 \u043f\u043e\u0434\u043a\u043b\u044e\u0447\u0438\u043b\u0441\u044f", new Object[0]);
            }
        }
        return VoiceText.t("millida.voice.state.disabled", "\u0413\u043e\u043b\u043e\u0441\u043e\u0432\u043e\u0439 \u0447\u0430\u0442 \u0432\u044b\u043a\u043b\u044e\u0447\u0435\u043d", new Object[0]);
    }

    public static String status(VoiceState state) {
        switch (state) {
            case SVC: {
                return VoiceText.t("millida.voice.status.svc", "\u041f\u043e\u0434\u043a\u043b\u044e\u0447\u0435\u043d\u043e \u0447\u0435\u0440\u0435\u0437 \u0433\u043e\u043b\u043e\u0441\u043e\u0432\u043e\u0439 \u0447\u0430\u0442 \u0441\u0435\u0440\u0432\u0435\u0440\u0430 (Simple Voice Chat)", new Object[0]);
            }
            case MILLIDA: {
                return VoiceText.t("millida.voice.status.millida", "\u041f\u043e\u0434\u043a\u043b\u044e\u0447\u0435\u043d\u043e \u0447\u0435\u0440\u0435\u0437 \u0433\u043e\u043b\u043e\u0441\u043e\u0432\u043e\u0439 \u0447\u0430\u0442 FabiClient", new Object[0]);
            }
        }
        return VoiceText.state(state);
    }

    public static String fix() {
        String code = VoiceHooks.reason();
        if (code == null || code.isEmpty()) {
            return "";
        }
        String fallback = VoiceText.fallbackFix(code);
        return fallback.isEmpty() ? "" : VoiceText.t("millida.voice.fix." + code, fallback, new Object[0]);
    }

    private static String fallbackFix(String code) {
        if ("disabled".equals(code)) {
            return "\u041d\u0430\u0436\u043c\u0438 \u00ab\u0412\u043a\u043b\u044e\u0447\u0438\u0442\u044c \u0433\u043e\u043b\u043e\u0441\u043e\u0432\u043e\u0439 \u0447\u0430\u0442\u00bb";
        }
        if ("local".equals(code)) {
            return "\u0413\u043e\u043b\u043e\u0441 \u0440\u0430\u0431\u043e\u0442\u0430\u0435\u0442 \u0442\u043e\u043b\u044c\u043a\u043e \u043d\u0430 \u0441\u0435\u0440\u0432\u0435\u0440\u0430\u0445, \u043a\u0443\u0434\u0430 \u0442\u044b \u0437\u0430\u0445\u043e\u0434\u0438\u0448\u044c \u043f\u043e \u0441\u0435\u0442\u0438";
        }
        if ("not_joined".equals(code)) {
            return "\u0417\u0430\u0439\u0434\u0438 \u043d\u0430 \u0441\u0435\u0440\u0432\u0435\u0440: \u0433\u043e\u043b\u043e\u0441 \u043f\u043e\u0434\u043a\u043b\u044e\u0447\u0438\u0442\u0441\u044f \u0441\u0430\u043c";
        }
        if ("unsupported".equals(code)) {
            return "\u0412\u044b\u0431\u0435\u0440\u0438 \u0432 \u043b\u0430\u0443\u043d\u0447\u0435\u0440\u0435 \u0434\u0440\u0443\u0433\u0443\u044e \u0432\u0435\u0440\u0441\u0438\u044e \u0438\u0433\u0440\u044b";
        }
        if ("no_token".equals(code)) {
            return "\u0417\u0430\u043a\u0440\u043e\u0439 \u0438\u0433\u0440\u0443 \u0438 \u0437\u0430\u043f\u0443\u0441\u0442\u0438 \u0435\u0451 \u0438\u0437 \u043b\u0430\u0443\u043d\u0447\u0435\u0440\u0430 FabiClient";
        }
        if ("ticket".equals(code) || "ticket_refused".equals(code)) {
            return "\u041f\u0435\u0440\u0435\u0437\u0430\u0439\u0434\u0438 \u043d\u0430 \u0441\u0435\u0440\u0432\u0435\u0440 \u0447\u0435\u0440\u0435\u0437 \u043c\u0438\u043d\u0443\u0442\u0443. \u041d\u0435 \u043f\u043e\u043c\u043e\u0433\u043b\u043e \u2014 \u043d\u0430\u043f\u0438\u0448\u0438 \u0432 \u043f\u043e\u0434\u0434\u0435\u0440\u0436\u043a\u0443 FabiClient";
        }
        if ("auth_timeout".equals(code)) {
            return "\u041f\u043e\u043f\u0440\u043e\u0441\u0438 \u0430\u0434\u043c\u0438\u043d\u0438\u0441\u0442\u0440\u0430\u0442\u043e\u0440\u0430 \u0441\u0435\u0440\u0432\u0435\u0440\u0430 \u043e\u0442\u043a\u0440\u044b\u0442\u044c UDP-\u043f\u043e\u0440\u0442 \u0433\u043e\u043b\u043e\u0441\u043e\u0432\u043e\u0433\u043e \u0447\u0430\u0442\u0430";
        }
        if ("timeout".equals(code)) {
            return "\u041c\u043e\u0434 \u043f\u043e\u0434\u043a\u043b\u044e\u0447\u0438\u0442\u0441\u044f \u0437\u0430\u043d\u043e\u0432\u043e \u0441\u0430\u043c. \u041d\u0435 \u043f\u043e\u043c\u043e\u0433\u043b\u043e \u2014 \u043f\u0435\u0440\u0435\u0437\u0430\u0439\u0434\u0438 \u043d\u0430 \u0441\u0435\u0440\u0432\u0435\u0440";
        }
        if ("unresolved".equals(code) || "address".equals(code)) {
            return "\u041f\u0435\u0440\u0435\u0437\u0430\u0439\u0434\u0438 \u043d\u0430 \u0441\u0435\u0440\u0432\u0435\u0440. \u041d\u0435 \u043f\u043e\u043c\u043e\u0433\u043b\u043e \u2014 \u0441\u043e\u043e\u0431\u0449\u0438 \u0430\u0434\u043c\u0438\u043d\u0438\u0441\u0442\u0440\u0430\u0442\u043e\u0440\u0443 \u0441\u0435\u0440\u0432\u0435\u0440\u0430";
        }
        if ("socket".equals(code)) {
            return "\u041f\u0440\u043e\u0432\u0435\u0440\u044c, \u043d\u0435 \u0431\u043b\u043e\u043a\u0438\u0440\u0443\u0435\u0442 \u043b\u0438 \u0438\u0433\u0440\u0443 \u0430\u043d\u0442\u0438\u0432\u0438\u0440\u0443\u0441 \u0438\u043b\u0438 \u0431\u0440\u0430\u043d\u0434\u043c\u0430\u0443\u044d\u0440, \u0438 \u043f\u0435\u0440\u0435\u0437\u0430\u0439\u0434\u0438 \u043d\u0430 \u0441\u0435\u0440\u0432\u0435\u0440";
        }
        return "";
    }

    public static String checkVerdict(MicCheck.Verdict verdict) {
        switch (verdict) {
            case RUNNING: {
                return VoiceText.t("millida.voice.check.listening", "\u0421\u043a\u0430\u0436\u0438 \u043f\u0430\u0440\u0443 \u0441\u043b\u043e\u0432 \u043e\u0431\u044b\u0447\u043d\u044b\u043c \u0433\u043e\u043b\u043e\u0441\u043e\u043c", new Object[0]);
            }
            case OK: {
                return VoiceText.t("millida.voice.check.ok", "\u041c\u0438\u043a\u0440\u043e\u0444\u043e\u043d \u0440\u0430\u0431\u043e\u0442\u0430\u0435\u0442: \u0442\u0435\u0431\u044f \u0445\u043e\u0440\u043e\u0448\u043e \u0441\u043b\u044b\u0448\u043d\u043e", new Object[0]);
            }
            case MUTED: {
                return VoiceText.t("millida.voice.check.muted", "\u041c\u0438\u043a\u0440\u043e\u0444\u043e\u043d \u0440\u0430\u0431\u043e\u0442\u0430\u0435\u0442, \u043d\u043e \u0432\u044b\u043a\u043b\u044e\u0447\u0435\u043d. \u0412\u043a\u043b\u044e\u0447\u0438 \u0435\u0433\u043e \u043a\u043d\u043e\u043f\u043a\u043e\u0439 \u0432\u043d\u0438\u0437\u0443 \u0438\u043b\u0438 \u043a\u043b\u0430\u0432\u0438\u0448\u0435\u0439 %s", VoiceText.keyName(KEY_MUTE, "K"));
            }
            case QUIET: {
                return VoiceText.t("millida.voice.check.quiet", "\u0422\u0435\u0431\u044f \u0441\u043b\u044b\u0448\u043d\u043e \u043e\u0447\u0435\u043d\u044c \u0442\u0438\u0445\u043e. \u041f\u0440\u0438\u0431\u0430\u0432\u044c \u00ab\u0413\u0440\u043e\u043c\u043a\u043e\u0441\u0442\u044c \u043c\u043e\u0435\u0433\u043e \u043c\u0438\u043a\u0440\u043e\u0444\u043e\u043d\u0430\u00bb \u0438\u043b\u0438 \u0433\u043e\u0432\u043e\u0440\u0438 \u0431\u043b\u0438\u0436\u0435 \u043a \u043d\u0435\u043c\u0443", new Object[0]);
            }
            case BELOW_THRESHOLD: {
                return VoiceText.t("millida.voice.check.below", "\u0413\u043e\u043b\u043e\u0441 \u043d\u0435 \u0434\u043e\u0445\u043e\u0434\u0438\u0442 \u0434\u043e \u043e\u0442\u043c\u0435\u0442\u043a\u0438 \u0432 \u0440\u0430\u0437\u0434\u0435\u043b\u0435 \u00ab\u041a\u0430\u043a \u0433\u043e\u0432\u043e\u0440\u0438\u0442\u044c\u00bb: \u0441\u0434\u0432\u0438\u043d\u044c \u043e\u0442\u043c\u0435\u0442\u043a\u0443 \u043b\u0435\u0432\u0435\u0435", new Object[0]);
            }
            case SILENT: {
                return VoiceText.t("millida.voice.check.silent", "\u041c\u0438\u043a\u0440\u043e\u0444\u043e\u043d \u043c\u043e\u043b\u0447\u0438\u0442. \u0412\u044b\u0431\u0435\u0440\u0438 \u0434\u0440\u0443\u0433\u043e\u0439 \u043c\u0438\u043a\u0440\u043e\u0444\u043e\u043d \u0432 \u0441\u043f\u0438\u0441\u043a\u0435 \u0438 \u043f\u0440\u043e\u0432\u0435\u0440\u044c \u0435\u0449\u0451 \u0440\u0430\u0437", new Object[0]);
            }
            case OFFLINE: {
                return VoiceText.t("millida.voice.check.offline", "\u041f\u0440\u043e\u0432\u0435\u0440\u0438\u0442\u044c \u043c\u0438\u043a\u0440\u043e\u0444\u043e\u043d \u043c\u043e\u0436\u043d\u043e, \u043a\u043e\u0433\u0434\u0430 \u0433\u043e\u043b\u043e\u0441\u043e\u0432\u043e\u0439 \u0447\u0430\u0442 \u043f\u043e\u0434\u043a\u043b\u044e\u0447\u0451\u043d \u043a \u0441\u0435\u0440\u0432\u0435\u0440\u0443", new Object[0]);
            }
        }
        return VoiceText.t("millida.voice.check.idle", "\u041d\u0430\u0436\u043c\u0438 \u0438 \u0441\u043a\u0430\u0436\u0438 \u043f\u0430\u0440\u0443 \u0441\u043b\u043e\u0432: \u043c\u043e\u0434 \u0441\u043a\u0430\u0436\u0435\u0442, \u0441\u043b\u044b\u0448\u043d\u043e \u043b\u0438 \u0442\u0435\u0431\u044f", new Object[0]);
    }

    public static String groupTypeHint(int type) {
        if (type == 1) {
            return VoiceText.t("millida.voice.group.type.open_hint", "\u0421\u043b\u044b\u0448\u043d\u043e \u0438 \u0443\u0447\u0430\u0441\u0442\u043d\u0438\u043a\u043e\u0432 \u0433\u0440\u0443\u043f\u043f\u044b, \u0438 \u0438\u0433\u0440\u043e\u043a\u043e\u0432 \u0440\u044f\u0434\u043e\u043c", new Object[0]);
        }
        if (type == 2) {
            return VoiceText.t("millida.voice.group.type.isolated_hint", "\u0421\u043b\u044b\u0448\u043d\u043e \u0442\u043e\u043b\u044c\u043a\u043e \u0443\u0447\u0430\u0441\u0442\u043d\u0438\u043a\u043e\u0432 \u0433\u0440\u0443\u043f\u043f\u044b", new Object[0]);
        }
        return VoiceText.t("millida.voice.group.type.normal_hint", "\u0423\u0447\u0430\u0441\u0442\u043d\u0438\u043a\u0438 \u0441\u043b\u044b\u0448\u0430\u0442 \u0434\u0440\u0443\u0433 \u0434\u0440\u0443\u0433\u0430 \u043d\u0430 \u043b\u044e\u0431\u043e\u043c \u0440\u0430\u0441\u0441\u0442\u043e\u044f\u043d\u0438\u0438", new Object[0]);
    }

    public static String reason() {
        String told = VoiceHooks.reasonText();
        if (told != null && !told.trim().isEmpty()) {
            return told.trim();
        }
        String code = VoiceHooks.reason();
        if (code == null || code.isEmpty()) {
            return "";
        }
        return VoiceText.t("millida.voice.reason." + code, VoiceText.fallbackReason(code), new Object[0]);
    }

    private static String fallbackReason(String code) {
        if ("disabled".equals(code)) {
            return "\u0412\u044b\u043a\u043b\u044e\u0447\u0435\u043d \u0432 \u043d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0430\u0445";
        }
        if ("local".equals(code)) {
            return "\u0412 \u043e\u0434\u0438\u043d\u043e\u0447\u043d\u043e\u0439 \u0438\u0433\u0440\u0435 \u0438 \u043f\u043e \u043b\u043e\u043a\u0430\u043b\u044c\u043d\u043e\u0439 \u0441\u0435\u0442\u0438 \u0433\u043e\u043b\u043e\u0441\u0430 \u043d\u0435\u0442";
        }
        if ("not_joined".equals(code)) {
            return "\u0417\u0430\u0439\u0434\u0438 \u043d\u0430 \u0441\u0435\u0440\u0432\u0435\u0440";
        }
        if ("unsupported".equals(code)) {
            return "\u041d\u0435\u0442 \u043d\u0430 \u044d\u0442\u043e\u0439 \u0432\u0435\u0440\u0441\u0438\u0438 \u0438\u0433\u0440\u044b";
        }
        if ("no_token".equals(code)) {
            return "\u0417\u0430\u0439\u0434\u0438 \u0432 \u0438\u0433\u0440\u0443 \u0447\u0435\u0440\u0435\u0437 \u043b\u0430\u0443\u043d\u0447\u0435\u0440 FabiClient";
        }
        if ("ticket".equals(code)) {
            return "\u0421\u0435\u0440\u0432\u0438\u0441 FabiClient \u043d\u0435 \u043f\u0443\u0441\u0442\u0438\u043b \u0432 \u0433\u043e\u043b\u043e\u0441\u043e\u0432\u043e\u0439 \u0447\u0430\u0442";
        }
        if ("ticket_refused".equals(code)) {
            return "\u0413\u043e\u043b\u043e\u0441\u043e\u0432\u043e\u0439 \u0441\u0435\u0440\u0432\u0435\u0440 FabiClient \u043e\u0442\u043a\u043b\u043e\u043d\u0438\u043b \u0432\u0445\u043e\u0434";
        }
        if ("auth_timeout".equals(code)) {
            return "\u0421\u0435\u0440\u0432\u0435\u0440 \u043d\u0435 \u043e\u0442\u0432\u0435\u0442\u0438\u043b: \u0432\u043e\u0437\u043c\u043e\u0436\u043d\u043e, \u0437\u0430\u043a\u0440\u044b\u0442 UDP-\u043f\u043e\u0440\u0442 \u0433\u043e\u043b\u043e\u0441\u043e\u0432\u043e\u0433\u043e \u0447\u0430\u0442\u0430";
        }
        if ("timeout".equals(code)) {
            return "\u0421\u0432\u044f\u0437\u044c \u0441 \u0433\u043e\u043b\u043e\u0441\u043e\u0432\u044b\u043c \u0441\u0435\u0440\u0432\u0435\u0440\u043e\u043c \u043f\u0440\u043e\u043f\u0430\u043b\u0430";
        }
        if ("unresolved".equals(code) || "address".equals(code)) {
            return "\u041d\u0435 \u043d\u0430\u0439\u0434\u0435\u043d \u0430\u0434\u0440\u0435\u0441 \u0433\u043e\u043b\u043e\u0441\u043e\u0432\u043e\u0433\u043e \u0441\u0435\u0440\u0432\u0435\u0440\u0430";
        }
        if ("socket".equals(code)) {
            return "\u041d\u0435 \u043f\u043e\u043b\u0443\u0447\u0438\u043b\u043e\u0441\u044c \u043e\u0442\u043a\u0440\u044b\u0442\u044c \u0441\u0435\u0442\u0435\u0432\u043e\u0435 \u0441\u043e\u0435\u0434\u0438\u043d\u0435\u043d\u0438\u0435";
        }
        if ("mic_silent".equals(code)) {
            return MIC_SILENT;
        }
        return code;
    }

    public static String micSilent() {
        return VoiceText.t("millida.voice.reason.mic_silent", MIC_SILENT, new Object[0]);
    }

    public static String micSilentHint() {
        String key = VoiceHooks.microphoneSilentHintKey();
        if (key.endsWith(".macos")) {
            return VoiceText.t(key, "macOS: \u0421\u0438\u0441\u0442\u0435\u043c\u043d\u044b\u0435 \u043d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438 > \u041a\u043e\u043d\u0444\u0438\u0434\u0435\u043d\u0446\u0438\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c > \u041c\u0438\u043a\u0440\u043e\u0444\u043e\u043d > FabiClient Launcher", new Object[0]);
        }
        if (key.endsWith(".windows")) {
            return VoiceText.t(key, "Windows: \u041f\u0430\u0440\u0430\u043c\u0435\u0442\u0440\u044b > \u041a\u043e\u043d\u0444\u0438\u0434\u0435\u043d\u0446\u0438\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c > \u041c\u0438\u043a\u0440\u043e\u0444\u043e\u043d: \u0440\u0430\u0437\u0440\u0435\u0448\u0438 \u0434\u043e\u0441\u0442\u0443\u043f \u043f\u0440\u0438\u043b\u043e\u0436\u0435\u043d\u0438\u044f\u043c", new Object[0]);
        }
        return VoiceText.t(key, "\u041f\u0440\u043e\u0432\u0435\u0440\u044c, \u0447\u0442\u043e \u043c\u0438\u043a\u0440\u043e\u0444\u043e\u043d \u043d\u0435 \u0432\u044b\u043a\u043b\u044e\u0447\u0435\u043d \u0432 \u0441\u0438\u0441\u0442\u0435\u043c\u0435 \u0438 \u0432\u044b\u0431\u0440\u0430\u043d \u0432\u0435\u0440\u043d\u044b\u0439 \u0432\u0445\u043e\u0434", new Object[0]);
    }

    public static String groupType(int type) {
        if (type == 1) {
            return VoiceText.t("millida.voice.group.type.open", "\u041e\u0442\u043a\u0440\u044b\u0442\u0430\u044f", new Object[0]);
        }
        if (type == 2) {
            return VoiceText.t("millida.voice.group.type.isolated", "\u0418\u0437\u043e\u043b\u0438\u0440\u043e\u0432\u0430\u043d\u043d\u0430\u044f", new Object[0]);
        }
        return VoiceText.t("millida.voice.group.type.normal", "\u041e\u0431\u044b\u0447\u043d\u0430\u044f", new Object[0]);
    }

    public static String device(String name) {
        return name == null || name.isEmpty() ? VoiceText.t("millida.voice.device_default", "\u041f\u043e \u0443\u043c\u043e\u043b\u0447\u0430\u043d\u0438\u044e", new Object[0]) : name;
    }

    public static String percent(float value) {
        return Math.round(value * 100.0f) + "%";
    }

    public static String decibels(double value) {
        return Math.round(value) + " " + VoiceText.t("millida.voice.db", "\u0434\u0411", new Object[0]);
    }
}

