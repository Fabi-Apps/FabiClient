package net.millida.core.hud.view;

import java.io.File;
import java.util.Collections;
import java.util.List;
import net.millida.core.friends.ChatDraft;
import net.millida.core.hud.Clipboard;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.media.Media;
import net.millida.core.hud.media.MediaState;
import net.millida.core.hud.media.NoMedia;
import net.millida.core.hud.visuals.ClientImport;
import net.millida.core.hud.visuals.ProfileCode;
import net.millida.core.i18n.Lang;
import net.millida.core.music.Cover;
import net.millida.core.music.Music;
import net.millida.core.music.MusicPlayer;
import net.millida.core.music.MusicText;
import net.millida.core.music.Station;
import net.millida.core.music.Track;
import net.millida.core.sound.UiSounds;

final class VwPages {
   private final VisualsWindow w;
   private final VwKit kit;
   private final ChatDraft field = new ChatDraft(24);
   private boolean creating;
   private String renaming;

   VwPages(VisualsWindow window) {
      this.w = window;
      this.kit = window.kit;
   }

   boolean typing() {
      return this.creating || this.renaming != null;
   }

   boolean type(char character) {
      if (!this.typing()) {
         return false;
      } else {
         if (character >= ' ' && character != 127) {
            this.field.type(character);
         }

         return true;
      }
   }

   boolean backspace() {
      if (!this.typing()) {
         return false;
      } else {
         this.field.backspace();
         return true;
      }
   }

   boolean enter() {
      HudSettings settings = this.w.hud.settings();
      String name = this.field.text().trim();
      if (this.creating) {
         this.creating = false;
         if (settings != null) {
            String made = settings.addProfile();
            if (made == null) {
               this.w.say(Lang.tr("mods.profiles_full"));
               UiSounds.error();
            } else {
               if (!name.isEmpty() && !name.equals(made)) {
                  settings.renameProfile(made, settings.freeProfileName(name));
               }

               this.w.hud.save();
               UiSounds.toggle(true);
            }
         }

         this.field.clear();
         return true;
      } else if (this.renaming != null) {
         if (settings != null && !name.isEmpty() && !name.equals(this.renaming) && settings.renameProfile(this.renaming, name)) {
            this.w.hud.save();
         }

         this.renaming = null;
         this.field.clear();
         return true;
      } else {
         return false;
      }
   }

   boolean escape() {
      if (!this.creating && this.renaming == null) {
         return false;
      } else {
         this.creating = false;
         this.renaming = null;
         this.field.clear();
         UiSounds.close();
         return true;
      }
   }

