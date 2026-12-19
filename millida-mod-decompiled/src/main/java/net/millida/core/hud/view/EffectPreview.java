package net.millida.core.hud.view;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Heads;
import net.millida.core.hud.visual.Palette;

public final class EffectPreview {
   private static final float TILT = 0.3F;
   private static final Set<String> SUPPORTED = new HashSet<>(
      Arrays.asList("trails", "jump_circles", "hit_particles", "kill_effect", "target_marker", "aura", "swing_trail", "crit_ring")
   );
   private static final int SKIN = -4158877;
   private static final int SHIRT = -13654874;
   private static final int PANTS = -12763236;
   private static final int IRON = -4604734;
   private static final int[] CONFETTI = new int[]{-38050, -11170, -10566067, -10566401, -4748033};
   private static final int[][] HEART = new int[][]{
      {0, 1, 1, 0, 1, 1, 0}, {1, 1, 1, 1, 1, 1, 1}, {1, 1, 1, 1, 1, 1, 1}, {0, 1, 1, 1, 1, 1, 0}, {0, 0, 1, 1, 1, 0, 0}, {0, 0, 0, 1, 0, 0, 0}
   };
   private final HudCanvas canvas;
   private final ModuleState state;
   private final long now;
   private final float x;
   private final float y;
   private final float w;
   private final float h;
   private final float s;
   private final float cx;
   private final float gy;
   private final float glow;
   private final String mode;
   private final int first;
   private final int second;

   private EffectPreview(HudCanvas canvas, ModuleState state, float x, float y, float w, float h, long now) {
      this.canvas = canvas;
      this.state = state;
      this.now = now;
      this.x = x;
      this.y = y;
      this.w = w;
      this.h = h;
      this.s = Math.min(h * 0.5F / 1.8F, w * 0.19F);
      this.cx = x + w / 2.0F;
      this.gy = y + h * 0.8F;
      this.glow = this.number("glow", 60) / 100.0F;
      String picked = this.text("colorMode", "solid");
      this.mode = picked;
      this.first = this.colour("color", -10566067);
      this.second = this.colour("color2", -4748033);
   }

   public static boolean supports(String moduleId) {
      return moduleId != null && SUPPORTED.contains(moduleId);
   }

   public static void draw(HudCanvas canvas, Hud hud, String moduleId, float x, float y, float width, float height, float radius, long now) {
      if (supports(moduleId) && !(width < 40.0F) && !(height < 30.0F)) {
         EffectPreview scene = new EffectPreview(canvas, hud.state(moduleId), x, y, width, height, now);
         Gfx.roundRect(canvas, x, y, width, height, radius, -15790061);
         canvas.clip(Math.round(x), Math.round(y), Math.round(x + width), Math.round(y + height));

         try {
            scene.floor();
            scene.play(moduleId);
         } finally {
            canvas.unclip();
         }
      }
   }

   private void play(String id) {
      if ("trails".equals(id)) {
         this.trails();
      } else if ("jump_circles".equals(id)) {
         this.jumpCircles();
      } else if ("hit_particles".equals(id)) {
         this.hitParticles();
      } else if ("kill_effect".equals(id)) {
         this.killEffect();
      } else if ("target_marker".equals(id)) {
         this.targetMarker();
      } else if ("aura".equals(id)) {
         this.aura();
      } else if ("swing_trail".equals(id)) {
         this.swingTrail();
      } else if ("crit_ring".equals(id)) {
         this.critRing();
      }
   }

   private void trails() {
      String style = this.text("style", "ribbon");
      float seconds = 0.6F + this.number("length", 2) * 0.45F;
      float width = this.number("width", 4) / 10.0F;
      float alpha = this.number("opacity", 100) / 100.0F;
      boolean feet = "feet".equals(this.text("height", "full"));
      float t = (float)this.now / 1000.0F;
      float speed = 1.6F;
      int samples = 48;
      float[] sx = new float[samples];
      float[] sz = new float[samples];

      for (int i = 0; i < samples; i++) {
         float at = t - seconds * i / (samples - 1);
         sx[i] = loopX(at * speed);
         sz[i] = loopZ(at * speed);
      }

      float fx = sx[0];
      float fz = sz[0];

      for (int pass = 0; pass < 2; pass++) {
         for (int i = samples - 2; i >= 0; i--) {
            boolean behind = sz[i] < fz;
            if (behind == (pass == 0)) {
               float age = (float)i / (samples - 1);
               int tint = Palette.pick(this.mode, this.first, this.second, age, this.now);
               int argb = alpha(tint, (1.0F - age) * alpha);
               this.trailPiece(style, sx[i], sz[i], sx[i + 1], sz[i + 1], i, age, argb, width, feet);
            }
         }

         if (pass == 0) {
            float phase = t * speed * 9.0F;
            this.figure(fx, 0.0F, fz, phase, -13654874, -12763236, false, 0.0F, this.nick());
         }
      }

      if (this.state.bool("sparks")) {
         for (int ix = 0; ix < 10; ix++) {
            float life = fraction(t * 1.3F + ix * 0.137F);
            int at = Math.min(samples - 1, Math.round(life * (samples - 1) * 0.6F));
            float drop = life * 0.9F;
            float side = (rand(ix, 3) - 0.5F) * 0.4F;
            this.dot(this.px(sx[at] + side), this.py(0.9F - drop, sz[at]), this.s * 0.03F, alpha(this.first, (1.0F - life) * alpha));
         }
      }
   }

