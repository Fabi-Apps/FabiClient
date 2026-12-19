package net.millida.core.menu;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.regex.Pattern;
import net.millida.core.http.HttpTransport;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

final class HostData {
   static final Pattern ID = Pattern.compile("[A-Za-z0-9_-]{1,64}");
   private final MenuApi api;
   private final Executor pool = Executors.newSingleThreadExecutor(new ThreadFactory() {
      @Override
      public Thread newThread(Runnable task) {
         Thread thread = new Thread(task, "Millida hosting panel");
         thread.setDaemon(true);
         return thread;
      }
   });
   private final Queue<Runnable> inbox = new ConcurrentLinkedQueue<>();
   String path = "";
   List<HostData.File> files = Collections.emptyList();
   boolean filesLoaded;
   List<HostData.Install> installs = Collections.emptyList();
   boolean installsLoaded;
   List<HostData.Plan> plans = Collections.emptyList();
   boolean plansLoaded;
   String error;
   boolean busy;

   HostData(MenuApi api) {
      this.api = api;
   }

   void tick() {
      Runnable next;
      while ((next = this.inbox.poll()) != null) {
         next.run();
      }
   }

   void clear() {
      this.path = "";
      this.files = Collections.emptyList();
      this.filesLoaded = false;
      this.installs = Collections.emptyList();
      this.installsLoaded = false;
      this.error = null;
   }

   void loadFiles(String server, String folder) {
      if (this.api != null && ID.matcher(server).matches()) {
         this.path = folder;
         this.filesLoaded = false;
         this.run(new Runnable() {
            @Override
            public void run() {
               HttpTransport.Reply reply = HostData.this.api.get("/hosting/servers/" + server + "/files?path=" + HostData.encode(folder));
               final List<HostData.File> list = reply != null && reply.success() ? HostData.files(reply.body()) : null;
               HostData.this.inbox.add(new Runnable() {
                  @Override
                  public void run() {
                     HostData.this.files = list == null ? Collections.emptyList() : list;
                     HostData.this.error = list == null ? MenuLang.text("host.error") : null;
                     HostData.this.filesLoaded = true;
                  }
               });
            }
         });
      }
   }

   void loadInstalls(String server) {
      if (this.api != null && ID.matcher(server).matches()) {
         this.installsLoaded = false;
         this.run(new Runnable() {
            @Override
            public void run() {
               HttpTransport.Reply reply = HostData.this.api.get("/hosting/servers/" + server + "/installs");
               final List<HostData.Install> list = reply != null && reply.success() ? HostData.installs(reply.body()) : null;
               HostData.this.inbox.add(new Runnable() {
                  @Override
                  public void run() {
                     HostData.this.installs = list == null ? Collections.emptyList() : list;
                     HostData.this.installsLoaded = true;
                  }
               });
            }
         });
      }
   }

   void loadPlans() {
      if (this.api != null && !this.plansLoaded) {
         this.run(new Runnable() {
            @Override
            public void run() {
               HttpTransport.Reply reply = HostData.this.api.get("/hosting/plans?brand=millida");
               final List<HostData.Plan> list = reply != null && reply.success() ? HostData.plans(reply.body()) : null;
               HostData.this.inbox.add(new Runnable() {
                  @Override
                  public void run() {
                     HostData.this.plans = list == null ? Collections.emptyList() : list;
                     HostData.this.plansLoaded = list != null;
                  }
               });
            }
         });
      }
   }

   void command(String server, String command, MenuApp app) {
      if (this.api != null && ID.matcher(server).matches() && !command.trim().isEmpty()) {
         this.run(
            new Runnable() {
               @Override
               public void run() {
                  final HttpTransport.Reply reply = HostData.this.api
                     .post("/hosting/servers/" + server + "/console/command", "{\"command\":\"" + Json.escape(command.trim()) + "\"}");
                  HostData.this.inbox.add(new Runnable() {
                     @Override
                     public void run() {
                        if (reply == null || !reply.success()) {
                           app.toast(MenuLang.text("host.error"));
                        }
                     }
                  });
               }
            }
         );
      }
   }

   void createFree(String kind, String plan, MenuApp app, Runnable done) {
      if (this.api != null && !this.busy) {
         this.busy = true;
         this.run(
            new Runnable() {
               @Override
               public void run() {
                  final HttpTransport.Reply reply = HostData.this.api
                     .post("/hosting/servers", "{\"playKind\":\"" + Json.escape(kind) + "\",\"planCode\":\"" + Json.escape(plan) + "\",\"brand\":\"millida\"}");
                  HostData.this.inbox.add(new Runnable() {
                     @Override
                     public void run() {
                        HostData.this.busy = false;
                        if (reply != null && reply.success()) {
                           done.run();
                        } else {
                           app.toast(MenuLang.text("host.error"));
                        }
                     }
                  });
               }
            }
         );
      }
   }

