/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 */
package net.millida.mod.hub;

import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.millida.core.web.Web;
import net.millida.core.web.WebBundle;
import net.millida.core.web.WebInstaller;
import net.millida.mod.hub.ModernDriver;

final class HubWeb {
    private static final String USER_AGENT = "FabiClientMod (https://fabiapps.us.ci)";

    private HubWeb() {
    }

    static void install(Path gameDir, String gameVersion, String loader) {
        if (FabricLoader.getInstance().isModLoaded("mcef-modern")) {
            ModernDriver.start();
            return;
        }
        WebBundle.Build build = WebBundle.find(gameVersion, loader);
        Web.use(build == null ? null : new WebInstaller(gameDir.toFile(), "https://api.fabiapps.us.ci/v2", USER_AGENT, build));
    }
}

