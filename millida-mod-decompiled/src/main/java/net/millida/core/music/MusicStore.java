package net.millida.core.music;

import java.io.File;
import java.io.IOException;

/**
 * Local cache access only. External catalogs and hosted track downloads have been removed;
 * playback links now open their respective music platforms.
 */
public final class MusicStore {
    private final File folder;

    public MusicStore(File folder, String ignoredBase) {
        this.folder = folder;
    }

    public static MusicStore at(File dataDir) {
        return new MusicStore(new File(dataDir, "music"), "");
    }

    public File folder() {
        return this.folder;
    }

    public File fileOf(Track track) {
        return new File(this.folder, track.file.replace('/', File.separatorChar));
    }

    public boolean has(Track track) {
        return this.fileOf(track).isFile();
    }

    public File ensure(Track track) throws IOException {
        File file = this.fileOf(track);
        if (file.isFile()) {
            return file;
        }
        throw new IOException("Hosted music downloads are disabled");
    }
}
