/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.chat;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import net.millida.core.chat.ChatFilter;
import net.millida.core.chat.ChatLine;
import net.millida.core.chat.ChatSource;

public final class ChatTabs {
    public static final int HISTORY = 5000;
    public static final int STACK_LINES = 20;
    public static final long STACK_MILLIS = 60000L;
    public static final int MAX_FRIEND_TABS = 4;
    public static final int MAX_UNREAD = 999;
    public static final int MAX_QUERY = 64;
    public static final String SERVER_TAB = "server";
    public static final String MILLIDA_TAB = "millida";
    public static final String PARTY_TAB = "party";
    public static final String FRIEND_PREFIX = "friend:";
    public static final String CUSTOM_PREFIX = "custom:";
    private static final String HIDE_NAME = "hide";
    private static final Pattern STAMP = Pattern.compile("^\\[\\d{1,2}:\\d{2}(?::\\d{2})?\\]\\s*");
    private static final ChatTabs CLIENT = new ChatTabs();
    private final ArrayDeque<ChatLine> history = new ArrayDeque();
    private final TabState server = new TabState("server", TabKind.SERVER, "", "", null);
    private final TabState millida = new TabState("millida", TabKind.MILLIDA, "", "", null);
    private final LinkedHashMap<String, TabState> friends = new LinkedHashMap();
    private List<TabState> custom = Collections.emptyList();
    private ChatFilter hidden;
    private TabState party;
    private Options options = Options.DEFAULT;
    private String active = "server";
    private String selectAfterConfigure;
    private long nextSeq = 1L;
    private boolean refresh;
    private boolean searchOpen;
    private boolean openedPending;
    private boolean closedPending;
    private String draft;
    private String query = "";
    private List<ChatLine> matches = Collections.emptyList();
    private int current;
    private boolean plusRequested;
    private boolean adding;

    public static ChatTabs client() {
        return CLIENT;
    }

