package net.millida.core.selftest;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

final class BotShots {
   private static volatile boolean busy;

   private BotShots() {
   }

   static void poll(VisualDriver game, int width, int height) {
      if (!busy) {
         File request = new File(SelfTest.dir(), "shot.req");
         if (request.isFile()) {
            String name;
            try {
               name = new String(Files.readAllBytes(request.toPath()), StandardCharsets.UTF_8).trim();
            } catch (Exception var8) {
               return;
            }

            request.delete();
            if (name.matches("[A-Za-z0-9_.-]{1,96}\\.png")) {
               final File target = new File(new File(SelfTest.dir(), "bot"), name);
               target.getParentFile().mkdirs();
               busy = true;

               try {
                  game.shot(target, width, height, new SelfTestDriver.Shot() {
                     @Override
                     public void done(boolean ok, String error, int w, int h) {
                        try {
                           FileOutputStream out = new FileOutputStream(new File(target.getPath() + ".done"));

                           try {
                              out.write((ok ? "ok" : "fail " + error).getBytes(StandardCharsets.UTF_8));
                           } catch (Throwable var9) {
                              try {
                                 out.close();
                              } catch (Throwable var8) {
                                 var9.addSuppressed(var8);
                              }

                              throw var9;
                           }

                           out.close();
                        } catch (Exception var10) {
                        }

                        BotShots.busy = false;
                     }
                  });
               } catch (RuntimeException var7) {
                  busy = false;
               }
            }
         }
      }
   }
}
