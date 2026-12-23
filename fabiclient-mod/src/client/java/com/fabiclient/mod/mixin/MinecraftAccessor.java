package com.fabiclient.mod.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Permite reemplazar la sesión activa de Minecraft en caliente al cambiar de cuenta
 * desde el selector de FabiClient sin necesidad de reiniciar el juego.
 */
@Mixin(Minecraft.class)
public interface MinecraftAccessor {

    @Accessor("user")
    @Mutable
    void fabiclient$setUser(User user);
}