    public static String plain(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); ++i) {
            char c = raw.charAt(i);
            if (c == '\u00a7') {
                ++i;
                continue;
            }
            out.append(c);
        }
        String text = out.toString().trim();
        return STAMP.matcher(text).replaceFirst("").trim();
    }

    public synchronized void configure(Options next) {
        if (next == null || next.equals(this.options)) {
            return;
        }
        boolean customChanged = !next.custom.equals(this.options.custom);
        this.options = next;
        if (customChanged) {
            this.custom = ChatTabs.customTabs(next.custom, this.custom);
        }
        this.hidden = ChatTabs.hideFilter(next.hide);
        if (!next.friends || !next.tabs) {
            this.friends.clear();
        }
        if (!next.tabs) {
            this.party = null;
        }
        if (!next.search && this.searchOpen) {
            this.closeSearch();
        }
        String wanted = this.selectAfterConfigure;
        this.selectAfterConfigure = null;
        if (wanted != null && this.state(wanted) != null) {
            this.active = wanted;
            this.state((String)wanted).unread = 0;
        }
        if (this.state(this.active) == null) {
            this.active = SERVER_TAB;
        }
        this.recomputeMatches(null);
        this.refresh = true;
    }

    private static List<TabState> customTabs(String spec, List<TabState> before) {
        ArrayList<TabState> out = new ArrayList<TabState>();
        for (ChatFilter filter : ChatFilter.parse(spec)) {
            String id = ChatTabs.customId(filter.name);
            TabState tab = new TabState(id, TabKind.CUSTOM, "", filter.name, filter);
            for (TabState old : before) {
                if (!old.id.equals(id)) continue;
                tab.unread = old.unread;
            }
            out.add(tab);
        }
        return Collections.unmodifiableList(out);
    }

    static ChatFilter hideFilter(String spec) {
        return spec == null || spec.trim().isEmpty() ? null : ChatFilter.one("hide=" + spec);
    }

    public static String customId(String name) {
        return CUSTOM_PREFIX + name.toLowerCase(Locale.ROOT);
    }

    public synchronized Options options() {
        return this.options;
    }

    public synchronized ChatLine arrive(ChatSource source, String raw, long now) {
        ChatSource from = source == null ? ChatSource.SERVER : source;
        String text = ChatTabs.plain(raw);
        if (this.options.tabs && from.kind == ChatSource.Kind.FRIEND && this.options.friends) {
            this.friendTab(from);
        }
        if (this.options.tabs && from.kind == ChatSource.Kind.PARTY && this.party == null) {
            this.party = new TabState(PARTY_TAB, TabKind.PARTY, "", "", null);
        }
        ChatLine earlier = this.options.stacking ? this.repeatOf(from, text, now) : null;
        ChatLine focus = this.focus();
        ChatLine line = new ChatLine(this.nextSeq++, from, text, now, earlier == null ? 1 : earlier.count + 1);
        if (earlier != null) {
            earlier.superseded = true;
            this.refresh = true;
        }
        this.push(line);
        if (earlier == null && !this.blocked(line)) {
            this.countUnread(line);
        }
        if (this.searching()) {
            this.recomputeMatches(focus == earlier ? line : focus);
        }
        return line;
    }

    public synchronized ChatLine adopt(String raw, long now) {
        ChatLine line = new ChatLine(this.nextSeq++, ChatSource.SERVER, ChatTabs.plain(raw), now, 1);
        this.push(line);
        return line;
    }

    private void push(ChatLine line) {
        this.history.addLast(line);
        while (this.history.size() > 5000) {
            this.history.removeFirst();
        }
    }

    private ChatLine repeatOf(ChatSource source, String text, long now) {
        if (text.isEmpty()) {
            return null;
        }
        int seen = 0;
        Iterator<ChatLine> newestFirst = this.history.descendingIterator();
        while (newestFirst.hasNext() && seen < 20) {
            ChatLine line = newestFirst.next();
            if (now - line.at > 60000L) {
                return null;
            }
            if (!line.source.equals(source)) continue;
            ++seen;
            if (line.superseded || !line.text.equals(text)) continue;
            return line;
        }
        return null;
    }

    private void countUnread(ChatLine line) {
        for (TabState tab : this.visibleTabs()) {
            if (tab.id.equals(this.active) || !this.accepts(tab, line)) continue;
            tab.unread = Math.min(999, tab.unread + 1);
        }
    }

    public synchronized boolean shown(ChatLine line) {
        if (line == null) {
            return true;
        }
        if (this.options.stacking && line.superseded) {
            return false;
        }
        if (this.blocked(line)) {
            return false;
        }
        TabState tab = this.state(this.active);
        if (tab != null && !this.accepts(tab, line)) {
            return false;
        }
        if (!this.searching()) {
            return true;
        }
        ChatLine focus = this.focus();
        return focus != null && this.contains(line) && line.seq <= focus.seq;
    }

    private boolean blocked(ChatLine line) {
        ChatFilter filter = this.hidden;
        return filter != null && line.source.kind != ChatSource.Kind.FRIEND && filter.matches(line.text);
    }

    private boolean accepts(TabState tab, ChatLine line) {
        ChatSource.Kind kind = line.source.kind;
        switch (tab.kind.ordinal()) {
            case 0: {
                return !this.options.tabs || kind == ChatSource.Kind.SERVER || kind == ChatSource.Kind.MILLIDA && !this.options.millida || kind == ChatSource.Kind.FRIEND && !this.options.friends;
            }
            case 1: {
                return kind == ChatSource.Kind.MILLIDA;
            }
            case 2: {
                return kind == ChatSource.Kind.PARTY;
            }
            case 3: {
                return kind == ChatSource.Kind.FRIEND && line.source.key.equals(tab.key);
            }
        }
        return tab.filter != null && tab.filter.matches(line.text);
    }

    private List<TabState> visibleTabs() {
        ArrayList<TabState> out = new ArrayList<TabState>();
        out.add(this.server);
        if (!this.options.tabs) {
            return out;
        }
        if (this.options.millida) {
            out.add(this.millida);
        }
        if (this.party != null) {
            out.add(this.party);
        }
        out.addAll(this.friends.values());
        out.addAll(this.custom);
        return out;
    }

    private TabState state(String id) {
        for (TabState tab : this.visibleTabs()) {
            if (!tab.id.equals(id)) continue;
            return tab;
        }
        return null;
    }

    public synchronized List<Tab> tabs() {
        ArrayList<Tab> out = new ArrayList<Tab>();
        for (TabState tab : this.visibleTabs()) {
            out.add(new Tab(tab.id, tab.kind, tab.title, tab.unread, tab.id.equals(this.active)));
        }
        return Collections.unmodifiableList(out);
    }

    public synchronized String active() {
        return this.active;
    }

    public synchronized boolean select(String id) {
        TabState tab = this.state(id);
        if (tab == null) {
            return false;
        }
        tab.unread = 0;
        if (!id.equals(this.active)) {
            this.active = id;
            this.refresh = true;
            this.recomputeMatches(null);
        }
        return true;
    }

    public synchronized boolean openFriend(ChatSource friend) {
        if (friend == null || friend.kind != ChatSource.Kind.FRIEND || !this.options.tabs || !this.options.friends) {
            return false;
        }
        return this.select(this.friendTab((ChatSource)friend).id);
    }

    public synchronized void closeTab(String id) {
        if (this.friends.remove(id) == null) {
            return;
        }
        if (id.equals(this.active)) {
            this.active = SERVER_TAB;
            this.recomputeMatches(null);
        }
        this.refresh = true;
    }

    private TabState friendTab(ChatSource friend) {
        String id = FRIEND_PREFIX + friend.key;
        TabState tab = this.friends.get(id);
        if (tab != null) {
            if (!friend.label.isEmpty()) {
                tab.title = friend.label;
            }
            return tab;
        }
        while (this.friends.size() >= 4) {
            String oldest = null;
            for (String each : this.friends.keySet()) {
                if (each.equals(this.active)) continue;
                oldest = each;
                break;
            }
            if (oldest == null) break;
            this.friends.remove(oldest);
        }
        tab = new TabState(id, TabKind.FRIEND, friend.key, friend.label.isEmpty() ? friend.key : friend.label, null);
        this.friends.put(id, tab);
        return tab;
    }

    public synchronized Route route(String typed) {
        String text;
        String string = text = typed == null ? "" : typed.trim();
        if (text.isEmpty() || text.startsWith("/")) {
            return new Route(RouteKind.SERVER, null);
        }
        TabState tab = this.state(this.active);
        TabKind kind = tab == null ? TabKind.SERVER : tab.kind;
        switch (kind.ordinal()) {
            case 1: {
                return new Route(RouteKind.MILLIDA, null);
            }
            case 3: {
                return new Route(RouteKind.FRIEND, tab.key);
            }
            case 2: {
                return new Route(RouteKind.BLOCKED, null);
            }
        }
        return new Route(RouteKind.SERVER, null);
    }

    public synchronized boolean takeRefresh() {
        boolean was = this.refresh;
        this.refresh = false;
        return was;
    }

    public synchronized void requestRefresh() {
        this.refresh = true;
    }

    public synchronized boolean searchOpen() {
        return this.searchOpen;
    }

    public synchronized void toggleSearch() {
        if (this.searchOpen) {
            this.closeSearch();
        } else {
            this.openSearch();
        }
    }

    public synchronized void openSearch() {
        if (this.searchOpen || !this.options.search) {
            return;
        }
        this.adding = false;
        this.searchOpen = true;
        this.openedPending = true;
        this.closedPending = false;
        this.query = "";
        this.matches = Collections.emptyList();
        this.current = 0;
        this.refresh = true;
    }

    public synchronized boolean closeSearch() {
        if (!this.searchOpen) {
            return false;
        }
        this.searchOpen = false;
        this.closedPending = !this.openedPending;
        this.openedPending = false;
        this.query = "";
        this.matches = Collections.emptyList();
        this.current = 0;
        this.refresh = true;
        return true;
    }

    public synchronized String syncInput(String typed) {
        String now;
        String string = now = typed == null ? "" : typed;
        if (this.openedPending) {
            this.openedPending = false;
            this.draft = now;
            return "";
        }
        if (this.closedPending) {
            this.closedPending = false;
            String back = this.draft == null ? "" : this.draft;
            this.draft = null;
            return back;
        }
        if (this.searchOpen) {
            this.query(now);
        }
        return null;
    }

    synchronized void query(String typed) {
        String next;
        String string = next = typed == null ? "" : typed.trim().toLowerCase(Locale.ROOT);
        if (next.length() > 64) {
            next = next.substring(0, 64);
        }
        if (next.equals(this.query)) {
            return;
        }
        this.query = next;
        this.recomputeMatches(null);
        this.refresh = true;
    }

    public synchronized String query() {
        return this.query;
    }

    public synchronized void older() {
        if (this.current + 1 < this.matches.size()) {
            ++this.current;
            this.refresh = true;
        }
    }

    public synchronized void newer() {
        if (this.current > 0) {
            --this.current;
            this.refresh = true;
        }
    }

    public synchronized int matchCount() {
        return this.matches.size();
    }

    public synchronized int matchIndex() {
        return this.matches.isEmpty() ? 0 : this.current + 1;
    }

    private boolean searching() {
        return this.searchOpen && !this.query.isEmpty();
    }

    private ChatLine focus() {
        return this.matches.isEmpty() ? null : this.matches.get(Math.min(this.current, this.matches.size() - 1));
    }

    private boolean contains(ChatLine line) {
        return line.text.toLowerCase(Locale.ROOT).contains(this.query);
    }

    private void recomputeMatches(ChatLine keep) {
        this.current = 0;
        if (!this.searching()) {
            this.matches = Collections.emptyList();
            return;
        }
        TabState tab = this.state(this.active);
        ArrayList<ChatLine> found = new ArrayList<ChatLine>();
        Iterator<ChatLine> newestFirst = this.history.descendingIterator();
        while (newestFirst.hasNext()) {
            ChatLine line = newestFirst.next();
            if (this.options.stacking && line.superseded || this.blocked(line) || tab != null && !this.accepts(tab, line) || !this.contains(line)) continue;
            if (line == keep) {
                this.current = found.size();
            }
            found.add(line);
        }
        this.matches = Collections.unmodifiableList(found);
    }

    public synchronized void requestPlus() {
        this.plusRequested = true;
    }

    public synchronized boolean takePlus() {
        boolean was = this.plusRequested;
        this.plusRequested = false;
        return was;
    }

    public synchronized boolean adding() {
        return this.adding;
    }

    public synchronized void startAdding() {
        this.closeSearch();
        this.adding = true;
    }

    public synchronized boolean stopAdding() {
        boolean was = this.adding;
        this.adding = false;
        return was;
    }

    public synchronized Plus plus(String typed, Friends lookup) {
        ChatSource friend;
        String text;
        String string = text = typed == null ? "" : typed.trim();
        if (text.isEmpty()) {
            return Plus.NOTHING;
        }
        if (text.indexOf(61) > 0) {
            ChatFilter filter = ChatFilter.one(text);
            if (filter == null) {
                return Plus.UNKNOWN;
            }
            String id = ChatTabs.customId(filter.name);
            if (this.state(id) != null) {
                this.select(id);
            } else {
                this.selectAfterConfigure = id;
            }
            this.adding = false;
            return Plus.CUSTOM;
        }
        ChatSource chatSource = friend = lookup == null ? null : lookup.find(text);
        if (friend == null || !this.openFriend(friend)) {
            return Plus.UNKNOWN;
        }
        this.adding = false;
        return Plus.FRIEND;
    }

    synchronized List<ChatLine> history() {
        return Collections.unmodifiableList(new ArrayList<ChatLine>(this.history));
    }

    static Map<String, Integer> unreadById(List<Tab> tabs) {
        LinkedHashMap<String, Integer> out = new LinkedHashMap<String, Integer>();
        for (Tab tab : tabs) {
            out.put(tab.id, tab.unread);
        }
        return out;
    }

    private static final class TabState {
        final String id;
        final TabKind kind;
        final String key;
        final ChatFilter filter;
        String title;
        int unread;

        TabState(String id, TabKind kind, String key, String title, ChatFilter filter) {
            this.id = id;
            this.kind = kind;
            this.key = key;
            this.title = title;
            this.filter = filter;
        }
    }

    public static enum TabKind {
        SERVER,
        MILLIDA,
        PARTY,
        FRIEND,
        CUSTOM;

    }

    public static final class Options {
        public static final Options DEFAULT = new Options(true, true, true, true, true, "");
        public final boolean tabs;
        public final boolean millida;
        public final boolean friends;
        public final boolean search;
        public final boolean stacking;
        public final String custom;
        public final String hide;

        public Options(boolean tabs, boolean millida, boolean friends, boolean search, boolean stacking, String custom) {
            this(tabs, millida, friends, search, stacking, custom, "");
        }

        public Options(boolean tabs, boolean millida, boolean friends, boolean search, boolean stacking, String custom, String hide) {
            this.tabs = tabs;
            this.millida = millida;
            this.friends = friends;
            this.search = search;
            this.stacking = stacking;
            this.custom = custom == null ? "" : custom;
            this.hide = hide == null ? "" : hide;
        }

        public boolean equals(Object other) {
            if (!(other instanceof Options)) {
                return false;
            }
            Options that = (Options)other;
            return this.tabs == that.tabs && this.millida == that.millida && this.friends == that.friends && this.search == that.search && this.stacking == that.stacking && this.custom.equals(that.custom) && this.hide.equals(that.hide);
        }

        public int hashCode() {
            return (this.custom.hashCode() * 31 + this.hide.hashCode()) * 31 + (this.tabs ? 1 : 0) + (this.millida ? 2 : 0) + (this.friends ? 4 : 0) + (this.search ? 8 : 0) + (this.stacking ? 16 : 0);
        }
    }

    public static final class Tab {
        public final String id;
        public final TabKind kind;
        public final String title;
        public final int unread;
        public final boolean active;

        Tab(String id, TabKind kind, String title, int unread, boolean active) {
            this.id = id;
            this.kind = kind;
            this.title = title;
            this.unread = unread;
            this.active = active;
        }
    }

    public static final class Route {
        public final RouteKind kind;
        public final String key;

        Route(RouteKind kind, String key) {
            this.kind = kind;
            this.key = key;
        }
    }

    public static enum RouteKind {
        SERVER,
        MILLIDA,
        FRIEND,
        BLOCKED;

    }

    public static enum Plus {
        NOTHING,
        FRIEND,
        CUSTOM,
        UNKNOWN;

    }

    public static interface Friends {
        public ChatSource find(String var1);
    }
}

