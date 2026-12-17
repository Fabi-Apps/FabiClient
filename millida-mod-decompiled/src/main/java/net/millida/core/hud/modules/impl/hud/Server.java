/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import java.util.List;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.TextModule;
import net.millida.core.hud.play.PlayTweaks;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="server_address", name="\u0410\u0434\u0440\u0435\u0441 \u0441\u0435\u0440\u0432\u0435\u0440\u0430", description="\u0413\u0434\u0435 \u0432\u044b \u0438\u0433\u0440\u0430\u0435\u0442\u0435", category=HudCategory.INFO, group=HudGroup.HUD, at={Anchor.TOP_RIGHT}, x=-2, y=30)
public final class Server
extends TextModule {
    @Override
    protected List<String> lines(HudContext context) {
        String server = context.game.server;
        if (!context.preview && PlayTweaks.streamerHides(context.hud, "server")) {
            return Server.one(Lang.tr("hud.server.hidden"));
        }
        return Server.one(server == null || server.isEmpty() ? Lang.tr("hud.server.singleplayer") : server);
    }
}