   private void trailPiece(String style, float x1, float z1, float x2, float z2, int index, float age, int argb, float width, boolean feet) {
      float low = feet ? 0.02F : 0.12F;
      float high = feet ? 0.12F + 0.3F * width : 0.5F + 1.2F * width;
      if (!"line".equals(style) && !"dash".equals(style)) {
         if (!"orbs".equals(style) && !"plasma".equals(style)) {
            if (!"stars".equals(style) && !"crystals".equals(style)) {
               if ("cubes".equals(style)) {
                  if (index % 3 == 0) {
                     float r = this.s * (0.05F + 0.07F * width) * (1.0F - age * 0.4F);
                     float lift = (feet ? 0.1F : 0.4F) + rand(index, 11) * (feet ? 0.15F : 1.0F);
                     this.cube(this.px(x1), this.py(lift, z1), r, argb);
                  }
               } else {
                  float wave = !"silk".equals(style) && !"aurora".equals(style) ? 0.0F : (float)Math.sin(index * 0.5F + (float)this.now / 160.0F) * 0.08F;
                  int fill = "aurora".equals(style) ? alpha(argb, 0.55F + 0.45F * (float)Math.sin(index * 0.4F)) : argb;
                  if (!"ribbon".equals(style) && !"silk".equals(style)) {
                     this.band(
                        this.px(x1), this.py(high + wave, z1), this.py(low, z1), this.px(x2), this.py(high + wave, z2), this.py(low, z2), alpha(fill, 0.8F)
                     );
                  } else {
                     float split = low + (high - low) * 0.75F;
                     this.band(
                        this.px(x1), this.py(split + wave, z1), this.py(low, z1), this.px(x2), this.py(split + wave, z2), this.py(low, z2), alpha(fill, 0.35F)
                     );
                     this.band(
                        this.px(x1),
                        this.py(high + wave, z1),
                        this.py(split + wave, z1),
                        this.px(x2),
                        this.py(high + wave, z2),
                        this.py(split + wave, z2),
                        fill
                     );
                  }
               }
            } else if (index % 3 == 0) {
               float r = this.s * (0.06F + 0.08F * width) * (1.0F - age * 0.4F);
               float lift = (feet ? 0.1F : 0.5F) + rand(index, 7) * (feet ? 0.2F : 1.0F);
               if ("crystals".equals(style)) {
                  this.diamond(this.px(x1), this.py(lift, z1), r, argb);
               } else {
                  this.star(this.px(x1), this.py(lift, z1), r, argb);
               }
            }
         } else if (index % 4 == 0) {
            float r = this.s * (0.07F + 0.09F * width) * ("plasma".equals(style) ? 1.4F : 1.0F) * (1.0F - age * 0.5F);
            this.dot(this.px(x1), this.py(feet ? 0.12F : 0.9F, z1), r, argb);
         }
      } else if (!"dash".equals(style) || index % 6 < 3) {
         float mid = feet ? 0.08F : 0.9F;
         float thick = 0.03F + 0.08F * width;
         this.band(this.px(x1), this.py(mid + thick, z1), this.py(mid - thick, z1), this.px(x2), this.py(mid + thick, z2), this.py(mid - thick, z2), argb);
      }
   }

   private void jumpCircles() {
      String style = this.text("style", "ring");
      float size = this.number("size", 5) / 10.0F;
      int points = Math.max(12, this.number("points", 32));
      long life = 400L + this.number("life", 4) * 180L;
      long period = Math.max(1500L, life + 700L);
      long at = this.now % period;
      float jump = 520.0F;
      float lift = (float)at < jump ? (float)Math.sin(Math.PI * at / jump) * 0.55F : 0.0F;
      boolean onJump = this.state.bool("onJump") || !this.state.bool("onLand");
      boolean onLand = this.state.bool("onLand");
      float since = -1.0F;
      if (onJump && at < life) {
         since = (float)at;
      } else if (onLand && (float)at >= jump && (float)at - jump < (float)life) {
         since = (float)at - jump;
      }

      if (since >= 0.0F) {
         float k = since / (float)life;
         float radius = 0.3F + k * (0.6F + 1.4F * size);
         float fade = 1.0F - k;
         this.ring(0.0F, 0.02F, 0.0F, radius, points, style, fade, true);
         this.ellipseFill(this.px(0.0F), this.py(0.02F, 0.0F), radius * this.s, radius * this.s * 0.3F, alpha(this.first, fade * 0.12F));
         this.figure(0.0F, lift, 0.0F, 0.0F, -13654874, -12763236, false, 0.0F, this.nick());
         this.ring(0.0F, 0.02F, 0.0F, radius, points, style, fade, false);
      } else {
         this.figure(0.0F, lift, 0.0F, 0.0F, -13654874, -12763236, false, 0.0F, this.nick());
      }
   }

   private void ring(float rx, float ry, float rz, float radius, int points, String style, float fade, boolean back) {
      int rings = "double".equals(style) ? 2 : ("wave".equals(style) ? 3 : 1);

      for (int r = 0; r < rings; r++) {
         float rad = radius * (1.0F - r * 0.22F);

         for (int i = 0; i < points; i++) {
            double angle = (Math.PI * 2) * i / points;
            float wx = rx + (float)Math.cos(angle) * rad;
            float wz = rz + (float)Math.sin(angle) * rad;
            if (wz < rz == back) {
               int tint = Palette.pick(this.mode, this.first, this.second, (float)i / points, this.now);
               int argb = alpha(tint, fade * (1.0F - r * 0.25F));
               float dotR = this.s * 0.045F * (1.0F + (rings > 1 ? 0.0F : 0.3F));
               if ("stars".equals(style)) {
                  this.star(this.px(wx), this.py(ry, wz), dotR * 1.8F, argb);
               } else {
                  this.dot(this.px(wx), this.py(ry, wz), dotR, argb);
               }
            }
         }
      }
   }

