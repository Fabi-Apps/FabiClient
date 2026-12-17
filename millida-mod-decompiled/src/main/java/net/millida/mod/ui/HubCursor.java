/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11875
 *  net.minecraft.class_11876
 */
package net.millida.mod.ui;

import net.millida.core.web.WebCursor;
import net.minecraft.class_11875;
import net.minecraft.class_11876;

final class HubCursor {
    private HubCursor() {
    }

    static class_11875 of(WebCursor cursor) {
        switch (cursor) {
            case TEXT: {
                return class_11876.field_62453;
            }
            case HAND: {
                return class_11876.field_62455;
            }
            case CROSSHAIR: {
                return class_11876.field_62454;
            }
            case RESIZE_EW: {
                return class_11876.field_62457;
            }
            case RESIZE_NS: {
                return class_11876.field_62456;
            }
            case RESIZE_NESW: 
            case RESIZE_NWSE: 
            case MOVE: {
                return class_11876.field_62458;
            }
            case NOT_ALLOWED: {
                return class_11876.field_62459;
            }
        }
        return class_11876.field_62452;
    }
}

