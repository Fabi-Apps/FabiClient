/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.millida.core.friends.ChatDraft;
import net.millida.core.friends.FriendsCodec;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.hud.Clipboard;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudFeed;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Heads;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.view.HubApp;
import net.millida.core.hud.view.HubFrame;
import net.millida.core.hud.view.HubSocial;
import net.millida.core.hud.view.HubView;
import net.millida.core.hud.view.HubWindow;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.PartyView;
import net.millida.core.i18n.Lang;
import net.millida.core.party.PartyCodec;
import net.millida.core.party.PartyFeed;
import net.millida.core.party.PartyLook;
import net.millida.core.party.PartyMates;
import net.millida.core.sound.UiSounds;

final class HubPartyApp
extends HubApp {
    static final int TAB_GROUP = 0;
    static final int TAB_CREATE = 1;
    static final int TAB_JOIN = 2;
    static final int FIELD_NONE = 0;
    static final int FIELD_NAME = 1;
    static final int FIELD_CODE = 2;
    static final int NAME_MAX = 24;
    static final int CODE_MAX = 16;
    static final float MEMBER_HEIGHT = 112.0f;
    static final float MEMBER_MIN_WIDTH = 330.0f;
    static final String PEARL = "minecraft:ender_pearl";
    static final String APPLE = "minecraft:golden_apple";
    static final String[] ICONS = PartyLook.ICONS;
    static final int[] COLOURS = PartyLook.COLOURS;
    static final String[] ARMOR_ICONS = new String[]{"hat", "shirt", "pants", "shoes"};
    private static final Map<String, PartyLook> LOOKS = new HashMap<String, PartyLook>();
    private final ChatDraft name = new ChatDraft(24);
    private final ChatDraft code = new ChatDraft(16);
    private int tab = 0;
    private int field = 0;
    private String icon = ICONS[0];
    private int colour = COLOURS[0];
    private boolean open = true;
    private PartyLook pending;
    private boolean busy;
    private boolean inviting;
    private String editing;
    private String selected;
    private String partyCode;
    private String codeFor;
    private int scroll;
    private int scrollMax;

    HubPartyApp() {
        super("party", "hub.app.party", "h-party", -30148, 780, 640);
    }

    @Override
    int[] place(int hubWidth, int hubHeight) {
        return HubWindow.centred(hubWidth, hubHeight, 780, Math.min(640, hubHeight - 220), 0);
    }

    @Override
    void render(HubFrame frame, int x, int y, int width, int height) {
        PartyCodec.Party current;
        PartyFeed party = HubSocial.party();
        if (party == null || !party.signedIn()) {
            frame.signIn(x, y, width, height, "shield", Lang.tr("hub.app.party"), "hub:party:signin");
            return;
        }
        if (frame.live) {
            party.seen(frame.now);
        }
        if ((current = party.party()) != null && this.pending != null && !LOOKS.containsKey(current.id)) {
            LOOKS.put(current.id, this.pending);
            this.pending = null;
        }
        float cx = x;
        cx += frame.chip(cx, y, Lang.tr("hub.party.tab_group"), null, this.tab == 0, "hub:pt:tab:0", this.tabAction(0)) + frame.u(6.0f);
        cx += frame.chip(cx, y, Lang.tr("hub.party.tab_create"), null, this.tab == 1, "hub:pt:tab:1", this.tabAction(1)) + frame.u(6.0f);
        frame.chip(cx, y, Lang.tr("hub.party.tab_join"), party.invites().isEmpty() ? null : String.valueOf(party.invites().size()), this.tab == 2, "hub:pt:tab:2", this.tabAction(2));
        float top = (float)y + frame.u(34.0f) + frame.u(12.0f);
        float bottom = y + height;
        if (!party.loaded()) {
            boolean failed = party.error() != null;
            frame.empty(x, top, width, bottom - top, "shield", failed ? Lang.tr("party.load_failed") : Lang.tr("party.loading"), failed ? party.error() : "");
            return;
        }
        HubFrame inner = frame.within(x, top, width, bottom - top);
        frame.canvas.clip(x, Math.round(top), x + width, Math.round(bottom));
        float start = top - (float)this.scroll;
        float end = this.tab == 1 ? this.create(inner, party, current, x, start, width) : (this.tab == 2 ? this.join(inner, party, current, x, start, width) : (current == null ? this.outside(inner, x, start, width, bottom - top) : this.group(inner, party, current, x, start, width)));
        frame.canvas.unclip();
        this.scrollMax = Math.max(0, Math.round(end - start - (bottom - top)));
        this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
    }

    private Runnable tabAction(final int which) {
        return new Runnable(){

            @Override
            public void run() {
                if (HubPartyApp.this.tab != which) {
                    UiSounds.tab();
                }
                if (HubPartyApp.this.editing != null) {
                    HubPartyApp.this.stopEditing();
                }
                HubPartyApp.this.tab = which;
                HubPartyApp.this.field = 0;
                HubPartyApp.this.scroll = 0;
            }
        };
    }

    private float outside(HubFrame frame, float x, float y, float width, float height) {
        float h = Math.max(frame.u(260.0f), height);
        frame.empty(x, y, width, h - frame.u(60.0f), "shield", Lang.tr("hub.party.none"), Lang.tr("hub.party.none_hint"));
        String make = Lang.tr("hub.party.create_short");
        String enter = Lang.tr("hub.party.tab_join");
        float mw = frame.buttonWidth(make);
        float ew = frame.buttonWidth(enter);
        float bx = x + (width - mw - ew - frame.u(8.0f)) / 2.0f;
        float by = y + h - frame.u(60.0f);
        frame.button(bx, by, mw, frame.u(34.0f), make, MenuLook.Kind.GREEN, "hub:pt:none:create", this.tabAction(1));
        frame.button(bx + mw + frame.u(8.0f), by, ew, frame.u(34.0f), enter, MenuLook.Kind.DARK, "hub:pt:none:join", this.tabAction(2));
        return y + h;
    }

    private float form(HubFrame frame, float x, float y, float width) {
        float label = frame.u(110.0f);
        float fx = x + label;
        float fw = Math.min(width - label, frame.u(420.0f));
        float row = y;
        frame.text(Lang.tr("hub.party.name"), x, row + frame.u(10.0f), frame.u(13.0f), -1460801554);
        frame.look.field(frame.canvas, fx, row, fw, frame.u(34.0f), this.name.text(), Lang.tr("hub.party.name_hint"), this.field == 1, frame.now);
        frame.hit(fx, row, fw, frame.u(34.0f), new Runnable(){

            @Override
            public void run() {
                HubPartyApp.this.field = 1;
            }
        });
        frame.text(Lang.tr("hub.party.icon"), x, (row += frame.u(34.0f) + frame.u(14.0f)) + frame.u(10.0f), frame.u(13.0f), -1460801554);
        float cell = frame.u(36.0f);
        for (int i = 0; i < ICONS.length; ++i) {
            final String each = ICONS[i];
            float ix = fx + (float)i * (cell + frame.u(4.0f));
            boolean on = each.equals(this.icon);
            float lit = frame.hover("hub:pt:icon:" + each, frame.over(ix, row, cell, cell));
            frame.plate(ix, row, cell, cell, on ? this.colour : MenuLook.mix(frame.modern() ? -15066339 : -14474201, frame.modern() ? -14671580 : -14013650, lit));
            frame.icon(each, ix + frame.u(8.0f), row + frame.u(8.0f), cell - frame.u(16.0f), on ? -654311424 : -1460801554);
            frame.hit(ix, row, cell, cell, new Runnable(){

                @Override
                public void run() {
                    HubPartyApp.this.icon = each;
                }
            });
        }
        frame.text(Lang.tr("hub.party.colour"), x, (row += cell + frame.u(14.0f)) + frame.u(8.0f), frame.u(13.0f), -1460801554);
        float swatch = frame.u(28.0f);
        for (int i = 0; i < COLOURS.length; ++i) {
            final int each = COLOURS[i];
            float sx = fx + (float)i * (swatch + frame.u(8.0f));
            if (each == this.colour) {
                frame.rect(sx - frame.u(3.0f), row - frame.u(3.0f), swatch + frame.u(6.0f), swatch + frame.u(6.0f), -1183762);
            }
            frame.rect(sx, row, swatch, swatch, each);
            frame.hit(sx, row, swatch, swatch, new Runnable(){

                @Override
                public void run() {
                    HubPartyApp.this.colour = each;
                }
            });
        }
        frame.text(Lang.tr("hub.party.access"), x, (row += swatch + frame.u(16.0f)) + frame.u(10.0f), frame.u(13.0f), -1460801554);
        float ax = fx;
        ax += frame.chip(ax, row, Lang.tr("hub.party.open"), null, this.open, "hub:pt:open", new Runnable(){

            @Override
            public void run() {
                HubPartyApp.this.open = true;
            }
        }) + frame.u(6.0f);
        frame.chip(ax, row, Lang.tr("hub.party.closed"), null, !this.open, "hub:pt:closed", new Runnable(){

            @Override
            public void run() {
                HubPartyApp.this.open = false;
            }
        });
        row += frame.u(34.0f) + frame.u(6.0f);
        for (String line : frame.wrap(Lang.tr(this.open ? "hub.party.open_hint" : "hub.party.closed_hint"), frame.u(12.0f), false, fw)) {
            frame.text(line, fx, row, frame.u(12.0f), -2131890194);
            row += frame.u(12.0f) * 1.35f;
        }
        float cardH = frame.u(56.0f);
        frame.panel(fx, row += frame.u(10.0f), fw, cardH);
        String shownName = this.name.text().trim().isEmpty() ? Lang.tr("hub.party.new") : this.name.text().trim();
        HubPartyApp.badge(frame, this.icon, this.colour, fx + frame.u(10.0f), row + frame.u(10.0f), frame.u(36.0f));
        frame.bold(frame.fit(shownName, frame.u(14.0f), true, fw - frame.u(70.0f)), fx + frame.u(56.0f), row + frame.u(10.0f), frame.u(14.0f), -1183762);
        frame.text(Lang.tr(this.open ? "hub.party.open" : "hub.party.closed"), fx + frame.u(56.0f), row + frame.u(10.0f) + frame.u(14.0f) * 1.3f + frame.u(2.0f), frame.u(12.0f), -2131890194);
        return row + cardH + frame.u(14.0f);
    }

    private float create(HubFrame frame, final PartyFeed party, PartyCodec.Party current, float x, float y, float width) {
        float fx = x + frame.u(110.0f);
        float row = this.form(frame, x, y, width);
        String make = Lang.tr("hub.party.create");
        float mw = frame.buttonWidth(make);
        if (current != null) {
            frame.text(Lang.tr("hub.party.already"), fx, row + frame.u(10.0f), frame.u(12.0f), -2131890194);
            return row + frame.u(40.0f);
        }
        frame.button(fx, row, mw, frame.u(34.0f), make, MenuLook.Kind.GREEN, "hub:pt:create", new Runnable(){

            @Override
            public void run() {
                if (HubPartyApp.this.busy) {
                    return;
                }
                HubPartyApp.this.busy = true;
                final PartyLook look = new PartyLook(HubPartyApp.this.name.text().trim(), HubPartyApp.this.icon, HubPartyApp.this.colour, HubPartyApp.this.open);
                party.create(look, new PartyFeed.Done(){

                    @Override
                    public void done(String error) {
                        HubPartyApp.this.busy = false;
                        if (error != null) {
                            HubSocial.say(error);
                            return;
                        }
                        HubPartyApp.this.pending = look;
                        HubPartyApp.this.tab = 0;
                        HubPartyApp.this.inviting = true;
                        HubPartyApp.this.field = 0;
                        HubPartyApp.this.name.clear();
                        HubSocial.say(Lang.tr("party.created"));
                    }
                });
            }
        });
        return row + frame.u(48.0f);
    }

    private void edit(PartyCodec.Party current, PartyLook look) {
        this.editing = current.id;
        this.name.clear();
        for (int i = 0; look != null && i < look.name.length(); ++i) {
            this.name.type(look.name.charAt(i));
        }
        this.icon = look == null ? ICONS[0] : look.icon;
        this.colour = look == null ? COLOURS[0] : look.colour;
        this.open = look == null || look.open;
        this.field = 0;
        this.scroll = 0;
    }

    private void stopEditing() {
        this.editing = null;
        this.field = 0;
        this.scroll = 0;
        this.name.clear();
    }

    private float restyle(HubFrame frame, final PartyFeed party, final PartyCodec.Party current, float x, float y, float width) {
        frame.caption(Lang.tr("hub.party.look"), x, y);
        float row = this.form(frame, x, y + frame.u(28.0f), width);
        float fx = x + frame.u(110.0f);
        String save = Lang.tr("hub.party.look_save");
        String cancel = Lang.tr("hub.party.look_cancel");
        float sw = frame.buttonWidth(save);
        frame.button(fx, row, sw, frame.u(34.0f), save, MenuLook.Kind.GREEN, "hub:pt:look:save", new Runnable(){

            @Override
            public void run() {
                HubPartyApp.this.saveLook(party, current.id);
            }
        });
        frame.button(fx + sw + frame.u(8.0f), row, frame.buttonWidth(cancel), frame.u(34.0f), cancel, MenuLook.Kind.DARK, "hub:pt:look:cancel", new Runnable(){

            @Override
            public void run() {
                HubPartyApp.this.stopEditing();
            }
        });
        return row + frame.u(48.0f);
    }

    private void saveLook(PartyFeed party, final String partyId) {
        if (this.busy) {
            return;
        }
        this.busy = true;
        final PartyLook look = new PartyLook(this.name.text().trim(), this.icon, this.colour, this.open);
        party.look(look, new PartyFeed.Done(){

            @Override
            public void done(String error) {
                HubPartyApp.this.busy = false;
                if (error != null) {
                    HubSocial.say(error);
                    return;
                }
                LOOKS.put(partyId, look);
                HubPartyApp.this.stopEditing();
                HubSocial.say(Lang.tr("hub.party.look_saved"));
            }
        });
    }

    private float join(HubFrame frame, final PartyFeed party, PartyCodec.Party current, float x, float y, float width) {
        float row = y;
        frame.caption(Lang.tr("hub.party.code"), x, row);
        String go = Lang.tr("hub.party.enter");
        float gw = frame.buttonWidth(go);
        float fw = Math.min(frame.u(260.0f), width - gw - frame.u(8.0f));
        frame.look.field(frame.canvas, x, row += frame.u(24.0f), fw, frame.u(34.0f), this.code.text(), Lang.tr("hub.party.code_hint"), this.field == 2, frame.now);
        frame.hit(x, row, fw, frame.u(34.0f), new Runnable(){

            @Override
            public void run() {
                HubPartyApp.this.field = 2;
            }
        });
        frame.button(x + fw + frame.u(8.0f), row, gw, frame.u(34.0f), go, MenuLook.Kind.GREEN, "hub:pt:join", new Runnable(){

            @Override
            public void run() {
                HubPartyApp.this.joinByCode(party);
            }
        });
        frame.caption(Lang.tr("party.invites"), x, row += frame.u(34.0f) + frame.u(18.0f));
        row += frame.u(24.0f);
        List<PartyCodec.Invite> invites = party.invites();
        if (invites.isEmpty()) {
            frame.text(Lang.tr("hub.party.no_invites"), x + frame.u(4.0f), row, frame.u(13.0f), -2131890194);
            return row + frame.u(24.0f);
        }
        for (final PartyCodec.Invite invite : invites) {
            float rowH = frame.u(52.0f);
            Heads.draw(frame.canvas, invite.fromNick, x + frame.u(4.0f), row + frame.u(8.0f), frame.u(36.0f));
            String accept = Lang.tr("party.accept");
            String decline = Lang.tr("party.decline");
            float aw = frame.buttonWidth(accept);
            float dw = frame.buttonWidth(decline);
            float bx = x + width - dw;
            frame.button(bx, row + frame.u(10.0f), dw, frame.u(32.0f), decline, MenuLook.Kind.DARK, "hub:pt:dec:" + invite.id, new Runnable(){

                @Override
                public void run() {
                    party.decline(invite.id, HubSocial.sayDone(null));
                }
            });
            frame.button(bx -= aw + frame.u(6.0f), row + frame.u(10.0f), aw, frame.u(32.0f), accept, MenuLook.Kind.GREEN, "hub:pt:acc:" + invite.id, new Runnable(){

                @Override
                public void run() {
                    party.accept(invite.id, new PartyFeed.Done(){

                        @Override
                        public void done(String error) {
                            HubSocial.say(error != null ? error : Lang.tr("party.joined"));
                            if (error == null) {
                                HubPartyApp.this.tab = 0;
                            }
                        }
                    });
                }
            });
            float tx = x + frame.u(50.0f);
            frame.bold(frame.fit(invite.fromNick, frame.u(14.0f), true, bx - tx - frame.u(8.0f)), tx, row + frame.u(9.0f), frame.u(14.0f), -1183762);
            String sub = invite.title != null ? invite.title : Lang.tr("party.invite_size", invite.size, invite.capacity);
            frame.text(frame.fit(sub, frame.u(12.0f), false, bx - tx - frame.u(8.0f)), tx, row + frame.u(9.0f) + frame.u(14.0f) * 1.3f + frame.u(2.0f), frame.u(12.0f), -2131890194);
            row += rowH;
        }
        if (current != null) {
            frame.text(Lang.tr("hub.party.join_leaves"), x + frame.u(4.0f), row + frame.u(8.0f), frame.u(12.0f), -2131890194);
            row += frame.u(30.0f);
        }
        return row;
    }

    private void joinByCode(PartyFeed party) {
        if (party == null || this.busy || this.code.isBlank()) {
            return;
        }
        this.busy = true;
        party.join(this.code.text().trim().toUpperCase(Locale.ROOT), new PartyFeed.Done(){

            @Override
            public void done(String error) {
                HubPartyApp.this.busy = false;
                if (error == null) {
                    HubPartyApp.this.code.clear();
                    HubPartyApp.this.field = 0;
                    HubPartyApp.this.tab = 0;
                }
                HubSocial.say(error != null ? error : Lang.tr("party.joined"));
            }
        });
    }

    private float group(HubFrame frame, final PartyFeed party, final PartyCodec.Party current, float x, float y, float width) {
        PartyCodec.Member chosen;
        boolean leads;
        final PartyLook look = current.look != null ? current.look : LOOKS.get(current.id);
        boolean bl = leads = party.me() != null && party.me().equals(current.leaderId);
        if (leads && current.id.equals(this.editing)) {
            return this.restyle(frame, party, current, x, y, width);
        }
        float row = y;
        float plate = frame.u(44.0f);
        HubPartyApp.badge(frame, look == null ? "shield" : look.icon, look == null ? -30148 : look.colour, x, row, plate);
        String leave = Lang.tr("hub.party.leave");
        String invite = Lang.tr("party.invite");
        float lw = frame.buttonWidth(leave);
        float iw = frame.buttonWidth(invite);
        float right = x + width - lw;
        frame.button(right, row + frame.u(6.0f), lw, frame.u(32.0f), leave, MenuLook.Kind.DARK, "hub:pt:leave", new Runnable(){

            @Override
            public void run() {
                if (!HubPartyApp.this.busy) {
                    HubPartyApp.this.busy = true;
                    party.leave(new PartyFeed.Done(){

                        @Override
                        public void done(String error) {
                            HubPartyApp.this.busy = false;
                            HubSocial.say(error != null ? error : Lang.tr("party.left"));
                        }
                    });
                }
            }
        });
        frame.button(right -= iw + frame.u(6.0f), row + frame.u(6.0f), iw, frame.u(32.0f), invite, this.inviting ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK, "hub:pt:invite", new Runnable(){

            @Override
            public void run() {
                HubPartyApp.this.inviting = !HubPartyApp.this.inviting;
            }
        });
        if (leads) {
            frame.iconButton(right -= frame.u(38.0f), row + frame.u(6.0f), frame.u(32.0f), "edit", "hub:pt:look", new Runnable(){

                @Override
                public void run() {
                    HubPartyApp.this.edit(current, look);
                }
            });
        }
        right = this.codeChip(frame, party, current, right - frame.u(10.0f), row + frame.u(6.0f));
        float tx = x + plate + frame.u(12.0f);
        String title = look != null && !look.name.isEmpty() ? look.name : Lang.tr("hub.party.default_name", current.members.isEmpty() ? "" : HubPartyApp.leaderNick(current));
        frame.bold(frame.fit(title, frame.u(17.0f), true, right - tx - frame.u(8.0f)), tx, row + frame.u(4.0f), frame.u(17.0f), -1183762);
        String sub = (look == null ? "" : Lang.tr(look.open ? "hub.party.open" : "hub.party.closed") + " \u00b7 ") + Lang.tr("hub.party.members", current.members.size()) + " \u00b7 " + HubPartyApp.here();
        frame.text(frame.fit(sub, frame.u(12.0f), false, right - tx - frame.u(8.0f)), tx, row + frame.u(4.0f) + frame.u(17.0f) * 1.3f + frame.u(2.0f), frame.u(12.0f), -2131890194);
        row += plate + frame.u(14.0f);
        if (!party.active()) {
            for (String line : frame.wrap(Lang.tr("party.module_off"), frame.u(12.0f), false, width)) {
                frame.text(line, x, row, frame.u(12.0f), -1750963);
                row += frame.u(12.0f) * 1.35f;
            }
            row += frame.u(8.0f);
        }
        if (this.inviting) {
            row = this.invites(frame, party, current, x, row, width);
        }
        frame.caption(Lang.tr("hub.party.members_caption"), x, row);
        row += frame.u(24.0f);
        int columns = Math.max(1, (int)((width + frame.u(8.0f)) / (frame.u(330.0f) + frame.u(8.0f))));
        float cardW = (width - frame.u(8.0f) * (float)(columns - 1)) / (float)columns;
        float cardH = frame.u(112.0f);
        String me = party.me();
        for (int i = 0; i < current.members.size(); ++i) {
            PartyCodec.Member member = current.members.get(i);
            float mx = x + (float)(i % columns) * (cardW + frame.u(8.0f));
            float my = row + (float)(i / columns) * (cardH + frame.u(8.0f));
            this.member(frame, party, member, member.userId.equals(me), mx, my, cardW, cardH);
        }
        row += (float)((current.members.size() + columns - 1) / columns) * (cardH + frame.u(8.0f)) + frame.u(6.0f);
        PartyCodec.Member member = chosen = this.selected == null ? null : current.member(this.selected);
        if (chosen != null) {
            frame.caption(Lang.tr("hub.party.inventory_of", chosen.nickname), x, row);
            row += frame.u(24.0f);
            row = this.inventory(frame, party, chosen, chosen.userId.equals(me), x, row, width) + frame.u(14.0f);
        }
        frame.caption(Lang.tr("hub.party.marks"), x, row);
        String hint = Lang.tr("hub.party.marks_hint");
        frame.text(hint, x + width - frame.width(hint, frame.u(11.0f), false), row, frame.u(11.0f), -2131890194);
        return this.marks(frame, party, x, row += frame.u(24.0f), width);
    }

    private static String leaderNick(PartyCodec.Party current) {
        for (PartyCodec.Member member : current.members) {
            if (!member.leader) continue;
            return member.nickname;
        }
        return current.members.get((int)0).nickname;
    }

    private static String here() {
        Hud hud = HudHooks.hud();
        return hud == null ? Lang.tr("hub.singleplayer") : HubView.server(hud.game());
    }

    private float codeChip(HubFrame frame, final PartyFeed party, PartyCodec.Party current, float right, float y) {
        if (!current.id.equals(this.codeFor)) {
            this.partyCode = null;
        }
        if (this.partyCode == null) {
            String get = Lang.tr("hub.party.get_code");
            float gw = frame.buttonWidth(get);
            final String partyId = current.id;
            frame.button(right - gw, y, gw, frame.u(32.0f), get, MenuLook.Kind.DARK, "hub:pt:code", new Runnable(){

                @Override
                public void run() {
                    if (HubPartyApp.this.busy) {
                        return;
                    }
                    HubPartyApp.this.busy = true;
                    party.code(new PartyFeed.Coded(){

                        @Override
                        public void coded(String value, String error) {
                            HubPartyApp.this.busy = false;
                            if (error != null) {
                                HubSocial.say(error);
                                return;
                            }
                            HubPartyApp.this.partyCode = value;
                            HubPartyApp.this.codeFor = partyId;
                        }
                    });
                }
            });
            return right - gw;
        }
        float copy = frame.u(32.0f);
        frame.iconButton(right - copy, y, copy, "copy", "hub:pt:copy", new Runnable(){

            @Override
            public void run() {
                Clipboard.set(HubPartyApp.this.partyCode);
                HubSocial.say(Lang.tr("hub.party.code_copied"));
            }
        });
        String text = "ID " + this.partyCode;
        float tw = frame.width(text, frame.u(13.0f), true);
        float tx = right - copy - frame.u(8.0f) - tw;
        frame.bold(text, tx, y + (frame.u(32.0f) - frame.u(13.0f) * 1.2f) / 2.0f, frame.u(13.0f), -1183762);
        return tx;
    }

    private float invites(HubFrame frame, final PartyFeed party, PartyCodec.Party current, float x, float y, float width) {
        FriendsFeed friends = HubSocial.friends();
        ArrayList<FriendsCodec.Friend> ready = new ArrayList<FriendsCodec.Friend>();
        if (HubSocial.signedIn(friends)) {
            for (FriendsCodec.Friend friend : friends.friends()) {
                if (!friend.online || current.member(friend.userId) != null) continue;
                ready.add(friend);
            }
        }
        frame.caption(Lang.tr("hub.party.invite_online"), x, y);
        float row = y + frame.u(24.0f);
        if (ready.isEmpty()) {
            frame.text(Lang.tr("hub.party.nobody_to_invite"), x + frame.u(4.0f), row, frame.u(13.0f), -2131890194);
            return row + frame.u(28.0f);
        }
        float cx = x;
        float h = frame.u(32.0f);
        for (final FriendsCodec.Friend friend : ready) {
            String label = HubSocial.name(friend);
            float w = frame.u(32.0f) + frame.width(label, frame.u(12.0f), true) + frame.u(14.0f);
            if (cx + w > x + width && cx > x) {
                cx = x;
                row += h + frame.u(6.0f);
            }
            boolean over = frame.over(cx, row, w, h);
            frame.look.button(frame.canvas, cx, row, w, h, "", MenuLook.Kind.DARK, frame.hover("hub:pt:inv:" + friend.userId, over), false, frame.u(12.0f));
            Heads.draw(frame.canvas, HubSocial.head(friend), cx + frame.u(7.0f), row + frame.u(7.0f), h - frame.u(14.0f));
            frame.bold(label, cx + frame.u(26.0f), row + (h - frame.u(12.0f) * 1.2f) / 2.0f, frame.u(12.0f), -1183762);
            frame.hit(cx, row, w, h, new Runnable(){

                @Override
                public void run() {
                    party.invite(friend.userId, HubSocial.sayDone(Lang.tr("party.invited", HubSocial.name(friend))));
                }
            });
            cx += w + frame.u(6.0f);
        }
        return row + h + frame.u(16.0f);
    }

    private void member(HubFrame frame, PartyFeed party, final PartyCodec.Member member, boolean self, float x, float y, float w, float h) {
        float health;
        HudSnapshot game;
        boolean on = member.userId.equals(this.selected);
        float lit = frame.hover("hub:pt:m:" + member.userId, frame.over(x, y, w, h));
        frame.plate(x, y, w, h, on ? (frame.modern() ? -14671580 : -14013650) : MenuLook.mix(frame.modern() ? -15066339 : -14474201, frame.modern() ? -14671580 : -14013650, lit));
        if (on) {
            frame.rect(x, y + frame.u(8.0f), frame.u(3.0f), h - frame.u(16.0f), MenuLook.ACCENT);
        }
        frame.hit(x, y, w, h, new Runnable(){

            @Override
            public void run() {
                HubPartyApp.this.selected = member.userId.equals(HubPartyApp.this.selected) ? null : member.userId;
            }
        });
        float pad = frame.u(12.0f);
        float head = frame.u(28.0f);
        Heads.draw(frame.canvas, member.nickname, x + pad, y + pad, head);
        float tx = x + pad + head + frame.u(8.0f);
        float nameW = frame.bold(frame.fit(member.nickname, frame.u(14.0f), true, w - (tx - x) - frame.u(80.0f)), tx, y + pad + frame.u(6.0f), frame.u(14.0f), -1183762);
        float after = tx + nameW + frame.u(6.0f);
        if (member.leader) {
            frame.icon("crown", after, y + pad + frame.u(6.0f), frame.u(14.0f), -10179);
            after += frame.u(18.0f);
        }
        if (self) {
            frame.text(Lang.tr("party.you"), after, y + pad + frame.u(7.0f), frame.u(12.0f), -2131890194);
        }
        PartyCodec.Share share = self ? null : party.share(member.userId);
        HudSnapshot hudSnapshot = game = self ? HubPartyApp.game() : null;
        float f = self ? (game != null && game.inWorld ? game.health : -1.0f) : (health = share == null ? -1.0f : share.health);
        float max = self ? (game == null ? 20.0f : game.maxHealth) : (share == null ? 20.0f : share.maxHealth);
        float row = y + pad + head + frame.u(8.0f);
        if (health < 0.0f) {
            frame.text(Lang.tr("party.no_share"), x + pad, row, frame.u(12.0f), -2131890194);
            return;
        }
        HubPartyApp.hearts(frame, health, max, x + pad, row, frame.u(14.0f));
        row += frame.u(22.0f);
        float ax = x + pad;
        for (int i = 0; i < 4; ++i) {
            int percent;
            int n = percent = self ? HubPartyApp.ownArmor(game, i) : PartyMates.armor(share, i);
            if (percent < 0) continue;
            int ink = percent > 60 ? -10566067 : (percent > 30 ? -18432 : -1750963);
            frame.icon(ARMOR_ICONS[i], ax, row, frame.u(14.0f), ink);
            String value = percent + "%";
            frame.bold(value, ax + frame.u(16.0f), row + frame.u(1.0f), frame.u(11.0f), ink);
            ax += frame.u(16.0f) + frame.width(value, frame.u(11.0f), true) + frame.u(8.0f);
        }
        float right = x + w - pad;
        right = this.cooldown(frame, "pf-apple", HubPartyApp.left(party, member.userId, self, APPLE), right, row);
        this.cooldown(frame, "pf-pearl", HubPartyApp.left(party, member.userId, self, PEARL), right - frame.u(8.0f), row);
    }

    private float cooldown(HubFrame frame, String icon, long left, float right, float y) {
        String text = left < 0L ? "\u2014" : (left == 0L ? Lang.tr("hub.party.ready") : String.format(Locale.ROOT, "%.1f", Float.valueOf((float)left / 1000.0f)).replace('.', ',') + " " + Lang.tr("hub.party.seconds"));
        int ink = left > 0L ? -1183762 : -2131890194;
        float tw = frame.width(text, frame.u(11.0f), true);
        frame.bold(text, right - tw, y + frame.u(1.0f), frame.u(11.0f), ink);
        frame.picture(icon, right - tw - frame.u(18.0f), y - frame.u(1.0f), frame.u(16.0f));
        return right - tw - frame.u(18.0f);
    }

    private static long left(PartyFeed party, String userId, boolean self, String item) {
        HudFeed feed;
        if (!self) {
            return party.sharesCooldowns(userId) ? Math.max(0L, party.cooldownLeft(userId, item)) : -1L;
        }
        HudSnapshot game = HubPartyApp.game();
        Hud hud = HudHooks.hud();
        HudFeed hudFeed = feed = hud == null ? null : hud.feed();
        if (game == null || feed == null) {
            return -1L;
        }
        for (HudSnapshot.Cooldown cooldown : game.cooldowns) {
            if (!item.equals(PartyCodec.resourceOf(cooldown.id))) continue;
            return Math.max(0L, feed.remaining(cooldown, System.currentTimeMillis()));
        }
        return 0L;
    }

    private static int ownArmor(HudSnapshot game, int index) {
        HudSnapshot.Item item;
        HudSnapshot.Item item2 = item = game == null ? null : game.armor[index];
        if (item == null || item.count < 1) {
            return -1;
        }
        return item.damageable() ? Math.round(100.0f * (float)(item.maxDamage - item.damage) / (float)Math.max(1, item.maxDamage)) : 100;
    }

    private static void hearts(HubFrame frame, float health, float max, float x, float y, float size) {
        float scaled = max > 0.0f ? health / max * 20.0f : health;
        int points = (int)Math.ceil(Math.max(0.0f, Math.min(20.0f, scaled)));
        for (int i = 0; i < 10; ++i) {
            int value = points - i * 2;
            int ink = value >= 2 ? -1750963 : (value == 1 ? -6538691 : 1089335278);
            frame.icon("heart", x + (float)i * (size + frame.u(2.0f)), y, size, ink);
        }
    }

    private float inventory(HubFrame frame, PartyFeed party, PartyCodec.Member member, boolean self, float x, float y, float width) {
        int col;
        PartyCodec.Item item;
        Iterator<PartyCodec.Item> iterator;
        PartyCodec.Item[] slots = new PartyCodec.Item[46];
        if (self) {
            HudSnapshot game = HubPartyApp.game();
            if (game != null) {
                iterator = HubPartyApp.ownItems(game).iterator();
                while (iterator.hasNext()) {
                    slots[item.slot] = item = iterator.next();
                }
            }
        } else {
            PartyCodec.Share share = party.share(member.userId);
            if (share == null || !party.seesInventory() || share.items().isEmpty()) {
                frame.text(Lang.tr("party.inventory_empty"), x + frame.u(4.0f), y, frame.u(13.0f), -2131890194);
                return y + frame.u(24.0f);
            }
            iterator = share.items().iterator();
            while (iterator.hasNext()) {
                slots[item.slot] = item = iterator.next();
            }
        }
        float cell = Math.max(frame.u(26.0f), Math.min(frame.u(40.0f), (width - frame.u(40.0f)) / 10.5f));
        float gap = frame.u(3.0f);
        float sideX = x;
        float gridX = x + cell + frame.u(14.0f);
        for (int i = 0; i < 4; ++i) {
            this.slot(frame, slots[36 + i], sideX, y + (float)i * (cell + gap), cell);
        }
        for (int row = 0; row < 3; ++row) {
            for (col = 0; col < 9; ++col) {
                this.slot(frame, slots[9 + row * 9 + col], gridX + (float)col * (cell + gap), y + (float)row * (cell + gap), cell);
            }
        }
        float hotbarY = y + 3.0f * (cell + gap) + frame.u(8.0f);
        for (col = 0; col < 9; ++col) {
            this.slot(frame, slots[0 + col], gridX + (float)col * (cell + gap), hotbarY, cell);
        }
        float offY = y + 4.0f * (cell + gap) + frame.u(8.0f);
        this.slot(frame, slots[40], sideX, offY, cell);
        return Math.max(hotbarY, offY) + cell;
    }

    private static List<PartyCodec.Item> ownItems(HudSnapshot game) {
        ArrayList<PartyCodec.Item> out = new ArrayList<PartyCodec.Item>();
        HubPartyApp.add(out, game.hotbar, 0);
        HubPartyApp.add(out, game.storage, 9);
        HubPartyApp.add(out, game.armor, 36);
        HubPartyApp.add(out, new HudSnapshot.Item[]{game.offHand}, 40);
        return out;
    }

    private static void add(List<PartyCodec.Item> out, HudSnapshot.Item[] items, int first) {
        for (int i = 0; i < items.length; ++i) {
            String id;
            HudSnapshot.Item item = items[i];
            String string = id = item == null || item.count < 1 ? null : PartyCodec.resourceOf(item.id);
            if (id == null) continue;
            double wear = item.damageable() ? Math.max(0.0, Math.min(1.0, (double)item.damage / (double)item.maxDamage)) : -1.0;
            out.add(new PartyCodec.Item(first + i, id, item.count, item.name, item.enchanted, wear));
        }
    }

    private void slot(HubFrame frame, PartyCodec.Item item, float x, float y, float size) {
        frame.rect(x, y, size, size, -14013392);
        frame.rect(x, y, size, frame.u(1.0f), 0x1FFFFFFF);
        if (item == null) {
            return;
        }
        boolean drawn = false;
        Object stack = PartyView.stack(frame.canvas, item.id);
        if (stack != null) {
            float scale = size * 0.75f / 16.0f;
            frame.canvas.push();
            frame.canvas.translate(x + (size - 16.0f * scale) / 2.0f, y + (size - 16.0f * scale) / 2.0f);
            frame.canvas.scale(scale);
            drawn = frame.canvas.item(stack, 0, 0);
            frame.canvas.pop();
        }
        if (!drawn) {
            frame.bold(frame.fit(PartyView.shortName(item), frame.u(9.0f), true, size - frame.u(4.0f)), x + frame.u(2.0f), y + frame.u(3.0f), frame.u(9.0f), -1460801554);
        }
        if (item.count > 1) {
            String count = String.valueOf(item.count);
            float cw = Type.width(frame.canvas, count, Type.Face.BOLD, frame.u(10.0f));
            frame.bold(count, x + size - cw - frame.u(2.0f), y + size - frame.u(13.0f), frame.u(10.0f), -1183762);
        }
        if (item.damage > 0.0) {
            float bar = (size - frame.u(6.0f)) * (float)(1.0 - item.damage);
            Gfx.rect(frame.canvas, x + frame.u(3.0f), y + size - frame.u(4.0f), bar, frame.u(2.0f), item.damage > 0.75 ? -1750963 : MenuLook.ACCENT);
        }
        if (frame.over(x, y, size, size)) {
            String name = item.name.isEmpty() ? PartyView.shortName(item) : item.name;
            String detail = name + (item.damage >= 0.0 ? " \u00b7 " + Lang.tr("party.durability", Math.round((1.0 - item.damage) * 100.0)) : "");
            frame.say(detail);
        }
    }

    private float marks(HubFrame frame, final PartyFeed party, float x, float y, float width) {
        float row = y;
        boolean any = false;
        if (party.seesMarks()) {
            for (final PartyCodec.Member member : party.others()) {
                PartyCodec.Share share = party.share(member.userId);
                if (share == null) continue;
                for (final PartyCodec.Mark mark : share.markList()) {
                    any = true;
                    float h = frame.u(48.0f);
                    frame.plate(x, row + frame.u(8.0f), frame.u(32.0f), frame.u(32.0f), 0xFF000000 | mark.color);
                    final boolean shown = party.markShown(member.userId, mark.id);
                    String toggle = shown ? Lang.tr("party.hide") : Lang.tr("party.show");
                    float tw = frame.buttonWidth(toggle);
                    frame.button(x + width - tw, row + frame.u(8.0f), tw, frame.u(32.0f), toggle, MenuLook.Kind.DARK, "hub:pt:mk:" + member.userId + ":" + mark.id, new Runnable(){

                        @Override
                        public void run() {
                            party.showMark(member.userId, mark.id, !shown);
                        }
                    });
                    float tx = x + frame.u(44.0f);
                    float room = x + width - tw - frame.u(10.0f) - tx;
                    frame.bold(frame.fit(mark.name + " \u00b7 " + member.nickname, frame.u(13.0f), true, room), tx, row + frame.u(8.0f), frame.u(13.0f), -1183762);
                    frame.text(frame.fit(PartyView.coords(mark.x, mark.y, mark.z) + " \u00b7 " + PartyView.dimensionName(mark.dimension), frame.u(11.0f), false, room), tx, row + frame.u(8.0f) + frame.u(13.0f) * 1.3f + frame.u(2.0f), frame.u(11.0f), -2131890194);
                    row += h;
                }
            }
        }
        if (!any) {
            frame.text(Lang.tr("hub.party.no_marks"), x + frame.u(4.0f), row, frame.u(13.0f), -2131890194);
            row += frame.u(24.0f);
        }
        return row;
    }

    private static void badge(HubFrame frame, String icon, int colour, float x, float y, float size) {
        frame.plate(x, y, size, size, colour);
        float glyph = size * 0.6f;
        frame.icon(icon, x + (size - glyph) / 2.0f, y + (size - glyph) / 2.0f, glyph, -654311424);
    }

    private static HudSnapshot game() {
        Hud hud = HudHooks.hud();
        return hud == null ? null : hud.game();
    }

    @Override
    boolean click(int x, int y, int button) {
        this.field = 0;
        return true;
    }

    @Override
    boolean scroll(int x, int y, double amount) {
        this.scroll = Math.max(0, Math.min(this.scrollMax, this.scroll + (amount > 0.0 ? -40 : 40)));
        return true;
    }

    private ChatDraft draft() {
        return this.field == 1 ? this.name : (this.field == 2 ? this.code : null);
    }

    @Override
    boolean typing() {
        return this.draft() != null;
    }

    @Override
    boolean key(int code, boolean enter) {
        if (!enter || this.draft() == null) {
            return false;
        }
        if (this.field == 2) {
            this.joinByCode(HubSocial.party());
        } else {
            this.field = 0;
        }
        return true;
    }

    @Override
    boolean type(char character) {
        ChatDraft target = this.draft();
        if (target == null || character < ' ' || character == '\u007f') {
            return false;
        }
        target.type(character);
        return true;
    }

    @Override
    boolean backspace() {
        ChatDraft target = this.draft();
        if (target == null) {
            return false;
        }
        target.backspace();
        return true;
    }

    @Override
    int badge() {
        PartyFeed party = HubSocial.party();
        return party == null ? 0 : party.invites().size();
    }

    @Override
    void closed() {
        this.field = 0;
    }

    @Override
    void hidden() {
        this.field = 0;
    }

    @Override
    boolean pinnable() {
        return true;
    }
}