   private void hitParticles() {
      String style = this.text("style", "star");
      int count = Math.max(2, this.number("count", 10));
      float speed = this.number("speed", 4) / 10.0F;
      float size = this.number("size", 4) / 10.0F;
      boolean fall = this.state.bool("fall");
      long period = 1300L;
      long at = this.now % period;
      long hitAt = 260L;
      float swing = at < hitAt ? (float)at / (float)hitAt : 0.0F;
      float flash = at >= hitAt && at < hitAt + 260L ? 1.0F - (float)(at - hitAt) / 260.0F : 0.0F;
      this.figure(-0.75F, 0.0F, 0.0F, 0.0F, -13654874, -12763236, true, 0.0F, this.nick(), swing);
      this.figure(0.75F, 0.0F, 0.0F, 0.0F, -4604734, -9539465, false, flash, null);
      if (at >= hitAt) {
         float k = (float)(at - hitAt) / (float)(period - hitAt);
         long burst = this.now / period;

         for (int i = 0; i < count; i++) {
            float angle = (float)((Math.PI * 2) * rand((int)burst * 97 + i, 1));
            float reach = (0.25F + 0.9F * speed) * (0.5F + rand(i, 2)) * easeOut(k);
            float wx = 0.75F + (float)Math.cos(angle) * reach;
            float wy = 1.15F + (float)Math.sin(angle) * reach * 0.8F - (fall ? k * k * 1.2F : 0.0F);
            float r = this.s * (0.06F + 0.1F * size) * (1.0F - k * 0.5F);
            int argb = alpha(Palette.pick(this.mode, this.first, this.second, rand(i, 5), this.now), 1.0F - k);
            this.particle(style, this.px(wx), this.py(Math.max(0.02F, wy), 0.1F), r, argb, i);
         }
      }
   }

   private void killEffect() {
      String style = this.text("style", "lightning");
      float size = this.number("size", 5) / 10.0F;
      long period = 2600L;
      long at = this.now % period;
      long strike = 500L;
      long back = 2000L;
      if (at >= strike && at < back) {
         float k = (float)(at - strike) / (float)(back - strike);
         Gfx.pushAlpha(Math.max(0.0F, 1.0F - k * 2.2F));

         try {
            this.figure(0.0F, -Math.min(1.0F, k * 4.0F) * 0.2F, 0.0F, 0.0F, -4604734, -9539465, false, Math.max(0.0F, 1.0F - k * 5.0F), null);
         } finally {
            Gfx.popAlpha();
         }

         long burst = this.now / period;
         float bright = Math.max(0.0F, 1.0F - k);
         if ("lightning".equals(style)) {
            if (k < 0.45F) {
               float flick = this.now / 60L % 2L == 0L ? 1.0F : 0.55F;
               float fade = 1.0F - k / 0.45F;
               this.bolt(0.0F, 3.4F, 0.0F, 0.1F, (int)burst, alpha(this.first, flick * fade), this.s * (0.06F + 0.05F * size));
               if (k < 0.12F) {
                  Gfx.rect(this.canvas, this.x, this.y, this.w, this.h, alpha(this.first, 0.12F * (1.0F - k / 0.12F)));
               }
            }

            this.ellipseFill(this.px(0.0F), this.py(0.0F, 0.0F), this.s * (0.6F + size), this.s * (0.6F + size) * 0.3F, alpha(this.first, bright * 0.3F));
            this.sparks(burst, k, size, bright);
         } else if (!"pillar".equals(style) && !"energy".equals(style)) {
            if ("soul".equals(style)) {
               for (int i = 0; i < 7; i++) {
                  float rise = k * (1.3F + rand(i, 4) * 1.2F);
                  float sway = (float)Math.sin(k * 8.0F + i) * 0.15F;
                  float wx = (rand(i, 6) - 0.5F) * 0.8F + sway;

                  for (int j = 0; j < 4; j++) {
                     this.dot(
                        this.px(wx - sway * j * 0.3F),
                        this.py(0.6F + rise - j * 0.12F, 0.05F),
                        this.s * (0.07F + 0.05F * size) * (1.0F - j * 0.2F),
                        alpha(Palette.pick(this.mode, this.first, this.second, i / 7.0F, this.now), bright * (1.0F - j * 0.25F))
                     );
                  }
               }
            } else if ("confetti".equals(style)) {
               for (int i = 0; i < 30; i++) {
                  float angle = (float)(Math.PI * (0.12 + 0.76 * rand(i, 8)));
                  float reach = (0.7F + size) * easeOut(k * 1.6F) * (0.4F + rand(i, 9));
                  float wx = (float)Math.cos(angle) * reach;
                  float wy = 1.0F + (float)Math.sin(angle) * reach * 1.3F - k * k * 2.6F;
                  float r = this.s * 0.06F;
                  Gfx.rect(
                     this.canvas,
                     this.px(wx) - r,
                     this.py(Math.max(0.02F, wy), 0.1F) - r * 0.6F,
                     r * 2.0F,
                     r * 1.2F,
                     alpha(CONFETTI[i % CONFETTI.length], bright)
                  );
               }
            } else {
               float radius = (0.3F + 1.3F * size) * easeOut(k * 1.5F);
               this.ring(0.0F, 0.9F, 0.0F, radius, 32, "ring", bright, true);

               for (int i = 0; i < 16; i++) {
                  float angle = (float)((Math.PI * 2) * rand((int)burst * 31 + i, 10));
                  float reach = (0.3F + size) * easeOut(k * 1.5F) * (0.5F + rand(i, 12));
                  float r = this.s * (0.06F + 0.06F * size) * (1.0F - k * 0.5F);
                  int argb = alpha(Palette.pick(this.mode, this.first, this.second, rand(i, 13), this.now), bright);
                  this.particle(
                     !"shards".equals(style) && !"frag".equals(style) ? "spark" : "cube",
                     this.px((float)Math.cos(angle) * reach),
                     this.py(0.9F + (float)Math.sin(angle) * reach, 0.1F),
                     r,
                     argb,
                     i
                  );
               }

               this.ring(0.0F, 0.9F, 0.0F, radius, 32, "ring", bright, false);
            }
         } else {
            float width = this.s * (0.3F + 0.45F * size) * (1.0F - k * 0.6F);
            int argb = alpha(Palette.pick(this.mode, this.first, this.second, 0.0F, this.now), bright * 0.6F);
            Gfx.rect(this.canvas, this.px(0.0F) - width, this.y, width * 2.0F, this.py(0.0F, 0.0F) - this.y, alpha(argb, 0.35F));
            Gfx.rect(this.canvas, this.px(0.0F) - width / 2.0F, this.y, width, this.py(0.0F, 0.0F) - this.y, argb);
            Gfx.rect(this.canvas, this.px(0.0F) - width / 6.0F, this.y, width / 3.0F, this.py(0.0F, 0.0F) - this.y, alpha(-1, bright * 0.8F));
            this.ellipseFill(this.px(0.0F), this.py(0.0F, 0.0F), width * 1.6F, width * 1.6F * 0.3F, alpha(argb, 0.8F));
         }
      } else {
         float shown = at >= back ? Math.min(1.0F, (float)(at - back) / 400.0F) : 1.0F;
         Gfx.pushAlpha(shown);

         try {
            this.figure(0.0F, 0.0F, 0.0F, 0.0F, -4604734, -9539465, false, 0.0F, null);
         } finally {
            Gfx.popAlpha();
         }
      }
   }

