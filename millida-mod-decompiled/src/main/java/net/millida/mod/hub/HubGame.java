/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1301
 *  net.minecraft.class_1675
 *  net.minecraft.class_238
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3966
 *  net.minecraft.class_437
 */
package net.millida.mod.hub;

import java.util.function.Predicate;
import net.millida.core.hud.view.Hub;
import net.millida.core.hud.view.HubLinks;
import net.millida.core.hud.view.HubMiddle;
import net.millida.core.hud.view.HubWheel;
import net.millida.core.hud.view.PhraseWheel;
import net.millida.core.hud.visual.ping.PingAim;
import net.millida.mod.hub.HubPick;
import net.millida.mod.ui.GuiBlit;
import net.millida.mod.ui.HubScreen;
import net.millida.mod.ui.HubWheelScreen;
import net.millida.mod.ui.PhraseWheelScreen;
import net.minecraft.class_1297;
import net.minecraft.class_1301;
import net.minecraft.class_1675;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3966;
import net.minecraft.class_437;

public final class HubGame {
    private static final double BLOCKS_PER_CHUNK = 16.0;

    private HubGame() {
    }

    public static void install() {
        Hub.opener(new Runnable(){

            @Override
            public void run() {
                class_310 client = class_310.method_1551();
                if (client.field_1755 == null && client.field_1724 != null) {
                    client.method_1507((class_437)new HubScreen());
                }
            }
        });
        Hub.files(file -> GuiBlit.open(file.toURI().toString()));
        Hub.links(GuiBlit::open);
        HubLinks.use(GuiBlit::open);
        PhraseWheel.opener(() -> {
            class_310 client = class_310.method_1551();
            if (client.field_1755 == null && client.field_1724 != null) {
                client.method_1507((class_437)new PhraseWheelScreen());
            } else {
                PhraseWheel.shared().cancel();
            }
        });
        PingAim.longRay(HubGame::longRay);
    }

    public static void tick(class_310 client) {
        HubMiddle.Step step = HubMiddle.shared().tick(client.field_1729.method_35707(), client.field_1755 == null && client.field_1724 != null && client.field_1687 != null, System.currentTimeMillis());
        if (step == HubMiddle.Step.WHEEL) {
            HubWheel.shared().open(true);
            client.method_1507((class_437)new HubWheelScreen());
        } else if (step == HubMiddle.Step.PICK && client instanceof HubPick) {
            ((HubPick)client).millida$pick();
        }
    }

    private static double[] longRay() {
        double[] dArray;
        class_243 at;
        class_238 sweep;
        boolean landed;
        double reach;
        class_243 look;
        class_243 end;
        class_310 client = class_310.method_1551();
        class_1297 camera = client.method_1560();
        if (camera == null || client.field_1687 == null) {
            return null;
        }
        double range = Math.min(256.0, (double)client.field_1690.method_38521() * 16.0);
        class_239 block = camera.method_5745(range, 1.0f, false);
        class_243 eye = camera.method_5836(1.0f);
        class_3966 entity = class_1675.method_18075((class_1297)camera, (class_243)eye, (class_243)(end = eye.method_1019((look = camera.method_5828(1.0f)).method_1021(reach = (landed = block != null && block.method_17783() == class_239.class_240.field_1332) ? eye.method_1022(block.method_17784()) : range))), (class_238)(sweep = camera.method_5829().method_18804(look.method_1021(reach)).method_1014(1.0)), (Predicate)class_1301.field_52443, (double)(reach * reach));
        Object object = entity != null ? entity.method_17784() : (at = landed ? block.method_17784() : null);
        if (at == null) {
            dArray = null;
        } else {
            double[] dArray2 = new double[3];
            dArray2[0] = at.field_1352;
            dArray2[1] = at.field_1351;
            dArray = dArray2;
            dArray2[2] = at.field_1350;
        }
        return dArray;
    }
}

