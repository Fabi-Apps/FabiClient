package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.List;

public final class HubNotes {
   private HubNotes() {
   }

   public static List<HubNotes.Entry> all() {
      HubStore store = HubStore.get();
      List<HubNotes.Entry> out = new ArrayList<>();
      synchronized (store) {
         for (HubStore.Note note : store.notes()) {
            out.add(new HubNotes.Entry(note.title, note.body, note.server, note.at));
         }

         return out;
      }
   }

   public static HubNotes.Entry pick(List<HubNotes.Entry> notes, String server, boolean sameServer) {
      HubNotes.Entry newest = null;

      for (HubNotes.Entry note : notes) {
         if (!note.title.trim().isEmpty() || !note.body.trim().isEmpty()) {
            if (sameServer && server != null && !server.isEmpty() && server.equalsIgnoreCase(note.server)) {
               return note;
            }

            if (newest == null) {
               newest = note;
            }
         }
      }

      return newest;
   }

   public static final class Entry {
      public final String title;
      public final String body;
      public final String server;
      public final long at;

      public Entry(String title, String body, String server, long at) {
         this.title = title == null ? "" : title;
         this.body = body == null ? "" : body;
         this.server = server == null ? "" : server;
         this.at = at;
      }
   }
}