   private void sparks(long burst, float k, float size, float bright) {
      for (int i = 0; i < 12; i++) {
         float angle = (float)(Math.PI * (0.15 + 0.7 * rand((int)burst * 7 + i, 17)));
         float reach = (0.4F + 0.8F * size) * easeOut(k * 1.4F) * (0.5F + rand(i, 18));
         float wx = (float)Math.cos(angle) * reach;
         float wy = (float)Math.sin(angle) * reach * 1.4F - k * k * 2.0F;
         this.dot(this.px(wx), this.py(Math.max(0.02F, wy), 0.1F), this.s * 0.035F, alpha(-1, bright));
      }
   }

   private void targetMarker() {
      String style = this.text("style", "ring");
      float speed = this.number("speed", 5) / 10.0F;
      float size = this.number("size", 5) / 10.0F;
      int points = Math.max(4, this.number("points", 16));
      float spin = (float)this.now / 1000.0F * (0.6F + speed * 2.4F);
      float radius = 0.45F + 0.5F * size;

      for (int pass = 0; pass < 2; pass++) {
         boolean back = pass == 0;
         if (!"ghosts".equals(style) && !"comets".equals(style)) {
            if ("square".equals(style)) {
               if (!back) {
                  float half = this.s * (0.35F + 0.35F * size);
                  float mx = this.px(0.0F);
                  float my = this.py(0.9F, 0.0F);
                  float pulse = 1.0F + 0.06F * (float)Math.sin(spin * 3.0F);
                  this.corners(mx, my, half * pulse, this.s * 0.04F, alpha(this.first, 0.95F));
               }
            } else {
               for (int r = 0; r < 2; r++) {
                  float wy = 0.9F + (float)Math.sin(spin * 1.2F + r * Math.PI) * 0.75F;

                  for (int i = 0; i < points * 2; i++) {
                     float a = spin + (float)((Math.PI * 2) * i / (points * 2));
                     float wx = (float)Math.cos(a) * radius;
                     float wz = (float)Math.sin(a) * radius;
                     if (wz < 0.0F == back) {
                        this.dot(
                           this.px(wx),
                           this.py(wy, wz),
                           this.s * 0.038F,
                           alpha(
                              Palette.pick(this.mode, this.first, this.second, i / (points * 2.0F), this.now),
                              "electric".equals(style) && rand(i + (int)(this.now / 80L), 14) < 0.3F ? 0.2F : 0.95F
                           )
                        );
                     }
                  }
               }
            }
         } else {
            int heads = 3;
            int tail = Math.max(3, points / 2);

            for (int g = 0; g < heads; g++) {
               for (int ix = tail - 1; ix >= 0; ix--) {
                  float a = spin + g * (float)((Math.PI * 2) / heads) - ix * 0.09F;
                  float wy = 0.9F + (float)Math.sin(a * 1.5F + g) * 0.5F;
                  float wx = (float)Math.cos(a) * radius;
                  float wz = (float)Math.sin(a) * radius;
                  if (wz < 0.0F == back) {
                     float age = (float)ix / tail;
                     this.dot(
                        this.px(wx),
                        this.py(wy, wz),
                        this.s * (0.07F - 0.05F * age) * (0.7F + size),
                        alpha(Palette.pick(this.mode, this.first, this.second, age, this.now), 1.0F - age)
                     );
                  }
               }
            }
         }

         if (back) {
            this.figure(0.0F, 0.0F, 0.0F, 0.0F, -4604734, -9539465, false, 0.0F, null);
         }
      }
   }

