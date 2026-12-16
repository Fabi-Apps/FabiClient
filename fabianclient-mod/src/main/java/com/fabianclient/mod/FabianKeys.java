package com.fabianclient.mod;

import com.fabianclient.mod.ui.WardrobeScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

/**
 * Atajos de teclado (port de WardrobeKey de Millida, solo el vestidor; sin duo/voz).
 * Usa el patrón de categoría de 1.21.11: KeyBinding.Category.create(Identifier).
 */
public final class FabianKeys {
    private static KeyBinding.Category category;
    private static KeyBinding opener;

    private FabianKeys() {
    }

    public static void register() {
        category = KeyBinding.Category.create(Identifier.of("fabianclient", "cosmetics"));
        opener = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.fabianclient.wardrobe", GLFW.GLFW_KEY_K, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (opener.wasPressed()) {
                openWardrobe(client);
            }
        });
    }

    private static void openWardrobe(MinecraftClient client) {
        if (client.currentScreen == null && FabianClient.started()) {
            client.setScreen(new WardrobeScreen());
        }
    }

    /** Tipo de tecla para construir KeyBinding manuales si hiciera falta. */
    static InputUtil.Type keyType() {
        return InputUtil.Type.KEYSYM;
    }
}
