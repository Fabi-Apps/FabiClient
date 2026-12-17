/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

final class HubShots {
    static final String TRASH = ".trash";
    private static final String EXTENSION = ".png";
    private final File folder;

    HubShots(File folder) {
        this.folder = folder;
    }

    Removed remove(File shot) throws IOException {
        Path real = HubShots.own(shot, this.folder);
        File trash = new File(this.folder, TRASH);
        if (!trash.isDirectory() && !trash.mkdirs()) {
            throw new IOException("cannot create " + trash);
        }
        if (!trash.getCanonicalFile().equals(new File(this.folder.getCanonicalFile(), TRASH))) {
            throw new IOException("the trash folder leads outside of the screenshots folder");
        }
        File kept = HubShots.free(trash, shot.getName());
        HubShots.move(real, kept.toPath());
        return new Removed(real.toFile(), kept);
    }

    File restore(Removed removed) throws IOException {
        Path real = HubShots.own(removed.kept, new File(this.folder, TRASH));
        File target = HubShots.free(this.folder, removed.from.getName());
        HubShots.move(real, target.toPath());
        return target;
    }

    private static Path own(File file, File parent) throws IOException {
        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(EXTENSION) || !Files.isRegularFile(file.toPath(), LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("not a screenshot: " + file.getName());
        }
        Path real = file.toPath().toRealPath(new LinkOption[0]);
        if (!parent.toPath().toRealPath(new LinkOption[0]).equals(real.getParent())) {
            throw new IOException("outside of the screenshots folder: " + file.getName());
        }
        return real;
    }

    private static File free(File parent, String name) {
        File target = new File(parent, name);
        String stem = name.substring(0, name.length() - EXTENSION.length());
        int copy = 2;
        while (target.exists()) {
            target = new File(parent, stem + " (" + copy + ")" + EXTENSION);
            ++copy;
        }
        return target;
    }

    private static void move(Path from, Path to) throws IOException {
        try {
            Files.move(from, to, StandardCopyOption.ATOMIC_MOVE);
        }
        catch (AtomicMoveNotSupportedException otherDisk) {
            Files.move(from, to, new CopyOption[0]);
        }
    }

    static final class Removed {
        final File from;
        final File kept;

        Removed(File from, File kept) {
            this.from = from;
            this.kept = kept;
        }
    }
}