   private void aura() {
      String style = this.text("style", "spiral");
      int count = Math.max(2, this.number("count", 12));
      float speed = this.number("speed", 5) / 10.0F;
      float size = this.number("size", 5) / 10.0F;
      float t = (float)this.now / 1000.0F * (0.4F + speed * 1.8F);
      float r = this.s * (0.045F + 0.06F * size);

      for (int pass = 0; pass < 2; pass++) {
         boolean back = pass == 0;
         if (!"halo".equals(style) && !"hat".equals(style) && !"ghostHat".equals(style)) {
            if ("wings".equals(style)) {
               if (back) {
                  this.wings(t, size);
               }
            } else {
               for (int i = 0; i < count; i++) {
                  float k = (float)i / count;
                  float a = t + (float)((Math.PI * 2) * k);
                  float radius = 0.55F + 0.25F * size;
                  float wy;
                  if ("rings".equals(style)) {
                     wy = 0.2F + fraction(t * 0.3F + i % 3 / 3.0F) * 1.6F;
                  } else if ("orbit".equals(style) || "hearts".equals(style) || "spirits".equals(style)) {
                     wy = 1.0F + (float)Math.sin(a * 2.0F) * 0.12F;
                  } else if ("tornado".equals(style)) {
                     wy = fraction(k + t * 0.2F) * 1.9F;
                     radius *= 0.4F + wy * 0.45F;
                  } else {
                     wy = fraction(k + t * 0.15F) * 1.9F;
                  }

                  float wx = (float)Math.cos(a) * radius;
                  float wz = (float)Math.sin(a) * radius;
                  if (wz < 0.0F == back) {
                     int argb = alpha(Palette.pick(this.mode, this.first, this.second, k, this.now), 0.95F);
                     if ("hearts".equals(style)) {
                        this.heart(this.px(wx), this.py(wy, wz), r * 1.6F, argb);
                     } else if ("star".equals(style)) {
                        this.star(this.px(wx), this.py(wy, wz), r * 1.8F, argb);
                     } else {
                        this.dot(this.px(wx), this.py(wy, wz), r, argb);
                     }
                  }
               }
            }
         } else if (!back) {
            this.hat(style, t, size);
         }

         if (back) {
            this.figure(0.0F, 0.0F, 0.0F, (float)Math.sin(t) * 0.3F, -13654874, -12763236, false, 0.0F, this.nick());
         }
      }
   }

   private void hat(String style, float t, float size) {
      int tint = Palette.pick(this.mode, this.first, this.second, 0.0F, this.now);
      float top = this.py(1.95F + 0.05F * (float)Math.sin(t * 2.0F), 0.0F);
      if ("halo".equals(style)) {
         float rx = this.s * (0.3F + 0.15F * size);
         this.ellipseRing(this.px(0.0F), top, rx, rx * 0.35F, this.s * 0.035F, alpha(tint, 0.95F));
      } else {
         float rx = this.s * (0.45F + 0.35F * size);
         float peak = this.s * (0.25F + 0.1F * size);
         float base = this.py(1.85F, 0.0F);
         int fill = alpha(tint, "ghostHat".equals(style) ? 0.35F : 0.7F);
         float step = Math.max(0.5F, rx / 40.0F);

         for (float dx = -rx; dx <= rx; dx += step) {
            float k = 1.0F - Math.abs(dx) / rx;
            float hy = peak * k;
            Gfx.rect(this.canvas, this.px(0.0F) + dx, base - hy, step, hy + this.s * 0.04F, fill);
         }

         this.ellipseRing(this.px(0.0F), base + this.s * 0.02F, rx, rx * 0.22F, this.s * 0.03F, alpha(tint, 0.95F));
      }
   }

