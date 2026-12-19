package net.millida.core.menu;

import net.millida.core.menu.Ds;
import net.millida.core.menu.Hits;
import net.millida.core.menu.Kit;
import net.millida.core.menu.MenuApp;
import net.millida.core.platform.Links;

final class MusicView {
    private static final String[] NAMES = {"YouTube Music", "YouTube", "Spotify", "SoundCloud", "Apple Music"};
    private static final String[] URLS = {
        "https://music.youtube.com/",
        "https://www.youtube.com/music",
        "https://open.spotify.com/",
        "https://soundcloud.com/",
        "https://music.apple.com/"
    };
    private final MenuApp app;

    MusicView(MenuApp app) {
        this.app = app;
    }

    void opened() {
    }

    boolean press(float x, float y) {
        return false;
    }

    boolean drag(float x) {
        return false;
    }

    void release() {
    }

    boolean scroll(float amount) {
        return false;
    }

    void render(Ds d) {
        Hits hits = this.app.hits;
        Kit.button(d, hits, 48.0f, 48.0f, 56.0f, 56.0f, null, "arrow-l", Kit.Look.DARK, true, this.app::back);
        float titleWidth = d.textMid("Music", 120.0f, 76.0f, Ds.BOLD, 28.0f, -527894);
        d.plate(120.0f + titleWidth + 16.0f, 66.0f, 34.0f, 20.0f, 4.0f, 0x26FFFFFF, 0, 0.0f, 0, 0.0f, 0, 0.0f);
        d.textMidCentered("Esc", 120.0f + titleWidth + 33.0f, 76.0f, Ds.BOLD, 12.0f, -527894);
        d.textMidCentered("Choose a music platform", d.width / 2.0f, 166.0f, Ds.TEXT, 16.0f, -1711803926);

        float gap = 16.0f;
        int columns = d.width >= 760.0f ? 3 : 2;
        float buttonWidth = Math.max(120.0f, Math.min(248.0f, (d.width - 96.0f - gap * (columns - 1)) / columns));
        float startX = (d.width - (buttonWidth * columns + gap * (columns - 1))) / 2.0f;
        for (int i = 0; i < NAMES.length; i++) {
            int row = i / columns;
            int column = i % columns;
            float x = startX + column * (buttonWidth + gap);
            float y = 220.0f + row * 76.0f;
            String name = NAMES[i];
            String url = URLS[i];
            Kit.button(d, hits, x, y, buttonWidth, 56.0f, name, "music", Kit.Look.DARK, true, () -> Links.open(url));
        }
        float noteY = columns == 2 ? 460.0f : 400.0f;
        d.textMidCentered("Playback and account access are handled by each platform.", d.width / 2.0f, noteY, Ds.TEXT, 13.0f, -1711803926);
    }
}