   void profiles(float x, float y, float width, float h) {
      HudSettings settings = this.w.hud.settings();
      float left = x + this.kit.u(24.0F);
      float room = width - this.kit.u(48.0F);
      this.kit.text(Lang.tr("vw.dock.profiles"), left, y + this.kit.u(18.0F), 20.0F, true, -855051);
      this.kit.text(Lang.tr("vw.profiles_sub"), left, y + this.kit.u(46.0F), 12.0F, false, 1894970357);
      if (settings != null) {
         float top = y + this.kit.u(80.0F);
         float bh = 34.0F;
         float nw = this.kit.button("vw:prof:new", left, top, bh, "add", Lang.tr("vw.new_profile"), 0, () -> {
            this.renaming = null;
            this.creating = true;
            this.field.clear();
            UiSounds.open();
         });
         float iw = this.kit.width(Lang.tr("vw.import"), 14.0F, true) + this.kit.u(52.0F);
         this.kit
            .button(
               "vw:prof:import", left + room - iw, top, iw, bh, "download", Lang.tr("vw.import"), 1, () -> this.importFromClient(System.currentTimeMillis())
            );
         float pw = this.kit.width(Lang.tr("vw.paste_add"), 14.0F, true) + this.kit.u(52.0F);
         this.kit
            .button("vw:prof:paste", left + room - iw - this.kit.u(8.0F) - pw, top, pw, bh, "clipboard", Lang.tr("vw.paste_add"), 1, () -> this.paste(settings));
         float ry = top + this.kit.u(bh + 16.0F);
         float rh = this.kit.u(56.0F);
         if (this.creating) {
            this.nameRow(left, ry, room, rh, null);
            ry += rh + this.kit.u(8.0F);
         }

         for (String name : settings.profileNames()) {
            if (ry + rh > y + h - this.kit.u(16.0F)) {
               break;
            }

            boolean active = name.equals(settings.activeProfile());
            if (name.equals(this.renaming)) {
               this.nameRow(left, ry, room, rh, name);
               ry += rh + this.kit.u(8.0F);
            } else {
               String key = "vw:prof:" + name;
               float lit = this.kit.lit(key, left, ry, room, rh);
               this.kit.plate(left, ry, room, rh, 10.0F, active ? this.kit.accA(0.075F) : MenuLook.mix(167772159, 251658239, lit));
               if (active) {
                  this.kit.ring(left, ry, room, rh, 10.0F, 2.0F, this.kit.acc);
               }

               float ts = this.kit.u(36.0F);
               this.kit.plate(left + this.kit.u(10.0F), ry + (rh - ts) / 2.0F, ts, ts, 5.0F, active ? this.kit.accA(0.14F) : 251658239);
               this.kit
                  .icon(
                     active ? "star" : "folder",
                     left + this.kit.u(10.0F) + (ts - this.kit.u(18.0F)) / 2.0F,
                     ry + (rh - this.kit.u(18.0F)) / 2.0F,
                     18.0F,
                     active ? this.kit.acc : -1275923467
                  );
               float nx = left + this.kit.u(10.0F) + ts + this.kit.u(12.0F);
               this.kit.text(this.kit.fit(HudSettings.shown(name), 14.0F, true, room * 0.45F), nx, ry + this.kit.u(11.0F), 14.0F, true, -855051);
               this.kit.text(Lang.tr("vw.modules_n", settings.enabledCount(name)), nx, ry + this.kit.u(31.0F), 12.0F, false, 1894970357);
               float bs = this.kit.u(32.0F);
               float bx = left + room - this.kit.u(10.0F) - bs;
               float by = ry + (rh - bs) / 2.0F;
               this.kit.iconButton(key + ":share", bx, by, 32.0F, "share", 16.0F, false, () -> {
                  if (settings.selectProfile(name)) {
                     this.w.hud.save();
                  }

                  this.share(settings);
               });
               bx -= bs + this.kit.u(4.0F);
               this.kit.iconButton(key + ":rename", bx, by, 32.0F, "pencil", 16.0F, false, () -> {
                  this.creating = false;
                  this.renaming = name;
                  this.field.clear();

                  for (char c : name.toCharArray()) {
                     this.field.type(c);
                  }
               });
               if (active) {
                  String text = Lang.tr("vw.active");
                  float aw = this.kit.width(text, 13.0F, true);
                  this.kit.textMid(text, bx - this.kit.u(12.0F) - aw, ry, rh, 13.0F, true, this.kit.acc);
               } else {
                  String text = Lang.tr("vw.load");
                  float lw = this.kit.width(text, 13.0F, true) + this.kit.u(24.0F);
                  this.kit.button(key + ":load", bx - this.kit.u(8.0F) - lw, by, lw, 32.0F, null, text, 1, () -> {
                     if (settings.selectProfile(name)) {
                        this.w.hud.save();
                        UiSounds.tab();
                     }
                  });
               }

               ry += rh + this.kit.u(8.0F);
            }
         }
      }
   }

   private void nameRow(float x, float y, float width, float h, String renamingName) {
      this.kit.plate(x, y, width, h, 10.0F, this.kit.accA(0.075F));
      this.kit.ring(x, y, width, h, 10.0F, 2.0F, this.kit.acc);
      float fx = x + this.kit.u(12.0F);
      float fw = width - this.kit.u(24.0F) - this.kit.u(140.0F);
      float fh = this.kit.u(34.0F);
      float fy = y + (h - fh) / 2.0F;
      this.kit.plate(fx, fy, fw, fh, 5.0F, 1191182336);
      String text = this.field.text();
      float tx = fx + this.kit.u(12.0F);
      float drawn = this.kit
         .textMid(
            text.isEmpty() ? Lang.tr("vw.profile_name") : this.kit.tail(text, fw - this.kit.u(24.0F), 14.0F),
            tx,
            fy,
            fh,
            14.0F,
            !text.isEmpty(),
            text.isEmpty() ? 1173550069 : -855051
         );
      this.kit.caret(tx + (text.isEmpty() ? 0.0F : drawn), fy, fh, 14.0F);
      this.kit.block(x, y, width, h);
      float bw = this.kit.u(120.0F);
      this.kit
         .button(
            "vw:prof:ok",
            x + width - this.kit.u(12.0F) - bw,
            fy,
            bw,
            34.0F,
            "corner-down-left",
            Lang.tr(renamingName == null ? "vw.create" : "vw.rename"),
            0,
            this::enter
         );
   }

   private void share(HudSettings settings) {
      String code = ProfileCode.encode(settings, settings.activeProfile());
      if (code != null) {
         if (code.length() > 4096) {
            this.w.say(Lang.tr("mods.share_too_big"));
            UiSounds.error();
         } else {
            Clipboard.set(code);
            this.w.say(Lang.tr("mods.share_copied", settings.activeProfile()));
            UiSounds.toggle(true);
         }
      }
   }

