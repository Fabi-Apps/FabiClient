/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.milli;

import java.util.HashMap;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import net.millida.core.friends.FriendsCodec;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.hud.GameKeys;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.KeyBinding;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.ModuleText;
import net.millida.core.hud.media.Rewind;
import net.millida.core.i18n.Lang;
import net.millida.core.milli.MilliApply;
import net.millida.core.milli.MilliBook;
import net.millida.core.milli.MilliChange;
import net.millida.core.party.PartyFeed;
import net.millida.core.waypoints.Waypoint;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.waypoints.WaypointService;

public final class MilliGame
implements MilliBook,
MilliApply.Target {
    public static final String MODULE_ID = "milli";
    private static final int HOTBAR_FIRST = 49;
    private static final int HOTBAR_LAST = 57;
    private static Timer timers;
    private final Hud hud;

    public MilliGame(Hud hud) {
        this.hud = hud;
    }

    private HudModule usable(String id) {
        HudModule module;
        HudModule hudModule = module = id == null ? null : this.hud.registry().get(id);
        if (module == null || MODULE_ID.equals(id) || !this.hud.listed(module) || !this.hud.available(module) || this.hud.blockedByServer(module) || this.hud.locked(module)) {
            return null;
        }
        return module;
    }

    @Override
    public boolean module(String id) {
        return this.usable(id) != null;
    }

    @Override
    public HudOption option(String moduleId, String optionId) {
        HudModule module = this.usable(moduleId);
        if (module == null) {
            return null;
        }
        for (HudOption option : module.options()) {
            if (!option.id.equals(optionId)) continue;
            return option.visible() ? option : null;
        }
        return null;
    }

    @Override
    public boolean locked(String moduleId, HudOption option, Object value) {
        return option instanceof HudOption.Choice && ((HudOption.Choice)option).plus(value) && !this.hud.plus();
    }

    @Override
    public boolean bindable(String moduleId) {
        HudModule module = this.usable(moduleId);
        return module != null && module.bindable();
    }

    @Override
    public Map<String, String> binds() {
        HashMap<String, String> out = new HashMap<String, String>();
        for (HudModule module : this.hud.registry().modules()) {
            ModuleState state = this.hud.state(module.id());
            if (state == null || !module.bindable() || !KeyBinding.valid(state.toggleKey()) || !"glfw".equals(KeyBinding.space(state.toggleKey()))) continue;
            out.put(module.id(), state.toggleKey());
        }
        return out;
    }

    @Override
    public String reserved(String binding) {
        int code = KeyBinding.code(binding);
        if (code == HudHooks.menuKey()) {
            return "menu";
        }
        if (code >= 49 && code <= 57) {
            return "hotbar";
        }
        for (HudModule module : this.hud.registry().modules()) {
            ModuleState state = this.hud.state(module.id());
            for (HudOption option : module.options()) {
                if (!(option instanceof HudOption.Key) || state == null || !binding.equals(state.text(option.id))) continue;
                return module.id() + "#" + option.id;
            }
        }
        return GameKeys.taken(code, System.currentTimeMillis());
    }

    @Override
    public boolean glfw() {
        return "glfw".equals(this.hud.keySpace());
    }

    @Override
    public boolean inWorld() {
        return this.hud.game() != null && this.hud.game().inWorld;
    }

    @Override
    public boolean canClip() {
        return this.inWorld() && Rewind.momentSeconds() > 0;
    }

    @Override
    public boolean inParty() {
        PartyFeed party = MilliGame.party();
        return party != null && party.party() != null;
    }

    @Override
    public String friend(String nick) {
        FriendsFeed friends;
        HudHooks.Sources sources = HudHooks.sources();
        FriendsFeed friendsFeed = friends = sources == null ? null : sources.friends();
        if (friends == null) {
            return null;
        }
        for (FriendsCodec.Friend friend : friends.friends()) {
            if (!nick.equalsIgnoreCase(friend.nickname) && !nick.equalsIgnoreCase(friend.gameNick)) continue;
            return friend.userId;
        }
        return null;
    }

    private static PartyFeed party() {
        HudHooks.Sources sources = HudHooks.sources();
        return sources == null ? null : sources.party();
    }

    @Override
    public Object read(MilliChange change) {
        ModuleState state = this.hud.state(change.id);
        if (state == null) {
            return null;
        }
        switch (change.type) {
            case MOD: {
                return state.enabled();
            }
            case OPT: {
                return state.get(change.option);
            }
            case BIND: {
                return state.toggleKey();
            }
        }
        return null;
    }

    @Override
    public void write(MilliChange change, Object value) {
        ModuleState state = this.hud.state(change.id);
        if (state == null) {
            return;
        }
        if (change.type == MilliChange.Type.MOD) {
            state.enabled(Boolean.TRUE.equals(value));
        } else if (change.type == MilliChange.Type.OPT) {
            state.set(change.option, value);
        } else if (change.type == MilliChange.Type.BIND) {
            state.toggleKey(value instanceof String ? (String)value : "");
        }
    }

    @Override
    public Runnable perform(MilliChange change) {
        if ("mark".equals(change.kind)) {
            return this.mark(change);
        }
        if ("timer".equals(change.kind)) {
            return this.timer(change);
        }
        if ("clip".equals(change.kind)) {
            Rewind.saveMoment();
            return null;
        }
        if ("party".equals(change.kind)) {
            this.party(change);
            return null;
        }
        throw new IllegalStateException("unknown action " + change.kind);
    }

    private Runnable mark(MilliChange change) {
        final WaypointService marks = WaypointHooks.service();
        if (marks == null || this.hud.game() == null) {
            throw new IllegalStateException("marks are not running");
        }
        double x = change.arg("x") instanceof Double ? (Double)change.arg("x") : this.hud.game().x;
        double y = change.arg("y") instanceof Double ? (Double)change.arg("y") : this.hud.game().y;
        double z = change.arg("z") instanceof Double ? (Double)change.arg("z") : this.hud.game().z;
        final Waypoint made = marks.add((String)change.arg("name"), x, y, z, 6211149);
        if (made == null) {
            throw new IllegalStateException("the mark was not added");
        }
        return new Runnable(){

            @Override
            public void run() {
                marks.remove(made.id);
            }
        };
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private Runnable timer(MilliChange change) {
        int seconds = (Integer)change.arg("sec");
        final String name = change.arg("name") instanceof String ? (String)change.arg("name") : Lang.tr("milli.timer");
        final TimerTask task = new TimerTask(){

            @Override
            public void run() {
                MilliGame.this.hud.feed().post(57824, name, Lang.tr("milli.timer.done"), true);
            }
        };
        Class<MilliGame> clazz = MilliGame.class;
        synchronized (MilliGame.class) {
            if (timers == null) {
                timers = new Timer("millida-milli-timers", true);
            }
            timers.schedule(task, (long)seconds * 1000L);
            // ** MonitorExit[var5_5] (shouldn't be in output)
            return new Runnable(){

                @Override
                public void run() {
                    task.cancel();
                }
            };
        }
    }

    private void party(MilliChange change) {
        PartyFeed party = MilliGame.party();
        if (party == null) {
            throw new IllegalStateException("no party service");
        }
        PartyFeed.Done done = new PartyFeed.Done(){

            @Override
            public void done(String error) {
                if (error != null) {
                    MilliGame.this.hud.feed().post(57764, Lang.tr("milli.name"), error, false);
                }
            }
        };
        if ("invite".equals(change.arg("action"))) {
            party.invite((String)change.arg("user"), done);
        } else {
            party.leave(done);
        }
    }

    @Override
    public void saved() {
        this.hud.save();
    }

    public String moduleName(String id) {
        HudModule module = this.hud.registry().get(id);
        return module == null ? id : ModuleText.name(module);
    }
}

