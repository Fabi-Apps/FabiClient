package net.millida.core.music;

/**
 * The launcher no longer hosts a music catalog. The menu exposes external platforms instead;
 * this accessor remains null for compatibility with the existing settings and HUD integrations.
 */
public final class Music {
    private Music() {
    }

    public static MusicPlayer player() {
        return null;
    }
}