   private void paste(HudSettings settings) {
      ProfileCode.Shared shared = ProfileCode.decode(Clipboard.get());
      if (shared == null) {
         this.w.say(Lang.tr("mods.paste_none"));
         UiSounds.error();
      } else {
         String name = ProfileCode.importInto(settings, shared);
         if (name == null) {
            this.w.say(Lang.tr("mods.profiles_full"));
            UiSounds.error();
         } else {
            settings.selectProfile(name);
            this.w.hud.save();
            this.w.say(Lang.tr("mods.paste_done", name));
            UiSounds.toggle(true);
         }
      }
   }

   private void importFromClient(long now) {
      HudHooks.Sources sources = HudHooks.sources();
      File game = sources == null ? null : sources.gameDir();
      ClientImport.Found found = ClientImport.find(this.w.hud, ClientImport.Places.of(game));
      this.w.section(VisualsWindow.Section.VISUALS);
      this.w.milli(true);
      this.w.milli.imported(found, now);
   }

   void music(float x, float y, float width, float h) {
      float left = x + this.kit.u(24.0F);
      float room = width - this.kit.u(48.0F);
      this.kit.text(Lang.tr("vw.music"), left, y + this.kit.u(18.0F), 20.0F, true, -855051);
      this.kit.text(Lang.tr("vw.music_sub"), left, y + this.kit.u(46.0F), 12.0F, false, 1894970357);
      float top = y + this.kit.u(80.0F);
      float bottom = y + h - this.kit.u(16.0F);
      MusicPlayer player = Music.player();
      List<Station> stations = player == null ? Collections.emptyList() : player.catalog().stations();
      if (player != null && !stations.isEmpty()) {
         Station current = player.station();
         float listW = this.kit.u(250.0F);
         float rh = this.kit.u(52.0F);
         float ry = top;

         for (Station station : stations) {
            if (ry + rh > bottom) {
               break;
            }

            boolean on = current != null && current.id.equals(station.id);
            String key = "vw:music:" + station.id;
            float lit = this.kit.lit(key, left, ry, listW, rh);
            this.kit.plate(left, ry, listW, rh, 10.0F, on ? this.kit.accA(0.075F) : MenuLook.mix(167772159, 251658239, lit));
            if (on) {
               this.kit.ring(left, ry, listW, rh, 10.0F, 2.0F, this.kit.acc);
            }

            float cs = this.kit.u(36.0F);
            Cover.draw(this.kit.c, left + this.kit.u(8.0F), ry + (rh - cs) / 2.0F, cs, station.id.hashCode(), station.tint);
            float nx = left + this.kit.u(8.0F) + cs + this.kit.u(10.0F);
            this.kit.text(this.kit.fit(station.name, 14.0F, true, listW - cs - this.kit.u(30.0F)), nx, ry + this.kit.u(9.0F), 14.0F, true, -855051);
            this.kit.text(Lang.tr("vw.music_tracks", station.tracks.size()), nx, ry + this.kit.u(29.0F), 12.0F, false, 1894970357);
            this.kit.hit(key, left, ry, listW, rh, () -> {
               player.play(station, null);
               UiSounds.tab();
            });
            ry += rh + this.kit.u(8.0F);
         }

         float px = left + listW + this.kit.u(16.0F);
         float pw = room - listW - this.kit.u(16.0F);
         this.kit.plate(px, top, pw, bottom - top, 10.0F, 167772159);
         Track track = player.track();
         float cover = Math.min(this.kit.u(150.0F), pw - this.kit.u(60.0F));
         float cx = px + (pw - cover) / 2.0F;
         float cy = top + this.kit.u(24.0F);
         Station shown = current != null ? current : stations.get(0);
         Cover.draw(this.kit.c, cx, cy, cover, track != null ? track.seed() : shown.id.hashCode(), shown.tint);
         cy += cover + this.kit.u(18.0F);
         this.kit
            .textCentre(this.kit.fit(track != null ? track.title : shown.name, 16.0F, true, pw - this.kit.u(32.0F)), px + pw / 2.0F, cy, 16.0F, true, -855051);
         cy += this.kit.u(24.0F);
         this.kit
            .textCentre(
               this.kit.fit(track != null ? track.artist : Lang.tr("vw.music_pick"), 12.5F, false, pw - this.kit.u(32.0F)),
               px + pw / 2.0F,
               cy,
               12.5F,
               false,
               1894970357
            );
         cy += this.kit.u(30.0F);
         if (track != null && track.seconds > 0) {
            float bw = pw - this.kit.u(48.0F);
            float bx = px + this.kit.u(24.0F);
            float f = Math.max(0.0F, Math.min(1.0F, (float)player.positionNow() / (float)track.millis()));
            this.kit.rect(bx, cy, bw, this.kit.u(4.0F), 452984831);
            this.kit.rect(bx, cy, bw * f, this.kit.u(4.0F), this.kit.acc);
            this.kit.text(MusicText.clock(player.positionNow()), bx, cy + this.kit.u(10.0F), 11.0F, false, 1894970357);
            String all = MusicText.clock(track.millis());
            this.kit.text(all, bx + bw - this.kit.width(all, 11.0F, false), cy + this.kit.u(10.0F), 11.0F, false, 1894970357);
         }

         cy += this.kit.u(34.0F);
         this.controls(px + pw / 2.0F, cy, player.isPlaying(), player::previous, () -> {
            if (player.station() == null) {
               player.play(stations.get(0), null);
            } else {
               player.toggle();
            }
         }, player::next);
      } else {
         this.nowPlaying(left, top, room, bottom);
      }
   }

