/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.widget;

import com.fabiclient.mod.FabiClientMod;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Representación 3D del jugador local para vistas previas en menús (con o sin mundo cargado).
 * Usa la skin/capa resuelta por {@code SkinCapeResolver} y los cosméticos equipados localmente.
 * Ported from Velo Client (MIT) - see THIRD_PARTY_NOTICES.md.
 */
public final class MenuAvatar extends AbstractWidget {

    /** Identificador reservado para el avatar de menú (nunca coincide con una entidad del mundo). */
    public static final int ID = -1_337_042;

    /** Altura del jugador de pie en bloques. */
    public static final float HEIGHT = 1.8f;

    private static volatile boolean renderFailedLogged;
    private float baseYaw = 18f;
    private float spinSpeed;

    public MenuAvatar(int x, int y, int width, int height) {
        super(x, y, width, height, net.minecraft.network.chat.Component.empty());
    }

    public MenuAvatar noStage() {
        return this;
    }

    /** {@code yaw} desplazamiento fijo en grados, {@code speed} grados por segundo. */
    public MenuAvatar spin(float yaw, float speed) {
        this.baseYaw = yaw;
        this.spinSpeed = speed;
        return this;
    }

    public MenuAvatar hurtPulse() {
        return this;
    }

    @Override
    protected void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
        float secs = (System.currentTimeMillis() % 3_600_000L) / 1000f;
        float yaw = baseYaw + secs * spinSpeed;
        int size = Math.max(20, Math.round(Math.min(this.width, this.height) * 0.42f));
        draw(context, getX(), getY(), getX() + width, getY() + height, size, yaw, 0f);
    }

    @Override
    protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput output) {
    }

    public static boolean is(int stateId) {
        return stateId == ID;
    }

    private static float ageTicks() {
        return (System.currentTimeMillis() % 3_600_000L) / 50f;
    }

    public static AvatarRenderState build() {
        var state = new AvatarRenderState();
        state.entityType = EntityType.PLAYER;
        state.id = ID;
        state.skin = skin();
        state.showCape = true;
        state.eyeHeight = 1.62f;
        state.boundingBoxWidth = 0.6f;
        state.boundingBoxHeight = 1.8f;
        state.ageInTicks = ageTicks();
        state.lightCoords = 0xF000F0;
        return state;
    }

    /**
     * Dibuja el avatar 3D en el rectángulo indicado con la rotación solicitada.
     * Devuelve {@code false} si el motor gráfico no pudo dibujarlo, para mostrar un respaldo 2D.
     */
    public static boolean draw(GuiGraphics context, int x1, int y1, int x2, int y2,
                               int size, float yawDegrees, float pitchDegrees) {
        if (context == null || x2 <= x1 || y2 <= y1 || size <= 0) {
            return false;
        }
        try {
            AvatarRenderState state = build();
            state.bodyRot = 180f + yawDegrees;
            state.yRot = 0f;
            state.xRot = Math.max(-25f, Math.min(25f, pitchDegrees));
            Quaternionf worldRotation = new Quaternionf().rotateZ((float) Math.PI);
            Quaternionf tilt = new Quaternionf();
            context.submitEntityRenderState(
                state,
                (float) size,
                new Vector3f(0f, HEIGHT / 2f, 0f),
                worldRotation,
                tilt,
                x1, y1, x2, y2
            );
            return true;
        } catch (Throwable t) {
            if (!renderFailedLogged) {
                renderFailedLogged = true;
                FabiClientMod.LOGGER.warn("No se pudo dibujar la vista previa 3D en menú", t);
            }
            return false;
        }
    }

    public static void drawPreviewDoll(GuiGraphics context, int x, int y, int w, int h, boolean hurt) {
        int size = Math.max(20, Math.round(Math.min(w, h) * 0.42f));
        draw(context, x, y, x + w, y + h, size, 18f, 0f);
    }

    private static PlayerSkin skin() {
        PlayerSkin vanilla = defaultSkin();
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null) {
                return vanilla;
            }
            GameProfile profile = mc.getGameProfile();
            if (profile != null) {
                try {
                    Supplier<PlayerSkin> lookup = mc.getSkinManager().createLookup(profile, false);
                    PlayerSkin resolved = lookup != null ? lookup.get() : null;
                    if (resolved != null) {
                        vanilla = resolved;
                    }
                } catch (Throwable ignored) {
                }
            }
            if (mc.getUser() != null && FabiClientMod.skinResolver() != null) {
                UUID selfId = mc.getUser().getProfileId();
                String name = mc.getUser().getName();
                PlayerSkin custom = FabiClientMod.skinResolver().resolvePlayerSkin(selfId, name, vanilla);
                if (custom != null) {
                    return custom;
                }
            }
        } catch (Throwable ignored) {
        }
        return vanilla;
    }

    private static PlayerSkin defaultSkin() {
        Identifier tex = Identifier.withDefaultNamespace("textures/entity/player/wide/steve.png");
        ClientAsset.Texture asset = new ClientAsset.ResourceTexture(tex, tex);
        return PlayerSkin.insecure(asset, asset, asset, PlayerModelType.WIDE);
    }
}
