/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind;

import java.io.File;
import net.millida.core.rewind.Mov;
import net.millida.core.rewind.Project;

public final class MontageInbox {
    private static volatile File waiting;
    private static volatile File ready;

    private MontageInbox() {
    }

    public static void waitFor(File project) {
        waiting = project;
    }

    public static boolean waiting() {
        return waiting != null;
    }

    public static void back() {
        File project = waiting;
        waiting = null;
        if (project != null) {
            ready = project;
        }
    }

    public static boolean filmed(File video) {
        Mov.Info info;
        File target = waiting;
        if (target == null || video == null) {
            return false;
        }
        waiting = null;
        Project project = Project.load(target);
        Mov.Info info2 = info = video.isFile() ? Project.info(video) : null;
        if (project == null) {
            return false;
        }
        if (info != null && info.frames() >= 2) {
            project.pieces.add(new Project.Piece(video, 0, info.frames() - 1));
            project.save();
        }
        ready = project.file != null ? project.file : target;
        return true;
    }

    public static File takeReady() {
        File project = ready;
        ready = null;
        return project;
    }
}

