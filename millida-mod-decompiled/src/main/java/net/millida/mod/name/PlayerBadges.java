/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.class_2561
 */
package net.millida.mod.name;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.millida.core.cosmetics.BadgeMark;
import net.millida.core.cosmetics.PlayerBadge;
import net.millida.core.cosmetics.PlayerFlair;
import net.millida.mod.Millida;
import net.millida.mod.compat.Compat;
import net.millida.mod.voice.VoiceNames;
import net.minecraft.class_2561;

public final class PlayerBadges {
    private PlayerBadges() {
    }

    public static class_2561 mark(UUID player, class_2561 name) {
        class_2561 badged = PlayerBadges.badged(player, name);
        class_2561 spoken = VoiceNames.mark(player, badged == null ? name : badged);
        return spoken == null ? badged : spoken;
    }

    private static class_2561 badged(UUID player, class_2561 name) {
        if (name == null || player == null || !Millida.started()) {
            return null;
        }
        PlayerBadge badge = Millida.core().cosmetics().badgeOf(player);
        if (!badge.shown()) {
            return null;
        }
        PlayerFlair flair = Millida.core().cosmetics().flairOf(player);
        String mark = BadgeMark.suffix(Millida.core().cosmetics().markOf(player), badge, flair) + BadgeMark.flair(flair);
        class_2561 named = Compat.prefixedBy(Compat.badge(BadgeMark.fontGlyph(badge), BadgeMark.glyph(badge), BadgeMark.color(badge, flair)), name);
        return mark.isEmpty() ? named : Compat.suffixed(named, mark);
    }

    public static class_2561 mark(GameProfile profile, class_2561 name) {
        return profile == null ? null : PlayerBadges.badged(profile.id(), name);
    }
}

