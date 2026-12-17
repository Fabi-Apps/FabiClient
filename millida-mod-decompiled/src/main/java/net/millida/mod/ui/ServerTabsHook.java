/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_124
 *  net.minecraft.class_2561
 *  net.minecraft.class_2588
 *  net.minecraft.class_310
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_339
 *  net.minecraft.class_4185
 *  net.minecraft.class_4267
 *  net.minecraft.class_4267$class_4270
 *  net.minecraft.class_4267$class_504
 *  net.minecraft.class_437
 *  net.minecraft.class_500
 *  net.minecraft.class_5250
 *  net.minecraft.class_5348
 *  net.minecraft.class_6382
 *  net.minecraft.class_641
 *  net.minecraft.class_642
 *  net.minecraft.class_642$class_8678
 *  net.minecraft.class_7919
 */
package net.millida.mod.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.hud.HudHooks;
import net.millida.core.ui.FeaturedEvents;
import net.millida.core.ui.ServerTabs;
import net.millida.core.ui.ServerTabsLayout;
import net.millida.mod.compat.Compat;
import net.millida.mod.ui.GuiBlit;
import net.millida.mod.ui.HostingScreens;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_2588;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_4185;
import net.minecraft.class_4267;
import net.minecraft.class_437;
import net.minecraft.class_500;
import net.minecraft.class_5250;
import net.minecraft.class_5348;
import net.minecraft.class_6382;
import net.minecraft.class_641;
import net.minecraft.class_642;
import net.minecraft.class_7919;

public final class ServerTabsHook {
    private static final int TAB_HEIGHT = 20;
    private static final long RETRY_MILLIS = 15000L;
    private static final int HEADER_HEIGHT = 13;
    private static final int EMPTY_HEIGHT = 28;
    private static final int ICON = 32;
    private static final Map<class_437, Integer> TAB = new WeakHashMap<class_437, Integer>();

    private ServerTabsHook() {
    }

    public static void add(class_437 screen, Iterable<?> listeners, Consumer<class_339> add) {
        HostingScreens.register();
        try {
            if (!(screen instanceof class_500)) {
                return;
            }
            class_4267 list = null;
            for (Object listener : listeners) {
                if (listener instanceof Keeper) {
                    ((Keeper)((Object)listener)).moved();
                    return;
                }
                if (!(listener instanceof class_4267)) continue;
                list = (class_4267)listener;
            }
            if (list == null) {
                return;
            }
            Keeper keeper = new Keeper((class_500)screen, list, listeners);
            for (class_4185 each : keeper.tabs) {
                add.accept((class_339)each);
            }
            add.accept((class_339)keeper.ownServer);
            add.accept(keeper);
            keeper.sync();
        }
        catch (LinkageError | RuntimeException throwable) {
            // empty catch block
        }
    }

    private static FriendsFeed feed() {
        HudHooks.Sources sources = HudHooks.sources();
        return sources == null ? null : sources.friends();
    }

