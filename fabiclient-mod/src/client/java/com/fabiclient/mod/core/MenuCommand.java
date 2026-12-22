package com.fabiclient.mod.core;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.ui.fabi.FabiScreens;
import com.fabiclient.mod.ui.fabi.drawer.FabiDrawerScreen;
import com.fabiclient.mod.ui.fabi.util.FabiUiSounds;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * Client-side commands (Fase 4): {@code /fabimodules} opens the ported Velo drawer at the
 * modules page, {@code /fabisettings} opens the settings page and {@code /fabiscreens}
 * toggles the Velo title/pause screens back to vanilla. Permission gate:
 * single-player or the {@code fabiclient.config} style gate (client commands are local,
 * so there is nothing for a server to grant).
 */
public final class MenuCommand {

    private MenuCommand() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(LiteralArgumentBuilder.<FabricClientCommandSource>literal("fabimodules")
                    .executes(ctx -> {
                        open(new FabiDrawerScreen().full());
                        return 1;
                    }));
            dispatcher.register(LiteralArgumentBuilder.<FabricClientCommandSource>literal("fabisettings")
                    .executes(ctx -> {
                        open(new FabiDrawerScreen());
                        return 1;
                    }));
            dispatcher.register(LiteralArgumentBuilder.<FabricClientCommandSource>literal("fabiscreens")
                    .executes(ctx -> {
                        boolean next = !FabiScreens.title();
                        FabiScreens.setTitle(next);
                        FabiScreens.setPause(next);
                        ctx.getSource().sendFeedback(Component.literal(
                                next ? "FabiClient menus: ON (title + pause)" : "FabiClient menus: OFF (vanilla screens)"));
                        return 1;
                    }));
        });
    }

    private static void open(FabiDrawerScreen screen) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen == null || !(mc.screen instanceof FabiDrawerScreen)) {
            FabiUiSounds.menuOpen();
            mc.setScreen(screen);
        }
    }
}
