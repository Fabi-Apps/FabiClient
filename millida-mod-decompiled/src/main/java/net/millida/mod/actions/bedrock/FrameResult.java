/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  software.bernie.geckolib.constant.dataticket.DataTicket
 */
package net.millida.mod.actions.bedrock;

import java.util.List;
import net.millida.mod.actions.bedrock.MobPose;
import net.millida.mod.actions.bedrock.RenderLayer;
import software.bernie.geckolib.constant.dataticket.DataTicket;

public record FrameResult(MobPose pose, List<RenderLayer> layers, float scaleX, float scaleY, float scaleZ) {
    public static final DataTicket<FrameResult> TICKET = DataTicket.create((String)"ans_frame", FrameResult.class);
}