    private static final class Keeper
    extends class_339 {
        private final class_500 screen;
        private final class_4267 list;
        private final class_4185[] tabs = new class_4185[4];
        private final class_4185 ownServer;
        private class_4185 edit;
        private class_4185 delete;
        private class_4185 refresh;
        private int tab = 0;
        private int appliedTop = Integer.MIN_VALUE;
        private int appliedHeight = Integer.MIN_VALUE;
        private int baseTop;
        private int baseHeight;
        private int appliedStrip = Integer.MIN_VALUE;
        private long retryAt;
        private final int[] iconX = new int[4];
        private final String[] tipped = new String[4];
        private final Object[] icons = new Object[4];
        private List<class_4267.class_504> ours;
        private String shown = "";
        private long checked;
        private boolean broken;

        Keeper(class_500 screen, class_4267 list, Iterable<?> listeners) {
            super(0, 0, 0, 0, (class_2561)class_2561.method_43473());
            int i;
            this.screen = screen;
            this.list = list;
            this.field_22763 = false;
            Integer was = TAB.get(screen);
            this.tab = was == null ? 0 : was;
            for (i = 0; i < this.icons.length; ++i) {
                this.icons[i] = Compat.id("millida", ServerTabs.TAB_ICONS[i]);
            }
            for (i = 0; i < this.tabs.length; ++i) {
                int target = i;
                this.tabs[i] = class_4185.method_46430((class_2561)class_2561.method_43471((String)ServerTabs.TAB_KEYS[i]), pressed -> this.choose(target)).method_46434(0, 0, 80, 20).method_46431();
            }
            this.ownServer = class_4185.method_46430((class_2561)class_2561.method_43471((String)"millida.servers.own_server"), pressed -> HostingScreens.open((class_437)screen)).method_46434(0, 0, 74, 20).method_46431();
            this.ownServer.field_22764 = false;
            this.findButtons(listeners);
            FriendsFeed feed = ServerTabsHook.feed();
            if (feed != null && feed.signedIn()) {
                feed.refresh();
            }
            ServerTabs.refresh(System.currentTimeMillis(), feed);
            FeaturedEvents.client().opened();
        }

        private void findButtons(Iterable<?> listeners) {
            for (Object listener : listeners) {
                String key;
                if (!(listener instanceof class_4185) || listener == this.ownServer) continue;
                class_4185 button = (class_4185)listener;
                String string = key = button.method_25369().method_10851() instanceof class_2588 ? ((class_2588)button.method_25369().method_10851()).method_11022() : "";
                if (key.equals("selectServer.edit")) {
                    this.edit = button;
                    continue;
                }
                if (key.equals("selectServer.delete")) {
                    this.delete = button;
                    continue;
                }
                if (!key.equals("selectServer.refresh")) continue;
                this.refresh = button;
            }
        }

        void moved() {
            this.appliedTop = Integer.MIN_VALUE;
            this.sync();
        }

        private void choose(int target) {
            this.tab = target;
            TAB.put((class_437)this.screen, target);
            this.shown = "";
            this.list.method_20122((class_4267.class_504)null);
            this.list.method_44382(0.0);
            this.sync();
        }

        protected void method_48579(class_332 graphics, int mouseX, int mouseY, float delta) {
            this.sync();
            if (this.broken) {
                return;
            }
            for (int i = 0; i < this.tabs.length; ++i) {
                if (!this.tabs[i].field_22764) continue;
                GuiBlit.draw(graphics, this.icons[i], this.iconX[i], this.tabs[i].method_46427() + 2, 16, 16);
            }
        }

        void sync() {
            if (this.broken) {
                return;
            }
            try {
                this.layout();
                this.content();
                this.buttons();
            }
            catch (LinkageError | RuntimeException unsupported) {
                this.broken = true;
                for (class_4185 each : this.tabs) {
                    each.field_22764 = false;
                }
                this.ownServer.field_22764 = false;
                try {
                    this.list.method_20125(this.screen.method_2529());
                }
                catch (LinkageError | RuntimeException throwable) {
                    // empty catch block
                }
            }
        }

        private void layout() {
            boolean[] on;
            class_327 font = class_310.method_1551().field_1772;
            if (this.list.method_46427() != this.appliedTop || this.list.method_25364() != this.appliedHeight) {
                this.baseTop = this.list.method_46427();
                this.baseHeight = this.list.method_25364();
                this.appliedStrip = Integer.MIN_VALUE;
            }
            if (!(on = ServerTabs.tabs(ServerTabs.featured()))[this.tab]) {
                this.choose(0);
                return;
            }
            List<ServerTabs.Server> friends = ServerTabs.friendServers(ServerTabsHook.feed());
            int playing = ServerTabs.friendsPlaying(friends);
            class_2561[] labels = new class_2561[this.tabs.length];
            int[] widths = new int[this.tabs.length];
            for (int i = 0; i < this.tabs.length; ++i) {
                labels[i] = i == 2 && playing > 0 ? class_2561.method_43469((String)"millida.servers.friends_count", (Object[])new Object[]{playing}) : class_2561.method_43471((String)ServerTabs.TAB_KEYS[i]);
                widths[i] = on[i] ? font.method_27525((class_5348)labels[i]) : -1;
            }
            int n = this.screen.field_22789;
            Objects.requireNonNull(font);
            ServerTabsLayout place = ServerTabsLayout.of(n, this.baseTop, 9, widths);
            if (this.appliedStrip != place.strip) {
                this.appliedStrip = place.strip;
                this.appliedTop = this.baseTop + place.strip;
                this.appliedHeight = Math.max(36, this.baseHeight - place.strip);
                this.list.method_57714(this.list.method_25368(), this.appliedHeight, this.appliedTop);
            }
            for (int i = 0; i < this.tabs.length; ++i) {
                String tip;
                class_2561 label;
                class_4185 button = this.tabs[i];
                button.field_22764 = on[i];
                if (!on[i]) continue;
                button.method_46421(place.x[i]);
                button.method_46419(place.y);
                button.method_25358(place.width[i]);
                button.field_22763 = i != this.tab;
                Object object = label = i == this.tab ? labels[i].method_27661().method_27692(class_124.field_1054) : labels[i];
                if (place.iconOnly) {
                    this.iconX[i] = place.x[i] + (place.width[i] - 16) / 2;
                    button.method_25355((class_2561)class_2561.method_43473());
                } else {
                    this.iconX[i] = ServerTabsLayout.iconX(place.x[i], place.width[i], widths[i]);
                    StringBuilder pad = new StringBuilder();
                    for (int k = 0; k < ServerTabsLayout.padSpaces(); ++k) {
                        pad.append(' ');
                    }
                    button.method_25355((class_2561)class_2561.method_43470((String)pad.toString()).method_10852(label));
                }
                String string = tip = place.iconOnly ? labels[i].getString() : null;
                if (!(tip == null ? this.tipped[i] != null : !tip.equals(this.tipped[i]))) continue;
                this.tipped[i] = tip;
                button.method_47400(tip == null ? null : class_7919.method_47407((class_2561)labels[i]));
            }
        }

        private void content() {
            int state;
            boolean refilled;
            long now = System.currentTimeMillis();
            FriendsFeed feed = ServerTabsHook.feed();
            if (this.tab == 3) {
                if (this.ours != null) {
                    this.drop();
                    this.list.method_20125(this.screen.method_2529());
                }
                return;
            }
            boolean bl = refilled = this.ours == null || this.list.method_25396().size() != this.ours.size() || !this.ours.isEmpty() && this.list.method_25396().get(0) != this.ours.get(0);
            if (!refilled && now - this.checked < 400L) {
                return;
            }
            this.checked = now;
            ServerTabs.refresh(now, feed);
            int n = state = feed == null ? 0 : ServerTabs.friendsState(feed.signedIn(), feed.loaded(), feed.error());
            if (state == 2 && now >= this.retryAt) {
                this.retryAt = now + 15000L;
                feed.refresh();
            }
            List<ServerTabs.Row> rows = ServerTabs.rows(this.tab, ServerTabs.featured(), ServerTabs.friendServers(feed), state);
            class_641 servers = this.screen.method_2529();
            String signature = this.signature(rows, servers);
            if (!refilled && signature.equals(this.shown)) {
                return;
            }
            this.shown = signature;
            class_4267.class_504 selected = (class_4267.class_504)this.list.method_25334();
            ArrayList<Object> lan = new ArrayList<Object>();
            for (Object each : this.list.method_25396()) {
                if (each instanceof class_4267.class_4270) continue;
                lan.add(each);
            }
            ArrayList<class_4267.class_504> made = new ArrayList<class_4267.class_504>();
            for (ServerTabs.Row row : rows) {
                if (row.kind == 0) {
                    made.add((class_4267.class_504)new Label(this.list, this.screen, (class_2561)class_2561.method_43471((String)row.key), true));
                    continue;
                }
                if (row.kind == 3) {
                    made.add((class_4267.class_504)new Label(this.list, this.screen, (class_2561)class_2561.method_43471((String)row.key), false));
                    continue;
                }
                if (row.kind == 1) {
                    made.add((class_4267.class_504)new Tile(this.list, this.screen, new class_642(row.server.name, row.server.address, class_642.class_8678.field_45611), row.server));
                    continue;
                }
                for (int i = 0; i < servers.method_2984(); ++i) {
                    made.add((class_4267.class_504)new Tile(this.list, this.screen, servers.method_2982(i), null));
                }
            }
            made.addAll(lan);
            List<class_4267.class_504> old = this.ours;
            this.list.method_25314(made);
            this.ours = made;
            FeaturedEvents.client().viewed(rows);
            Keeper.close(old);
            class_4267.class_504 again = this.match(selected);
            if (again != null) {
                this.list.method_20122(again);
            }
        }

        private void buttons() {
            boolean friends;
            boolean foreign;
            class_4267.class_504 selected = (class_4267.class_504)this.list.method_25334();
            boolean bl = foreign = selected instanceof Label || selected instanceof Tile && ((Tile)selected).meta != null;
            if (foreign) {
                if (this.edit != null) {
                    this.edit.field_22763 = false;
                }
                if (this.delete != null) {
                    this.delete.field_22763 = false;
                }
            }
            boolean bl2 = friends = this.tab == 2;
            if (this.refresh != null) {
                this.refresh.field_22764 = !friends;
                this.ownServer.method_46421(this.refresh.method_46426());
                this.ownServer.method_46419(this.refresh.method_46427());
                this.ownServer.method_25358(this.refresh.method_25368());
                this.ownServer.field_22764 = friends;
            } else {
                this.ownServer.field_22764 = false;
            }
        }

        private class_4267.class_504 match(class_4267.class_504 selected) {
            if (!(selected instanceof class_4267.class_4270) || selected instanceof Label) {
                return null;
            }
            class_642 data = ((class_4267.class_4270)selected).method_20133();
            for (class_4267.class_504 each : this.ours) {
                class_642 mine;
                if (!(each instanceof Tile) || (mine = ((Tile)each).method_20133()) != data && !ServerTabs.key(mine.field_3761).equals(ServerTabs.key(data.field_3761))) continue;
                return each;
            }
            return null;
        }

        private String signature(List<ServerTabs.Row> rows, class_641 servers) {
            StringBuilder out = new StringBuilder().append(this.tab).append('|').append(servers.method_2984());
            for (ServerTabs.Row row : rows) {
                out.append('|').append(row.kind).append(row.key);
                if (row.server == null) continue;
                out.append(row.server.address).append(row.server.name).append(row.server.hosting).append(row.server.players);
            }
            for (int i = 0; i < servers.method_2984(); ++i) {
                out.append('|').append(System.identityHashCode(servers.method_2982(i)));
            }
            return out.toString();
        }

        private void drop() {
            List<class_4267.class_504> old = this.ours;
            this.ours = null;
            this.shown = "";
            Keeper.close(old);
        }

        private static void close(List<class_4267.class_504> entries) {
            if (entries == null) {
                return;
            }
            for (class_4267.class_504 each : entries) {
                if (!(each instanceof Tile) && !(each instanceof Label)) continue;
                each.close();
            }
        }

        public boolean method_25405(double x, double y) {
            return false;
        }

        protected void method_47399(class_6382 output) {
        }
    }