   void action(String path, String body, MenuApp app, Runnable after) {
      if (this.api != null) {
         this.run(new Runnable() {
            @Override
            public void run() {
               final HttpTransport.Reply reply = HostData.this.api.post(path, body);
               HostData.this.inbox.add(new Runnable() {
                  @Override
                  public void run() {
                     boolean good = reply != null && reply.success();
                     app.toast(MenuLang.text(good ? "host.done" : "host.error"));
                     if (good && after != null) {
                        after.run();
                     }
                  }
               });
            }
         });
      }
   }

   private void run(Runnable task) {
      try {
         this.pool.execute(new Runnable() {
            @Override
            public void run() {
               try {
                  task.run();
               } catch (RuntimeException var2) {
                  HostData.this.inbox.add(new Runnable() {
                     @Override
                     public void run() {
                        HostData.this.error = MenuLang.text("host.error");
                        HostData.this.filesLoaded = true;
                        HostData.this.installsLoaded = true;
                        HostData.this.busy = false;
                     }
                  });
               }
            }
         });
      } catch (RuntimeException var3) {
      }
   }

   static List<HostData.File> files(String body) {
      JsonValue root = Json.parse(body);
      JsonValue list = root.isArray() ? root : (root.get("entries").isArray() ? root.get("entries") : root.get("files"));
      List<HostData.File> out = new ArrayList<>();

      for (JsonValue item : list.items()) {
         String name = item.get("name").asString("");
         if (!name.isEmpty()) {
            out.add(new HostData.File(name, item.get("dir").asBoolean(false), (long)item.get("size").asDouble(0.0)));
         }
      }

      Collections.sort(out, new Comparator<HostData.File>() {
         public int compare(HostData.File a, HostData.File b) {
            return a.dir != b.dir ? (a.dir ? -1 : 1) : a.name.compareToIgnoreCase(b.name);
         }
      });
      return out;
   }

   static List<HostData.Install> installs(String body) {
      JsonValue root = Json.parse(body);
      JsonValue list = root.isArray() ? root : root.get("installs");
      List<HostData.Install> out = new ArrayList<>();

      for (JsonValue item : list.items()) {
         String name = item.get("title").asString(item.get("name").asString(item.get("slug").asString("")));
         if (!name.isEmpty()) {
            out.add(
               new HostData.Install(
                  name, item.get("kind").asString(item.get("type").asString("")), item.get("version").asString(item.get("versionNumber").asString(""))
               )
            );
         }
      }

      return out;
   }

   static List<HostData.Plan> plans(String body) {
      JsonValue root = Json.parse(body);
      JsonValue list = root.isArray() ? root : root.get("plans");
      List<HostData.Plan> out = new ArrayList<>();

      for (JsonValue item : list.items()) {
         String code = item.get("code").asString("");
         if (!code.isEmpty()) {
            HostData.Plan plan = new HostData.Plan(
               code,
               item.get("name").asString(code),
               item.get("line").asString(""),
               item.get("ramMb").asInt(0),
               item.get("maxPlayers").asInt(0),
               (long)item.get("priceKopecks").asDouble(0.0)
            );
            plan.hidden = item.get("custom").asBoolean(false) || item.get("proxyOnly").asBoolean(false);
            out.add(plan);
         }
      }

      return out;
   }

   static String encode(String value) {
      try {
         return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
      } catch (UnsupportedEncodingException var2) {
         return "";
      }
   }

   static final class File {
      final String name;
      final boolean dir;
      final long size;

      File(String name, boolean dir, long size) {
         this.name = name;
         this.dir = dir;
         this.size = size;
      }
   }

   static final class Install {
      final String name;
      final String kind;
      final String version;

      Install(String name, String kind, String version) {
         this.name = name;
         this.kind = kind;
         this.version = version;
      }
   }

   static final class Plan {
      final String code;
      final String name;
      final String line;
      final int ramMb;
      final int maxPlayers;
      final long priceKopecks;
      boolean hidden;

      Plan(String code, String name, String line, int ramMb, int maxPlayers, long priceKopecks) {
         this.code = code;
         this.name = name;
         this.line = line;
         this.ramMb = ramMb;
         this.maxPlayers = maxPlayers;
         this.priceKopecks = priceKopecks;
      }

      boolean free() {
         return "free".equals(this.line) || "free".equals(this.code) || this.priceKopecks <= 0L;
      }
   }
}
