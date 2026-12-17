/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.skin;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Locale;
import net.millida.core.skin.PlayerIdentity;
import net.millida.core.skin.SkinModel;
import net.millida.core.skin.SkinProfile;
import net.millida.core.skin.SkinSource;
import net.millida.core.skin.SkinTexture;

public final class LocalSkinSource
implements SkinSource {
    public static final String ID = "local";
    private final Path root;

    public LocalSkinSource(Path root) {
        this.root = root;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public boolean enabled() {
        return true;
    }

    @Override
    public boolean resolvesByName() {
        return false;
    }

    @Override
    public SkinProfile fetch(PlayerIdentity identity) {
        SkinTexture skin = this.lookup("skins", identity);
        SkinTexture cape = this.lookup("capes", identity);
        SkinTexture elytra = this.lookup("elytras", identity);
        if (skin == null && cape == null && elytra == null) {
            return null;
        }
        return new SkinProfile(skin, cape, elytra, this.readModel(identity), ID);
    }

    private SkinModel readModel(PlayerIdentity identity) {
        for (String key : this.keys(identity)) {
            Path marker = LocalSkinSource.safeChild(this.root.resolve("models"), key + ".txt");
            if (marker == null || !Files.isRegularFile(marker, new LinkOption[0])) continue;
            try {
                byte[] body = Files.readAllBytes(marker);
                return SkinModel.parse(new String(body, Charset.forName("UTF-8")), null);
            }
            catch (IOException e) {
                return null;
            }
        }
        return null;
    }

    private SkinTexture lookup(String folder, PlayerIdentity identity) {
        Path directory = this.root.resolve(folder);
        for (String key : this.keys(identity)) {
            Path candidate = LocalSkinSource.safeChild(directory, key + ".png");
            if (candidate == null || !Files.isRegularFile(candidate, new LinkOption[0])) continue;
            return SkinTexture.local(candidate);
        }
        return null;
    }

    private String[] keys(PlayerIdentity identity) {
        String name = identity.hasName() ? identity.name() : "";
        return new String[]{identity.compactId(), identity.dashedId(), name, name.toLowerCase(Locale.ROOT)};
    }

    public static Path safeChild(Path directory, String fileName) {
        if (fileName == null || fileName.trim().isEmpty() || fileName.length() > 128) {
            return null;
        }
        if (fileName.contains("/") || fileName.contains("\\") || fileName.contains("..")) {
            return null;
        }
        try {
            Path resolved = directory.resolve(fileName).normalize();
            return resolved.startsWith(directory.normalize()) ? resolved : null;
        }
        catch (InvalidPathException e) {
            return null;
        }
    }
}

