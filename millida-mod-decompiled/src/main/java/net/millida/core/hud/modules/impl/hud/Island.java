/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.core.chat.ChatTabsGlue;
import net.millida.core.combat.CombatPrefs;
import net.millida.core.combat.CombatTag;
import net.millida.core.combat.ServerEvents;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudFeed;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.OverlayCover;
import net.millida.core.hud.fight.KillLog;
import net.millida.core.hud.gfx.Brand;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Heads;
import net.millida.core.hud.media.Media;
import net.millida.core.hud.media.MediaState;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.modules.impl.combat.KillFeed;
import net.millida.core.hud.modules.impl.hud.IslandPanel;
import net.millida.core.hud.modules.impl.hud.Spring;
import net.millida.core.hud.play.QuickPhrases;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.KeySetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.visual.flight.GlideFlight;
import net.millida.core.i18n.Lang;
import net.millida.core.party.PartyCodec;
import net.millida.core.party.PartyFeed;
import net.millida.core.voice.VoiceHooks;

@ModuleInfo(id="dynamic_island", name="\u0414\u0438\u043d\u0430\u043c\u0438\u0447\u0435\u0441\u043a\u0438\u0439 \u043e\u0441\u0442\u0440\u043e\u0432", description="\u0412\u0440\u0435\u043c\u044f, FPS \u0438 \u043f\u0438\u043d\u0433 \u0432\u0432\u0435\u0440\u0445\u0443 \u044d\u043a\u0440\u0430\u043d\u0430; \u0440\u0430\u0441\u043a\u0440\u044b\u0432\u0430\u0435\u0442\u0441\u044f \u0434\u043b\u044f \u0441\u043e\u0431\u044b\u0442\u0438\u0439 \u0438 \u043c\u0443\u0437\u044b\u043a\u0438", category=HudCategory.INFO, group=HudGroup.HUD, enabled=false, at={Anchor.TOP_CENTER}, x=0, y=4)
public final class Island
extends HudModule {
    static final int BASE_HEIGHT = 16;
    static final int NOTICE_HEIGHT = 30;
    static final int PLAYER_HEIGHT = 18;
    static final int PLAYER_COVER = 12;
    static final int PLAYER_TITLE_ROOM = 96;
    public static final int OPEN_PLAYER_WIDTH = 184;
    public static final int OPEN_PLAYER_HEIGHT = 52;
    static final int DETAILS_WIDTH = 204;
    static final int DETAILS_HEIGHT = 54;
    static final float TEXT_SIZE = 7.5f;
    static final long LEAVE_MILLIS = 180L;
    static final float FADE_MILLIS = 220.0f;
    static final float FADE_OUT = 0.45f;
    static final float FADE_IN_FROM = 0.3f;
    static final long PRESS_MILLIS = 240L;
    static final int OPEN_PAD = 6;
    static final int OPEN_COVER = 40;
    static final float OPEN_TEXT_X = 54.0f;
    static final float OPEN_TEXT_WIDTH = 123.0f;
    public static final float BAR_Y = 30.0f;
    static final float BAR_HEIGHT = 3.0f;
    static final float BAR_REACH_ABOVE = 5.0f;
    static final float BAR_REACH_BELOW = 4.0f;
    static final float CONTROL_GAP = 20.0f;
    static final float CONTROL_Y = 40.0f;
    static final float CONTROL_HIT = 8.0f;
    static final float BUTTON = 12.0f;
    static final float BUTTON_ICON = 7.0f;
    static final float TRACK_SWAP_MILLIS = 260.0f;
    static final float TRACK_OUT = 0.5f;
    static final float TRACK_SLIDE = 3.0f;
    static final float TRACK_IN_FROM = 0.4f;
    static final String NO_SEEK = "hud.island.no_seek";
    static final float MARQUEE_SPEED = 22.0f;
    static final long MARQUEE_PAUSE = 1600L;
    static final float MARQUEE_GAP = 24.0f;
    static final Locale RUSSIAN = new Locale("ru");
    static final int INVITE_HEIGHT = 30;
    static final int EVENT_HEIGHT = 28;
    static final long INVITE_MILLIS = 15000L;
    static final long EVENT_LEAD_MILLIS = 60000L;
    static final long TAP_MILLIS = 450L;
    static final long JOIN_WAIT_MILLIS = 30000L;
    static final float CHIP_HEIGHT = 13.0f;
    static final float CHIP_TEXT = 6.5f;
    static final float CHIP_PAD = 6.0f;
    static final int ITEM_CACHE = 16;
    static final float MAX_NAME = 90.0f;
    static final float MAX_EVENT_NAME = 140.0f;
    static final int VOICE_HEAD = 10;
    static final int VOICE_BARS = 5;
    static final int INVITE_HEAD = 18;
    static final int EVENT_ICON = 16;
    private final BoolSetting brand = this.bool("brand", "\u041d\u0430\u0437\u0432\u0430\u043d\u0438\u0435 Millida", true);
    private final BoolSetting clock = this.bool("clock", "\u0412\u0440\u0435\u043c\u044f", true);
    private final BoolSetting seconds = this.bool("seconds", "\u0421\u0435\u043a\u0443\u043d\u0434\u044b", false);
    private final BoolSetting fps = this.bool("fps", "FPS", true);
    private final BoolSetting ping = this.bool("ping", "\u041f\u0438\u043d\u0433", true);
    private final BoolSetting server = this.bool("server", "\u0410\u0434\u0440\u0435\u0441 \u0441\u0435\u0440\u0432\u0435\u0440\u0430", false);
    private final BoolSetting notices = this.bool("notices", "\u0421\u043e\u0431\u044b\u0442\u0438\u044f", true);
    private final ModeSetting<Music> musicView = this.mode("music", "\u041c\u0443\u0437\u044b\u043a\u0430", Music.class, Music.PLAYER);
    private final KeySetting playKey = this.key("playKey", "\u041f\u0430\u0443\u0437\u0430 \u0438 \u043f\u0440\u043e\u0434\u043e\u043b\u0436\u0435\u043d\u0438\u0435");
    private final KeySetting nextKey = this.key("nextKey", "\u0421\u043b\u0435\u0434\u0443\u044e\u0449\u0438\u0439 \u0442\u0440\u0435\u043a");
    private final KeySetting previousKey = this.key("previousKey", "\u041f\u0440\u0435\u0434\u044b\u0434\u0443\u0449\u0438\u0439 \u0442\u0440\u0435\u043a");
    private final BoolSetting showInvites = this.bool("invites", "\u041f\u0440\u0438\u0433\u043b\u0430\u0448\u0435\u043d\u0438\u044f \u0432 \u043f\u0430\u0442\u0438", true);
    private final KeySetting acceptKey = this.key("acceptKey", "\u041f\u0440\u0438\u043d\u044f\u0442\u044c \u043f\u0440\u0438\u0433\u043b\u0430\u0448\u0435\u043d\u0438\u0435");
    private final KeySetting declineKey = this.key("declineKey", "\u041e\u0442\u043a\u043b\u043e\u043d\u0438\u0442\u044c \u043f\u0440\u0438\u0433\u043b\u0430\u0448\u0435\u043d\u0438\u0435");
    private final BoolSetting showEvents = this.bool("events", "\u0418\u0432\u0435\u043d\u0442\u044b \u0441\u0435\u0440\u0432\u0435\u0440\u0430", true);
    private final KeySetting joinKey = this.key("joinKey", "\u0417\u0430\u0439\u0442\u0438 \u043d\u0430 \u0438\u0432\u0435\u043d\u0442");
    private final BoolSetting showCombat = this.bool("combat", "\u0411\u043e\u0439", true);
    private final ModeSetting<CombatTimer> combatTimer = this.mode("combatTimer", "\u0422\u0430\u0439\u043c\u0435\u0440 \u0431\u043e\u044f", CombatTimer.class, CombatTimer.AUTO);
    private final IntSetting combatSeconds = this.slider("combatSeconds", "\u0414\u043b\u0438\u0442\u0435\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u0431\u043e\u044f \u0431\u0435\u0437 \u0441\u0435\u0440\u0432\u0435\u0440\u0430", 5, 60, 5, 15, " \u0441");
    private final BoolSetting showVoice = this.bool("voice", "\u041a\u0442\u043e \u0433\u043e\u0432\u043e\u0440\u0438\u0442 \u0432 \u043f\u0430\u0442\u0438", true);
    private final KeySetting panelKey = this.key("panelKey", "\u041e\u0442\u043a\u0440\u044b\u0442\u044c \u043f\u0430\u043d\u0435\u043b\u044c");
    final BoolSetting tabMusic = this.bool("tabMusic", "\u0412\u043a\u043b\u0430\u0434\u043a\u0430 \u00ab\u041c\u0443\u0437\u044b\u043a\u0430\u00bb", true);
    final BoolSetting lyrics = this.bool("lyrics", "\u0422\u0435\u043a\u0441\u0442 \u043f\u0435\u0441\u043d\u0438 (LRCLIB)", true);
    final BoolSetting tabNotices = this.bool("tabNotices", "\u0412\u043a\u043b\u0430\u0434\u043a\u0430 \u00ab\u0423\u0432\u0435\u0434\u043e\u043c\u043b\u0435\u043d\u0438\u044f\u00bb", true);
    final BoolSetting tabParty = this.bool("tabParty", "\u0412\u043a\u043b\u0430\u0434\u043a\u0430 \u00ab\u041f\u0430\u0442\u0438\u00bb", true);
    final BoolSetting tabEvents = this.bool("tabEvents", "\u0412\u043a\u043b\u0430\u0434\u043a\u0430 \u00ab\u0418\u0432\u0435\u043d\u0442\u044b\u00bb", true);
    private final Spring shownWidth = new Spring();
    private final Spring shownHeight = new Spring();
    private long lastAt = -1L;
    private long openUntil = -1L;
    private Mode shown;
    private Mode previous;
    private long switchedAt;
    private float ink = 1.0f;
    private int pressed = -1;
    private long pressedAt;
    private boolean scrubbing;
    private float scrubFraction;
    private String marqueeText;
    private long marqueeSince;
    private final Marquee marqueeGlyphs = new Marquee();
    private MediaState lastTrack;
    private MediaState outgoing;
    private long swappedAt;
    private float barFrom;
    private final IslandPanel panel = new IslandPanel(this);
    private volatile boolean panelOpen;
    private volatile boolean panelSawChat;
    private final List<Hit> hits = new ArrayList<Hit>();
    private final List<Hit> drawing = new ArrayList<Hit>();
    private boolean recording;
    private float originX;
    private float originY;
    private boolean tapPending;
    private Object tapPlacement;
    private long tapAt;
    private final Map<String, Long> inviteSeen = new HashMap<String, Long>();
    private final Set<String> answered = ConcurrentHashMap.newKeySet();
    private List<PartyCodec.Invite> knownInvites;
    private volatile PartyCodec.Invite activeInvite;
    private volatile ServerEvents.Event activeEvent;
    private PartyCodec.Invite invite;
    private ServerEvents.Event event;
    private CombatTag.State combat;
    private String speaker;
    private KillLog.Entry streak;
    private volatile String pendingJoinId;
    private volatile long pendingJoinAt;
    private final Map<String, Object> stacks = new LinkedHashMap<String, Object>(16, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Object> eldest) {
            return this.size() > 16;
        }
    };
    private static final Object NO_STACK = new Object();
    static final int PIXEL_STEPS = 4;
    private final SimpleDateFormat minutesFormat = new SimpleDateFormat("HH:mm", Locale.ROOT);
    private final SimpleDateFormat secondsFormat = new SimpleDateFormat("HH:mm:ss", Locale.ROOT);
    private long clockSecond = Long.MIN_VALUE;
    private boolean clockSeconds;
    private String clockText = "";
    static final int SEPARATOR = 9;
    static final float TIME_Y = 34.0f;

    public Island() {
        this.acceptKey.visibleWhen(() -> (Boolean)this.showInvites.get());
        this.declineKey.visibleWhen(() -> (Boolean)this.showInvites.get());
        this.joinKey.visibleWhen(() -> (Boolean)this.showEvents.get());
        this.combatTimer.visibleWhen(() -> (Boolean)this.showCombat.get());
        this.combatSeconds.visibleWhen(() -> (Boolean)this.showCombat.get() != false && this.combatTimer.get() == CombatTimer.AUTO);
        this.lyrics.visibleWhen(() -> (Boolean)this.tabMusic.get());
    }

    @Override
    public void keyPressed(String optionId) {
        if (this.playKey.id().equals(optionId)) {
            Media.toggle();
        } else if (this.nextKey.id().equals(optionId)) {
            Media.next();
        } else if (this.previousKey.id().equals(optionId)) {
            Media.previous();
        } else if (this.acceptKey.id().equals(optionId)) {
            this.answer(this.activeInvite, true);
        } else if (this.declineKey.id().equals(optionId)) {
            this.answer(this.activeInvite, false);
        } else if (this.joinKey.id().equals(optionId)) {
            ServerEvents.Event shownEvent = this.activeEvent;
            if (shownEvent != null) {
                Island.send(Island.joinCommand(shownEvent), System.currentTimeMillis());
            }
        } else if (this.panelKey.id().equals(optionId)) {
            this.togglePanelByKey();
        }
    }

    private void togglePanelByKey() {
        if (this.panelOpen) {
            this.panelOpen = false;
            return;
        }
        this.panelSawChat = false;
        this.panelOpen = true;
        HudHooks.openChat();
    }

    @Override
    public boolean interactive() {
        return true;
    }

    @Override
    public boolean dodgesToasts() {
        return true;
    }

    @Override
    public boolean visible(HudContext context) {
        return context.preview || this.panelOpen || !OverlayCover.titleUp(OverlayCover.now());
    }

    private MediaState music(HudContext context) {
        return this.musicView.get(context) == Music.OFF ? null : Media.state();
    }

    boolean open(HudContext context) {
        if (context.preview) {
            return context.pointed();
        }
        if (context.pointed() || this.scrubbing) {
            this.openUntil = context.now + 180L;
        }
        return this.openUntil >= 0L && context.now < this.openUntil && context.now > this.openUntil - 360L;
    }

    Mode mode(HudContext context) {
        KillLog.Entry nextStreak;
        Signals signals = new Signals();
        signals.panel = this.panelShown(context);
        signals.hovered = !signals.panel && this.open(context);
        signals.music = this.music(context) != null;
        signals.line = this.musicView.get(context) == Music.LINE;
        PartyCodec.Invite nextInvite = this.shownInvite(context);
        ServerEvents.Event nextEvent = this.shownEvent(context);
        CombatTag.State nextCombat = this.shownCombat(context);
        String nextSpeaker = this.shownSpeaker(context);
        this.activeInvite = nextInvite;
        this.activeEvent = nextEvent;
        if (nextInvite != null) {
            this.invite = nextInvite;
        }
        if (nextEvent != null) {
            this.event = nextEvent;
        }
        if (nextCombat != null) {
            this.combat = nextCombat;
        }
        if (nextSpeaker != null) {
            this.speaker = nextSpeaker;
        }
        signals.invite = nextInvite != null;
        signals.event = nextEvent != null;
        signals.combat = nextCombat != null;
        signals.voice = nextSpeaker != null;
        signals.glide = !context.preview && GlideFlight.islandShown(context.now);
        KillLog.Entry entry = nextStreak = context.preview ? null : KillFeed.islandStreak(context.now);
        if (nextStreak != null) {
            this.streak = nextStreak;
        }
        signals.streak = nextStreak != null;
        signals.notice = !signals.panel && !signals.hovered && !signals.invite && (Boolean)this.notices.get(context) != false && context.hud.feed().current(context.now) != null;
        return Island.pick(signals);
    }

    static Mode pick(Signals signals) {
        boolean answering;
        if (signals.panel) {
            return Mode.PANEL;
        }
        boolean bl = answering = signals.invite || signals.event && !signals.notice;
        if (signals.hovered && !answering) {
            return signals.music ? Mode.OPEN_PLAYER : Mode.DETAILS;
        }
        if (signals.invite) {
            return Mode.INVITE;
        }
        if (signals.streak) {
            return Mode.STREAK;
        }
        if (signals.notice) {
            return Mode.NOTICE;
        }
        if (signals.event) {
            return Mode.EVENT;
        }
        if (signals.combat) {
            return Mode.COMBAT;
        }
        if (signals.glide) {
            return Mode.GLIDE;
        }
        if (signals.voice) {
            return Mode.VOICE;
        }
        if (signals.music) {
            return signals.line ? Mode.LINE : Mode.PLAYER;
        }
        return Mode.BASE;
    }

    private void track(HudContext context, Mode mode) {
        if (context.preview) {
            this.previous = null;
            this.shown = mode;
            return;
        }
        if (this.shown != mode) {
            this.previous = this.shown;
            this.shown = mode;
            this.switchedAt = context.now;
        }
    }

    @Override
    public int[] measure(HudContext context) {
        long elapsed;
        this.publish(context);
        Mode mode = this.mode(context);
        this.track(context, mode);
        int[] target = this.size(context, mode);
        long l = elapsed = this.lastAt < 0L ? -1L : context.now - this.lastAt;
        if (context.preview || elapsed < 0L || elapsed > 1000L) {
            this.shownWidth.settle(target[0]);
            this.shownHeight.settle(target[1]);
        } else if (elapsed > 0L) {
            this.shownWidth.step(target[0], elapsed);
            this.shownHeight.step(target[1], elapsed);
        }
        this.lastAt = context.now;
        return new int[]{(int)Math.ceil(Math.max(1.0f, this.shownWidth.value)), (int)Math.ceil(Math.max(1.0f, this.shownHeight.value))};
    }

    int[] size(HudContext context, Mode mode) {
        switch (mode.ordinal()) {
            case 2: {
                return this.noticeSize(context, context.hud.feed().current(context.now));
            }
            case 3: {
                return new int[]{this.playerWidth(context, Media.state()), 18};
            }
            case 4: {
                return new int[]{184, 52};
            }
            case 5: {
                return new int[]{204, 54};
            }
            case 1: {
                return new int[]{this.lineWidth(context, Media.state()), 16};
            }
            case 6: {
                return this.inviteSize(context, this.invite);
            }
            case 7: {
                return this.eventSize(context, this.event);
            }
            case 8: {
                return new int[]{this.combatWidth(context, this.combat), 16};
            }
            case 9: {
                return new int[]{this.voiceWidth(context, this.speaker), 16};
            }
            case 11: {
                return new int[]{this.glideWidth(context), 16};
            }
            case 12: {
                return new int[]{this.streakWidth(context), 16};
            }
            case 10: {
                return this.panel.size(context);
            }
        }
        return new int[]{this.baseWidth(context), 16};
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        float fade;
        this.followScrub(context, width);
        this.followTrack(context);
        this.followTap(context);
        this.followPanel(context);
        this.followJoin(context);
        this.drawing.clear();
        Mode mode = this.mode(context);
        this.track(context, mode);
        float pillWidth = this.shownWidth.placed ? Math.max(1.0f, this.shownWidth.value) : (float)width;
        float pillHeight = this.shownHeight.placed ? Math.max(1.0f, this.shownHeight.value) : (float)height;
        float left = ((float)width - pillWidth) / 2.0f;
        float top = ((float)height - pillHeight) / 2.0f;
        context.theme.pill(context.canvas, left, top, pillWidth, pillHeight, context.style);
        float f = fade = this.previous == null ? 1.0f : Island.clamp((float)(context.now - this.switchedAt) / 220.0f);
        if (fade >= 1.0f) {
            this.previous = null;
        } else {
            this.content(context, this.previous, width, height, pillWidth, pillHeight, Island.smooth(1.0f - fade / 0.45f), false);
        }
        this.content(context, mode, width, height, pillWidth, pillHeight, this.previous == null ? 1.0f : Island.smooth((fade - 0.3f) / 0.7f), true);
        this.hits.clear();
        if (!context.preview) {
            this.hits.addAll(this.drawing);
        }
    }

    private void followTrack(HudContext context) {
        if (context.preview) {
            this.outgoing = null;
            this.lastTrack = null;
            return;
        }
        MediaState state = this.music(context);
        if (state != null && this.lastTrack != null && !Island.sameTrack(state, this.lastTrack)) {
            this.outgoing = this.lastTrack;
            this.swappedAt = context.now;
            this.barFrom = this.lastTrack.progress(context.now);
        }
        if (state != null) {
            this.lastTrack = state;
        }
        if (this.outgoing != null && this.trackSwap(context) >= 1.0f) {
            this.outgoing = null;
        }
    }

    private static void slide(HudContext context, float dy) {
        context.canvas.push();
        context.canvas.translate(0.0f, context.theme.roundedCorners() ? dy : (float)Math.round(dy));
    }

    private static void slid(HudContext context) {
        context.canvas.pop();
    }

    static boolean sameTrack(MediaState a, MediaState b) {
        return a.title.equals(b.title) && a.artist.equals(b.artist);
    }

    float trackSwap(HudContext context) {
        return this.outgoing == null ? 1.0f : Island.clamp((float)(context.now - this.swappedAt) / 260.0f);
    }

    private void content(HudContext context, Mode mode, int width, int height, float pillWidth, float pillHeight, float alpha, boolean live) {
        int[] target = this.size(context, mode);
        float fit = Math.min(pillWidth / (float)target[0], pillHeight / (float)target[1]);
        float strength = alpha * Island.clamp((fit - 0.82f) / 0.16f);
        if (strength <= 0.02f) {
            return;
        }
        context.canvas.push();
        context.canvas.translate((float)(width - target[0]) / 2.0f, (float)(height - target[1]) / 2.0f);
        this.ink = strength;
        this.originX = (float)(width - target[0]) / 2.0f;
        this.originY = (float)(height - target[1]) / 2.0f;
        this.recording = live && !context.preview && strength >= 0.6f;
        switch (mode.ordinal()) {
            case 2: {
                this.drawNotice(context, target[0], context.hud.feed().current(context.now));
                break;
            }
            case 3: {
                if (this.outgoing != null) {
                    float swap = this.trackSwap(context);
                    this.ink = strength * (1.0f - Island.ease(context, swap / 0.5f));
                    Island.slide(context, -3.0f * Island.ease(context, swap / 0.5f));
                    this.drawPlayer(context, target[0], this.outgoing);
                    Island.slid(context);
                    this.ink = strength * Island.ease(context, (swap - 0.4f) / 0.6f);
                    Island.slide(context, 3.0f * (1.0f - Island.ease(context, (swap - 0.4f) / 0.6f)));
                    this.drawPlayer(context, target[0], Media.state());
                    Island.slid(context);
                    break;
                }
                this.drawPlayer(context, target[0], Media.state());
                break;
            }
            case 4: {
                this.drawOpenPlayer(context, target[0], Media.state(), (float)(width - target[0]) / 2.0f, (float)(height - target[1]) / 2.0f);
                break;
            }
            case 5: {
                this.drawDetails(context, target[0]);
                break;
            }
            case 1: {
                if (this.outgoing != null) {
                    float swap = this.trackSwap(context);
                    this.ink = strength * (1.0f - Island.ease(context, swap / 0.5f));
                    Island.slide(context, -3.0f * Island.ease(context, swap / 0.5f));
                    this.drawLine(context, this.outgoing);
                    Island.slid(context);
                    this.ink = strength * Island.ease(context, (swap - 0.4f) / 0.6f);
                    Island.slide(context, 3.0f * (1.0f - Island.ease(context, (swap - 0.4f) / 0.6f)));
                    this.drawLine(context, Media.state());
                    Island.slid(context);
                    break;
                }
                this.drawLine(context, Media.state());
                break;
            }
            case 6: {
                this.drawInvite(context, target[0], this.invite);
                break;
            }
            case 7: {
                this.drawEvent(context, target[0], this.event);
                break;
            }
            case 8: {
                this.drawCombat(context, this.combat);
                break;
            }
            case 9: {
                this.drawVoice(context, this.speaker);
                break;
            }
            case 11: {
                this.drawGlide(context);
                break;
            }
            case 12: {
                this.drawStreak(context);
                break;
            }
            case 10: {
                this.panel.draw(context, target[0]);
                break;
            }
            default: {
                this.drawBase(context);
            }
        }
        this.ink = 1.0f;
        this.recording = false;
        context.canvas.pop();
    }

    static float clamp(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }

    static float ease(HudContext context, float value) {
        float t = Island.clamp(value);
        return context.theme.roundedCorners() ? Island.smooth(t) : (float)Math.round(t * 4.0f) / 4.0f;
    }

    static float smooth(float value) {
        float t = Island.clamp(value);
        return t * t * (3.0f - 2.0f * t);
    }

    int ink(int color) {
        return Plates.alpha(color, this.ink);
    }

    float strength() {
        return this.ink;
    }

    boolean solid() {
        return this.ink >= 0.6f;
    }

    void label(HudContext context, String text, float x, float y, float size, boolean bold, int color) {
        int tinted = this.ink(color);
        if (tinted >>> 24 >= 6) {
            context.theme.label(context.canvas, text, x, y, size, bold, tinted);
        }
    }

    void icon(HudContext context, int codePoint, float x, float y, float size, int color) {
        int tinted = this.ink(color);
        if (tinted >>> 24 >= 6) {
            context.theme.icon(context.canvas, codePoint, x, y, size, tinted);
        }
    }

    List<Part> parts(HudContext context) {
        ArrayList<Part> parts = new ArrayList<Part>();
        if (((Boolean)this.clock.get(context)).booleanValue()) {
            parts.add(new Part(this.clock(context), ""));
        }
        int frames = context.hud.fps();
        if (((Boolean)this.fps.get(context)).booleanValue() && (frames > 0 || context.preview)) {
            parts.add(new Part(String.valueOf(frames > 0 ? frames : 144), " FPS"));
        }
        if (((Boolean)this.ping.get(context)).booleanValue() && context.game.ping != Integer.MIN_VALUE && context.game.server != null) {
            parts.add(new Part(String.valueOf(context.game.ping), " ms"));
        }
        if (((Boolean)this.server.get(context)).booleanValue() && context.game.server != null) {
            parts.add(new Part(context.game.server, ""));
        }
        return parts;
    }

    private String clock(HudContext context) {
        boolean withSeconds = (Boolean)this.seconds.get(context);
        long second = Math.floorDiv(context.now, 1000L);
        if (second != this.clockSecond || withSeconds != this.clockSeconds) {
            this.clockSecond = second;
            this.clockSeconds = withSeconds;
            this.clockText = (withSeconds ? this.secondsFormat : this.minutesFormat).format(new Date(context.now));
        }
        return this.clockText;
    }

    int brandWidth(HudContext context) {
        return (Boolean)this.brand.get(context) != false ? 12 + Math.round(Plates.labelWidth(context, "Millida", 8.0f, true)) : 0;
    }

    int partWidth(HudContext context, Part part) {
        return Math.round(Plates.labelWidth(context, part.value, 7.5f, false) + Plates.labelWidth(context, part.unit, 7.5f, false));
    }

    int baseWidth(HudContext context) {
        int width = this.brandWidth(context);
        for (Part part : this.parts(context)) {
            width += (width > 0 ? 9 : 0) + this.partWidth(context, part);
        }
        return Math.max(32, width + 16);
    }

    private void mark(HudContext context, float x, float y, float size) {
        if (this.solid() && Brand.draw(context.canvas, Brand.status(), x, y, size)) {
            return;
        }
        if (!this.solid()) {
            return;
        }
        this.icon(context, 57400, x, y, size, context.theme.accentColor() | 0xFF000000);
    }

    void drawBase(HudContext context) {
        float x = 8.0f;
        float textY = 3.5f;
        boolean first = true;
        if (((Boolean)this.brand.get(context)).booleanValue()) {
            this.mark(context, x, 3.5f, 9.0f);
            this.label(context, "Millida", x += 12.0f, 3.1999998f, 8.0f, true, context.style.textColor);
            x += Plates.labelWidth(context, "Millida", 8.0f, true);
            first = false;
        }
        for (Part part : this.parts(context)) {
            if (!first) {
                this.dot(context, x + 4.5f, 8.0f);
                x += 9.0f;
            }
            first = false;
            this.label(context, part.value, x, textY, 7.5f, false, context.style.textColor);
            this.label(context, part.unit, x += Plates.labelWidth(context, part.value, 7.5f, false), textY, 7.5f, false, Plates.muted(context));
            x += Plates.labelWidth(context, part.unit, 7.5f, false);
        }
    }

    private void dot(HudContext context, float centreX, float centreY) {
        this.disc(context, Math.round(centreX - 1.0f), Math.round(centreY - 1.0f), 2, Plates.alpha(context.theme.mutedColor(), 0.6f));
    }

    private void disc(HudContext context, int x, int y, int size, int color) {
        if (this.solid()) {
            context.theme.meter(context.canvas, x, y, size, size, 1.0f, color);
            return;
        }
        Gfx.roundRect(context.canvas, x, y, size, size, (float)size / 2.0f, this.ink(color));
    }

    int[] noticeSize(HudContext context, HudFeed.Notice notice) {
        if (notice == null) {
            return new int[]{this.baseWidth(context), 16};
        }
        float text = Math.max(Plates.labelWidth(context, notice.title, 8.0f, true), Plates.labelWidth(context, notice.detail, 7.0f, false));
        return new int[]{Math.max(120, Math.round(text) + 46), 30};
    }

    void drawNotice(HudContext context, int width, HudFeed.Notice notice) {
        if (notice == null) {
            return;
        }
        int tone = notice.positive ? context.theme.accentColor() | 0xFF000000 : -38050;
        int circle = 20;
        int cx = 6;
        int cy = (30 - circle) / 2;
        this.tile(context, cx, cy, circle, Plates.alpha(tone, 0.22f));
        this.icon(context, notice.icon, cx + 5, cy + 5, 10.0f, tone);
        float textX = cx + circle + 8;
        this.label(context, notice.title, textX, 5.0f, 8.0f, true, context.style.textColor);
        this.label(context, notice.detail, textX, 16.0f, 7.0f, false, context.theme.mutedColor());
    }

    int lineWidth(HudContext context, MediaState state) {
        if (state == null) {
            return this.baseWidth(context);
        }
        String text = Island.lineText(state);
        return 23 + Math.round(Math.min(130.0f, Plates.labelWidth(context, text, 7.5f, false))) + 8 + Math.round(Plates.labelWidth(context, "-0:00", 7.5f, false)) + 8;
    }

    static String lineText(MediaState state) {
        return state.artist.isEmpty() ? state.title : state.title + " \u2014 " + state.artist;
    }

    void drawLine(HudContext context, MediaState state) {
        if (state == null) {
            return;
        }
        int cover = 10;
        this.cover(context, state, 8.0f, (float)(16 - cover) / 2.0f, cover);
        float textY = 3.5f;
        String text = Plates.fit(context, Island.lineText(state), 7.5f, false, 130.0f);
        this.label(context, text, 8 + cover + 5, textY, 7.5f, false, context.style.textColor);
        String left = "-" + HudFeed.clock(state.durationMillis - state.position(context.now));
        float x = (float)(8 + cover + 5) + Plates.labelWidth(context, text, 7.5f, false) + 8.0f;
        this.label(context, left, x, textY, 7.5f, false, Plates.muted(context));
    }

    void tile(HudContext context, float x, float y, float size, int color) {
        context.theme.hudTile(context.canvas, x, y, size, this.ink(color));
    }

    void cover(HudContext context, MediaState state, float x, float y, float size) {
        if (state.hasCover()) {
            Gfx.pushAlpha(this.ink);
            context.theme.coverArt(context.canvas, "media." + state.coverKey, state.cover, state.coverSize, state.coverSize, x, y, size);
            Gfx.popAlpha();
            return;
        }
        this.tile(context, x, y, size, Plates.alpha(context.theme.accentColor(), 0.25f));
        float icon = size * 0.55f;
        this.icon(context, 57638, x + (size - icon) / 2.0f, y + (size - icon) / 2.0f, icon, context.theme.accentColor() | 0xFF000000);
    }

    static String remaining(MediaState state, long position) {
        return "-" + HudFeed.clock(state.durationMillis - position);
    }

    static String widestRemaining(MediaState state) {
        return ("-" + HudFeed.clock(state.durationMillis)).replaceAll("[0-9]", "0");
    }

    int playerWidth(HudContext context, MediaState state) {
        if (state == null) {
            return this.baseWidth(context);
        }
        float title = Math.min(96.0f, Plates.labelWidth(context, state.title, 7.0f, true));
        float time = Plates.labelWidth(context, Island.widestRemaining(state), 6.5f, false);
        return Math.round(21.0f + title + 6.0f + time + 7.0f);
    }

    void drawPlayer(HudContext context, int width, MediaState state) {
        if (state == null) {
            return;
        }
        this.cover(context, state, 4.0f, 3.0f, 12.0f);
        float textX = 21.0f;
        String left = Island.remaining(state, state.position(context.now));
        float reserve = Plates.labelWidth(context, Island.widestRemaining(state), 6.5f, false);
        float leftWidth = Plates.labelWidth(context, left, 6.5f, false);
        float room = (float)width - textX - 6.0f - reserve - 7.0f;
        this.marquee(context, state.title, textX, 4.7999997f, 7.0f, true, context.style.textColor, room);
        this.label(context, left, (float)(width - 7) - leftWidth, 5.1f, 6.5f, false, Plates.muted(context));
    }

    static int[] cuts(String text) {
        int count = text.codePointCount(0, text.length());
        int[] cuts = new int[count + 1];
        int at = 0;
        for (int i = 1; i <= count; ++i) {
            cuts[i] = at = text.offsetByCodePoints(at, 1);
        }
        return cuts;
    }

    static float marqueeOffset(long elapsed, float span) {
        long scroll = Math.max(1L, (long)Math.round(span / 22.0f * 1000.0f));
        long phase = Math.max(0L, elapsed) % (1600L + scroll);
        return phase < 1600L ? 0.0f : Math.min(span, (float)(phase - 1600L) / 1000.0f * 22.0f);
    }

    void marquee(HudContext context, String text, float x, float y, float size, boolean bold, int color, float room) {
        float full = Plates.labelWidth(context, text, size, bold);
        if (full <= room || room <= 0.0f) {
            this.label(context, Plates.fit(context, text, size, bold, Math.max(0.0f, room)), x, y, size, bold, color);
            return;
        }
        if (!text.equals(this.marqueeText)) {
            this.marqueeText = text;
            this.marqueeSince = context.now;
        }
        int[] cuts = Island.cuts(text);
        float[] at = this.marqueeGlyphs.prefixes(context, text, cuts, size, bold);
        float span = full + 24.0f;
        float offset = Island.marqueeOffset(context.now - this.marqueeSince, span);
        for (int copy = 0; copy < 2; ++copy) {
            float shift = (float)copy * span - offset;
            int runStart = -1;
            for (int i = 0; i < cuts.length - 1; ++i) {
                boolean inside;
                float left = at[i] + shift;
                float right = at[i + 1] + shift;
                boolean bl = inside = left >= 0.0f && right <= room;
                if (inside && runStart < 0) {
                    runStart = i;
                }
                if (!inside && runStart >= 0) {
                    this.label(context, text.substring(cuts[runStart], cuts[i]), x + at[runStart] + shift, y, size, bold, color);
                    runStart = -1;
                }
                if (inside || !(right > 0.0f) || !(left < room)) continue;
                float seen = (Math.min(right, room) - Math.max(left, 0.0f)) / Math.max(0.5f, right - left);
                this.label(context, text.substring(cuts[i], cuts[i + 1]), x + left, y, size, bold, Plates.alpha(color, seen * seen));
            }
            if (runStart < 0) continue;
            this.label(context, text.substring(cuts[runStart]), x + at[runStart] + shift, y, size, bold, color);
        }
    }

    public static float[] control(int index) {
        float centre = 115.5f;
        return new float[]{centre + (float)(index - 1) * 20.0f, 40.0f};
    }

    public static float barFraction(float x) {
        return Island.clamp((x - 54.0f) / 123.0f);
    }

    public static float barX(float fraction) {
        return 54.0f + 123.0f * Island.clamp(fraction);
    }

    static boolean onBar(float x, float y) {
        return x >= 51.0f && x <= 180.0f && y >= 25.0f && y <= 37.0f;
    }

    private void followScrub(HudContext context, int width) {
        if (!this.scrubbing) {
            return;
        }
        MediaState state = this.music(context);
        if (state == null || !state.canSeek) {
            this.scrubbing = false;
            return;
        }
        if (context.pointed()) {
            this.scrubFraction = Island.barFraction((float)context.pointerX - (float)(width - 184) / 2.0f);
        }
        if (!context.pointed() || !context.hud.pointerHeld(context.now)) {
            this.scrubbing = false;
            Media.seek(this.scrubFraction);
        }
    }

    private void trackFace(HudContext context, MediaState state, long position, boolean held) {
        this.cover(context, state, 6.0f, 6.0f, 40.0f);
        this.marquee(context, state.title, 54.0f, 7.0f, 8.0f, true, context.style.textColor, 123.0f);
        this.label(context, Plates.fit(context, state.artist, 7.0f, false, 123.0f), 54.0f, 18.0f, 7.0f, false, Plates.muted(context));
        String elapsed = HudFeed.clock(position);
        String left = Island.remaining(state, position);
        this.label(context, elapsed, 54.0f, 34.0f, 6.0f, false, held ? context.style.textColor : Plates.muted(context));
        this.label(context, left, 177.0f - Plates.labelWidth(context, left, 6.0f, false), 34.0f, 6.0f, false, Plates.muted(context));
    }

    void drawOpenPlayer(HudContext context, int width, MediaState state, float originX, float originY) {
        float fraction;
        if (state == null) {
            return;
        }
        float x = 54.0f;
        boolean seekable = state.canSeek;
        boolean held = seekable && this.scrubbing;
        boolean overBar = context.pointed() && Island.onBar((float)context.pointerX - originX, (float)context.pointerY - originY);
        boolean active = held || seekable && overBar;
        long position = held ? Math.round((double)this.scrubFraction * (double)state.durationMillis) : state.position(context.now);
        float strength = this.ink;
        float swap = this.trackSwap(context);
        if (this.outgoing != null) {
            this.ink = strength * (1.0f - Island.ease(context, swap / 0.5f));
            Island.slide(context, -3.0f * Island.ease(context, swap / 0.5f));
            this.trackFace(context, this.outgoing, this.outgoing.position(context.now), false);
            Island.slid(context);
            float in = Island.ease(context, (swap - 0.4f) / 0.6f);
            this.ink = strength * in;
            Island.slide(context, 3.0f * (1.0f - in));
            this.trackFace(context, state, position, held);
            Island.slid(context);
        } else {
            this.trackFace(context, state, position, held);
        }
        this.ink = strength;
        float f = fraction = held ? this.scrubFraction : state.progress(context.now);
        if (this.outgoing != null && !held) {
            fraction = this.barFrom + (fraction - this.barFrom) * Island.ease(context, swap);
        }
        Gfx.pushAlpha(this.ink);
        context.theme.seekBar(context.canvas, x, 30.0f, 123.0f, 3.0f, fraction, active);
        Gfx.popAlpha();
        if (!seekable && overBar) {
            String hint = Plates.fit(context, Lang.tr(NO_SEEK), 6.0f, false, 79.0f);
            this.label(context, hint, x + (123.0f - Plates.labelWidth(context, hint, 6.0f, false)) / 2.0f, 34.0f, 6.0f, false, context.style.textColor);
            return;
        }
        int[] icons = new int[]{57699, state.playing ? 57650 : 57664, 57700};
        for (int i = 0; i < icons.length; ++i) {
            float[] centre = Island.control(i);
            boolean main = i == 1;
            boolean hover = context.pointed() && Island.overControl((float)context.pointerX - originX, (float)context.pointerY - originY, i);
            float pressAge = this.pressed == i ? (float)(context.now - this.pressedAt) / 240.0f : 1.0f;
            float press = pressAge < 1.0f ? 1.0f - Island.ease(context, pressAge) : 0.0f;
            float left0 = centre[0] - 6.0f;
            float top = centre[1] - 6.0f;
            Gfx.pushAlpha(this.ink);
            context.theme.islandButton(context.canvas, left0, top, 12.0f, main, hover, press);
            Gfx.popAlpha();
            float sink = press >= 0.5f && !context.theme.roundedCorners() ? 1.0f : 0.0f;
            this.icon(context, icons[i], centre[0] - 3.5f, centre[1] - 3.5f + sink, 7.0f, main ? context.theme.onAccentColor() : context.style.textColor);
        }
    }

    static boolean overControl(float x, float y, int index) {
        float[] centre = Island.control(index);
        return Math.abs(x - centre[0]) <= 8.0f && Math.abs(y - centre[1]) <= 8.0f;
    }

    @Override
    public boolean click(HudContext context, int x, int y, int button) {
        float originY;
        if (button != 0) {
            return false;
        }
        for (int i = this.hits.size() - 1; !context.preview && i >= 0; --i) {
            Hit hit = this.hits.get(i);
            if (!hit.contains(x, y)) continue;
            hit.action.act((float)x - hit.x, (float)y - hit.y);
            return true;
        }
        MediaState state = this.music(context);
        if (this.shown != Mode.OPEN_PLAYER || this.previous != null || state == null) {
            return this.tap(context);
        }
        float originX = ((float)Math.ceil(this.shownWidth.value) - 184.0f) / 2.0f;
        if (Island.onBar((float)x - originX, (float)y - (originY = ((float)Math.ceil(this.shownHeight.value) - 52.0f) / 2.0f))) {
            if (state.canSeek) {
                this.scrubbing = true;
                this.scrubFraction = Island.barFraction((float)x - originX);
            }
            return true;
        }
        for (int i = 0; i < 3; ++i) {
            if (!Island.overControl((float)x - originX, (float)y - originY, i)) continue;
            if (i == 0) {
                Media.previous();
            } else if (i == 1) {
                Media.toggle();
            } else {
                Media.next();
            }
            this.pressed = i;
            this.pressedAt = context.now;
            return true;
        }
        return this.tap(context);
    }

    void drawDetails(HudContext context, int width) {
        float left = 12.0f;
        this.label(context, this.clock(context), left, 10.0f, 17.0f, true, context.style.textColor);
        String day = new SimpleDateFormat("EEEE, d MMMM", RUSSIAN).format(new Date(context.now));
        this.label(context, Plates.fit(context, day, 7.0f, false, 92.0f), left, 35.0f, 7.0f, false, Plates.muted(context));
        float split = 112.0f;
        Gfx.rect(context.canvas, split - 8.0f, 11.0f, 0.5f, 32.0f, this.ink(Plates.alpha(context.theme.mutedColor(), 0.3f)));
        int fps = context.hud.fps();
        String[][] rows = new String[][]{{"FPS", fps > 0 ? String.valueOf(fps) : (context.preview ? "144" : "\u2014")}, {Lang.tr("hud.ping.label"), context.game.ping != Integer.MIN_VALUE && context.game.server != null ? context.game.ping + " ms" : "\u2014"}, {context.game.server != null ? Lang.tr("hud.island.server") : Lang.tr("hud.island.world"), context.game.server != null ? context.game.server : Lang.tr("hud.server.singleplayer")}};
        for (int i = 0; i < rows.length; ++i) {
            float y = 11.0f + (float)i * 11.5f;
            this.label(context, rows[i][0], split, y, 7.0f, false, Plates.muted(context));
            float room = (float)width - 12.0f - split - Plates.labelWidth(context, rows[i][0], 7.0f, false) - 6.0f;
            String value = Plates.fit(context, rows[i][1], 7.0f, true, room);
            this.label(context, value, (float)width - 12.0f - Plates.labelWidth(context, value, 7.0f, true), y, 7.0f, true, context.style.textColor);
        }
    }

    private void publish(HudContext context) {
        if (context.preview) {
            return;
        }
        CombatPrefs.mode(((CombatTimer)this.combatTimer.get((HudContext)context)).prefs);
        CombatPrefs.localSeconds((Integer)this.combatSeconds.get(context));
    }

    boolean panelShown(HudContext context) {
        return !context.preview && this.panelOpen && this.panel.hasTabs(context);
    }

    static boolean chatOpen(HudContext context) {
        return context.hud.arrangingInChat(context.now) || context.game.screenOpen;
    }

    private boolean tap(HudContext context) {
        this.tapPending = true;
        this.tapPlacement = context.state.placement();
        this.tapAt = context.now;
        return false;
    }

    private void followTap(HudContext context) {
        if (!this.tapPending || context.preview || context.hud.pointerHeld(context.now)) {
            return;
        }
        this.tapPending = false;
        if (context.state.placement() == this.tapPlacement && context.now - this.tapAt <= 450L && context.hud.arrangingInChat(context.now) && this.panel.hasTabs(context)) {
            this.panelSawChat = true;
            this.panelOpen = !this.panelOpen;
        }
    }

    private void followPanel(HudContext context) {
        if (!this.panelOpen || context.preview) {
            return;
        }
        if (context.hud.arrangingInChat(context.now)) {
            this.panelSawChat = true;
        } else if (this.panelSawChat) {
            this.panelOpen = false;
        }
    }

    private void followJoin(HudContext context) {
        if (this.pendingJoinId == null || context.preview) {
            return;
        }
        if (context.now - this.pendingJoinAt > 30000L || !Island.chatOpen(context)) {
            this.pendingJoinId = null;
        }
    }

    static PartyFeed partyFeed() {
        HudHooks.Sources sources = HudHooks.sources();
        return sources == null ? null : sources.party();
    }

    PartyCodec.Invite shownInvite(HudContext context) {
        if (context.preview || !((Boolean)this.showInvites.get(context)).booleanValue()) {
            return null;
        }
        PartyFeed feed = Island.partyFeed();
        if (feed == null) {
            return null;
        }
        List<PartyCodec.Invite> invites = feed.invites();
        if (invites != this.knownInvites) {
            this.knownInvites = invites;
            HashSet<String> ids = new HashSet<String>();
            for (PartyCodec.Invite each : invites) {
                ids.add(each.id);
            }
            this.inviteSeen.keySet().retainAll(ids);
            this.answered.retainAll(ids);
        }
        for (PartyCodec.Invite each : invites) {
            if (each.id == null || this.answered.contains(each.id)) continue;
            Long seen = this.inviteSeen.get(each.id);
            if (seen == null) {
                seen = context.now;
                this.inviteSeen.put(each.id, seen);
            }
            if (context.now - seen >= 15000L) continue;
            return each;
        }
        return null;
    }

    List<PartyCodec.Invite> pendingInvites() {
        PartyFeed feed = Island.partyFeed();
        ArrayList<PartyCodec.Invite> out = new ArrayList<PartyCodec.Invite>();
        if (feed == null) {
            return out;
        }
        for (PartyCodec.Invite each : feed.invites()) {
            if (each.id == null || this.answered.contains(each.id)) continue;
            out.add(each);
        }
        return out;
    }

    float inviteLeft(HudContext context, PartyCodec.Invite target) {
        Long seen = this.inviteSeen.get(target.id);
        return seen == null ? 0.0f : Island.clamp(1.0f - (float)(context.now - seen) / 15000.0f);
    }

    void answer(PartyCodec.Invite target, boolean accept) {
        PartyFeed feed = Island.partyFeed();
        if (target == null || target.id == null || feed == null || !this.answered.add(target.id)) {
            return;
        }
        PartyFeed.Done done = error -> {
            if (error != null) {
                this.answered.remove(target.id);
                Island.notice(57778, Lang.tr("hud.island.invite_failed"), error, false);
            } else if (accept) {
                Island.notice(57764, Lang.tr("hud.island.joined_party"), Island.nick(target), true);
            }
        };
        if (accept) {
            feed.accept(target.id, done);
        } else {
            feed.decline(target.id, done);
        }
    }

    static PartyFeed.Done failures() {
        return error -> {
            if (error != null) {
                Island.notice(57778, Lang.tr("hud.island.party_failed"), error, false);
            }
        };
    }

    static void notice(int icon, String title, String detail, boolean positive) {
        Hud hud = HudHooks.hud();
        if (hud != null) {
            hud.feed().post(icon, title, detail, positive);
        }
    }

    static String nick(PartyCodec.Invite target) {
        return target.fromNick == null || target.fromNick.trim().isEmpty() ? "?" : target.fromNick.trim();
    }

    ServerEvents.Event shownEvent(HudContext context) {
        if (context.preview || !((Boolean)this.showEvents.get(context)).booleanValue()) {
            return null;
        }
        ServerEvents.Event best = null;
        for (ServerEvents.Event each : ServerEvents.list()) {
            long left = each.startsAt - context.now;
            if (each.name.isEmpty() || left <= 0L || left > 60000L || best != null && each.startsAt >= best.startsAt) continue;
            best = each;
        }
        return best;
    }

    static String joinCommand(ServerEvents.Event target) {
        if (target == null || !target.joinable()) {
            return null;
        }
        String line = QuickPhrases.line(target.joinCommand);
        return line != null && line.length() > 1 && line.charAt(0) == '/' ? line : null;
    }

    boolean joinArmed(ServerEvents.Event target) {
        String armed = this.pendingJoinId;
        return armed != null && armed.equals(target.id);
    }

    void armJoin(ServerEvents.Event target) {
        this.armJoin(target, System.currentTimeMillis());
    }

    void armJoin(ServerEvents.Event target, long now) {
        String command = Island.joinCommand(target);
        if (command == null || !QuickPhrases.client().afterScreen(command, now)) {
            return;
        }
        this.pendingJoinAt = now;
        this.pendingJoinId = target.id;
        ChatTabsGlue.client().closeChatSoon(now);
    }

    static void send(String command, long now) {
        if (command != null) {
            QuickPhrases.client().press(command, now, 1000L);
        }
    }

    String joinLabel(ServerEvents.Event target) {
        return this.joinArmed(target) ? Lang.tr("hud.island.join_after_chat") : Lang.tr("hud.island.join");
    }

    static String startsIn(long left) {
        return left > 0L ? Lang.tr("hud.island.starts_in", HudFeed.clock(left + 999L)) : Lang.tr("hud.island.started");
    }

    CombatTag.State shownCombat(HudContext context) {
        if (context.preview || !((Boolean)this.showCombat.get(context)).booleanValue()) {
            return null;
        }
        CombatTag.State state = CombatTag.current(context.now);
        return state != null && CombatPrefs.accepts(((CombatTimer)this.combatTimer.get((HudContext)context)).prefs, state.source) ? state : null;
    }

    String shownSpeaker(HudContext context) {
        if (context.preview || !((Boolean)this.showVoice.get(context)).booleanValue()) {
            return null;
        }
        for (String nick : VoiceHooks.partySpeakers()) {
            if (nick == null || nick.trim().isEmpty()) continue;
            return nick.trim();
        }
        return null;
    }

    boolean hovering(HudContext context, float x, float y, float width, float height) {
        if (!this.recording || !context.pointed()) {
            return false;
        }
        float px = (float)context.pointerX - this.originX;
        float py = (float)context.pointerY - this.originY;
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }

    void hit(float x, float y, float width, float height, Act action) {
        if (this.recording && action != null) {
            this.drawing.add(new Hit(this.originX + x, this.originY + y, width, height, action));
        }
    }

    void shape(HudContext context, float x, float y, float width, float height, int color) {
        if (context.theme.roundedCorners()) {
            Gfx.roundRect(context.canvas, x, y, width, height, Math.min(4.0f, height / 2.0f), this.ink(color));
        } else {
            Gfx.notch(context.canvas, x, y, width, height, Theme.buttonCut(height), this.ink(color));
        }
    }

    float chipWidth(HudContext context, String text) {
        return Plates.labelWidth(context, text, 6.5f, true) + 12.0f;
    }

    float chip(HudContext context, String text, float x, float y, boolean primary, Act action) {
        boolean hover;
        float width = this.chipWidth(context, text);
        boolean bl = hover = action != null && this.hovering(context, x, y, width, 13.0f);
        int fill = primary ? (hover ? context.theme.accentHoverColor() : context.theme.accentColor() | 0xFF000000) : context.theme.textColor() & 0xFFFFFF | (hover ? 0x2E000000 : 0x14000000);
        this.shape(context, x, y, width, 13.0f, fill);
        this.label(context, text, x + 6.0f, y + 2.6f, 6.5f, true, primary ? context.theme.onAccentColor() : context.style.textColor);
        this.hit(x, y, width, 13.0f, action);
        return width;
    }

    void head(HudContext context, String nick, float x, float y, float size) {
        Gfx.pushAlpha(this.ink);
        Heads.draw(context.canvas, nick, x, y, size);
        Gfx.popAlpha();
    }

    void eventIcon(HudContext context, String id, float x, float y) {
        Object stack;
        Object object = stack = this.solid() ? this.stack(context, id) : null;
        if (stack != null && context.canvas.item(stack, Math.round(x), Math.round(y))) {
            return;
        }
        this.tile(context, x, y, 16.0f, Plates.alpha(context.theme.accentColor() | 0xFF000000, 0.22f));
        this.icon(context, 57722, x + 4.0f, y + 4.0f, 8.0f, context.theme.accentColor() | 0xFF000000);
    }

    private Object stack(HudContext context, String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        String resource = id.indexOf(58) < 0 ? "minecraft:" + id.trim() : id.trim();
        Object known = this.stacks.get(resource);
        if (known == null) {
            Object built = context.canvas.itemStack(resource);
            known = built == null ? NO_STACK : built;
            this.stacks.put(resource, known);
        }
        return known == NO_STACK ? null : known;
    }

    void bars(HudContext context, float x, float centreY, float tall) {
        int color = context.theme.accentColor() | 0xFF000000;
        for (int i = 0; i < 5; ++i) {
            float wave = Math.abs((float)Math.sin((double)context.now / 160.0 + (double)i * 1.3));
            float bar = 2.0f + (tall - 2.0f) * wave;
            if (!context.theme.roundedCorners()) {
                bar = Math.round(bar);
            }
            Gfx.rect(context.canvas, x + (float)i * 3.0f, centreY - bar / 2.0f, 2.0f, bar, this.ink(color));
        }
    }

    static String combatTime(CombatTag.State state, long now) {
        String clock = HudFeed.clock(state.remaining(now) + 999L);
        return state.source == CombatTag.Source.SERVER ? clock : "~" + clock;
    }

    int combatWidth(HudContext context, CombatTag.State state) {
        if (state == null) {
            return this.baseWidth(context);
        }
        float width = 17.0f + Plates.labelWidth(context, Lang.tr("hud.island.combat"), 7.5f, true) + 6.0f + Plates.labelWidth(context, Island.combatTime(state, context.now).replaceAll("[0-9]", "0"), 7.5f, false);
        if (!state.opponent.isEmpty()) {
            width += 13.0f + Plates.labelWidth(context, Plates.fit(context, state.opponent, 7.5f, false, 90.0f), 7.5f, false);
        }
        return Math.round(width + 8.0f);
    }

    void drawCombat(HudContext context, CombatTag.State state) {
        if (state == null) {
            return;
        }
        boolean rounded = context.theme.roundedCorners();
        float pulse = rounded ? 0.35f + 0.65f * (0.5f + 0.5f * (float)Math.cos((double)context.now / 1000.0 * Math.PI * 2.0)) : (context.now / 500L % 2L == 0L ? 1.0f : 0.3f);
        int red = Plates.alpha(-38050, pulse);
        float x = 8.0f;
        if (rounded) {
            Gfx.circle(context.canvas, x + 2.0f, 8.0f, 2.0f, this.ink(red));
        } else {
            Gfx.rect(context.canvas, x, 6.0f, 4.0f, 4.0f, this.ink(red));
        }
        float textY = 3.5f;
        String title = Lang.tr("hud.island.combat");
        this.label(context, title, x += 9.0f, textY, 7.5f, true, context.style.textColor);
        String time = Island.combatTime(state, context.now);
        this.label(context, time, x += Plates.labelWidth(context, title, 7.5f, true) + 6.0f, textY, 7.5f, false, context.style.textColor);
        x += Plates.labelWidth(context, time.replaceAll("[0-9]", "0"), 7.5f, false);
        if (!state.opponent.isEmpty()) {
            Gfx.rect(context.canvas, x += 6.0f, 4.0f, 1.0f, 8.0f, this.ink(Plates.alpha(context.theme.mutedColor(), 0.35f)));
            this.label(context, Plates.fit(context, state.opponent, 7.5f, false, 90.0f), x += 7.0f, textY, 7.5f, false, Plates.muted(context));
        }
    }

    String streakTitle() {
        return this.streak == null ? "" : KillFeed.streakText(HudHooks.state("kill_feed"), this.streak.streak);
    }

    int streakWidth(HudContext context) {
        if (this.streak == null) {
            return this.baseWidth(context);
        }
        float width = 17.0f + Plates.labelWidth(context, this.streakTitle(), 7.5f, true) + 6.0f + 1.0f + 6.0f + Plates.labelWidth(context, Plates.fit(context, this.streak.victim, 7.5f, false, 90.0f), 7.5f, false);
        return Math.round(width + 8.0f);
    }

    void drawStreak(HudContext context) {
        if (this.streak == null) {
            return;
        }
        boolean rounded = context.theme.roundedCorners();
        int gold = -11170;
        float x = 8.0f;
        if (rounded) {
            Gfx.circle(context.canvas, x + 2.0f, 8.0f, 2.0f, this.ink(gold));
        } else {
            Gfx.rect(context.canvas, x, 6.0f, 4.0f, 4.0f, this.ink(gold));
        }
        float textY = 3.5f;
        String title = this.streakTitle();
        this.label(context, title, x += 9.0f, textY, 7.5f, true, gold);
        Gfx.rect(context.canvas, x += Plates.labelWidth(context, title, 7.5f, true) + 6.0f, 4.0f, 1.0f, 8.0f, this.ink(Plates.alpha(context.theme.mutedColor(), 0.35f)));
        this.label(context, Plates.fit(context, this.streak.victim, 7.5f, false, 90.0f), x += 7.0f, textY, 7.5f, false, Plates.muted(context));
    }

    static String glideSpeed() {
        return Lang.tr("hud.island.glide_speed", String.valueOf(Math.round(GlideFlight.client().speed())));
    }

    static String glideHeight() {
        return Lang.tr("hud.island.glide_height", String.valueOf(Math.round(GlideFlight.client().altitude())));
    }

    int glideWidth(HudContext context) {
        float width = 17.0f + Plates.labelWidth(context, Island.glideSpeed().replaceAll("[0-9]", "0"), 7.5f, true) + 6.0f + 1.0f + 6.0f + Plates.labelWidth(context, Island.glideHeight().replaceAll("[0-9]", "0"), 7.5f, false);
        return Math.round(width + 8.0f);
    }

    void drawGlide(HudContext context) {
        boolean rounded = context.theme.roundedCorners();
        float x = 8.0f;
        int accent = context.style.textColor;
        if (rounded) {
            Gfx.circle(context.canvas, x + 2.0f, 8.0f, 2.0f, this.ink(accent));
        } else {
            Gfx.rect(context.canvas, x, 6.0f, 4.0f, 4.0f, this.ink(accent));
        }
        float textY = 3.5f;
        String speedText = Island.glideSpeed();
        this.label(context, speedText, x += 9.0f, textY, 7.5f, true, context.style.textColor);
        Gfx.rect(context.canvas, x += Plates.labelWidth(context, speedText.replaceAll("[0-9]", "0"), 7.5f, true) + 6.0f, 4.0f, 1.0f, 8.0f, this.ink(Plates.alpha(context.theme.mutedColor(), 0.35f)));
        this.label(context, Island.glideHeight(), x += 7.0f, textY, 7.5f, false, Plates.muted(context));
    }

    int voiceWidth(HudContext context, String nick) {
        if (nick == null) {
            return this.baseWidth(context);
        }
        float name = Plates.labelWidth(context, Plates.fit(context, nick, 7.0f, true, 90.0f), 7.0f, true);
        return Math.round(21.0f + name + 6.0f + 15.0f - 1.0f + 8.0f);
    }

    void drawVoice(HudContext context, String nick) {
        if (nick == null) {
            return;
        }
        this.head(context, nick, 6.0f, 3.0f, 10.0f);
        float x = 21.0f;
        String name = Plates.fit(context, nick, 7.0f, true, 90.0f);
        this.label(context, name, x, 3.7999997f, 7.0f, true, context.style.textColor);
        this.bars(context, x += Plates.labelWidth(context, name, 7.0f, true) + 6.0f, 8.0f, 8.0f);
    }

    String withKey(HudContext context, String text, String binding) {
        String name = binding == null || binding.isEmpty() ? null : context.hud.keyName(binding);
        return name == null || name.isEmpty() ? text : text + " " + name;
    }

    String acceptLabel(HudContext context) {
        return this.withKey(context, Lang.tr("hud.island.accept"), (String)this.acceptKey.get(context));
    }

    String declineLabel(HudContext context) {
        return this.withKey(context, Lang.tr("hud.island.decline"), (String)this.declineKey.get(context));
    }

    int[] inviteSize(HudContext context, PartyCodec.Invite target) {
        if (target == null) {
            return new int[]{this.baseWidth(context), 16};
        }
        float text = Math.max(Plates.labelWidth(context, Plates.fit(context, Island.nick(target), 8.0f, true, 90.0f), 8.0f, true), Plates.labelWidth(context, Lang.tr("hud.island.invite_sub"), 7.0f, false));
        float buttons = this.chipWidth(context, this.acceptLabel(context)) + 4.0f + this.chipWidth(context, this.declineLabel(context));
        return new int[]{Math.round(31.0f + text + 10.0f + buttons + 7.0f), 30};
    }

    void drawInvite(HudContext context, int width, PartyCodec.Invite target) {
        if (target == null) {
            return;
        }
        this.head(context, Island.nick(target), 6.0f, 6.0f, 18.0f);
        float textX = 31.0f;
        this.label(context, Plates.fit(context, Island.nick(target), 8.0f, true, 90.0f), textX, 6.0f, 8.0f, true, context.style.textColor);
        this.label(context, Lang.tr("hud.island.invite_sub"), textX, 17.0f, 7.0f, false, Plates.muted(context));
        String accept = this.acceptLabel(context);
        String decline = this.declineLabel(context);
        float y = 8.5f;
        float declineX = (float)width - 7.0f - this.chipWidth(context, decline);
        float acceptX = declineX - 4.0f - this.chipWidth(context, accept);
        this.chip(context, accept, acceptX, y, true, (px, py) -> this.answer(target, true));
        this.chip(context, decline, declineX, y, false, (px, py) -> this.answer(target, false));
        float left = this.inviteLeft(context, target);
        if (left > 0.0f) {
            Gfx.rect(context.canvas, 6.0f, 28.0f, ((float)width - 12.0f) * left, 1.0f, this.ink(context.theme.accentColor() | 0xFF000000));
        }
    }

    String eventSub(HudContext context, ServerEvents.Event target) {
        String when = Island.startsIn(target.startsAt - context.now);
        return target.place.isEmpty() ? when : target.place + " \u00b7 " + when;
    }

    int[] eventSize(HudContext context, ServerEvents.Event target) {
        if (target == null) {
            return new int[]{this.baseWidth(context), 16};
        }
        float text = Math.max(Plates.labelWidth(context, Plates.fit(context, target.name, 8.0f, true, 140.0f), 8.0f, true), Plates.labelWidth(context, this.eventSub(context, target).replaceAll("[0-9]", "0"), 7.0f, false));
        float button = Island.joinCommand(target) != null ? 10.0f + this.chipWidth(context, this.joinLabel(target)) : 0.0f;
        return new int[]{Math.round(29.0f + text + button + 7.0f), 28};
    }

    void drawEvent(HudContext context, int width, ServerEvents.Event target) {
        if (target == null) {
            return;
        }
        this.eventIcon(context, target.icon, 6.0f, 6.0f);
        float textX = 29.0f;
        this.label(context, Plates.fit(context, target.name, 8.0f, true, 140.0f), textX, 5.0f, 8.0f, true, context.style.textColor);
        this.label(context, this.eventSub(context, target), textX, 16.0f, 7.0f, false, Plates.muted(context));
        if (Island.joinCommand(target) == null) {
            return;
        }
        String text = this.joinLabel(target);
        boolean armed = this.joinArmed(target);
        this.chip(context, text, (float)width - 7.0f - this.chipWidth(context, text), 7.5f, !armed, armed ? null : (px, py) -> this.armJoin(target));
    }

    static enum Music implements Labeled
    {
        PLAYER("\u041f\u043b\u0435\u0435\u0440"),
        LINE("\u0421\u0442\u0440\u043e\u043a\u043e\u0439"),
        OFF("\u041d\u0435 \u043f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0442\u044c");

        private final String label;

        private Music(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }

    static enum CombatTimer implements Labeled
    {
        AUTO("\u0410\u0432\u0442\u043e", CombatPrefs.Mode.AUTO),
        SERVER("\u0422\u043e\u043b\u044c\u043a\u043e \u0441 \u0441\u0435\u0440\u0432\u0435\u0440\u0430", CombatPrefs.Mode.SERVER_ONLY),
        OFF("\u0412\u044b\u043a\u043b\u044e\u0447\u0435\u043d", CombatPrefs.Mode.OFF);

        private final String label;
        final CombatPrefs.Mode prefs;

        private CombatTimer(String label, CombatPrefs.Mode prefs) {
            this.label = label;
            this.prefs = prefs;
        }

        @Override
        public String label() {
            return this.label;
        }
    }

    static final class Marquee {
        private final Map<String, float[]> widths = new LinkedHashMap<String, float[]>(8, 0.75f, true){

            @Override
            protected boolean removeEldestEntry(Map.Entry<String, float[]> eldest) {
                return this.size() > 4;
            }
        };
        private Object theme;

        Marquee() {
        }

        float[] prefixes(HudContext context, String text, int[] cuts, float size, boolean bold) {
            String key;
            float[] known;
            if (this.theme != context.theme) {
                this.widths.clear();
                this.theme = context.theme;
            }
            if ((known = this.widths.get(key = size + (bold ? "b" : "r") + text)) == null) {
                known = new float[cuts.length];
                for (int i = 0; i < cuts.length; ++i) {
                    known[i] = Plates.labelWidth(context, text.substring(0, cuts[i]), size, bold);
                }
                this.widths.put(key, known);
            }
            return known;
        }
    }

    static final class Signals {
        boolean panel;
        boolean hovered;
        boolean invite;
        boolean notice;
        boolean event;
        boolean combat;
        boolean voice;
        boolean glide;
        boolean streak;
        boolean music;
        boolean line;

        Signals() {
        }
    }

    static enum Mode {
        BASE,
        LINE,
        NOTICE,
        PLAYER,
        OPEN_PLAYER,
        DETAILS,
        INVITE,
        EVENT,
        COMBAT,
        VOICE,
        PANEL,
        GLIDE,
        STREAK;

    }

    static final class Part {
        final String value;
        final String unit;

        Part(String value, String unit) {
            this.value = value;
            this.unit = unit;
        }
    }

    static final class Hit {
        final float x;
        final float y;
        final float width;
        final float height;
        final Act action;

        Hit(float x, float y, float width, float height, Act action) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.action = action;
        }

        boolean contains(float px, float py) {
            return px >= this.x && px <= this.x + this.width && py >= this.y && py <= this.y + this.height;
        }
    }

    static interface Act {
        public void act(float var1, float var2);
    }
}

