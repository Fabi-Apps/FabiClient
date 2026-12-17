/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import net.millida.core.telemetry.LoaderInfo;

final class LoadingConflicts {
    static final String[] IDS = new String[]{"drippyloadingscreen", "customsplashscreen", "simplesplashscreen", "loadingscreentips", "mod-loading-screen", "moderate-loading-screen", "dark-loading-screen", "earlyloadingscreen", "animatedlogo", "animatedmojanglogo", "animated_loading_overlay", "load_my_overlay", "mojanglogoanimation", "smoothloadingscreen", "quilt_loading_screen", "splashscreen", "splashwindow", "modernsplash", "modern_splash"};

    private LoadingConflicts() {
    }

    static String installed() {
        try {
            return LoaderInfo.firstLoaded(IDS);
        }
        catch (Throwable unknown) {
            return null;
        }
    }
}

