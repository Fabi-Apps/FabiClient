/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 *  software.bernie.geckolib.cache.model.GeoBone
 *  software.bernie.geckolib.cache.model.GeoQuad
 *  software.bernie.geckolib.cache.model.GeoVertex
 *  software.bernie.geckolib.cache.model.cuboid.CuboidGeoBone
 *  software.bernie.geckolib.cache.model.cuboid.GeoCube
 */
package net.millida.mod.actions.tune;

import java.util.Map;
import java.util.WeakHashMap;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.cache.model.GeoBone;
import software.bernie.geckolib.cache.model.GeoQuad;
import software.bernie.geckolib.cache.model.GeoVertex;
import software.bernie.geckolib.cache.model.cuboid.CuboidGeoBone;
import software.bernie.geckolib.cache.model.cuboid.GeoCube;

public final class ItemCenter {
    private static final Map<BakedGeoModel, float[]> CACHE = new WeakHashMap<BakedGeoModel, float[]>();
    private static final float[] NONE = new float[0];

    private ItemCenter() {
    }

    public static synchronized float[] of(BakedGeoModel var0, GeoBone var1) {
        float[] var2 = CACHE.get(var0);
        if (var2 == null) {
            float[] fArray;
            float[] var3 = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -3.4028235E38f, -3.4028235E38f, -3.4028235E38f};
            ItemCenter.walk(var1, var3, 0);
            if (var3[0] > var3[3]) {
                fArray = NONE;
            } else {
                float[] fArray2 = new float[3];
                fArray2[0] = (var3[0] + var3[3]) * 0.5f;
                fArray2[1] = (var3[1] + var3[4]) * 0.5f;
                fArray = fArray2;
                fArray2[2] = (var3[2] + var3[5]) * 0.5f;
            }
            var2 = fArray;
            CACHE.put(var0, var2);
        }
        return var2.length == 0 ? null : var2;
    }

    private static void walk(GeoBone var0, float[] var1, int var2) {
        if (var0 != null && var2 <= 32) {
            if (var0 instanceof CuboidGeoBone) {
                CuboidGeoBone var3 = (CuboidGeoBone)var0;
                if (var3.cubes != null) {
                    GeoCube[] geoCubeArray = var3.cubes;
                    int n = geoCubeArray.length;
                    for (int i = 0; i < n; ++i) {
                        GeoCube var7 = geoCubeArray[i];
                        for (GeoQuad var11 : var7.quads()) {
                            if (var11 == null) continue;
                            for (GeoVertex var15 : var11.vertices()) {
                                var1[0] = Math.min(var1[0], var15.posX());
                                var1[1] = Math.min(var1[1], var15.posY());
                                var1[2] = Math.min(var1[2], var15.posZ());
                                var1[3] = Math.max(var1[3], var15.posX());
                                var1[4] = Math.max(var1[4], var15.posY());
                                var1[5] = Math.max(var1[5], var15.posZ());
                            }
                        }
                    }
                }
            }
            for (GeoBone var19 : var0.children()) {
                ItemCenter.walk(var19, var1, var2 + 1);
            }
        }
    }
}

