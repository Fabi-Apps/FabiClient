/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1113
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1799
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_7923
 */
package net.millida.mod.actions.sound;

import java.util.Locale;
import java.util.function.Predicate;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.mob.AnimatedMobs;
import net.millida.mod.actions.sound.PackSounds;
import net.minecraft.class_1113;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_7923;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class SoundMuting {
    private static final double RADIUS = 1.5;
    private static boolean replaying;

    private SoundMuting() {
    }

    public static boolean shouldMute(class_1113 sound) {
        if (replaying) {
            return false;
        }
        class_2960 id = sound.method_4775();
        if (id != null && id.method_12836().equals("minecraft")) {
            String step;
            String path = id.method_12832();
            if (PackSounds.DEBUG_ALL) {
                ActionsCommon.LOGGER.info(String.format(Locale.ROOT, "[ans-sound] vanilla %s %s pos=%.2f,%.2f,%.2f", id, sound.method_4774(), sound.method_4784(), sound.method_4779(), sound.method_4778()));
            }
            String voice = (step = SoundMuting.stepEvent(path)) == null ? SoundMuting.voiceEvent(path) : null;
            String item = step == null && voice == null ? SoundMuting.itemEvent(path) : null;
            boolean silenced = PackSounds.silenced(id);
            if (step == null && voice == null && item == null && !silenced) {
                return false;
            }
            class_310 mc = class_310.method_1551();
            if (mc.field_1687 == null) {
                return false;
            }
            if (silenced) {
                if (PackSounds.DEBUG) {
                    ActionsCommon.LOGGER.info("[ans-sound] mute {} (silenced by the pack)", (Object)id);
                }
                return true;
            }
            if (sound.method_4787()) {
                return false;
            }
            class_243 at = new class_243(sound.method_4784(), sound.method_4779(), sound.method_4778());
            if (item != null) {
                return SoundMuting.replaceItem(mc, sound, id, at, item);
            }
            class_1297 source = SoundMuting.nearest(mc, at, e -> true);
            if (source == null) {
                return false;
            }
            AnimatedMob<?> mob = AnimatedMobs.get(source.method_5864());
            if (step == null) {
                String typePath = class_7923.field_41177.method_10221((class_1299<?>)((Object)source.method_5864())).method_12832();
                if (!SoundMuting.sameMob(path, typePath)) {
                    return false;
                }
                String bedrockId = mob != null ? mob.id() : typePath;
                PackSounds.Override o = PackSounds.entityOverride(bedrockId, source, voice);
                if (o == null) {
                    return false;
                }
                if (o.mute()) {
                    if (PackSounds.DEBUG) {
                        ActionsCommon.LOGGER.info("[ans-sound] mute {} from {} #{} (pack event '{}' muted)", new Object[]{id, bedrockId, source.method_5628(), voice});
                    }
                    return true;
                }
                return o.id() != null && !o.id().equals((Object)id) ? SoundMuting.replace(o, sound, String.valueOf(id) + " from " + bedrockId + " #" + source.method_5628() + " ('" + voice + "')") : false;
            }
            if (mob != null && PackSounds.muted(mob.id()).contains(step)) {
                if (PackSounds.DEBUG) {
                    ActionsCommon.LOGGER.info(String.format(Locale.ROOT, "[ans-sound] mute %s from %s #%d (pack mutes '%s') t=%d pos=%.2f,%.2f,%.2f", id, mob.id(), source.method_5628(), step, source.field_6012, at.field_1352, at.field_1351, at.field_1350));
                }
                return true;
            }
            return false;
        }
        return false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static boolean replace(PackSounds.Override o, class_1113 sound, String log) {
        boolean var3;
        replaying = true;
        try {
            var3 = PackSounds.playOverride(o, sound.method_4784(), sound.method_4779(), sound.method_4778(), sound.method_4774(), log);
        }
        finally {
            replaying = false;
        }
        return var3;
    }

    private static boolean replaceItem(class_310 mc, class_1113 sound, class_2960 id, class_243 at, String item) {
        Object event;
        if (item.equals("ignite")) {
            event = "ignite";
        } else {
            class_1297 holder = SoundMuting.nearest(mc, at, e -> {
                class_1309 l;
                return e instanceof class_1309 && SoundMuting.spearTier((l = (class_1309)e).method_6047()) != null;
            });
            if (holder == null) {
                return false;
            }
            event = "item." + SoundMuting.spearTier(((class_1309)holder).method_6047()) + "_spear." + item;
        }
        PackSounds.Override o = PackSounds.individual((String)event);
        if (o == null) {
            return false;
        }
        if (o.mute()) {
            return true;
        }
        return o.id() != null && !o.id().equals((Object)id) ? SoundMuting.replace(o, sound, String.valueOf(id) + " ('" + (String)event + "')") : false;
    }

    private static String spearTier(class_1799 stack) {
        if (stack.method_7960()) {
            return null;
        }
        String p = class_7923.field_41178.method_10221((class_1792)((Object)stack.method_7909())).method_12832();
        return p.endsWith("_spear") ? p.substring(0, p.length() - "_spear".length()) : null;
    }

    static String stepEvent(String path) {
        String last;
        int dot = path.lastIndexOf(46);
        return switch (last = dot < 0 ? path : path.substring(dot + 1)) {
            case "step", "step_wood" -> "step";
            case "step_sand", "step_lava", "gallop", "flap" -> last;
            default -> null;
        };
    }

    static String voiceEvent(String path) {
        String last;
        if (!path.startsWith("entity.")) {
            return null;
        }
        if (path.startsWith("entity.player.attack.")) {
            return "attack." + path.substring("entity.player.attack.".length());
        }
        int dot = path.lastIndexOf(46);
        return switch (last = path.substring(dot + 1)) {
            case "ambient" -> "ambient";
            case "hurt", "hurt_small" -> "hurt";
            case "death", "death_small" -> "death";
            case "primed" -> "fuse";
            case "squish" -> "squish.big";
            case "squish_small" -> "squish.small";
            case "thunder" -> "thunder";
            case "impact" -> "explode";
            case "spawn" -> "spawn";
            case "small_fall", "big_fall" -> "fall";
            case "equip" -> "armor.equip_generic";
            case "unequip" -> "armor.unequip_generic";
            case "harness_goggles_down" -> "attach";
            case "harness_goggles_up" -> "detach";
            default -> null;
        };
    }

    static String itemEvent(String path) {
        return switch (path) {
            case "item.spear.attack", "item.spear_wood.attack" -> "attack_miss";
            case "item.spear.hit", "item.spear_wood.hit" -> "attack_hit";
            case "item.spear.use", "item.spear_wood.use" -> "use";
            case "item.flintandsteel.use" -> "ignite";
            default -> null;
        };
    }

    static boolean sameMob(String path, String typePath) {
        int a = path.indexOf(46);
        int b = path.indexOf(46, a + 1);
        if (a >= 0 && b >= 0) {
            String mob = path.substring(a + 1, b);
            if (mob.equals("ghastling")) {
                mob = "happy_ghast";
            }
            return mob.equals(typePath) || mob.startsWith(typePath + "_") || mob.endsWith("_" + typePath) || typePath.startsWith(mob + "_") || typePath.endsWith("_" + mob);
        }
        return false;
    }

    private static class_1297 nearest(class_310 mc, class_243 at, Predicate<class_1297> filter) {
        class_1297 best = null;
        double bestD = 2.25;
        for (class_1297 e : mc.field_1687.method_8333((class_1297)null, new class_238(at, at).method_1014(2.5), filter)) {
            double d = Math.min(e.method_73189().method_1025(at), e.method_43389().method_60933().method_1025(at));
            if (!(d < bestD)) continue;
            bestD = d;
            best = e;
        }
        return best;
    }
}

