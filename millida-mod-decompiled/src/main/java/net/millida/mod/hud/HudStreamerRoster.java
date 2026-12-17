/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_634
 *  net.minecraft.class_640
 */
package net.millida.mod.hud;

import java.util.ArrayList;
import java.util.Collections;
import net.millida.core.hud.play.StreamerNames;
import net.minecraft.class_310;
import net.minecraft.class_634;
import net.minecraft.class_640;

final class HudStreamerRoster {
    static final StreamerNames.Roster ROSTER = new StreamerNames.Roster(){

        @Override
        public String own() {
            class_310 client = class_310.method_1551();
            return client.field_1724 == null ? null : client.field_1724.method_7334().name();
        }

        @Override
        public Iterable<String> others() {
            class_634 connection = class_310.method_1551().method_1562();
            if (connection == null) {
                return Collections.emptyList();
            }
            ArrayList<String> names = new ArrayList<String>();
            for (class_640 info : connection.method_2880()) {
                names.add(info.method_2966().name());
            }
            return names;
        }
    };

    private HudStreamerRoster() {
    }
}

