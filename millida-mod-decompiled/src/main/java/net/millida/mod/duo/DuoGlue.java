/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1074
 *  net.minecraft.class_1297
 *  net.minecraft.class_1313
 *  net.minecraft.class_1657
 *  net.minecraft.class_243
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_746
 */
package net.millida.mod.duo;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.millida.core.duo.DuoCodec;
import net.millida.core.duo.DuoEmote;
import net.millida.core.duo.DuoHooks;
import net.millida.core.duo.DuoRole;
import net.millida.core.duo.DuoService;
import net.millida.mod.Millida;
import net.millida.mod.compat.Compat;
import net.millida.mod.duo.DuoSay;
import net.millida.mod.emote.Emotes;
import net.minecraft.class_1074;
import net.minecraft.class_1297;
import net.minecraft.class_1313;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_746;

public final class DuoGlue
implements DuoService.World,
DuoService.Stage,
DuoService.Notices,
DuoHooks.Frame {
    static final long PROMPT_REPEAT_MILLIS = 2000L;
    static final String ACCEPT_KEY = "key.millida.duo_accept";
    static final String DECLINE_KEY = "key.millida.duo_decline";
    private DuoService service;
    private long promptShownAt;

    private DuoGlue() {
    }

    public static void install() {
        DuoGlue glue = new DuoGlue();
        glue.service = Millida.core().duoService(glue, glue);
        glue.service.world(glue);
        DuoHooks.install(glue.service, glue);
        DuoHooks.acceptKey(DuoGlue.keyNamed(ACCEPT_KEY));
        DuoHooks.declineKey(DuoGlue.keyNamed(DECLINE_KEY));
    }

    private static DuoHooks.KeyName keyNamed(final String id) {
        return new DuoHooks.KeyName(){

            @Override
            public String name() {
                for (class_304 key : class_310.method_1551().field_1690.field_1839) {
                    if (!id.equals(key.method_1431())) continue;
                    return DuoSay.keyName(key);
                }
                return null;
            }
        };
    }

    private static class_746 me() {
        return class_310.method_1551().field_1724;
    }

    @Override
    public UUID self() {
        class_746 player = DuoGlue.me();
        return player == null || class_310.method_1551().field_1687 == null ? null : player.method_5667();
    }

    @Override
    public double[] locate(UUID id) {
        double[] dArray;
        class_310 client = class_310.method_1551();
        if (client.field_1687 == null || id == null) {
            return null;
        }
        class_1657 player = client.field_1687.method_18470(id);
        if (player == null) {
            dArray = null;
        } else {
            double[] dArray2 = new double[4];
            dArray2[0] = player.method_23317();
            dArray2[1] = player.method_23318();
            dArray2[2] = player.method_23321();
            dArray = dArray2;
            dArray2[3] = DuoSay.yaw(player);
        }
        return dArray;
    }

    @Override
    public String name(UUID id) {
        class_310 client = class_310.method_1551();
        class_1657 player = client.field_1687 == null || id == null ? null : client.field_1687.method_18470(id);
        return player == null ? null : player.method_5477().getString();
    }

    @Override
    public boolean shown(UUID id) {
        class_310 client = class_310.method_1551();
        class_746 self = DuoGlue.me();
        class_1657 player = client.field_1687 == null || id == null ? null : client.field_1687.method_18470(id);
        return player != null && self != null && !player.method_7325() && !player.method_5756((class_1657)self);
    }

    @Override
    public List<UUID> around(double radius) {
        class_310 client = class_310.method_1551();
        class_746 self = DuoGlue.me();
        ArrayList<UUID> out = new ArrayList<UUID>();
        if (client.field_1687 == null || self == null) {
            return out;
        }
        for (class_1657 player : client.field_1687.method_18456()) {
            if (!(player.method_5858((class_1297)self) <= radius * radius)) continue;
            out.add(player.method_5667());
        }
        return out;
    }

    @Override
    public void face(float yaw) {
        class_746 player = DuoGlue.me();
        if (player != null) {
            DuoSay.face(player, yaw);
        }
    }

    @Override
    public void walk(double dx, double dz) {
        class_746 player = DuoGlue.me();
        if (player != null && !player.method_5765()) {
            player.method_5784(class_1313.field_6308, new class_243(dx, 0.0, dz));
        }
    }

    @Override
    public void play(UUID player, DuoEmote emote, DuoRole role, long localStartMillis) {
        Emotes.playAt(player, emote.clip(role), localStartMillis);
    }

    @Override
    public void stop(UUID player) {
        Emotes.stop(player);
    }

    @Override
    public void notice(DuoService.Notice notice, String detail, DuoEmote emote) {
        String name = emote == null ? "" : DuoGlue.emoteName(emote);
        switch (notice) {
            case SENT: {
                DuoGlue.say(DuoGlue.t("millida.duo.sent", "\u041f\u0440\u0438\u0433\u043b\u0430\u0448\u0435\u043d\u0438\u0435 \u043e\u0442\u043f\u0440\u0430\u0432\u043b\u0435\u043d\u043e: %s", name));
                break;
            }
            case INVITED: {
                this.promptShownAt = 0L;
                break;
            }
            case ACCEPTED: {
                DuoGlue.say(DuoGlue.t("millida.duo.accepted", "\u0412\u0441\u0442\u0430\u0451\u043c \u043d\u0430 \u043c\u0435\u0441\u0442\u0430: %s", name));
                break;
            }
            case DECLINED: {
                DuoGlue.say(detail == null || detail.isEmpty() ? DuoGlue.t("millida.duo.declined", "\u0418\u0433\u0440\u043e\u043a \u043e\u0442\u043a\u0430\u0437\u0430\u043b\u0441\u044f", new Object[0]) : DuoGlue.t("millida.duo.declined_by", "%s \u043e\u0442\u043a\u0430\u0437\u0430\u043b\u0441\u044f", detail));
                break;
            }
            case EXPIRED: {
                DuoGlue.say(DuoGlue.t("millida.duo.expired", "\u041f\u0440\u0438\u0433\u043b\u0430\u0448\u0435\u043d\u0438\u0435 \u0438\u0441\u0442\u0435\u043a\u043b\u043e", new Object[0]));
                break;
            }
            case CANCELLED: {
                DuoGlue.say(DuoGlue.t("millida.duo.cancelled", "\u042d\u043c\u043e\u0446\u0438\u044f \u0432\u0434\u0432\u043e\u0451\u043c \u043e\u0442\u043c\u0435\u043d\u0435\u043d\u0430", new Object[0]));
                break;
            }
            case TOO_FAR: {
                DuoGlue.say(DuoGlue.t("millida.duo.too_far", "\u0421\u043b\u0438\u0448\u043a\u043e\u043c \u0434\u0430\u043b\u0435\u043a\u043e: \u0432\u0441\u0442\u0430\u043d\u044c\u0442\u0435 \u0431\u043b\u0438\u0436\u0435 \u0442\u0440\u0451\u0445 \u0431\u043b\u043e\u043a\u043e\u0432", new Object[0]));
                break;
            }
            case NO_PARTNER: {
                DuoGlue.say(DuoGlue.t("millida.duo.no_partner", "\u0420\u044f\u0434\u043e\u043c \u043d\u0438\u043a\u043e\u0433\u043e: \u043f\u043e\u0434\u043e\u0439\u0434\u0438 \u043a \u0434\u0440\u0443\u0433\u0443 \u0431\u043b\u0438\u0436\u0435 \u0442\u0440\u0451\u0445 \u0431\u043b\u043e\u043a\u043e\u0432", new Object[0]));
                break;
            }
            case REFUSED: {
                String code = detail == null ? "UNAVAILABLE" : detail;
                DuoGlue.say(DuoGlue.t("millida.duo.refused." + code.toLowerCase(Locale.ROOT), DuoGlue.t("millida.duo.refused.unavailable", "\u041d\u0435 \u043f\u043e\u043b\u0443\u0447\u0438\u043b\u043e\u0441\u044c \u043f\u043e\u0437\u0432\u0430\u0442\u044c: \u043f\u043e\u043f\u0440\u043e\u0431\u0443\u0439 \u0435\u0449\u0451 \u0440\u0430\u0437", new Object[0]), new Object[0]));
                break;
            }
        }
    }

    @Override
    public void frame(long now) {
        DuoCodec.Invite invite = this.service.incoming(now);
        if (invite == null || now - this.promptShownAt < 2000L) {
            return;
        }
        this.promptShownAt = now;
        long left = Math.max(1L, (this.service.incomingExpiresLocal() - now + 999L) / 1000L);
        DuoGlue.say(DuoGlue.t("millida.duo.invited", "%s \u0437\u043e\u0432\u0451\u0442: %s. %s - \u043f\u0440\u0438\u043d\u044f\u0442\u044c, %s - \u043e\u0442\u043a\u0430\u0437\u0430\u0442\u044c\u0441\u044f (%s \u0441)", invite.fromName, DuoGlue.emoteName(invite.emote), DuoHooks.acceptKeyName(), DuoHooks.declineKeyName(), left));
    }

    private static String emoteName(DuoEmote emote) {
        return DuoGlue.t("millida.cosmetic." + emote.code, emote.code, new Object[0]);
    }

    private static String t(String key, String fallback, Object ... args) {
        String said = class_1074.method_4662((String)key, (Object[])args);
        if (!said.equals(key)) {
            return said;
        }
        return args.length == 0 ? fallback : String.format(fallback, args);
    }

    private static void say(String text) {
        class_746 player = DuoGlue.me();
        if (player != null) {
            DuoSay.overlay(player, Compat.text(text));
        }
    }
}

