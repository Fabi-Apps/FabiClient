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
        private static final String MODE_HOLD = "Mantener";
        private static final String MODE_TOGGLE = "Alternar";

        private boolean active;
        private boolean needsBaseCapture;
        private boolean prevKeyDown;
        private float baseYaw;
        private float basePitch;
        private float yawOffset;
        private float pitchOffset;
        private CameraType savedPerspective;
        private Object lastLevel;

        public FreelookModule() {
            super("freelook", ModuleGroup.PLAYER, true);
            addOption(new ModuleOption.Keybind("key", "opt.freelook.key", "Tecla de cámara libre", GLFW.GLFW_KEY_LEFT_ALT));
            addOption(new ModuleOption.Choice("mode", "opt.freelook.mode", "Modo de activación", java.util.List.of(MODE_HOLD, MODE_TOGGLE), MODE_HOLD));
            addOption(new ModuleOption.Range("distance", "opt.freelook.distance", "Distancia de órbita", 1.5, 10.0, 0.5, 4.5, " m"));
            addOption(new ModuleOption.Toggle("third_person", "opt.freelook.tp", "Cambiar a 3ª persona auto", true));
            addOption(new ModuleOption.Toggle("invert_y", "opt.freelook.inv", "Invertir eje vertical", false));
        }

        @Override
        public String fallbackTitle() { return "Cámara libre (360°)"; }

        @Override
        public String fallbackDescription() { return "Orbita la cámara 360° alrededor de tu personaje en tercera persona sin girar el cuerpo ni cambiar la dirección de movimiento."; }

        @Override
        public void onToggle(boolean enabled) {
            if (!enabled) {
                stop(Minecraft.getInstance());
            }
        }

        @Override
        public void onClientTick(Minecraft mc) {
            if (!isEnabled() || mc == null || mc.player == null || mc.level == null) {
                prevKeyDown = false;
                stop(mc);
                return;
            }
            if (lastLevel != mc.level) {
                lastLevel = mc.level;
                prevKeyDown = false;
                stop(mc);
                return;
            }
            int key = intOpt("key", FabiClientMod.config().freelookKey());
            boolean pressed = key > 0 && mc.screen == null && InputConstants.isKeyDown(mc.getWindow(), key);
            boolean toggleMode = MODE_TOGGLE.equalsIgnoreCase(strOpt("mode", MODE_HOLD));

            if (toggleMode) {
                if (pressed && !prevKeyDown) {
                    if (active) {
                        stop(mc);
                    } else {
                        start(mc);
                    }
                }
                prevKeyDown = pressed;
            } else {
                prevKeyDown = pressed;
                if (mc.screen != null) {
                    stop(mc);
                    return;
                }
                if (pressed && !active) {
                    start(mc);
                } else if (!pressed && active) {
                    stop(mc);
                }
            }
        }

        private void start(Minecraft mc) {
            active = true;
            needsBaseCapture = true;
            baseYaw = mc.player.getYRot();
            basePitch = mc.player.getXRot();
            yawOffset = 0f;
            pitchOffset = 0f;
            if (savedPerspective == null && mc.options != null) {
                savedPerspective = mc.options.getCameraType();
            }
            if (boolOpt("third_person", true) && mc.options != null && mc.options.getCameraType() == CameraType.FIRST_PERSON) {
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            }
        }

        public void stop(Minecraft mc) {
            if (!active) return;
            active = false;
            needsBaseCapture = false;
            yawOffset = 0f;
            pitchOffset = 0f;
            if (savedPerspective != null && mc != null && mc.options != null) {
                mc.options.setCameraType(savedPerspective);
            }
            savedPerspective = null;
        }

        public void captureBaseIfNeeded(float cameraYaw, float cameraPitch) {
            if (needsBaseCapture) {
                baseYaw = cameraYaw;
                basePitch = cameraPitch;
                needsBaseCapture = false;
            }
        }

        public boolean isActive() { return active; }
        public float effectiveYaw() { return baseYaw + yawOffset; }
        public float effectivePitch() { return Math.max(-89f, Math.min(89f, basePitch + pitchOffset)); }
        public float yaw() { return effectiveYaw(); }
        public float pitch() { return effectivePitch(); }
        public double orbitDistance() { return Math.max(1.5, Math.min(10.0, numOpt("distance", 4.5))); }

        public static double[] cameraOffset(float yaw, float pitch, double distance) {
            double yawRad = Math.toRadians(yaw);
            double pitchRad = Math.toRadians(pitch);
            double forwardX = -Math.sin(yawRad) * Math.cos(pitchRad);
            double forwardY = -Math.sin(pitchRad);
            double forwardZ = Math.cos(yawRad) * Math.cos(pitchRad);
            return new double[] { -forwardX * distance, -forwardY * distance, -forwardZ * distance };
        }

        public boolean handleTurn(double dx, double dy) {
            if (!active) return false;
            yawOffset += (float) (dx * 0.15);
            float sign = boolOpt("invert_y", false) ? -1f : 1f;
            float nextPitch = basePitch + pitchOffset + (float) (dy * 0.15 * sign);
            nextPitch = Math.max(-89f, Math.min(89f, nextPitch));
            pitchOffset = nextPitch - basePitch;
            return true;
        }
    }
}
