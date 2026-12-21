/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.util;

/** FabiClient shim for Velo's social NotificationOverlay (no social backend). */
public final class NotificationOverlay {

    private NotificationOverlay() {
    }

    public static boolean hasNotifications() {
        return false;
    }

    public static void push(String title, String body) {
    }

    /** Toast shape the title screen's logo easter egg constructs. */
    public static final class Toast {
        public Toast(Object icon, Object accent, String title, String body, long durationMillis,
                     Object action, Object onExpire, Object tag) {
        }
    }

    public static void show(Toast toast) {
    }
}
