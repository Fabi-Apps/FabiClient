/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.util;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.ui.UiAudio;

/**
 * FabiClient replacement for Velo's FabiUiSounds: every ported Velo widget routes its
 * click/toggle/slider feedback through here, which plays Fabi's own interface sounds.
 */
public final class FabiUiSounds {

    private FabiUiSounds() {
    }

    /** A plain click (buttons, links, rows). */
    public static void click(float pitch) {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.click();
        }
    }

    /** A switch flipped on or off. */
    public static void toggle(boolean on) {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.toggle(on);
        }
    }

    /** A slider moved one step (throttled, so dragging doesn't machine-gun). */
    private static long lastSlider;

    public static void slider() {
        long now = System.nanoTime();
        if (FabiClientMod.isSoundsEnabled() && now - lastSlider > 45_000_000L) {
            lastSlider = now;
            UiAudio.click();
        }
    }

    /** The window / drawer closing. */
    public static void tab() {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.close();
        }
    }

    /** The R-Shift menu or a Velo window opening. */
    public static void menuOpen() {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.open();
        }
    }

    /** The menu closing. */
    public static void menuClose() {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.close();
        }
    }

    /** Drawer expanding to full mode. */
    public static void expand() {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.open();
        }
    }

    /** Drawer collapsing back to the rail. */
    public static void collapse() {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.close();
        }
    }

    /** Page switch inside the window / drawer. */
    public static void page() {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.click();
        }
    }

    /** Back to the previous drawer page. */
    public static void back() {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.close();
        }
    }

    /** In-drawer guide steps. */
    public static void guideNext() {
        click(1.0f);
    }

    public static void guideBack() {
        click(0.9f);
    }

    public static void guideDone() {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.open();
        }
    }

    /** Played-time narration on the stats strip: true when a sound played recently (suppresses the extra click). */
    public static boolean playedWithin(int seconds) {
        return true;
    }

    /** The soft hover sound when a hotspot is hovered for the first time. */
    public static void hoverSoft() {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.click();
        }
    }

    /** Once-per-launch sound when the game finishes loading. */
    public static void gameLoaded() {
    }
}