    private static final class Label
    extends class_4267.class_4270 {
        private final class_2561 text;
        private final boolean header;

        Label(class_4267 list, class_500 screen, class_2561 text, boolean header) {
            class_4267 class_42672 = list;
            Objects.requireNonNull(class_42672);
            super(class_42672, screen, new class_642("", "", class_642.class_8678.field_45611));
            this.text = header ? text.method_27661().method_27692(class_124.field_1067) : text;
            this.header = header;
        }

        public void method_73383(int height) {
            super.method_73383(this.header ? 13 : 28);
        }

        public void method_25343(class_332 graphics, int mouseX, int mouseY, boolean hovered, float delta) {
            class_327 font = class_310.method_1551().field_1772;
            if (this.header) {
                graphics.method_51439(font, this.text, this.method_73380(), this.method_73382() + 1, -5725542, false);
            } else {
                graphics.method_51439(font, this.text, this.method_73388() - font.method_27525((class_5348)this.text) / 2, this.method_73385() - 4, -5725542, true);
            }
        }

        public boolean method_25402(class_11909 event, boolean doubleClick) {
            return false;
        }

        public boolean method_25404(class_11908 event) {
            return false;
        }

        public void method_74043() {
        }

        public class_2561 method_37006() {
            return this.text;
        }
    }

