package net.millida.core.hud;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class HudSnapshot {
   public static final int UNKNOWN = Integer.MIN_VALUE;
   public boolean inWorld;
   public boolean hideGui;
   public boolean debugScreen;
   public boolean screenOpen;
   public boolean thirdPerson;
   public double x;
   public double y;
   public double z;
   public float yaw;
   public float pitch;
   public String biome;
   public int ping = Integer.MIN_VALUE;
   public String server;
   public int bossBars;
   public int toastBottom;
   public long dayTime = -1L;
   public boolean sprinting;
   public boolean sneaking;
   public boolean sleeping;
   public boolean gliding;
   public boolean canBeHurt = true;
   public float health = -1.0F;
   public int food = Integer.MIN_VALUE;
   public float saturation = -1.0F;
   public float attackStrength = -1.0F;
   public String dimension;
   public float maxHealth = -1.0F;
   public float absorption;
   public int hurtTime;
   public float hurtDir = Float.NaN;
   public double attackerX = Double.NaN;
   public double attackerZ = Double.NaN;
   public int useTicks = -1;
   public int useDuration = -1;
   public String useKind;
   public HudSnapshot.Item useItem;
   public double aimDistance = -1.0;
   public double surfaceDistance = -1.0;
   public double surfaceX = Double.NaN;
   public double surfaceY = Double.NaN;
   public double surfaceZ = Double.NaN;
   public int surfaceNormalX;
   public int surfaceNormalY;
   public int surfaceNormalZ;
   public int aimHurtTime;
   public double farX = Double.NaN;
   public double farY = Double.NaN;
   public double farZ = Double.NaN;
   public double farDistance = -1.0;
   public final HudSnapshot.Item[] armor = new HudSnapshot.Item[4];
   public HudSnapshot.Item mainHand;
   public HudSnapshot.Item offHand;
   public final List<HudSnapshot.Effect> effects = new ArrayList<>();
   public final List<HudSnapshot.Effect> iconEffects = new ArrayList<>();
   public final Map<String, Integer> inventory = new HashMap<>();
   public final HudSnapshot.Item[] storage = new HudSnapshot.Item[27];
   public final HudSnapshot.Item[] hotbar = new HudSnapshot.Item[9];
   public HudSnapshot.Food heldFood;
   public final List<HudSnapshot.Cooldown> cooldowns = new ArrayList<>();
   public final List<HudSnapshot.Tnt> tnt = new ArrayList<>();
   public Object aimEntity;
   public boolean aimPlayer;
   public HudSnapshot.Target target;
   public HudSnapshot.Target self;
   public int selectedSlot = -1;
   public HudSnapshot.Look look;
   public final List<String> packs = new ArrayList<>();
   public final Map<String, HudSnapshot.Item> kinds = new HashMap<>();
   private final boolean[] keys = new boolean[HudSnapshot.Key.values().length];
   private final String[] keyNames = new String[HudSnapshot.Key.values().length];
   private static final String[][] LEGACY_IDS = new String[][]{
      {"enderpearl", "ender_pearl"},
      {"totem", "totem_of_undying"},
      {"applegold", "golden_apple"},
      {"tippedarrow", "tipped_arrow"},
      {"spectralarrow", "spectral_arrow"},
      {"potion", "potion"},
      {"splashpotion", "splash_potion"},
      {"expbottle", "experience_bottle"},
      {"snowball", "snowball"},
      {"egg", "egg"}
   };
   public static final int LEGACY_SPLASH_BIT = 16384;

   public void surface(double x, double y, double z, int normalX, int normalY, int normalZ) {
      this.surfaceX = x;
      this.surfaceY = y;
      this.surfaceZ = z;
      this.surfaceNormalX = normalX;
      this.surfaceNormalY = normalY;
      this.surfaceNormalZ = normalZ;
   }

   public void far(double x, double y, double z, double distance) {
      this.farX = x;
      this.farY = y;
      this.farZ = z;
      this.farDistance = distance;
   }

   public void clear() {
      this.farX = Double.NaN;
      this.farY = Double.NaN;
      this.farZ = Double.NaN;
      this.farDistance = -1.0;
      this.inWorld = false;
      this.hideGui = false;
      this.debugScreen = false;
      this.screenOpen = false;
      this.thirdPerson = false;
      this.x = 0.0;
      this.y = 0.0;
      this.z = 0.0;
      this.yaw = 0.0F;
      this.pitch = 0.0F;
      this.biome = null;
      this.ping = Integer.MIN_VALUE;
      this.server = null;
      this.bossBars = 0;
      this.toastBottom = 0;
      this.dayTime = -1L;
      this.sprinting = false;
      this.sneaking = false;
      this.sleeping = false;
      this.gliding = false;
      this.health = -1.0F;
      this.food = Integer.MIN_VALUE;
      this.saturation = -1.0F;
      this.attackStrength = -1.0F;
      this.dimension = null;
      this.maxHealth = -1.0F;
      this.absorption = 0.0F;
      this.hurtTime = 0;
      this.hurtDir = Float.NaN;
      this.attackerX = Double.NaN;
      this.attackerZ = Double.NaN;
      this.useTicks = -1;
      this.useDuration = -1;
      this.useKind = null;
      this.useItem = null;
      this.aimDistance = -1.0;
      this.surfaceDistance = -1.0;
      this.surfaceX = Double.NaN;
      this.surfaceY = Double.NaN;
      this.surfaceZ = Double.NaN;
      this.surfaceNormalX = 0;
      this.surfaceNormalY = 0;
      this.surfaceNormalZ = 0;
      this.aimHurtTime = 0;

      for (int i = 0; i < this.armor.length; i++) {
         this.armor[i] = null;
      }

      this.mainHand = null;
      this.offHand = null;
      this.effects.clear();
      this.iconEffects.clear();
      this.inventory.clear();

      for (int i = 0; i < this.storage.length; i++) {
         this.storage[i] = null;
      }

      for (int i = 0; i < this.hotbar.length; i++) {
         this.hotbar[i] = null;
      }

      this.heldFood = null;
      this.cooldowns.clear();
      this.tnt.clear();
      this.aimEntity = null;
      this.aimPlayer = false;
      this.target = null;
      this.self = null;
      this.selectedSlot = -1;
      this.look = null;
      this.packs.clear();
      this.kinds.clear();

      for (int i = 0; i < this.keys.length; i++) {
         this.keys[i] = false;
      }
   }

   public void key(HudSnapshot.Key key, boolean down) {
      this.keys[key.ordinal()] = down;
   }

   public boolean key(HudSnapshot.Key key) {
      return this.keys[key.ordinal()];
   }

   public void keyName(HudSnapshot.Key key, String name) {
      this.keyNames[key.ordinal()] = name != null && !name.trim().isEmpty() ? name.trim() : null;
   }

   public String keyName(HudSnapshot.Key key) {
      return this.keyNames[key.ordinal()];
   }

   public void count(String descriptionId, int amount) {
      if (amount > 0) {
         String id = itemId(descriptionId);
         Integer known = this.inventory.get(id);
         this.inventory.put(id, (known == null ? 0 : known) + amount);
      }
   }

   public void kind(HudSnapshot.Item item) {
      if (item != null && !item.id.isEmpty() && !this.kinds.containsKey(item.id)) {
         this.kinds.put(item.id, item);
      }
   }

   public int counted(String id) {
      Integer known = this.inventory.get(id);
      return known == null ? 0 : known;
   }

   public List<HudSnapshot.Effect> effects() {
      return Collections.unmodifiableList(this.effects);
   }

   public static String effectId(String descriptionId) {
      if (descriptionId == null) {
         return "";
      } else {
         String id = descriptionId.trim();

         for (String prefix : new String[]{"effect.minecraft.", "effect.", "potion."}) {
            if (id.startsWith(prefix)) {
               id = id.substring(prefix.length());
               break;
            }
         }

         return Effects.canonical(id);
      }
   }

   public static String legacyItemId(String descriptionId, int metadata) {
      String id = itemId(descriptionId);
      return "potion".equals(id) && (metadata & 16384) != 0 ? "splash_potion" : id;
   }

   public static String itemId(String descriptionId) {
      if (descriptionId == null) {
         return "";
      } else {
         String id = descriptionId.trim();

         for (String prefix : new String[]{"item.minecraft.", "block.minecraft.", "item.", "tile."}) {
            if (id.startsWith(prefix)) {
               id = id.substring(prefix.length());
               break;
            }
         }

         if (id.endsWith(".name")) {
            id = id.substring(0, id.length() - ".name".length());
         }

         String flat = id.replace("_", "").toLowerCase(Locale.ROOT);

         for (String[] legacy : LEGACY_IDS) {
            if (legacy[0].equals(flat)) {
               return legacy[1];
            }
         }

         return id.toLowerCase(Locale.ROOT);
      }
   }

   public static final class Cooldown {
      public final String id;
      public final String name;
      public final Object stack;
      public final float fraction;

      public Cooldown(Object stack, String descriptionId, String name, float fraction) {
         this.stack = stack;
         this.id = HudSnapshot.itemId(descriptionId);
         this.name = name == null ? "" : name;
         this.fraction = Math.max(0.0F, Math.min(1.0F, fraction));
      }
   }

   public static final class Effect {
      public final String name;
      public final String id;
      public final int amplifier;
      public final int duration;
      public final boolean harmful;

      public Effect(String name, int amplifier, int duration, boolean harmful) {
         this(name, "", amplifier, duration, harmful);
      }

      public Effect(String name, String descriptionId, int amplifier, int duration, boolean harmful) {
         this.name = name == null ? "" : name;
         this.id = HudSnapshot.effectId(descriptionId);
         this.amplifier = Math.max(0, amplifier);
         this.duration = duration;
         this.harmful = harmful || Effects.harmful(this.id);
      }
   }

   public static final class Food {
      public final int nutrition;
      public final float saturation;

      public Food(int nutrition, float saturation) {
         this.nutrition = Math.max(0, nutrition);
         this.saturation = Math.max(0.0F, saturation);
      }
   }

   public static final class Item {
      public final Object stack;
      public final String id;
      public final String name;
      public final int count;
      public final int damage;
      public final int maxDamage;
      public String rarity = "";
      public boolean enchanted;
      public final List<HudSnapshot.Effect> effects = new ArrayList<>(0);

      public Item(Object stack, String descriptionId, String name, int count, int damage, int maxDamage) {
         this.stack = stack;
         this.id = HudSnapshot.itemId(descriptionId);
         this.name = name == null ? "" : name;
         this.count = count;
         this.damage = damage;
         this.maxDamage = maxDamage;
      }

      public boolean damageable() {
         return this.maxDamage > 0;
      }

      public int durability() {
         return Math.max(0, this.maxDamage - this.damage);
      }
   }

   public static enum Key {
      FORWARD,
      BACK,
      LEFT,
      RIGHT,
      JUMP,
      SNEAK,
      SPRINT,
      ATTACK,
      USE;
   }

   public static final class Look {
      public final String name;
      public final Object stack;
      public final boolean living;
      public final float health;
      public final float maxHealth;

      public Look(String name, Object stack, boolean living, float health, float maxHealth) {
         this.name = name == null ? "" : name;
         this.stack = stack;
         this.living = living;
         this.health = Math.max(0.0F, health);
         this.maxHealth = Math.max(1.0F, maxHealth);
      }
   }

   public static final class Target {
      public final String name;
      public final float health;
      public final float maxHealth;
      public final boolean player;
      public final Object skin;
      public final boolean visible;
      public final HudSnapshot.Item held;
      public final HudSnapshot.Item[] armor = new HudSnapshot.Item[4];
      public final int id;
      public final Object entity;
      public double x = Double.NaN;
      public double y = Double.NaN;
      public double z = Double.NaN;
      public float height;
      public String useKind;
      public int useTicks = -1;
      public int useDuration = -1;
      public HudSnapshot.Item using;
      public String belowName;
      public final List<String> healthTexts = new ArrayList<>(2);
      private float shown = Float.NaN;

      public float shownHealth() {
         if (Float.isNaN(this.shown)) {
            float hinted = HealthHints.pick(this.belowName, this.healthTexts);
            this.shown = hinted >= 0.0F ? hinted : this.health;
         }

         return this.shown;
      }

      public float shownMaxHealth() {
         return Math.max(this.maxHealth, this.shownHealth());
      }

      public Target(String name, float health, float maxHealth, boolean player, Object skin, boolean visible) {
         this(name, health, maxHealth, player, skin, visible, null, null);
      }

      public Target(String name, float health, float maxHealth, boolean player, Object skin, boolean visible, HudSnapshot.Item held, HudSnapshot.Item[] armor) {
         this(name, health, maxHealth, player, skin, visible, held, armor, -1, null);
      }

      public Target(
         String name,
         float health,
         float maxHealth,
         boolean player,
         Object skin,
         boolean visible,
         HudSnapshot.Item held,
         HudSnapshot.Item[] armor,
         int id,
         Object entity
      ) {
         this.id = id;
         this.entity = entity;
         this.held = held;

         for (int i = 0; armor != null && i < armor.length && i < this.armor.length; i++) {
            this.armor[i] = armor[i];
         }

         this.name = name == null ? "" : name;
         this.health = Math.max(0.0F, health);
         this.maxHealth = Math.max(1.0F, maxHealth);
         this.player = player;
         this.skin = skin;
         this.visible = visible;
      }

      public HudSnapshot.Target at(double x, double y, double z, float height) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.height = height;
         return this;
      }

      public boolean placed() {
         return !Double.isNaN(this.x);
      }

      public HudSnapshot.Target using(String kind, int ticks, int duration, HudSnapshot.Item item) {
         this.useKind = kind;
         this.useTicks = ticks;
         this.useDuration = duration;
         this.using = item;
         return this;
      }
   }

   public static final class Tnt {
      public final double distance;
      public final int fuse;

      public Tnt(double distance, int fuse) {
         this.distance = distance;
         this.fuse = Math.max(0, fuse);
      }
   }
}
