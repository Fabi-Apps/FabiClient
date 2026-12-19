package net.millida.core.menu;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import net.millida.core.http.HttpTransport;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class MenuLogin {
   private final MenuApi api;
   private final MenuHost host;
   private final MenuFeeds feeds;
   private volatile MenuLogin.State state = MenuLogin.State.IDLE;
   private volatile String code = "";
   private volatile String link = "";
   private volatile long generation;

   MenuLogin(MenuApi api, MenuHost host, MenuFeeds feeds) {
      this.api = api;
      this.host = host;
      this.feeds = feeds;
   }

   public MenuLogin.State state() {
      return this.state;
   }

   public String link() {
      return this.link;
   }

   public String code() {
      return this.code;
   }

   public synchronized void reset() {
      this.generation++;
      this.state = MenuLogin.State.IDLE;
      this.code = "";
      this.link = "";
   }

   public synchronized void start() {
      if (this.api != null && this.state != MenuLogin.State.WAITING) {
         this.state = MenuLogin.State.WAITING;
         final long mine = ++this.generation;
         Thread worker = new Thread(new Runnable() {
            @Override
            public void run() {
               MenuLogin.this.poll(mine);
            }
         }, "Millida menu login");
         worker.setDaemon(true);
         worker.start();
      }
   }

   private void poll(long mine) {
      try {
         HttpTransport.Reply init = this.api.post("/auth/launcher/init", "{\"clientName\":\"Millida Launcher\"}");
         if (init == null || !init.success()) {
            this.state = MenuLogin.State.FAILED;
            return;
         }

         JsonValue start = Json.parse(init.body());
         String device = start.get("deviceCode").asString("");
         this.code = start.get("userCode").asString("");
         String url = start.get("verifyUrl").asString("");
         long deadline = System.currentTimeMillis() + Math.max(60, start.get("expiresInSec").asInt(900)) * 1000L;
         long pause = Math.max(2, start.get("intervalSec").asInt(3)) * 1000L;
         if (device.isEmpty() || !ours(url)) {
            this.state = MenuLogin.State.FAILED;
            return;
         }

         this.link = url;
         this.host.openLink(url);

         while (System.currentTimeMillis() < deadline && mine == this.generation) {
            Thread.sleep(pause);
            HttpTransport.Reply poll = this.api.post("/auth/launcher/poll", "{\"deviceCode\":\"" + Json.escape(device) + "\"}");
            if (poll != null && poll.success()) {
               JsonValue answer = Json.parse(poll.body());
               String status = answer.get("status").asString("");
               if ("ok".equals(status)) {
                  this.api.adopt(answer.get("accessToken").asString(""));
                  this.code = "";
                  this.state = MenuLogin.State.IDLE;
                  this.feeds.accountChanged();
                  return;
               }

               if ("denied".equals(status) || "expired".equals(status)) {
                  break;
               }
            }
         }

         this.state = MenuLogin.State.FAILED;
      } catch (InterruptedException var14) {
         Thread.currentThread().interrupt();
         this.state = MenuLogin.State.FAILED;
      } catch (RuntimeException var15) {
         this.state = MenuLogin.State.FAILED;
      }
   }

   public void again(String url) {
      if (ours(url)) {
         this.host.openLink(url);
      }
   }

   static boolean ours(String url) {
      try {
         URI uri = new URI(url);
         String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
         return "https".equalsIgnoreCase(uri.getScheme()) && uri.getUserInfo() == null && (host.equals("millida.net") || host.endsWith(".millida.net"));
      } catch (RuntimeException | URISyntaxException var3) {
         return false;
      }
   }

   public static enum State {
      IDLE,
      WAITING,
      FAILED;
   }
}
