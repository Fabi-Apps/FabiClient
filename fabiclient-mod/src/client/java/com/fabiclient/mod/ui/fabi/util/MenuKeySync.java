/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.util;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;
import com.mojang.blaze3d.platform.InputConstants;

/** Sincronización y guardado real de la tecla que abre el menú de FabiClient. */
public final class MenuKeySync {

    private MenuKeySync() {
    }

    public static void setCode(int keyCode) {
        if (keyCode <= 0) {
            return;
        }
        FabiConfig cfg = FabiClientMod.config();
        if (cfg != null) {
            cfg.menuKey(keyCode);
            FabiClientMod.saveConfig();
        }
    }

    public static void set(String keyName) {
        if (keyName == null || keyName.isBlank()) {
            return;
        }
        try {
            InputConstants.Key key = InputConstants.getKey(keyName);
            if (key != null && key.getValue() > 0) {
                setCode(key.getValue());
            }
        } catch (Exception ignored) {
            // Nombre de tecla no reconocido
        }
    }
}
