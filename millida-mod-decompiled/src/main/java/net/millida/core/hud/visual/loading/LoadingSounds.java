/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import net.millida.core.hud.visual.loading.LoadingAnimation;
import net.millida.core.hud.visual.loading.LoadingBlocks;
import net.millida.core.hud.visual.loading.LoadingFrame;
import net.millida.core.hud.visual.loading.LoadingLook;
import net.millida.core.hud.visual.loading.LoadingNoise;
import net.millida.core.hud.visual.loading.LoadingPickaxe;

final class LoadingSounds {
    static final String LAND = "block.stone.step";
    static final String FLIP = "ui.button.click";
    static final String HIT = "block.stone.hit";
    static final String BREAK = "block.stone.break";
    static final String WHOOSH = "entity.player.attack.sweep";
    static final String CRUMBLE = "block.deepslate.break";
    static final String GRAVEL = "block.gravel.break";
    static final String CHIME = "block.amethyst_block.chime";
    static final float GAP_MS = 40.0f;
    static final float HIT_GAP_MS = 80.0f;
    static final float LAND_VOLUME = 0.35f;
    static final float LAND_PITCH = 0.85f;
    static final float LAND_PITCH_SPREAD = 0.35f;
    static final float FLIP_VOLUME = 0.22f;
    static final float FLIP_PITCH = 0.9f;
    static final float FLIP_PITCH_RISE = 0.7f;
    static final float HIT_VOLUME = 0.3f;
    static final float HIT_PITCH = 0.5f;
    static final float HIT_PITCH_SPREAD = 0.15f;
    static final float POP_VOLUME = 0.6f;
    static final float POP_PITCH = 0.8f;
    static final float POP_PITCH_SPREAD = 0.4f;
    static final float THUD_VOLUME = 0.7f;
    static final float THUD_PITCH = 0.55f;
    static final float WHOOSH_VOLUME = 0.35f;
    static final float WHOOSH_PITCH = 0.6f;
    static final float CRUMBLE_VOLUME = 0.8f;
    static final float CRUMBLE_PITCH = 0.7f;
    static final float GRAVEL_VOLUME = 0.5f;
    static final float GRAVEL_PITCH = 0.6f;
    static final float CHIME_VOLUME = 0.5f;
    static final float CHIME_PITCH = 1.2f;
    private final int seed;
    private float heard;
    private float lastLand = Float.NEGATIVE_INFINITY;
    private float lastFlip = Float.NEGATIVE_INFINITY;
    private float lastHit = Float.NEGATIVE_INFINITY;
    private float lastPop = Float.NEGATIVE_INFINITY;
    private boolean finished;
    private boolean departed;
    private int played;

    LoadingSounds(int seed) {
        this.seed = seed;
    }

    void collect(LoadingLook look, LoadingFrame frame, LoadingBlocks blocks, LoadingPickaxe pickaxe, boolean reloaded, LoadingAnimation.Speaker speaker) {
        float to = frame.cue.paced();
        float step = to - this.heard;
        this.heard = Math.max(this.heard, to);
        boolean finishing = frame.finishing() && !this.finished;
        boolean departing = frame.fadeOut >= 1.0f && !this.departed;
        this.finished |= frame.finishing();
        this.departed |= frame.fadeOut >= 1.0f;
        float volume = (float)look.volume / 100.0f;
        if (!(reloaded && look.sound && volume > 0.0f && speaker != null)) {
            return;
        }
        switch (look.style) {
            case BLOCKS: {
                if (step > 0.0f) {
                    this.blocks(blocks, step, to, volume, speaker);
                }
                if (!departing) break;
                this.play(speaker, BREAK, 0.7f * volume, 0.55f);
                this.play(speaker, WHOOSH, 0.35f * volume, 0.6f);
                break;
            }
            case PICKAXE: {
                if (step > 0.0f) {
                    this.pickaxe(pickaxe, step, to, volume, speaker);
                }
                if (!departing) break;
                this.play(speaker, CRUMBLE, 0.8f * volume, 0.7f);
                this.play(speaker, GRAVEL, 0.5f * volume, 0.6f);
                break;
            }
            default: {
                if (!finishing) break;
                this.play(speaker, CHIME, 0.5f * volume, 1.2f);
            }
        }
    }

    int played() {
        return this.played;
    }

    private void blocks(LoadingBlocks blocks, float step, float to, float volume, LoadingAnimation.Speaker speaker) {
        float wave;
        if (to - this.lastLand >= 40.0f && blocks.landed(step) > 0) {
            this.lastLand = to;
            this.play(speaker, LAND, 0.35f * volume, 0.85f + 0.35f * this.noise());
        }
        float f = wave = to - this.lastFlip >= 40.0f ? blocks.flipped(step) : -1.0f;
        if (wave >= 0.0f) {
            this.lastFlip = to;
            this.play(speaker, FLIP, 0.22f * volume, 0.9f + 0.7f * wave);
        }
    }

    private void pickaxe(LoadingPickaxe pickaxe, float step, float to, float volume, LoadingAnimation.Speaker speaker) {
        if (to - this.lastPop >= 40.0f && pickaxe.pops(step) > 0) {
            this.lastPop = to;
            this.play(speaker, BREAK, 0.6f * volume, 0.8f + 0.4f * this.noise());
        }
        if (to - this.lastHit >= 80.0f && pickaxe.hits(step) > 0) {
            this.lastHit = to;
            this.play(speaker, HIT, 0.3f * volume, 0.5f + 0.15f * this.noise());
        }
    }

    private float noise() {
        return LoadingNoise.unit(this.seed, this.played, 40);
    }

    private void play(LoadingAnimation.Speaker speaker, String event, float volume, float pitch) {
        ++this.played;
        speaker.play(event, Math.min(1.0f, volume), pitch);
    }
}

