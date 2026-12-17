/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.selftest;

import java.io.File;
import net.millida.core.selftest.SelfTestDriver;

public interface VisualDriver {
    public static final String KEY_ATTACK = "attack";
    public static final String KEY_USE = "use";
    public static final String KEY_JUMP = "jump";
    public static final String KEY_FORWARD = "forward";
    public static final String KEY_BACK = "back";
    public static final String KEY_LEFT = "left";
    public static final String KEY_RIGHT = "right";
    public static final String KEY_SNEAK = "sneak";
    public static final String KEY_SPRINT = "sprint";

    public void resize(int var1, int var2);

    public boolean enterWorld(String var1, String var2);

    public int[] blockPosition();

    public void command(String var1);

    public void click(String var1);

    public void hold(String var1, boolean var2);

    public void releaseKeys();

    public void fly(boolean var1);

    public void chat(String var1);

    public void openChat(String var1);

    public void type(char var1);

    public void clearChat();

    public void openMenu();

    default public void openModule(String moduleId) {
        this.openMenu();
    }

    public boolean menuOpen();

    default public void openPause() {
        this.openMenu();
    }

    public void tidy();

    public void clearParticles();

    public void hideHud(boolean var1);

    public void shot(File var1, int var2, int var3, SelfTestDriver.Shot var4);
}