    private static final class Tile
    extends class_4267.class_4270 {
        final ServerTabs.Server meta;

        Tile(class_4267 list, class_500 screen, class_642 data, ServerTabs.Server meta) {
            class_4267 class_42672 = list;
            Objects.requireNonNull(class_42672);
            super(class_42672, screen, data);
            this.meta = meta;
        }

        public void method_25343(class_332 graphics, int mouseX, int mouseY, boolean hovered, float delta) {
            super.method_25343(graphics, mouseX, mouseY, hovered, delta);
            if (this.meta == null) {
                return;
            }
            class_327 font = class_310.method_1551().field_1772;
            class_642 data = this.method_20133();
            int x = this.method_73380() + 32 + 3 + font.method_1727(data.field_3752) + 4;
            int y = this.method_73382() + 1;
            int right = this.method_73389() - (data.field_3753 == null ? 0 : font.method_27525((class_5348)data.field_3753)) - 24;
            for (ServerTabs.Badge badge : ServerTabs.badges(this.meta)) {
                class_5250 text = badge.argument == null ? class_2561.method_43471((String)badge.key) : class_2561.method_43469((String)badge.key, (Object[])new Object[]{badge.argument});
                int width = font.method_27525((class_5348)text) + 4;
                if (x + width > right) {
                    return;
                }
                graphics.method_25294(x, y - 1, x + width, y + 9, badge.background);
                graphics.method_51439(font, (class_2561)text, x + 2, y, badge.text, false);
                x += width + 3;
            }
        }

        public void method_74043() {
            if (this.meta != null) {
                FeaturedEvents.client().clicked(this.meta, System.currentTimeMillis());
            }
            super.method_74043();
        }

        public boolean method_25404(class_11908 event) {
            return !event.method_74239() && super.method_25404(event);
        }

        public boolean method_25402(class_11909 event, boolean doubleClick) {
            double left = event.comp_4798() - (double)this.method_73380();
            if (left >= 0.0 && left < 32.0 && event.method_74245() == 0) {
                this.method_74043();
                return true;
            }
            return super.method_25402(event, doubleClick);
        }
    }
}

