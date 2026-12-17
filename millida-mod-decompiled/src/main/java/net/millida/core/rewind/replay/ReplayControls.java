/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind.replay;

import java.util.List;
import net.millida.core.rewind.replay.CameraPath;

public interface ReplayControls {
    public static final int CAMERA_FREE = 0;
    public static final int CAMERA_EYES = 1;
    public static final int CAMERA_BEHIND = 2;

    public String title();

    public String server();

    public long start();

    public long end();

    public long time();

    public boolean playing();

    public void play(boolean var1);

    public void seek(long var1);

    public float speed();

    public void speed(float var1);

    public float[] speeds();

    public int camera();

    public void camera(int var1);

    public String followed();

    public List<Long> markers();

    public CameraPath path();

    public boolean pathOn();

    public void pathOn(boolean var1);

    public void addKey();

    public void removeKey();

    public long markIn();

    public long markOut();

    public void marks(long var1, long var3);

    public boolean exporting();

    public float exportProgress();

    public boolean export(int var1, int var2);

    public void cancelExport();

    public void exit();

    public String note(long var1);
}

