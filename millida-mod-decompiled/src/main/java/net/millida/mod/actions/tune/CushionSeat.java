/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  software.bernie.geckolib.constant.dataticket.DataTicket
 */
package net.millida.mod.actions.tune;

import java.util.Locale;
import java.util.Set;
import net.minecraft.class_1297;
import software.bernie.geckolib.constant.dataticket.DataTicket;

public final class CushionSeat {
    public static final DataTicket<Float> TICKET = DataTicket.create((String)"ans_cushion_seat", Float.class);
    public static final float OFFSET = CushionSeat.parse("ans.cushionSeat", 0.125f);
    public static final float FURNITURE = CushionSeat.parse("ans.cushionFurniture", 0.0f);
    private static final Set<String> NAMES = Set.of("couch", "couch corner", "couch left", "couch middle", "couch right", "cowch", "cowch corner", "cowch left", "cowch middle", "cowch right", "sofa", "sofa corner", "sofa left", "sofa middle", "sofa right", "couch middle legs", "cowch middle legs", "sofa middle legs", "acacia chair", "bamboo chair", "birch chair", "chair", "cherry chair", "crimson chair", "dark chair", "dark oak chair", "jungle chair", "mangrove chair", "oak chair", "pale chair", "pale oak chair", "poplar chair", "spruce chair", "warped chair", "acacia stool", "bamboo stool", "birch stool", "cherry stool", "crimson stool", "dark oak stool", "dark stool", "jungle stool", "mangrove stool", "oak stool", "pale oak stool", "pale stool", "poplar stool", "spruce stool", "stool", "warped stool");

    private CushionSeat() {
    }

    public static boolean furniture(class_1297 var0) {
        if (var0 != null && var0.method_16914()) {
            String var1 = var0.method_5797().getString().replaceAll("\u00a7.", "").toLowerCase(Locale.ROOT).trim();
            return NAMES.contains(var1) || NAMES.contains(var1.replace("chair", " chair").replace("stool", " stool").trim());
        }
        return false;
    }

    private static float parse(String var0, float var1) {
        try {
            return Float.parseFloat(System.getProperty(var0, Float.toString(var1)));
        }
        catch (NumberFormatException var3) {
            return var1;
        }
    }
}

