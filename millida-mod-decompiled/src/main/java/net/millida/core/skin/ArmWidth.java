/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.skin;

import java.util.UUID;
import net.millida.core.skin.SkinModel;
import net.millida.core.skin.SkinProfile;
import net.millida.core.skin.SkinResolver;

public final class ArmWidth {
    private ArmWidth() {
    }

    public static boolean slim(SkinResolver skins, UUID player) {
        SkinModel model;
        if (player == null) {
            return false;
        }
        SkinProfile profile = skins == null ? null : skins.cached(player);
        SkinModel skinModel = model = profile == null ? null : profile.model();
        if (model == null) {
            model = SkinModel.defaultFor(player);
        }
        return model == SkinModel.SLIM;
    }
}

