package net.millida.core.hud.visuals;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.millida.core.hud.HudSettings;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class ProfileCode {
   public static final String PREFIX = "MLD1.";
   static final int MAX_JSON = 262144;
   public static final int MAX_CODE = 65536;

   private ProfileCode() {
   }

   public static String encode(HudSettings settings, String profile) {
      String modules = settings.exportChanged(profile);
      if (modules == null) {
         return null;
      } else {
         String json = "{\"n\":\"" + Json.escape(profile) + "\",\"m\":" + modules + "}";
         byte[] raw = json.getBytes(StandardCharsets.UTF_8);
         Deflater deflater = new Deflater(9);
         deflater.setInput(raw);
         deflater.finish();
         ByteArrayOutputStream out = new ByteArrayOutputStream();
         byte[] buffer = new byte[4096];

         while (!deflater.finished()) {
            out.write(buffer, 0, deflater.deflate(buffer));
         }

         deflater.end();
         return "MLD1." + ProfileCode.Base64Url.encode(out.toByteArray());
      }
   }

   public static ProfileCode.Shared decode(String text) {
      if (text == null) {
         return null;
      } else {
         String code = text.trim();
         if (code.startsWith("MLD1.") && code.length() <= 65536) {
            byte[] packed = ProfileCode.Base64Url.decode(code.substring("MLD1.".length()));
            if (packed == null) {
               return null;
            } else {
               Inflater inflater = new Inflater();
               inflater.setInput(packed);
               ByteArrayOutputStream out = new ByteArrayOutputStream();
               byte[] buffer = new byte[4096];

               try {
                  while (!inflater.finished()) {
                     int n = inflater.inflate(buffer);
                     if (n != 0 || !inflater.needsInput() && !inflater.needsDictionary()) {
                        out.write(buffer, 0, n);
                        if (out.size() <= 262144) {
                           continue;
                        }

                        return null;
                     }

                     return null;
                  }
               } catch (DataFormatException var13) {
                  return null;
               } finally {
                  inflater.end();
               }

               JsonValue root;
               try {
                  root = Json.parse(new String(out.toByteArray(), StandardCharsets.UTF_8));
               } catch (RuntimeException var12) {
                  return null;
               }

               JsonValue modules = root.get("m");
               return !modules.isObject() ? null : new ProfileCode.Shared(root.get("n").asString(""), modules);
            }
         } else {
            return null;
         }
      }
   }

   public static String importInto(HudSettings settings, ProfileCode.Shared shared) {
      String name = settings.freeProfileName(shared.name);
      return name == null ? null : settings.importProfile(name, shared.modules);
   }

   static final class Base64Url {
      private static final char[] ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_".toCharArray();

      private Base64Url() {
      }

      static String encode(byte[] data) {
         StringBuilder out = new StringBuilder((data.length * 4 + 2) / 3);

         for (int i = 0; i < data.length; i += 3) {
            int b = (data[i] & 255) << 16;
            int count = Math.min(3, data.length - i);
            if (count > 1) {
               b |= (data[i + 1] & 255) << 8;
            }

            if (count > 2) {
               b |= data[i + 2] & 255;
            }

            out.append(ALPHABET[b >> 18 & 63]).append(ALPHABET[b >> 12 & 63]);
            if (count > 1) {
               out.append(ALPHABET[b >> 6 & 63]);
            }

            if (count > 2) {
               out.append(ALPHABET[b & 63]);
            }
         }

         return out.toString();
      }

      static byte[] decode(String text) {
         ByteArrayOutputStream out = new ByteArrayOutputStream();
         int buffer = 0;
         int bits = 0;

         for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int v;
            if (c >= 'A' && c <= 'Z') {
               v = c - 'A';
            } else if (c >= 'a' && c <= 'z') {
               v = c - 'a' + 26;
            } else if (c >= '0' && c <= '9') {
               v = c - '0' + 52;
            } else if (c != '-' && c != '+') {
               if (c != '_' && c != '/') {
                  if (c != '=' && !Character.isWhitespace(c)) {
                     return null;
                  }
                  continue;
               }

               v = 63;
            } else {
               v = 62;
            }

            buffer = buffer << 6 | v;
            bits += 6;
            if (bits >= 8) {
               bits -= 8;
               out.write(buffer >> bits & 0xFF);
            }
         }

         return out.toByteArray();
      }
   }

   public static final class Shared {
      public final String name;
      public final JsonValue modules;

      Shared(String name, JsonValue modules) {
         this.name = name;
         this.modules = modules;
      }
   }
}
