/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import net.millida.core.hosting.HostingPanel;
import net.millida.core.menu.OptRow;
import net.millida.core.menu.ServerRow;

public interface MenuHost {
    public String nick();

    default public boolean licensed() {
        return true;
    }

    default public String uuid() {
        return "";
    }

    public String gameVersion();

    public void openVanilla(String var1);

    public void copy(String var1);

    public List<OptRow> options();

    public void openHosting();

    default public boolean vanillaSettings() {
        return false;
    }

    default public void openMillida() {
    }

    default public Set<String> mods() {
        return Collections.emptySet();
    }

    default public HostingPanel hostingPanel() {
        return null;
    }

    public void openSingleplayer();

    public int fov();

    public void fov(int var1);

    public int difficulty();

    public void difficulty(int var1);

    public void openRealms();

    public void openWardrobe();

    public void openFriends();

    public boolean hasMods();

    public void openMods();

    public void openLink(String var1);

    public void showVanillaTitle();

    public void quit();

    public void click();

    public int friendsOnline();

    public List<ServerRow> savedServers();

    public void connect(ServerRow var1);

    public void addServer();

    public void editServer(ServerRow var1);

    public void removeServer(ServerRow var1);

    public void directJoin();
}

