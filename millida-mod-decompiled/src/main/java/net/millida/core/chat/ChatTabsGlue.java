/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.chat;

import java.util.ArrayDeque;
import java.util.IdentityHashMap;
import java.util.Map;
import net.millida.core.MillidaCore;
import net.millida.core.chat.ChatFilter;
import net.millida.core.chat.ChatLine;
import net.millida.core.chat.ChatSource;
import net.millida.core.chat.ChatTabs;
import net.millida.core.chat.EmojiCodes;
import net.millida.core.chat.FriendRelay;
import net.millida.core.combat.CombatFeed;
import net.millida.core.friends.FriendsCodec;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.view.ChatTabsView;
import net.millida.core.i18n.Lang;
import net.millida.core.social.ChatBubbles;
import net.millida.core.text.SafeText;

public final class ChatTabsGlue {
    public static final int KEY_OTHER = 0;
    public static final int KEY_ENTER = 1;
    public static final int KEY_ESCAPE = 2;
    public static final int KEY_UP = 3;
    public static final int KEY_DOWN = 4;
    static final long REFRESH_MILLIS = 250L;
    static final long CLOSE_WAIT_MILLIS = 1000L;
    static final int TRACKED = 6000;
    static final String DM_COLOR = "\u00a7d";
    private static final ChatTabsGlue CLIENT = new ChatTabsGlue(ChatTabs.client(), ChatTabsView.client());
    private final ChatTabs model;
    private final ChatTabsView view;
    private final Map<Object, ChatLine> lines = new IdentityHashMap<Object, ChatLine>();
    private final ArrayDeque<Object> order = new ArrayDeque();
    private final FriendRelay relay = new FriendRelay();
    private volatile boolean active;
    private volatile long closeAskedAt = -1L;
    private ChatSource tag;
    private ChatLine pending;
    private boolean provided;
    private boolean placeholder;
    private boolean dirty;
    private long refreshedAt;
    private boolean arrivalSeen;
    private boolean layoutSeen;

    ChatTabsGlue(ChatTabs model, ChatTabsView view) {
        this.model = model;
        this.view = view;
    }

    public static ChatTabsGlue client() {
        return CLIENT;
    }

    public void closeChatSoon(long now) {
        this.closeAskedAt = now;
    }

    public boolean active() {
        return this.active;
    }

    public boolean hooksSeen() {
        return this.arrivalSeen && this.layoutSeen;
    }

    public void tick(Game game, boolean hooked, long now) {
        boolean on;
        long closeAsked = this.closeAskedAt;
        this.closeAskedAt = -1L;
        if (closeAsked >= 0L && now - closeAsked <= 1000L && now >= closeAsked) {
            game.closeChat();
        }
        if (!this.provided && hooked) {
            this.provided = true;
            HudHooks.provide("chat_tabs");
        }
        if (on = HudHooks.active("chat_tabs")) {
            this.model.configure(ChatTabsGlue.options());
        }
        if (on != this.active) {
            this.active = on;
            if (!on) {
                this.model.closeSearch();
            }
            this.model.requestRefresh();
        }
        if (on && this.model.options().tabs && this.model.options().friends) {
            this.relay(game);
        }
        this.flush(game, now);
    }

    private static ChatTabs.Options options() {
        ModuleState state = HudHooks.state("chat_tabs");
        return new ChatTabs.Options(state.bool("tabs"), state.bool("millida") && HudHooks.active("millida_chat"), state.bool("friends"), state.bool("search"), state.bool("stacking"), state.text("custom"), state.text("hide"));
    }

    public void flush(Game game, long now) {
        this.dirty |= this.model.takeRefresh();
        if (this.dirty && now - this.refreshedAt >= 250L) {
            this.dirty = false;
            this.refreshedAt = now;
            game.refresh();
        }
    }

