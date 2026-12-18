/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_437
 */
package net.millida.mod.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.millida.core.MillidaCore;
import net.millida.core.cosmetics.Wardrobe;
import net.millida.core.menu.WardrobeSource;
import net.millida.core.skin.SkinTexture;
import net.millida.mod.Millida;
import net.millida.mod.ui.HudScreen;
import net.minecraft.class_310;
import net.minecraft.class_437;

final class MenuWardrobe
implements WardrobeSource {
    MenuWardrobe() {
    }

    @Override
    public Wardrobe wardrobe() {
        return Millida.wardrobe();
    }

    @Override
    public MillidaCore core() {
        return Millida.core();
    }

    @Override
    public void bind() {
        class_310 client = class_310.method_1551();
        String nick = client.method_1548() == null ? null : client.method_1548().method_1676();
        if (client.field_1724 != null) {
            Millida.wardrobe().bind(client.field_1724.method_5667(), nick);
        } else if (client.method_1548() != null) {
            Millida.wardrobe().bind(client.method_1548().method_44717(), nick);
        }
    }

    @Override
    public Object picture(String url) {
        return Millida.textures().lookup(SkinTexture.remote(url));
    }

    @Override
    public void preload(List<String> urls) {
        ArrayList<SkinTexture> textures = new ArrayList<SkinTexture>();
        for (String url : urls) {
            textures.add(SkinTexture.remote(url));
        }
        Millida.textures().warm(textures);
    }

    @Override
    public void skinChanged() {
        UUID owner = Millida.wardrobe().owner();
        if (owner != null) {
            Millida.core().skins().refresh(owner);
            Millida.skins().forget(owner);
        }
    }

    @Override
    public Object head() {
        return null;
    }

    @Override
    public void openClassic() {
        class_310 client = class_310.method_1551();
        client.execute(() -> client.method_1507((class_437)HudScreen.cosmetics()));
    }
}

