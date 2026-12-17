/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.selftest;

import java.io.File;
import net.millida.core.selftest.SelfTestDriver;
import net.millida.core.selftest.VisualDriver;

final class BareVisuals
implements VisualDriver {
    private final SelfTestDriver driver;

    BareVisuals(SelfTestDriver driver) {
        this.driver = driver;
    }

    private static UnsupportedOperationException missing(String what) {
        return new UnsupportedOperationException(what + ": \u043d\u0430 \u044d\u0442\u043e\u0439 \u0432\u0435\u0440\u0441\u0438\u0438 \u043d\u0435\u0442 \u043f\u043e\u043b\u043d\u043e\u0433\u043e \u0434\u0440\u0430\u0439\u0432\u0435\u0440\u0430 \u0432\u0438\u0437\u0443\u0430\u043b\u043e\u0432");
    }

    @Override
    public void resize(int width, int height) {
    }

    @Override
    public boolean enterWorld(String name, String seed) {
        this.driver.openWorld(name);
        return true;
    }

    @Override
    public int[] blockPosition() {
        throw BareVisuals.missing("blockPosition");
    }

    @Override
    public void command(String command) {
        throw BareVisuals.missing("command");
    }

    @Override
    public void click(String key) {
        throw BareVisuals.missing("click");
    }

    @Override
    public void hold(String key, boolean down) {
        throw BareVisuals.missing("hold");
    }

    @Override
    public void releaseKeys() {
    }

    @Override
    public void fly(boolean flying) {
        throw BareVisuals.missing("fly");
    }

    @Override
    public void chat(String message) {
        throw BareVisuals.missing("chat");
    }

    @Override
    public void openChat(String text) {
        throw BareVisuals.missing("openChat");
    }

    @Override
    public void type(char character) {
        throw BareVisuals.missing("type");
    }

    @Override
    public void clearChat() {
    }

    @Override
    public void openMenu() {
        throw BareVisuals.missing("openMenu");
    }

    @Override
    public boolean menuOpen() {
        return false;
    }

    @Override
    public void tidy() {
    }

    @Override
    public void clearParticles() {
    }

    @Override
    public void hideHud(boolean hidden) {
    }

    @Override
    public void shot(File file, int width, int height, SelfTestDriver.Shot done) {
        this.driver.screenshot(file, done);
    }
}

