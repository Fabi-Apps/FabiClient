package com.fabiclient.mod.modules.impl;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import com.fabiclient.mod.modules.ModuleGroup;
import com.fabiclient.mod.modules.ModuleOption;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class CameraControlModules {
    private CameraControlModules() {}

    public static final class ZoomModule extends FabiModule {
        private float currentFactor = 1.0f;
        private float scrollZoomLevel = 3.5f;
        private boolean zooming = false;
        private double previousSens = -1.0;

        public ZoomModule() {
            super("zoom", ModuleGroup.VISUALS, true);
            addOption(new ModuleOption.Keybind("key", "opt.zoom.key", "Tecla de Zoom", GLFW.GLFW_KEY_C));
            addOption(new ModuleOption.Range("factor", "opt.zoom.factor", "Aumento inicial", 1.5, 10.0, 0.5, 3.5, "x"));
            addOption(new ModuleOption.Toggle("smooth", "opt.zoom.smooth", "Transición suave", true));
            addOption(new ModuleOption.Toggle("scroll", "opt.zoom.scroll", "Ajustar con rueda", true));
            addOption(new ModuleOption.Toggle("cinematic", "opt.zoom.cinematic", "Reducir sensibilidad", true));
        }

        @Override
        public String fallbackTitle() { return "Zoom"; }

        @Override
        public String fallbackDescription() { return "Acerca la vista de cámara suavemente con ajuste por rueda."; }

        public boolean isZooming(Minecraft mc) {
            if (!isEnabled() || mc.screen != null) {
                setZoomingState(mc, false);
                return false;
            }
            int key = intOpt("key", FabiClientMod.config().zoomKey());
            boolean pressed = key > 0 && InputConstants.isKeyDown(mc.getWindow(), key);
            if (pressed && !zooming) {
                scrollZoomLevel = (float) numOpt("factor", 3.5);
            }
            setZoomingState(mc, pressed);
            return pressed;
        }

        private void setZoomingState(Minecraft mc, boolean active) {
            if (active == zooming) return;
            zooming = active;
            if (boolOpt("cinematic", true) && mc.options != null) {
                if (active) {
                    previousSens = mc.options.sensitivity().get();
                    mc.options.sensitivity().set(previousSens / Math.max(1.5, scrollZoomLevel * 0.65));
                } else if (previousSens >= 0.0) {
                    mc.options.sensitivity().set(previousSens);
                    previousSens = -1.0;
                }
            }
        }

        public boolean handleScroll(double deltaY) {
            if (!zooming || !boolOpt("scroll", true) || deltaY == 0) return false;
            scrollZoomLevel = Math.max(1.3f, Math.min(18.0f, scrollZoomLevel + (float) (deltaY * 0.65)));
            return true;
        }

        public float applyFov(Minecraft mc, float baseFov, float partialTick) {
            boolean active = isZooming(mc);
            float target = active ? Math.max(0.06f, 1.0f / Math.max(1.1f, scrollZoomLevel)) : 1.0f;
            if (boolOpt("smooth", true)) {
                currentFactor += (target - currentFactor) * 0.28f;
            } else {
                currentFactor = target;
            }
            if (Math.abs(1.0f - currentFactor) < 0.002f && !active) {
                return baseFov;
            }
            return baseFov * currentFactor;
        }
    }

    public static final class FreelookModule extends FabiModule {
        private boolean active;
        private float camYaw;
        private float camPitch;
        private CameraType savedPerspective;

        public FreelookModule() {
            super("freelook", ModuleGroup.PLAYER, true);
            addOption(new ModuleOption.Keybind("key", "opt.freelook.key", "Tecla de Freelook", GLFW.GLFW_KEY_LEFT_ALT));
            addOption(new ModuleOption.Toggle("third_person", "opt.freelook.tp", "Cambiar a 3ª persona auto", true));
            addOption(new ModuleOption.Toggle("invert_y", "opt.freelook.inv", "Invertir eje vertical", false));
        }

        @Override
        public String fallbackTitle() { return "Freelook"; }

        @Override
        public String fallbackDescription() { return "Rota la cámara libremente sin girar el cuerpo del personaje."; }

        @Override
        public void onClientTick(Minecraft mc) {
            if (!isEnabled() || mc.player == null || mc.screen != null) {
                stop(mc);
                return;
            }
            int key = intOpt("key", FabiClientMod.config().freelookKey());
            boolean pressed = key > 0 && InputConstants.isKeyDown(mc.getWindow(), key);
            if (pressed && !active) {
                active = true;
                camYaw = mc.player.getYRot();
                camPitch = mc.player.getXRot();
                savedPerspective = mc.options.getCameraType();
                if (boolOpt("third_person", true) && savedPerspective == CameraType.FIRST_PERSON) {
                    mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                }
            } else if (!pressed && active) {
                stop(mc);
            }
        }

        public void stop(Minecraft mc) {
            if (!active) return;
            active = false;
            if (savedPerspective != null && mc != null && mc.options != null) {
                mc.options.setCameraType(savedPerspective);
            }
            savedPerspective = null;
        }

        public boolean isActive() { return active; }
        public float yaw() { return camYaw; }
        public float pitch() { return camPitch; }

        public boolean handleTurn(double dx, double dy) {
            if (!active) return false;
            camYaw += (float) (dx * 0.15);
            float sign = boolOpt("invert_y", false) ? -1f : 1f;
            camPitch = Math.max(-90f, Math.min(90f, camPitch + (float) (dy * 0.15 * sign)));
            return true;
        }
    }
}
