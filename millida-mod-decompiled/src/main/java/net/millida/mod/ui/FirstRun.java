/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_437
 */
package net.millida.mod.ui;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Locale;
import net.millida.core.menu.FirstSetup;
import net.millida.core.menu.MenuPrefs;
import net.millida.mod.ui.GraphicsAuto;
import net.millida.mod.ui.MenuV23;
import net.millida.mod.ui.SettingsSync;
import net.millida.mod.ui.SetupScreen;
import net.minecraft.class_310;
import net.minecraft.class_437;

final class FirstRun {
    private static boolean checked;

    private FirstRun() {
    }

    static void check(class_310 game, class_437 menu) {
        boolean forced;
        SettingsSync.start(game);
        if (!checked) {
            FirstRun.quiet(game);
        }
        if (checked) {
            return;
        }
        checked = true;
        MenuPrefs prefs = MenuV23.prefs();
        boolean bl = forced = System.getProperty("millida.setup") != null;
        if (prefs.setupDone() && !forced) {
            return;
        }
        if (!(forced || FirstRun.fresh(game) && System.getProperty("fabric.client.gametest") == null)) {
            prefs.setupDone(true);
            return;
        }
        prefs.graphicsAuto(true);
        GraphicsAuto.apply(game);
        prefs.setupDone(true);
        Locale os = Locale.getDefault();
        String code = FirstSetup.language(os.getLanguage(), os.getCountry(), game.method_1526().method_4665().keySet());
        game.field_1690.method_1640();
        if (code != null && "en_us".equals(game.field_1690.field_1883)) {
            game.method_1526().method_4667(code);
            game.field_1690.field_1883 = code;
            game.field_1690.method_1640();
            game.method_1521().thenRun(() -> game.execute(() -> game.method_1507((class_437)new SetupScreen(game.field_1755))));
        } else {
            game.method_1507((class_437)new SetupScreen(menu));
        }
    }

    private static void quiet(class_310 game) {
        boolean changed = false;
        if (!game.field_1690.field_21840) {
            game.field_1690.field_21840 = true;
            changed = true;
        }
        if (((Boolean)game.field_1690.method_42440().method_41753()).booleanValue()) {
            game.field_1690.method_42440().method_41748((Boolean)((Object)false));
            changed = true;
        }
        if (changed) {
            game.field_1690.method_1640();
        }
    }

    private static boolean fresh(class_310 game) {
        try {
            Path options = game.field_1697.toPath().resolve("options.txt");
            long created = Files.readAttributes(options, BasicFileAttributes.class, new LinkOption[0]).creationTime().toMillis();
            return FirstSetup.fresh(created, ManagementFactory.getRuntimeMXBean().getStartTime());
        }
        catch (IOException | RuntimeException unknown) {
            return false;
        }
    }
}

