package net.millida.core.music;

import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;

/** Retained for saved HUD layouts; platform playback is opened from the Music page. */
@ModuleInfo(id="music_player", name="Music platforms", description="Open external music services from the menu", category=HudCategory.INFO, group=HudGroup.HUD, enabled=false, at={Anchor.TOP_RIGHT}, x=2, y=30)
public final class MusicHud extends HudModule {
    public static final String ID = "music_player";

    @Override
    public void keyPressed(String optionId) {
    }

    @Override
    public boolean interactive() {
        return false;
    }

    @Override
    public boolean visible(HudContext context) {
        return false;
    }

    @Override
    public int[] measure(HudContext context) {
        return new int[]{0, 0};
    }

    @Override
    public boolean click(HudContext context, int x, int y, int button) {
        return false;
    }

    @Override
    public void draw(HudContext context, int width, int height) {
    }
}