   private void nowPlaying(float x, float top, float width, float bottom) {
      MediaState state = Media.state();
      float pw = Math.min(width, this.kit.u(360.0F));
      float px = x + (width - pw) / 2.0F;
      this.kit.plate(px, top, pw, bottom - top, 10.0F, 167772159);
      float cover = this.kit.u(150.0F);
      float cx = px + (pw - cover) / 2.0F;
      float cy = top + this.kit.u(28.0F);
      if (state != null && state.hasCover()) {
         Gfx.notchedPicture(this.kit.c, "media." + state.coverKey, state.cover, state.coverSize, state.coverSize, cx, cy, cover, this.kit.u(10.0F));
      } else {
         this.kit.plate(cx, cy, cover, cover, 10.0F, 251658239);
         this.kit.icon("music-2", cx + cover * 0.3F, cy + cover * 0.3F, cover * 0.4F / this.kit.k(), 1894970357);
      }

      cy += cover + this.kit.u(20.0F);
      if (state != null) {
         this.kit.textCentre(this.kit.fit(state.title, 16.0F, true, pw - this.kit.u(40.0F)), px + pw / 2.0F, cy, 16.0F, true, -855051);
         cy += this.kit.u(24.0F);
         this.kit
            .textCentre(
               this.kit.fit(state.artist.isEmpty() ? Lang.tr("hub.music.no_artist") : state.artist, 12.5F, false, pw - this.kit.u(40.0F)),
               px + pw / 2.0F,
               cy,
               12.5F,
               false,
               1894970357
            );
         cy += this.kit.u(30.0F);
         if (state.durationMillis > 0L) {
            float bw = pw - this.kit.u(56.0F);
            float bx = px + this.kit.u(28.0F);
            float f = Math.max(0.0F, Math.min(1.0F, state.progress(System.currentTimeMillis())));
            this.kit.rect(bx, cy, bw, this.kit.u(4.0F), 452984831);
            this.kit.rect(bx, cy, bw * f, this.kit.u(4.0F), this.kit.acc);
         }

         cy += this.kit.u(28.0F);
         this.controls(px + pw / 2.0F, cy, state.playing, Media::previous, Media::toggle, Media::next);
      } else {
         boolean linked = Media.source() != NoMedia.INSTANCE;
         this.kit.textCentre(Lang.tr("hub.music.idle"), px + pw / 2.0F, cy, 16.0F, true, -855051);
         cy += this.kit.u(28.0F);
         List<String> lines = HudMenu.wrapFace(
            this.kit.c, Lang.tr(linked ? "hub.music.idle_hint" : "hub.music.no_launcher"), pw - this.kit.u(48.0F), this.kit.u(12.5F), VwKit.face(false)
         );

         for (int i = 0; i < Math.min(3, lines.size()); i++) {
            this.kit.textCentre(lines.get(i), px + pw / 2.0F, cy, 12.5F, false, 1894970357);
            cy += this.kit.u(18.0F);
         }
      }
   }

   private void controls(float centre, float y, boolean playing, Runnable back, Runnable play, Runnable next) {
      float big = this.kit.u(44.0F);
      float small = this.kit.u(36.0F);
      this.kit.button("vw:music:prev", centre - big / 2.0F - this.kit.u(16.0F) - small, y + (big - small) / 2.0F, small, 36.0F, "skip-back", null, 1, back);
      this.kit.button("vw:music:play", centre - big / 2.0F, y, big, 44.0F, playing ? "pause" : "play", null, 0, play);
      this.kit.button("vw:music:next", centre + big / 2.0F + this.kit.u(16.0F), y + (big - small) / 2.0F, small, 36.0F, "skip-forward", null, 1, next);
   }
}