    private void relay(final Game game) {
        FriendsFeed feed;
        MillidaCore core = game.core();
        FriendsFeed friendsFeed = feed = core == null ? null : core.friends();
        if (feed == null) {
            return;
        }
        this.relay.tick(feed, new FriendRelay.Out(){

            @Override
            public void message(String userId, String nick, String text) {
                ChatTabsGlue.this.print(game, ChatSource.friend(userId, nick), ChatTabsGlue.DM_COLOR + Lang.tr("chat_tabs.dm") + " " + nick + "\u00a77: \u00a7f" + text);
            }
        }, Lang.tr("chat_tabs.dm_attachment"));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void print(Game game, ChatSource source, String line) {
        this.tag = source;
        try {
            game.print(line);
        }
        finally {
            this.tag = null;
        }
    }

    public int arrive(String text) {
        return this.arrive(text, true);
    }

    public int arrive(String text, boolean tagged) {
        ChatLine line;
        ChatSource source;
        if (this.tag == null && text != null) {
            CombatFeed.chat(text, System.currentTimeMillis());
            ChatBubbles.heard(text, System.currentTimeMillis());
        }
        ChatSource chatSource = source = tagged ? this.tag : null;
        if (tagged) {
            this.tag = null;
        }
        this.arrivalSeen = true;
        if (!this.active || text == null) {
            return 1;
        }
        this.pending = line = this.model.arrive(source, text, System.currentTimeMillis());
        return line.count();
    }

    public boolean hidden(Object message, String text) {
        this.layoutSeen = true;
        return this.active && !this.model.shown(this.bind(message, text));
    }

    public void stored(Object message, String text) {
        if (this.active) {
            this.bind(message, text);
        }
    }

    public boolean knows(Object message) {
        return this.lines.containsKey(message);
    }

    private ChatLine bind(Object message, String text) {
        ChatLine line = this.lines.get(message);
        if (line != null) {
            return line;
        }
        line = this.pending;
        this.pending = null;
        if (line == null) {
            line = this.model.adopt(text == null ? "" : text, System.currentTimeMillis());
        }
        this.lines.put(message, line);
        this.order.addLast(message);
        while (this.order.size() > 6000) {
            this.lines.remove(this.order.removeFirst());
        }
        return line;
    }

    public void frame(Game game, Input input) {
        String typed;
        String emoji;
        if (input != null && HudHooks.active("chat_emoji") && (emoji = EmojiCodes.complete(typed = input.value())) != null) {
            input.value(emoji);
        }
        if (!this.active || input == null) {
            return;
        }
        String replaced = this.model.syncInput(input.value());
        if (replaced != null) {
            input.value(replaced);
        }
        if (this.model.takePlus()) {
            this.plus(game, input);
        }
        this.showPlaceholder(input);
        this.flush(game, System.currentTimeMillis());
    }

    private void showPlaceholder(Input input) {
        boolean want;
        boolean bl = want = this.model.adding() && input.value().isEmpty();
        if (want) {
            input.suggestion(Lang.tr("chat_tabs.plus.placeholder"));
        } else if (this.placeholder) {
            input.suggestion(null);
        }
        this.placeholder = want;
    }

    private void plus(Game game, Input input) {
        String typed = input.value().trim();
        if (!typed.isEmpty()) {
            this.add(game, input, typed);
        } else if (!this.model.stopAdding()) {
            this.model.startAdding();
            game.hint(Lang.tr("chat_tabs.plus.start"));
        }
    }

    private void add(Game game, Input input, String typed) {
        MillidaCore core = game.core();
        final FriendsFeed feed = core == null ? null : core.friends();
        ChatTabs.Plus outcome = this.model.plus(typed, new ChatTabs.Friends(){

            @Override
            public ChatSource find(String nick) {
                return feed == null ? null : ChatTabsGlue.friend(feed, nick);
            }
        });
        if (outcome == ChatTabs.Plus.FRIEND) {
            input.value("");
        } else if (outcome == ChatTabs.Plus.CUSTOM) {
            if (ChatTabsGlue.remember(typed)) {
                input.value("");
            } else {
                game.hint(Lang.tr("chat_tabs.plus.too_long"));
            }
        } else {
            game.hint(Lang.tr("chat_tabs.plus.unknown"));
        }
    }

    private static boolean remember(String entry) {
        String next;
        ModuleState state = HudHooks.state("chat_tabs");
        String spec = state.text("custom").trim();
        ChatFilter added = ChatFilter.one(entry);
        for (ChatFilter existing : ChatFilter.parse(spec)) {
            if (added == null || !existing.name.equalsIgnoreCase(added.name)) continue;
            return true;
        }
        String string = next = spec.isEmpty() ? entry : spec + ", " + entry;
        if (next.length() > 120) {
            return false;
        }
        state.set("custom", next);
        HudHooks.hud().save();
        return true;
    }

    static ChatSource friend(FriendsFeed feed, String nick) {
        for (FriendsCodec.Friend each : feed.friends()) {
            if (!nick.equalsIgnoreCase(each.nickname) && !nick.equalsIgnoreCase(each.displayName) && !nick.equalsIgnoreCase(each.gameNick)) continue;
            return ChatSource.friend(each.userId, each.nickname);
        }
        return null;
    }

    private static String nickOf(FriendsFeed feed, String userId) {
        FriendsCodec.Friend known = feed.friend(userId);
        return known == null || known.nickname == null ? userId : known.nickname;
    }

    public boolean key(Game game, Input input, int key) {
        if (!this.active || input == null || key == 0) {
            return false;
        }
        if (this.model.adding() && (key == 2 || key == 1)) {
            String typed = input.value().trim();
            if (key == 2 || typed.isEmpty()) {
                this.model.stopAdding();
            } else {
                this.add(game, input, typed);
            }
            return true;
        }
        if (this.model.searchOpen()) {
            if (key == 2) {
                this.model.closeSearch();
                String back = this.model.syncInput(input.value());
                if (back != null) {
                    input.value(back);
                }
            } else if (key == 4) {
                this.model.newer();
            } else {
                this.model.older();
            }
            this.flush(game, System.currentTimeMillis());
            return true;
        }
        if (key != 1) {
            return false;
        }
        String text = input.value();
        ChatTabs.Route route = this.model.route(text);
        MillidaCore core = game.core();
        switch (route.kind) {
            case SERVER: {
                return false;
            }
            case BLOCKED: {
                game.hint(Lang.tr("chat_tabs.blocked"));
                return true;
            }
            case MILLIDA: {
                if (core == null) break;
                core.irc().say(text);
                break;
            }
            default: {
                this.sendFriend(game, core, route.key, text);
            }
        }
        game.remember(text);
        game.closeChat();
        return true;
    }

    private void sendFriend(final Game game, MillidaCore core, String userId, final String text) {
        FriendsFeed feed;
        FriendsFeed friendsFeed = feed = core == null ? null : core.friends();
        if (feed == null) {
            return;
        }
        final String nick = SafeText.clean(ChatTabsGlue.nickOf(feed, userId), 32);
        final ChatSource source = ChatSource.friend(userId, nick);
        feed.send(userId, text, new FriendsFeed.Done(){

            @Override
            public void done(String error) {
                if (error == null) {
                    ChatTabsGlue.this.print(game, source, ChatTabsGlue.DM_COLOR + Lang.tr("chat_tabs.dm") + " " + Lang.tr("chat_tabs.dm_to", nick) + "\u00a77: \u00a7f" + SafeText.clean(text, 256));
                } else {
                    ChatTabsGlue.this.print(game, source, "\u00a7c" + SafeText.clean(error, 256));
                }
            }
        });
    }

    public void render(HudCanvas canvas, float chatTop, float chatWidth, int mouseX, int mouseY) {
        if (this.active) {
            this.view.render(canvas, this.model, 2.0f, chatTop - 11.0f - 2.0f, chatWidth, mouseX, mouseY);
        }
    }

    public boolean press(double x, double y, int button) {
        return this.active && this.view.press(this.model, (int)x, (int)y, button);
    }

    public void closed() {
        this.view.closed();
        this.model.stopAdding();
        this.placeholder = false;
        if (this.model.closeSearch()) {
            this.model.syncInput("");
        }
    }

    public static interface Game {
        public void print(String var1);

        public void hint(String var1);

        public void refresh();

        public void remember(String var1);

        public void closeChat();

        public MillidaCore core();
    }

    public static interface Input {
        public String value();

        public void value(String var1);

        public void suggestion(String var1);
    }
}

