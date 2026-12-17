/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.music;

import java.io.File;
import net.millida.core.music.MusicCatalog;
import net.millida.core.music.MusicPlayer;
import net.millida.core.music.MusicPrefs;
import net.millida.core.music.MusicStore;

public final class Music {
    private static volatile MusicPlayer player;
    private static volatile Catalog catalog;

    private Music() {
    }

    public static MusicPlayer player() {
        return player;
    }

    public static synchronized MusicPlayer install(File dataDir, MusicPlayer.Decoder decoder, MusicPlayer.GameVolume volume) {
        MusicPlayer made;
        if (player != null) {
            return player;
        }
        MusicStore store = MusicStore.at(dataDir);
        player = made = new MusicPlayer(store, new MusicPrefs(new File(store.folder(), "prefs.json")), decoder, volume);
        Music.load(made);
        return made;
    }

    public static Catalog catalog() {
        return catalog;
    }

    public static synchronized void reload() {
        MusicPlayer made = player;
        if (made != null && catalog == Catalog.FAILED) {
            Music.load(made);
        }
    }

    private static void load(final MusicPlayer made) {
        catalog = Catalog.LOADING;
        Thread loader = new Thread(new Runnable(){

            @Override
            public void run() {
                Catalog outcome = Catalog.FAILED;
                try {
                    MusicCatalog parsed = MusicCatalog.parse(made.store().catalogText());
                    made.catalog(parsed);
                    outcome = parsed.stations().isEmpty() ? Catalog.FAILED : Catalog.READY;
                }
                finally {
                    catalog = outcome;
                }
            }
        }, "millida-music-catalog");
        loader.setDaemon(true);
        loader.start();
    }

    static {
        catalog = Catalog.LOADING;
    }

    public static enum Catalog {
        LOADING,
        READY,
        FAILED;

    }
}

