/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_3283
 */
package net.millida.mod.hud;

import java.io.File;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.millida.mod.hud.HudChatTabs;
import net.millida.mod.hud.HudFontReload;
import net.minecraft.class_310;
import net.minecraft.class_3283;

final class HudPackSelection {
    static final boolean SUPPORTED = true;
    private static final ExecutorService FONT_LOADER = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "FabiClient font loader");
        thread.setDaemon(true);
        return thread;
    });

    private HudPackSelection() {
    }

    static int guiScale(class_310 client) {
        int scaled = client.method_22683().method_4486();
        return scaled <= 0 ? 1 : Math.round((float)client.method_22683().method_4489() / (float)scaled);
    }

    static File folder(class_310 client) {
        return new File(String.valueOf(client.method_1479()));
    }

    static boolean selected(class_310 client, String id) {
        return client.method_1520().method_29210().contains(id);
    }

    static boolean select(class_310 client, String id, boolean on) {
        class_3283 repository = client.method_1520();
        repository.method_14445();
        if (on && !repository.method_29206().contains(id)) {
            return false;
        }
        ArrayList<String> ids = new ArrayList<String>(repository.method_29210());
        ids.remove(id);
        if (on) {
            ids.add(id);
        }
        repository.method_14447(ids);
        client.field_1690.field_1887.remove(id);
        if (on) {
            client.field_1690.field_1887.add(id);
        }
        client.field_1690.method_1640();
        return true;
    }

    static CompletableFuture<Void> reloadFonts(class_310 client) {
        CompletableFuture<Void> fonts;
        try {
            fonts = HudFontReload.start(client, FONT_LOADER);
        }
        catch (ClassCastException | LinkageError noAccessor) {
            return client.method_1521();
        }
        return ((CompletableFuture)fonts.whenComplete((done, failed) -> {
            if (failed != null) {
                client.execute(() -> ((class_310)client).method_1521());
            }
        })).thenRun(HudChatTabs::rescale);
    }
}

