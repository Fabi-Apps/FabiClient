package net.millida.core.duo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DuoEmotes {
   public static final String HIGH_FIVE = "DUO_HIGH_FIVE";
   private static final Map<String, DuoEmote> ALL = new LinkedHashMap<>();

   private DuoEmotes() {
   }

   private static void add(DuoEmote emote) {
      ALL.put(emote.code, emote);
   }

   public static DuoEmote byCode(String code) {
      return code == null ? null : ALL.get(code);
   }

   public static boolean isDuo(String code) {
      return byCode(code) != null;
   }

   public static List<DuoEmote> all() {
      return Collections.unmodifiableList(new ArrayList<>(ALL.values()));
   }

   static {
      add(new DuoEmote("DUO_HIGH_FIVE", "high_five", 1.0, 0.0F, 0.0F, true));
      add(new DuoEmote("DUO_HUG", "hug", 0.65, 0.0F, 0.0F, false));
      add(new DuoEmote("DUO_FIST_BUMP", "fist_bump", 0.95, 0.0F, 0.0F, false));
      add(new DuoEmote("DUO_HANDSHAKE", "handshake", 0.85, 0.0F, 0.0F, false));
      add(new DuoEmote("DUO_BOW", "bow", 1.5, 0.0F, 0.0F, false));
      add(new DuoEmote("DUO_SELFIE", "selfie", 0.7, -90.0F, 90.0F, false));
      add(new DuoEmote("DUO_DANCE", "dance", 1.1, 0.0F, 0.0F, false));
      add(new DuoEmote("DUO_WALTZ", "waltz", 0.6, 0.0F, 0.0F, false));
      add(new DuoEmote("DUO_TWIRL", "twirl", 0.7, 0.0F, 0.0F, false, 720.0F, 0.5F, 2.5F));
      add(new DuoEmote("DUO_SWORD_DUEL", "sword_duel", 2.0, 0.0F, 0.0F, false));
   }
}