   private void wings(float t, float size) {
      float flap = (float)Math.sin(t * 3.0F) * 0.2F;

      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 14; i++) {
            float k = i / 13.0F;
            float wx = side * (0.25F + k * (0.6F + 0.5F * size));
            float wy = 1.25F + (float)Math.sin(k * Math.PI) * (0.35F + flap) - k * 0.3F;

            for (int j = 0; j < 4; j++) {
               float down = j * 0.13F * (1.0F - k * 0.5F);
               this.dot(
                  this.px(wx),
                  this.py(wy - down, -0.2F),
                  this.s * 0.035F,
                  alpha(Palette.pick(this.mode, this.first, this.second, k, this.now), 0.9F - j * 0.18F)
               );
            }
         }
      }
   }

   private void swingTrail() {
      long life = Math.max(60L, (long)this.number("life", 300));
      float width = this.number("width", 5) / 10.0F;
      float alpha = this.number("opacity", 90) / 100.0F;
      boolean own = "own".equals(this.text("source", "rarity"));
      long swing = 280L;
      long period = Math.max(900L, swing + life + 250L);
      long at = this.now % period;
      float progress = Math.min(1.0F, (float)at / (float)swing);
      this.figure(-0.2F, 0.0F, 0.0F, 0.0F, -13654874, -12763236, true, 0.0F, this.nick(), progress);
      float fade = at <= swing ? 1.0F : Math.max(0.0F, 1.0F - (float)(at - swing) / (float)life);
      if (!(fade <= 0.0F)) {
         float ox = this.px(-0.2F) + this.s * 0.25F;
         float oy = this.py(1.25F, 0.0F);
         float radius = this.s * 0.95F;
         int arcs = 26;
         float start = -2.2F;
         float sweep = 2.6F;
         int shown = Math.max(1, Math.round(arcs * progress));

         for (int i = 0; i < shown; i++) {
            float k = (float)i / (arcs - 1);
            float a = start + sweep * k;
            float lead = (float)(shown - 1 - i) / arcs;
            int tint = own ? Palette.pick(this.mode, this.first, this.second, k, this.now) : -8395777;
            int argb = alpha(tint, alpha * fade * (1.0F - lead * 0.8F));
            float thick = this.s * (0.05F + 0.12F * width) * (0.4F + 0.6F * (float)Math.sin(Math.PI * k));
            this.dot(ox + (float)Math.cos(a) * radius, oy + (float)Math.sin(a) * radius * 0.75F, thick, argb);
         }
      }
   }

   private void critRing() {
      float size = this.number("size", 5) / 10.0F;
      long period = 1400L;
      long at = this.now % period;
      long hitAt = 300L;
      float swing = at < hitAt ? (float)at / (float)hitAt : 0.0F;
      float lift = at < hitAt ? (float)Math.sin(Math.PI * at / hitAt) * 0.35F : 0.0F;
      this.figure(-0.75F, lift, 0.0F, 0.0F, -13654874, -12763236, true, 0.0F, this.nick(), swing);
      float flash = at >= hitAt && at < hitAt + 240L ? 1.0F - (float)(at - hitAt) / 240.0F : 0.0F;
      this.figure(0.75F, 0.0F, 0.0F, 0.0F, -4604734, -9539465, false, flash, null);
      if (at >= hitAt && this.state.bool("ring")) {
         float k = (float)(at - hitAt) / (float)(period - hitAt);
         float rx = this.s * (0.2F + (0.5F + 0.8F * size) * easeOut(k));
         int tint = Palette.pick(this.mode, this.first, this.second, k, this.now);
         this.ellipseFill(this.px(0.75F), this.py(1.0F, 0.1F), rx, rx * 0.85F, alpha(tint, 0.12F * (1.0F - k)));
         this.ellipseRing(this.px(0.75F), this.py(1.0F, 0.1F), rx, rx * 0.85F, this.s * 0.08F * (1.0F - k * 0.6F), alpha(tint, 1.0F - k));
         long burst = this.now / period;

         for (int i = 0; i < 8; i++) {
            float angle = (float)((Math.PI * 2) * (i / 8.0F + rand((int)burst, 15) * 0.1F));
            float reach = (0.3F + 0.6F * size) * easeOut(k);
            this.star(
               this.px(0.75F + (float)Math.cos(angle) * reach),
               this.py(1.0F + (float)Math.sin(angle) * reach * 0.85F, 0.1F),
               this.s * 0.11F * (1.0F - k),
               alpha(tint, 1.0F - k)
            );
         }
      }
   }

   private void figure(float fx, float lift, float fz, float walk, int shirt, int pants, boolean sword, float hurt, String nick) {
      this.figure(fx, lift, fz, walk, shirt, pants, sword, hurt, nick, -1.0F);
   }

   private void figure(float fx, float lift, float fz, float walk, int shirt, int pants, boolean sword, float hurt, String nick, float swing) {
      float u = this.s * 1.8F / 32.0F;
      float bx = this.px(fx);
      float foot = this.py(lift, fz);
      float shadow = Math.max(0.4F, 1.0F - lift * 0.8F);
      this.ellipseFill(bx, this.py(0.0F, fz), 7.0F * u * shadow, 7.0F * u * 0.3F * shadow, 1711276032);
      float legSwing = (float)Math.sin(walk) * u;
      this.rect(bx - 4.0F * u, foot - 12.0F * u - Math.max(0.0F, legSwing), 4.0F * u, 12.0F * u, pants);
      this.rect(bx, foot - 12.0F * u - Math.max(0.0F, -legSwing), 4.0F * u, 12.0F * u, shade(pants));
      this.rect(bx - 4.0F * u, foot - 2.0F * u - Math.max(0.0F, legSwing), 4.0F * u, 2.0F * u, -11908529);
      this.rect(bx, foot - 2.0F * u - Math.max(0.0F, -legSwing), 4.0F * u, 2.0F * u, shade(-11908529));
      float body = foot - 24.0F * u;
      this.rect(bx - 4.0F * u, body, 4.0F * u, 12.0F * u, shirt);
      this.rect(bx, body, 4.0F * u, 12.0F * u, shade(shirt));
      float armSwing = (float)Math.sin(walk) * u * 1.5F;
      boolean metal = shirt == -4604734;
      this.rect(bx - 8.0F * u, body - armSwing, 4.0F * u, 12.0F * u, metal ? -4604734 : -4158877);
      this.rect(bx - 8.0F * u, body - armSwing, 4.0F * u, 4.0F * u, shirt);
      float raise = swing >= 0.0F ? (float)Math.sin(Math.PI * Math.min(1.0F, swing)) * 3.0F * u : 0.0F;
      this.rect(bx + 4.0F * u, body + armSwing - raise, 4.0F * u, 12.0F * u, shade(metal ? -4604734 : -4158877));
      this.rect(bx + 4.0F * u, body + armSwing - raise, 4.0F * u, 4.0F * u, shade(shirt));
      if (sword) {
         float hx = bx + 6.0F * u;
         float hy = body + armSwing - raise + 11.0F * u;

         for (int i = 0; i < 9; i++) {
            this.rect(hx + i * u, hy - i * u, 1.4F * u, 1.4F * u, i < 2 ? -9745877 : (i == 2 ? -13660278 : -8395808));
         }
      }

      float head = body - 8.0F * u;
      if (!Heads.draw(this.canvas, nick == null ? "" : nick, bx - 4.0F * u, head, 8.0F * u)) {
         this.rect(bx - 4.0F * u, head, 8.0F * u, 8.0F * u, metal ? -4604734 : -4158877);
         this.rect(bx - 4.0F * u, head, 8.0F * u, 2.0F * u, metal ? shade(-4604734) : -12899812);
      }

      if (metal && nick == null) {
         this.rect(bx - 4.0F * u, head, 8.0F * u, 8.0F * u, -4604734);
         this.rect(bx - 3.0F * u, head + 4.0F * u, 6.0F * u, 1.0F * u, shade(shade(-4604734)));
      }

      if (hurt > 0.0F) {
         int red = alpha(-54742, 0.55F * hurt);
         this.rect(bx - 8.0F * u, body, 16.0F * u, 12.0F * u, red);
         this.rect(bx - 4.0F * u, head, 8.0F * u, 8.0F * u, red);
         this.rect(bx - 4.0F * u, foot - 12.0F * u, 8.0F * u, 12.0F * u, red);
      }
   }

   private String nick() {
      return "";
   }

   private void floor() {
      for (int i = 0; i < 6; i++) {
         float k = 0.48F - i * 0.065F;
         this.ellipseFill(this.cx, this.gy, this.w * k, this.w * k * 0.3F, 150994943);
      }
   }

   private float px(float wx) {
      return this.cx + wx * this.s;
   }

   private float py(float wy, float wz) {
      return this.gy - wy * this.s + wz * this.s * 0.3F;
   }

   private static float loopX(float t) {
      return (float)Math.sin(t) * 2.1F;
   }

   private static float loopZ(float t) {
      return (float)Math.cos(t) * 0.5F;
   }

   private void rect(float rx, float ry, float rw, float rh, int argb) {
      Gfx.rect(this.canvas, rx, ry, rw, rh, argb);
   }

   private void dot(float sx, float sy, float r, int argb) {
      if (!(r <= 0.0F) && argb >>> 24 != 0) {
         if (this.glow > 0.0F) {
            Gfx.circle(this.canvas, sx, sy, r * 2.6F, alpha(argb, 0.16F * this.glow));
            Gfx.circle(this.canvas, sx, sy, r * 1.7F, alpha(argb, 0.3F * this.glow));
         }

         Gfx.circle(this.canvas, sx, sy, r, argb);
      }
   }

   private void star(float sx, float sy, float r, int argb) {
      if (this.glow > 0.0F) {
         Gfx.circle(this.canvas, sx, sy, r * 1.4F, alpha(argb, 0.18F * this.glow));
      }

      float thin = Math.max(r * 0.22F, 0.5F);
      this.rect(sx - r, sy - thin / 2.0F, r * 2.0F, thin, argb);
      this.rect(sx - thin / 2.0F, sy - r, thin, r * 2.0F, argb);
      this.rect(sx - thin, sy - thin, thin * 2.0F, thin * 2.0F, argb);
   }

   private void diamond(float sx, float sy, float r, int argb) {
      float step = Math.max(0.5F, r / 6.0F);

      for (float dy = -r; dy <= r; dy += step) {
         float half = (r - Math.abs(dy)) * 0.6F;
         this.rect(sx - half, sy + dy, half * 2.0F, step, argb);
      }
   }

   private void cube(float sx, float sy, float r, int argb) {
      this.rect(sx - r, sy - r, r * 2.0F, r * 2.0F, argb);
      this.rect(sx - r, sy - r, r * 2.0F, r * 0.6F, alpha(-1, (argb >>> 24) / 255.0F * 0.35F));
      this.rect(sx, sy - r * 0.4F, r, r * 1.4F, alpha(-16777216, (argb >>> 24) / 255.0F * 0.25F));
   }

   private void heart(float sx, float sy, float r, int argb) {
      float cell = r * 2.0F / 7.0F;

      for (int row = 0; row < HEART.length; row++) {
         for (int col = 0; col < HEART[row].length; col++) {
            if (HEART[row][col] == 1) {
               this.rect(sx - r + col * cell, sy - r * 0.85F + row * cell, cell, cell, argb);
            }
         }
      }
   }

   private void particle(String style, float sx, float sy, float r, int argb, int index) {
      if ("heart".equals(style)) {
         this.heart(sx, sy, r * 1.2F, argb);
      } else if ("cube".equals(style) || "shards".equals(style)) {
         this.cube(sx, sy, r * 0.8F, argb);
      } else if ("spark".equals(style)) {
         this.rect(sx - r * 1.4F, sy - r * 0.2F, r * 2.8F, r * 0.4F, argb);
         this.dot(sx + r * 1.4F, sy, r * 0.35F, argb);
      } else if ("bubble".equals(style)) {
         this.ellipseRing(sx, sy, r, r, Math.max(0.5F, r * 0.25F), argb);
      } else if ("flash".equals(style)) {
         this.dot(sx, sy, r * 1.2F, argb);
      } else if ("confetti".equals(style)) {
         this.rect(sx - r, sy - r * 0.6F, r * 2.0F, r * 1.2F, alpha(CONFETTI[index % CONFETTI.length], (argb >>> 24) / 255.0F));
      } else {
         this.star(sx, sy, r * 1.3F, argb);
      }
   }

   private void bolt(float fromX, float fromY, float toX, float toY, int seed, int argb, float thick) {
      int parts = 7;
      float lastX = this.px(fromX);
      float lastY = this.py(fromY, 0.0F);

      for (int i = 1; i <= parts; i++) {
         float k = (float)i / parts;
         float wx = fromX + (toX - fromX) * k + (i == parts ? 0.0F : (rand(seed * 13 + i, 16) - 0.5F) * 0.6F);
         float wy = fromY + (toY - fromY) * k;
         float nx = this.px(wx);
         float ny = this.py(wy, 0.0F);
         this.line(lastX, lastY, nx, ny, thick * 2.2F, alpha(argb, 0.3F));
         this.line(lastX, lastY, nx, ny, thick, argb);
         this.line(lastX, lastY, nx, ny, thick * 0.4F, alpha(-1, (argb >>> 24) / 255.0F));
         lastX = nx;
         lastY = ny;
      }
   }

   private void line(float x1, float y1, float x2, float y2, float thick, int argb) {
      float length = (float)Math.hypot(x2 - x1, y2 - y1);
      int steps = Math.max(1, Math.round(length / Math.max(0.5F, thick * 0.5F)));

      for (int i = 0; i <= steps; i++) {
         float k = (float)i / steps;
         this.rect(x1 + (x2 - x1) * k - thick / 2.0F, y1 + (y2 - y1) * k - thick / 2.0F, thick, thick, argb);
      }
   }

   private void corners(float mx, float my, float half, float thick, int argb) {
      float arm = half * 0.4F;

      for (int sx = -1; sx <= 1; sx += 2) {
         for (int sy = -1; sy <= 1; sy += 2) {
            float cxr = mx + sx * half;
            float cyr = my + sy * half;
            this.rect(sx < 0 ? cxr : cxr - arm, cyr - thick / 2.0F, arm, thick, argb);
            this.rect(cxr - thick / 2.0F, sy < 0 ? cyr : cyr - arm, thick, arm, argb);
         }
      }
   }

   private void band(float x1, float top1, float bottom1, float x2, float top2, float bottom2, int argb) {
      if (x2 < x1) {
         float t = x1;
         x1 = x2;
         x2 = t;
         t = top1;
         top1 = top2;
         top2 = t;
         t = bottom1;
         bottom1 = bottom2;
         bottom2 = t;
      }

      float span = x2 - x1;
      float step = Math.max(0.5F, 1.0F / Math.max(1, this.canvas.guiScale()));
      if (span < step) {
         this.rect(x1, Math.min(top1, top2), Math.max(step, span), Math.max(bottom1, bottom2) - Math.min(top1, top2), argb);
      } else {
         for (float at = x1; at < x2; at += step) {
            float k = (at - x1) / span;
            float top = top1 + (top2 - top1) * k;
            float bottom = bottom1 + (bottom2 - bottom1) * k;
            this.rect(at, top, Math.min(step, x2 - at), bottom - top, argb);
         }
      }
   }

   private void ellipseFill(float ex, float ey, float rx, float ry, int argb) {
      if (!(rx <= 0.0F) && !(ry <= 0.0F) && argb >>> 24 != 0) {
         float pixel = 1.0F / Math.max(1, this.canvas.guiScale());
         float step = Math.max(pixel, Math.round(ry / 12.0F / pixel) * pixel);
         float top = (float)Math.floor((ey - ry) / pixel) * pixel;

         for (float row = top; row < ey + ry; row += step) {
            float mid = (row + step / 2.0F - ey) / ry;
            float half = rx * (float)Math.sqrt(Math.max(0.0F, 1.0F - mid * mid));
            if (half > 0.0F) {
               this.rect(ex - half, row, half * 2.0F, step, argb);
            }
         }
      }
   }

   private void ellipseRing(float ex, float ey, float rx, float ry, float thick, int argb) {
      int dots = Math.max(16, Math.round((rx + ry) / Math.max(0.5F, thick) * 1.6F));

      for (int i = 0; i < dots; i++) {
         double a = (Math.PI * 2) * i / dots;
         this.rect(ex + (float)Math.cos(a) * rx - thick / 2.0F, ey + (float)Math.sin(a) * ry - thick / 2.0F, thick, thick, argb);
      }
   }

   private int number(String id, int fallback) {
      Object value = this.state == null ? null : this.state.get(id);
      return value instanceof Integer ? (Integer)value : fallback;
   }

   private String text(String id, String fallback) {
      Object value = this.state == null ? null : this.state.get(id);
      return value instanceof String && !((String)value).isEmpty() ? (String)value : fallback;
   }

   private int colour(String id, int fallback) {
      Object value = this.state == null ? null : this.state.get(id);
      return value instanceof Integer ? (Integer)value | 0xFF000000 : fallback;
   }

   static int alpha(int argb, float factor) {
      int a = Math.round((argb >>> 24 & 0xFF) * Math.max(0.0F, Math.min(1.0F, factor)));
      return a << 24 | argb & 16777215;
   }

   private static int shade(int argb) {
      int r = (argb >> 16 & 0xFF) * 4 / 5;
      int g = (argb >> 8 & 0xFF) * 4 / 5;
      int b = (argb & 0xFF) * 4 / 5;
      return argb & 0xFF000000 | r << 16 | g << 8 | b;
   }

   private static float easeOut(float k) {
      float t = Math.max(0.0F, Math.min(1.0F, k));
      return 1.0F - (1.0F - t) * (1.0F - t);
   }

   private static float fraction(float value) {
      return value - (float)Math.floor(value);
   }

   private static float rand(int index, int salt) {
      int v = index * 668265261 + salt * 374761393;
      v ^= v >>> 15;
      v *= -2048144789;
      v ^= v >>> 13;
      return (v & 16777215) / 1.6777216E7F;
   }
}
