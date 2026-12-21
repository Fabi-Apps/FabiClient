/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.util;

/** FabiClient no-op shim for Velo's render profiler switch. */
public final class ModuleProfiler {

    private ModuleProfiler() {
    }

    public static boolean enabled = false;
}
