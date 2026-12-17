/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.combat;

import net.millida.core.combat.CombatChatParser;
import net.millida.core.combat.CombatPrefs;
import net.millida.core.combat.CombatTag;
import net.millida.core.combat.ServerCombatMessage;
import net.millida.core.combat.ServerEvents;
import net.millida.core.json.JsonValue;

public final class CombatFeed {
    private static int chatSeconds = -1;
    private static boolean chatSeen;

    private CombatFeed() {
    }

    public static synchronized void server(JsonValue root, long now) {
        CombatFeed.server(ServerCombatMessage.parse(root, now), now);
    }

    public static synchronized void server(ServerCombatMessage message, long now) {
        if (message == null) {
            return;
        }
        if (message.session) {
            CombatTag.reset();
            ServerEvents.clear();
            CombatFeed.forgetChat();
        }
        if (message.hasCombat) {
            CombatTag.State before = CombatTag.server();
            long since = before != null && before.open(now) ? before.since : now;
            String opponent = message.opponent.isEmpty() && before != null && before.open(now) ? before.opponent : message.opponent;
            CombatTag.fromServer(message.combatSeconds == 0 ? new CombatTag.State(now, now, CombatTag.Source.SERVER, "") : new CombatTag.State(since, now + (long)message.combatSeconds * 1000L, CombatTag.Source.SERVER, opponent));
            CombatTag.fromChat(null);
            CombatTag.fromLocal(null);
        }
        if (message.hasEvents) {
            ServerEvents.replace(message.events);
        }
    }

    public static synchronized void chat(String line, long now) {
        boolean open;
        if (CombatPrefs.mode() != CombatPrefs.Mode.AUTO || CombatTag.serverDriven()) {
            return;
        }
        CombatChatParser.Verdict verdict = CombatChatParser.parse(line);
        if (verdict == null) {
            return;
        }
        chatSeen = true;
        CombatTag.State before = CombatTag.chat();
        boolean bl = open = before != null && before.open(now);
        if (verdict.kind == CombatChatParser.Kind.UNTAG) {
            if (open) {
                CombatTag.fromChat(new CombatTag.State(before.since, now, CombatTag.Source.CHAT, before.opponent));
            }
            CombatTag.fromLocal(null);
            return;
        }
        if (verdict.seconds != -1) {
            chatSeconds = verdict.seconds;
        }
        String opponent = verdict.opponent.isEmpty() && open ? before.opponent : verdict.opponent;
        CombatTag.fromChat(new CombatTag.State(open ? before.since : now, now + CombatFeed.chatMillis(), CombatTag.Source.CHAT, opponent));
        CombatTag.fromLocal(null);
    }

    public static synchronized void exchange(long now) {
        if (CombatPrefs.mode() != CombatPrefs.Mode.AUTO || CombatTag.serverDriven()) {
            return;
        }
        if (chatSeen) {
            CombatTag.State chat = CombatTag.chat();
            if (chat != null && chat.open(now)) {
                CombatTag.fromChat(new CombatTag.State(chat.since, Math.max(chat.until, now + CombatFeed.chatMillis()), CombatTag.Source.CHAT, chat.opponent));
            }
            return;
        }
        CombatTag.State before = CombatTag.local();
        boolean open = before != null && before.open(now);
        CombatTag.fromLocal(new CombatTag.State(open ? before.since : now, now + (long)CombatPrefs.localSeconds() * 1000L, CombatTag.Source.LOCAL, ""));
    }

    public static synchronized void reset() {
        CombatTag.reset();
        ServerEvents.clear();
        CombatFeed.forgetChat();
    }

    private static long chatMillis() {
        int seconds = chatSeconds != -1 ? chatSeconds : CombatPrefs.localSeconds();
        return (long)seconds * 1000L;
    }

    private static void forgetChat() {
        chatSeconds = -1;
        chatSeen = false;
    }
}

