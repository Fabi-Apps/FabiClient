/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.skin;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import net.millida.core.skin.SkinPart;

public final class FirstPersonArms {
    public static final boolean COSTUME_IN_HAND = false;
    private static final Set<SkinPart> ARM = Collections.unmodifiableSet(EnumSet.of(SkinPart.RIGHT_ARM, SkinPart.LEFT_ARM, SkinPart.RIGHT_SLEEVE, SkinPart.LEFT_SLEEVE));
    private static int depth;

    private FirstPersonArms() {
    }

    public static Set<SkinPart> armParts() {
        return ARM;
    }

    public static Set<SkinPart> hiddenInHand(Set<SkinPart> covered, boolean costumeInHand) {
        if (covered == null || covered.isEmpty()) {
            return Collections.emptySet();
        }
        EnumSet<SkinPart> out = EnumSet.copyOf(covered);
        if (!costumeInHand) {
            out.removeAll(ARM);
        }
        return out.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet(out);
    }

    public static <T> T skinInHand(T masked, T plain, boolean costumeInHand) {
        if (costumeInHand || plain == null) {
            return masked;
        }
        return plain;
    }

    public static void begin() {
        ++depth;
    }

    public static void end() {
        depth = Math.max(0, depth - 1);
    }

    public static boolean drawing() {
        return depth > 0;
    }

    public static Set<SkinPart> hiddenNow(Set<SkinPart> covered) {
        return FirstPersonArms.drawing() ? FirstPersonArms.hiddenInHand(covered, false) : covered;
    }
}

