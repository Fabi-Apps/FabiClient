package com.fabiclient.mod.platform;

import com.fabiclient.mod.core.FabiPaths;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.Person;
import net.minecraft.client.Minecraft;

/**
 * Fabric / Quilt implementation of PlatformBridge.
 * Detects Quilt Loader at runtime when the universal Fabric/Quilt JAR runs on Quilt.
 */
public final class FabricPlatformBridge implements PlatformBridge {

    @Override
    public String loaderName() {
        return FabricLoader.getInstance().isModLoaded("quilt_loader") ? "quilt" : "fabric";
    }

    @Override
    public String minecraftVersion() {
        return FabricLoader.getInstance().getModContainer("minecraft")
            .map(c -> c.getMetadata().getVersion().getFriendlyString())
            .orElse("1.21.11");
    }

    @Override
    public Path gameDir() {
        return FabricLoader.getInstance().getGameDir();
    }

    @Override
    public Path configDir() {
        return FabiPaths.config();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public List<ModInfo> installedMods() {
        return FabricLoader.getInstance().getAllMods().stream()
            .map(ModContainer::getMetadata)
            .map(m -> new ModInfo(
                m.getId(),
                m.getName(),
                m.getVersion().getFriendlyString(),
                m.getDescription() == null ? "" : m.getDescription(),
                m.getAuthors().stream().map(Person::getName).toList()
            ))
            .sorted(Comparator.comparing(m -> m.name().toLowerCase(Locale.ROOT)))
            .toList();
    }

    @Override
    public void copyToClipboard(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.keyboardHandler != null && text != null) {
            mc.keyboardHandler.setClipboard(text);
        }
    }
}
