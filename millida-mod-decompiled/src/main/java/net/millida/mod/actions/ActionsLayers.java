/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  software.bernie.geckolib.renderer.GeoReplacedEntityRenderer
 */
package net.millida.mod.actions;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import software.bernie.geckolib.renderer.GeoReplacedEntityRenderer;

public final class ActionsLayers {
    private static final List<Consumer<GeoReplacedEntityRenderer<?, ?, ?>>> ADDERS = new CopyOnWriteArrayList();

    private ActionsLayers() {
    }

    public static void register(Consumer<GeoReplacedEntityRenderer<?, ?, ?>> adder) {
        ADDERS.add(adder);
    }

    public static <R> R built(R renderer) {
        if (renderer instanceof GeoReplacedEntityRenderer) {
            GeoReplacedEntityRenderer replaced = (GeoReplacedEntityRenderer)renderer;
            for (Consumer<GeoReplacedEntityRenderer<?, ?, ?>> adder : ADDERS) {
                adder.accept(replaced);
            }
        }
        return renderer;
    }
}

