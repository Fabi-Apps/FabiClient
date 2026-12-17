/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.millida.core.hud.view.HubApp;
import net.millida.core.hud.view.HubChatApp;
import net.millida.core.hud.view.HubFriendsApp;
import net.millida.core.hud.view.HubMediaApp;
import net.millida.core.hud.view.HubModsApp;
import net.millida.core.hud.view.HubMusicApp;
import net.millida.core.hud.view.HubNotesApp;
import net.millida.core.hud.view.HubPageApp;
import net.millida.core.hud.view.HubPartyApp;
import net.millida.core.hud.view.HubPassApp;
import net.millida.core.hud.view.HubPerfApp;
import net.millida.core.hud.view.HubSettingsApp;
import net.millida.core.hud.view.HubWebApp;
import net.millida.core.hud.view.HudMenu;

final class HubApps {
    static final String FRIENDS = "friends";
    static final String CHAT = "chat";
    static final String PARTY = "party";
    static final String MUSIC = "music";
    static final String WEB = "web";
    static final String MEDIA = "media";
    static final String NOTES = "notes";
    static final String PASS = "pass";
    static final String PERF = "perf";
    static final String VOICE = "voice";
    static final String MODS = "mods";
    static final String SETTINGS = "settings";
    private final List<HubApp> apps = new ArrayList<HubApp>();
    private final Set<Integer> groupStarts = new HashSet<Integer>();

    HubApps() {
    }

    static HubApps defaults() {
        HubApps out = new HubApps();
        out.add(new HubFriendsApp());
        out.add(new HubChatApp());
        out.add(new HubPartyApp());
        out.add(new HubMusicApp());
        out.group();
        out.add(new HubWebApp());
        out.add(new HubMediaApp());
        out.add(new HubNotesApp());
        out.add(new HubPassApp());
        out.group();
        out.add(new HubPerfApp());
        out.add(new HubPageApp(VOICE, "hub.app.voice", "h-voice", -11563521, 760, 560, HudMenu.Page.VOICE));
        out.add(new HubModsApp());
        out.add(new HubSettingsApp());
        return out;
    }

    void add(HubApp app) {
        if (this.find(app.id()) == null) {
            this.apps.add(app);
        }
    }

    void replace(HubApp app) {
        for (int i = 0; i < this.apps.size(); ++i) {
            if (!this.apps.get(i).id().equals(app.id())) continue;
            this.apps.set(i, app);
            return;
        }
        this.apps.add(app);
    }

    private void group() {
        this.groupStarts.add(this.apps.size());
    }

    boolean startsGroup(int index) {
        return index > 0 && this.groupStarts.contains(index);
    }

    List<HubApp> all() {
        return Collections.unmodifiableList(this.apps);
    }

    HubApp find(String id) {
        for (HubApp app : this.apps) {
            if (!app.id().equals(id)) continue;
            return app;
        }
        return null;
    }
}

