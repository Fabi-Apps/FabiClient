/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.millida.core.hosting.HostingPanel;
import net.millida.core.hud.HudHooks;
import net.millida.core.menu.MenuHost;
import net.millida.core.menu.MenuLinks;
import net.millida.core.menu.OptRow;
import net.millida.core.menu.ServerRow;
import net.millida.core.platform.LoaderMods;

public abstract class BasicMenuHost
implements MenuHost {
    public static final String HOSTING_PAGE = "https://millida.net/hosting";

    protected abstract boolean show(Target var1);

    @Override
    public boolean licensed() {
        return BasicMenuHost.licensed(this.nick(), this.uuid());
    }

    static boolean licensed(String nick, String uuid) {
        if (uuid == null || uuid.isEmpty() || nick == null) {
            return false;
        }
        UUID offline = UUID.nameUUIDFromBytes(("OfflinePlayer:" + nick).getBytes(StandardCharsets.UTF_8));
        return !offline.toString().equalsIgnoreCase(uuid);
    }

    @Override
    public void openVanilla(String section) {
        Target target = BasicMenuHost.section(section);
        if (!this.show(target) && target != Target.OPTIONS) {
            this.show(Target.OPTIONS);
        }
    }

    static Target section(String section) {
        if (section == null) {
            return Target.OPTIONS;
        }
        switch (section) {
            case "video": {
                return Target.VIDEO;
            }
            case "sound": {
                return Target.SOUND;
            }
            case "controls": {
                return Target.CONTROLS;
            }
            case "language": {
                return Target.LANGUAGE;
            }
            case "chat": {
                return Target.CHAT;
            }
            case "access": {
                return Target.ACCESS;
            }
            case "skin": {
                return Target.SKIN;
            }
            case "online": {
                return Target.ONLINE;
            }
            case "packs": {
                return Target.PACKS;
            }
        }
        return Target.OPTIONS;
    }

    @Override
    public List<OptRow> options() {
        return Collections.emptyList();
    }

    @Override
    public void openHosting() {
        if (!this.show(Target.HOSTING)) {
            this.openLink(HOSTING_PAGE);
        }
    }

    @Override
    public void openMillida() {
        this.show(Target.MILLIDA);
    }

    @Override
    public Set<String> mods() {
        return LoaderMods.ids();
    }

    @Override
    public HostingPanel hostingPanel() {
        HudHooks.Sources sources = HudHooks.sources();
        return sources == null ? null : sources.hosting();
    }

    @Override
    public void openSingleplayer() {
        this.show(Target.SINGLEPLAYER);
    }

    @Override
    public int fov() {
        return 70;
    }

    @Override
    public void fov(int degrees) {
    }

    @Override
    public int difficulty() {
        return -1;
    }

    @Override
    public void difficulty(int level) {
    }

    @Override
    public void openRealms() {
        if (!this.show(Target.REALMS)) {
            this.show(Target.MULTIPLAYER);
        }
    }

    @Override
    public void openWardrobe() {
        this.show(Target.WARDROBE);
    }

    @Override
    public void openFriends() {
        if (!this.show(Target.FRIENDS)) {
            this.show(Target.WARDROBE);
        }
    }

    @Override
    public boolean hasMods() {
        return false;
    }

    @Override
    public void openMods() {
        if (!this.show(Target.MODS)) {
            this.show(Target.MILLIDA);
        }
    }

    @Override
    public void openLink(String url) {
        MenuLinks.open(url);
    }

    @Override
    public void showVanillaTitle() {
        this.show(Target.VANILLA_TITLE);
    }

    @Override
    public void addServer() {
        this.show(Target.MULTIPLAYER);
    }

    @Override
    public void editServer(ServerRow row) {
        this.show(Target.MULTIPLAYER);
    }

    @Override
    public void directJoin() {
        this.show(Target.MULTIPLAYER);
    }

    public static enum Target {
        SINGLEPLAYER,
        MULTIPLAYER,
        REALMS,
        OPTIONS,
        VIDEO,
        SOUND,
        CONTROLS,
        LANGUAGE,
        CHAT,
        ACCESS,
        SKIN,
        ONLINE,
        PACKS,
        VANILLA_TITLE,
        WARDROBE,
        FRIENDS,
        MILLIDA,
        MODS,
        HOSTING;

    }
}

