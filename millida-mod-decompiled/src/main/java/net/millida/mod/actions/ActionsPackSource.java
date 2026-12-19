/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_2960
 *  net.minecraft.class_3258$class_8615
 *  net.minecraft.class_3264
 *  net.minecraft.class_3285
 *  net.minecraft.class_3288
 *  net.minecraft.class_3288$class_3289
 *  net.minecraft.class_3288$class_7680
 *  net.minecraft.class_5352
 *  net.minecraft.class_9224
 *  net.minecraft.class_9225
 */
package net.millida.mod.actions;

import java.io.File;
import java.util.Optional;
import java.util.function.Consumer;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.ActionsSwitch;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3258;
import net.minecraft.class_3264;
import net.minecraft.class_3285;
import net.minecraft.class_3288;
import net.minecraft.class_5352;
import net.minecraft.class_9224;
import net.minecraft.class_9225;

public final class ActionsPackSource
implements class_3285 {
    public static final String ID = "millida/actions";
    private static final String TITLE_SCREEN = "textures/gui/title/";

    public static boolean hides(class_2960 location) {
        return "minecraft".equals(location.method_12836()) && location.method_12832().startsWith(TITLE_SCREEN);
    }

    public void method_14453(Consumer<class_3288> found) {
        if (!ActionsSwitch.live()) {
            return;
        }
        File file = ActionsSwitch.store().file();
        class_3288 pack = class_3288.method_45275((class_9224)new class_9224(ID, (class_2561)class_2561.method_43470((String)"FabiClient: Actions & Stuff"), class_5352.field_25348, Optional.empty()), (class_3288.class_7680)new class_3258.class_8615(file), (class_3264)class_3264.field_14188, (class_9225)new class_9225(true, class_3288.class_3289.field_14280, false));
        if (pack == null) {
            ActionsCommon.LOGGER.warn("Actions pack {} is unreadable", (Object)file);
            return;
        }
        found.accept(pack);
    }
}

