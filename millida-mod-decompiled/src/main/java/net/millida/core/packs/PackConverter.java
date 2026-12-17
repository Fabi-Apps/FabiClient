/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.packs;

import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import javax.imageio.ImageIO;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class PackConverter {
    public static final int FLATTENING = 4;
    static final int MAX_ENTRY = 0x4000000;
    static final long MAX_UNPACKED = 0x40000000L;
    static final long MAX_PIXELS = 0x4000000L;
    private static final ThreadLocal<long[]> BUDGET;
    private static final String TEX = "assets/minecraft/textures/";
    static final Map<String, String> BLOCKS;
    static final Map<String, String> ITEMS;
    static final Map<String, String> OTHER;
    private static final String[] COLOURS;
    private static final String[] WOODS;

    private static boolean spend(int bytes) {
        long[] left = BUDGET.get();
        if (left == null) {
            return true;
        }
        left[0] = left[0] - (long)bytes;
        return left[0] >= 0L;
    }

    private PackConverter() {
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static int format(File zip) {
        try (ZipFile file = new ZipFile(zip);){
            String root = PackConverter.root(file);
            if (root == null) {
                int n = -1;
                return n;
            }
            ZipEntry meta = file.getEntry(root + "pack.mcmeta");
            JsonValue pack = Json.parse(PackConverter.text(PackConverter.read(file, meta))).get("pack");
            int n = pack.get("pack_format").asInt(-1);
            return n;
        }
        catch (IOException | RuntimeException unreadable) {
            return -1;
        }
    }

    public static boolean old(File zip) {
        int format = PackConverter.format(zip);
        return format >= 1 && format < 4;
    }

    public static Result convert(File source, File target, int format) throws IOException {
        int textures = 0;
        int dropped = 0;
        BUDGET.set(new long[]{0x40000000L});
        File part = new File(target.getAbsoluteFile().getParentFile(), target.getName() + ".part");
        try (ZipFile in = new ZipFile(source);
             ZipOutputStream out = new ZipOutputStream(new FileOutputStream(part));){
            String root = PackConverter.root(in);
            if (root == null) {
                throw new IOException("no pack.mcmeta");
            }
            HashSet<String> written = new HashSet<String>();
            Enumeration<? extends ZipEntry> entries = in.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (entry.isDirectory() || !entry.getName().startsWith(root)) continue;
                String path = entry.getName().substring(root.length());
                if (path.equals("pack.mcmeta")) {
                    PackConverter.put(out, written, "pack.mcmeta", PackConverter.meta(PackConverter.read(in, entry), format));
                    continue;
                }
                Map<String, byte[]> made = PackConverter.convertEntry(path, in, entry);
                if (made == null) {
                    ++dropped;
                    continue;
                }
                for (Map.Entry<String, byte[]> each : made.entrySet()) {
                    if (!PackConverter.put(out, written, each.getKey(), each.getValue()) || !each.getKey().endsWith(".png")) continue;
                    ++textures;
                }
            }
        }
        catch (IOException | OutOfMemoryError | RuntimeException failed) {
            part.delete();
            throw failed instanceof IOException ? (IOException)failed : new IOException(failed);
        }
        finally {
            BUDGET.remove();
        }
        if (target.exists() && !target.delete()) {
            part.delete();
            throw new IOException("target busy");
        }
        if (!part.renameTo(target)) {
            part.delete();
            throw new IOException("cannot place");
        }
        return new Result(target, textures, dropped);
    }

    static String root(ZipFile file) {
        String best = null;
        Enumeration<? extends ZipEntry> entries = file.entries();
        while (entries.hasMoreElements()) {
            String prefix;
            String name = entries.nextElement().getName();
            if (!name.endsWith("pack.mcmeta") || name.contains("__MACOSX") || !(prefix = name.substring(0, name.length() - "pack.mcmeta".length())).isEmpty() && !prefix.endsWith("/") || best != null && prefix.length() >= best.length()) continue;
            best = prefix;
        }
        return best;
    }

    static Map<String, byte[]> convertEntry(String path, ZipFile in, ZipEntry entry) throws IOException {
        String name;
        LinkedHashMap<String, byte[]> out = new LinkedHashMap<String, byte[]>();
        String lower = path.toLowerCase(Locale.ROOT);
        if (lower.startsWith("__macosx") || lower.endsWith(".ds_store") || lower.endsWith("thumbs.db")) {
            return null;
        }
        if (path.equals("pack.png")) {
            out.put(path, PackConverter.read(in, entry));
            return out;
        }
        if (!path.startsWith("assets/")) {
            return null;
        }
        if (!path.startsWith("assets/minecraft/")) {
            out.put(path, PackConverter.read(in, entry));
            return out;
        }
        String inside = path.substring("assets/minecraft/".length());
        if (inside.startsWith("models/") || inside.startsWith("blockstates/") || inside.startsWith("mcpatcher/") || inside.startsWith("optifine/") || inside.startsWith("lang/") || inside.startsWith("shaders/") || inside.startsWith("font/") && inside.endsWith(".json") || inside.equals("sounds.json")) {
            return null;
        }
        if (!path.startsWith(TEX)) {
            out.put(path, PackConverter.read(in, entry));
            return out;
        }
        String tex = path.substring(TEX.length());
        boolean meta = tex.endsWith(".png.mcmeta");
        String string = meta ? tex.substring(0, tex.length() - ".png.mcmeta".length()) : (name = tex.endsWith(".png") ? tex.substring(0, tex.length() - 4) : null);
        if (name == null) {
            out.put(path, PackConverter.read(in, entry));
            return out;
        }
        if (!meta && name.equals("gui/icons")) {
            return PackConverter.icons(PackConverter.read(in, entry));
        }
        if (!meta && name.equals("gui/widgets")) {
            return PackConverter.widgets(PackConverter.read(in, entry));
        }
        if (!meta && name.equals("particle/particles")) {
            return PackConverter.particles(PackConverter.read(in, entry));
        }
        if (!meta && name.equals("environment/moon_phases")) {
            return PackConverter.moons(PackConverter.read(in, entry));
        }
        if (name.substring(name.lastIndexOf(47) + 1).startsWith("._")) {
            return null;
        }
        List<String> targets = PackConverter.rename(name);
        if (targets.isEmpty()) {
            return null;
        }
        byte[] data = PackConverter.read(in, entry);
        for (String target : targets) {
            out.put(TEX + target + (meta ? ".png.mcmeta" : ".png"), data);
        }
        return out;
    }

    static List<String> rename(String name) {
        String now;
        ArrayList<String> out = new ArrayList<String>();
        if (name.startsWith("blocks/") && name.indexOf(47, 7) < 0) {
            String now2;
            String old = name.substring(7);
            String string = now2 = BLOCKS.containsKey(old) ? BLOCKS.get(old) : old;
            if (now2 != null) {
                for (String each : now2.split(",")) {
                    out.add(each.startsWith("gui/") ? each : "block/" + each);
                }
            }
            return out;
        }
        if (name.startsWith("items/") && name.indexOf(47, 6) < 0) {
            String now3;
            String old = name.substring(6);
            String string = now3 = ITEMS.containsKey(old) ? ITEMS.get(old) : old;
            if (now3 != null) {
                for (String each : now3.split(",")) {
                    out.add(each.startsWith("gui/") ? each : "item/" + each);
                }
            }
            return out;
        }
        if (name.startsWith("models/armor/")) {
            String now4 = PackConverter.armour(name.substring("models/armor/".length()));
            if (now4 != null) {
                out.add(now4);
            }
            return out;
        }
        String string = now = OTHER.containsKey(name) ? OTHER.get(name) : name;
        if (now != null) {
            for (String each : now.split(",")) {
                out.add(each);
            }
        }
        return out;
    }

    static String armour(String old) {
        String material;
        Matcher m = Pattern.compile("^([a-z]+)_layer_([12])(_overlay)?$").matcher(old);
        if (!m.matches()) {
            return null;
        }
        String string = material = m.group(1).equals("gold") ? "gold" : m.group(1);
        if (!material.matches("leather|chainmail|iron|gold|diamond")) {
            return null;
        }
        String layer = m.group(2).equals("1") ? "humanoid" : "humanoid_leggings";
        return "entity/equipment/" + layer + "/" + material + (m.group(3) == null ? "" : "_overlay");
    }

    static Map<String, byte[]> icons(byte[] png) throws IOException {
        String[][] hearts;
        BufferedImage sheet = PackConverter.image(png);
        LinkedHashMap<String, byte[]> out = new LinkedHashMap<String, byte[]>();
        if (sheet == null) {
            return out;
        }
        double k = (double)sheet.getWidth() / 256.0;
        String hud = "assets/minecraft/textures/gui/sprites/hud/";
        PackConverter.cut(out, sheet, k, 0, 0, 15, 15, hud + "crosshair.png");
        for (String[] heart : hearts = new String[][]{{"container", "16", "0"}, {"container_blinking", "25", "0"}, {"full", "52", "0"}, {"half", "61", "0"}, {"full_blinking", "70", "0"}, {"half_blinking", "79", "0"}, {"poisoned_full", "88", "0"}, {"poisoned_half", "97", "0"}, {"poisoned_full_blinking", "106", "0"}, {"poisoned_half_blinking", "115", "0"}, {"withered_full", "124", "0"}, {"withered_half", "133", "0"}, {"withered_full_blinking", "142", "0"}, {"withered_half_blinking", "151", "0"}, {"absorbing_full", "160", "0"}, {"absorbing_half", "169", "0"}, {"container_hardcore", "16", "45"}, {"container_hardcore_blinking", "25", "45"}, {"hardcore_full", "52", "45"}, {"hardcore_half", "61", "45"}, {"hardcore_full_blinking", "70", "45"}, {"hardcore_half_blinking", "79", "45"}, {"poisoned_hardcore_full", "88", "45"}, {"poisoned_hardcore_half", "97", "45"}, {"poisoned_hardcore_full_blinking", "106", "45"}, {"poisoned_hardcore_half_blinking", "115", "45"}, {"withered_hardcore_full", "124", "45"}, {"withered_hardcore_half", "133", "45"}, {"withered_hardcore_full_blinking", "142", "45"}, {"withered_hardcore_half_blinking", "151", "45"}, {"absorbing_hardcore_full", "160", "45"}, {"absorbing_hardcore_half", "169", "45"}}) {
            PackConverter.cut(out, sheet, k, Integer.parseInt(heart[1]), Integer.parseInt(heart[2]), 9, 9, hud + "heart/" + heart[0] + ".png");
        }
        PackConverter.cut(out, sheet, k, 16, 9, 9, 9, hud + "armor_empty.png");
        PackConverter.cut(out, sheet, k, 25, 9, 9, 9, hud + "armor_half.png");
        PackConverter.cut(out, sheet, k, 34, 9, 9, 9, hud + "armor_full.png");
        PackConverter.cut(out, sheet, k, 16, 18, 9, 9, hud + "air.png");
        PackConverter.cut(out, sheet, k, 25, 18, 9, 9, hud + "air_bursting.png");
        PackConverter.cut(out, sheet, k, 16, 27, 9, 9, hud + "food_empty.png");
        PackConverter.cut(out, sheet, k, 133, 27, 9, 9, hud + "food_empty_hunger.png");
        PackConverter.cut(out, sheet, k, 52, 27, 9, 9, hud + "food_full.png");
        PackConverter.cut(out, sheet, k, 61, 27, 9, 9, hud + "food_half.png");
        PackConverter.cut(out, sheet, k, 88, 27, 9, 9, hud + "food_full_hunger.png");
        PackConverter.cut(out, sheet, k, 97, 27, 9, 9, hud + "food_half_hunger.png");
        PackConverter.cut(out, sheet, k, 0, 64, 182, 5, hud + "experience_bar_background.png");
        PackConverter.cut(out, sheet, k, 0, 69, 182, 5, hud + "experience_bar_progress.png");
        PackConverter.cut(out, sheet, k, 0, 84, 182, 5, hud + "jump_bar_background.png");
        PackConverter.cut(out, sheet, k, 0, 89, 182, 5, hud + "jump_bar_progress.png");
        return out;
    }

    static Map<String, byte[]> widgets(byte[] png) throws IOException {
        BufferedImage sheet = PackConverter.image(png);
        LinkedHashMap<String, byte[]> out = new LinkedHashMap<String, byte[]>();
        if (sheet == null) {
            return out;
        }
        double k = (double)sheet.getWidth() / 256.0;
        String sprites = "assets/minecraft/textures/gui/sprites/";
        PackConverter.cut(out, sheet, k, 0, 0, 182, 22, sprites + "hud/hotbar.png");
        PackConverter.cut(out, sheet, k, 0, 22, 24, 23, sprites + "hud/hotbar_selection.png");
        String button = "{\"gui\":{\"scaling\":{\"type\":\"nine_slice\",\"width\":200,\"height\":20,\"border\":3}}}";
        PackConverter.cut(out, sheet, k, 0, 46, 200, 20, sprites + "widget/button_disabled.png");
        PackConverter.cut(out, sheet, k, 0, 66, 200, 20, sprites + "widget/button.png");
        PackConverter.cut(out, sheet, k, 0, 86, 200, 20, sprites + "widget/button_highlighted.png");
        for (String name : new String[]{"button_disabled", "button", "button_highlighted"}) {
            out.put(sprites + "widget/" + name + ".png.mcmeta", button.getBytes("UTF-8"));
        }
        return out;
    }

    static Map<String, byte[]> particles(byte[] png) throws IOException {
        BufferedImage sheet = PackConverter.image(png);
        LinkedHashMap<String, byte[]> out = new LinkedHashMap<String, byte[]>();
        if (sheet == null) {
            return out;
        }
        double k = (double)sheet.getWidth() / 128.0;
        String dir = "assets/minecraft/textures/particle/";
        for (int i = 0; i < 8; ++i) {
            PackConverter.cut(out, sheet, k, i * 8, 0, 8, 8, dir + "generic_" + i + ".png");
        }
        PackConverter.cut(out, sheet, k, 8, 32, 8, 8, dir + "critical_hit.png");
        PackConverter.cut(out, sheet, k, 8, 32, 8, 8, dir + "enchanted_hit.png");
        return out;
    }

    static Map<String, byte[]> moons(byte[] png) throws IOException {
        BufferedImage sheet = PackConverter.image(png);
        LinkedHashMap<String, byte[]> out = new LinkedHashMap<String, byte[]>();
        if (sheet == null) {
            return out;
        }
        String[] phases = new String[]{"full_moon", "waning_gibbous", "third_quarter", "waning_crescent", "new_moon", "waxing_crescent", "first_quarter", "waxing_gibbous"};
        int w = sheet.getWidth() / 4;
        int h = sheet.getHeight() / 2;
        for (int i = 0; i < 8; ++i) {
            PackConverter.cut(out, sheet, 1.0, i % 4 * w, i / 4 * h, w, h, "assets/minecraft/textures/environment/celestial/moon/" + phases[i] + ".png");
        }
        return out;
    }

    private static void cut(Map<String, byte[]> out, BufferedImage sheet, double k, int x, int y, int w, int h, String path) throws IOException {
        int sx = (int)Math.round((double)x * k);
        int sy = (int)Math.round((double)y * k);
        int sw = Math.max(1, (int)Math.round((double)w * k));
        int sh = Math.max(1, (int)Math.round((double)h * k));
        if (sx + sw > sheet.getWidth() || sy + sh > sheet.getHeight()) {
            return;
        }
        BufferedImage part = new BufferedImage(sw, sh, 2);
        int[] pixels = sheet.getRGB(sx, sy, sw, sh, null, 0, sw);
        part.setRGB(0, 0, sw, sh, pixels, 0, sw);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write((RenderedImage)part, "png", bytes);
        out.put(path, bytes.toByteArray());
    }

    private static BufferedImage image(byte[] png) throws IOException {
        if (PackConverter.pixels(png) > 0x4000000L) {
            throw new IOException("picture too big");
        }
        BufferedImage read = ImageIO.read(new ByteArrayInputStream(png));
        if (read == null || read.getWidth() < 16) {
            return null;
        }
        if (read.getType() == 2) {
            return read;
        }
        BufferedImage argb = new BufferedImage(read.getWidth(), read.getHeight(), 2);
        argb.getGraphics().drawImage(read, 0, 0, null);
        return argb;
    }

    static long pixels(byte[] png) {
        if (png == null || png.length < 24 || png[12] != 73 || png[13] != 72 || png[14] != 68 || png[15] != 82) {
            return 0L;
        }
        long width = ((long)png[16] & 0xFFL) << 24 | (long)((png[17] & 0xFF) << 16) | (long)((png[18] & 0xFF) << 8) | (long)(png[19] & 0xFF);
        long height = ((long)png[20] & 0xFFL) << 24 | (long)((png[21] & 0xFF) << 16) | (long)((png[22] & 0xFF) << 8) | (long)(png[23] & 0xFF);
        return width * height;
    }

    static byte[] meta(byte[] old, int format) throws IOException {
        String description = "\"\"";
        try {
            JsonValue value = Json.parse(PackConverter.text(old)).get("pack").get("description");
            if (!value.isNull()) {
                description = value.toJson();
            }
        }
        catch (RuntimeException broken) {
            description = "\"\"";
        }
        String json = "{\"pack\":{\"description\":" + description + ",\"pack_format\":" + format + ",\"min_format\":" + format + ",\"max_format\":" + format + "}}";
        return json.getBytes("UTF-8");
    }

    private static String text(byte[] data) throws IOException {
        String text = new String(data, "UTF-8");
        return text.startsWith("\ufeff") ? text.substring(1) : text;
    }

    private static byte[] read(ZipFile file, ZipEntry entry) throws IOException {
        if (entry == null) {
            throw new IOException("missing");
        }
        try (InputStream in = file.getInputStream(entry);){
            int n;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[32768];
            while ((n = in.read(buffer)) != -1) {
                if (out.size() + n > 0x4000000 || !PackConverter.spend(n)) {
                    throw new IOException("pack too big");
                }
                out.write(buffer, 0, n);
            }
            byte[] byArray = out.toByteArray();
            return byArray;
        }
    }

    private static boolean put(ZipOutputStream out, Set<String> written, String path, byte[] data) throws IOException {
        if (!written.add(path)) {
            return false;
        }
        out.putNextEntry(new ZipEntry(path));
        out.write(data);
        out.closeEntry();
        return true;
    }

    private static String colour(String old) {
        return old.equals("silver") ? "light_gray" : old;
    }

    private static String wood(String old) {
        return old.equals("big_oak") || old.equals("roofed_oak") ? "dark_oak" : old;
    }

    private static void pairs(Map<String, String> map, String ... pairs) {
        for (int i = 0; i < pairs.length; i += 2) {
            map.put(pairs[i], pairs[i + 1]);
        }
    }

    static {
        int i;
        BUDGET = new ThreadLocal();
        BLOCKS = new HashMap<String, String>();
        ITEMS = new HashMap<String, String>();
        OTHER = new HashMap<String, String>();
        COLOURS = new String[]{"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "silver", "cyan", "purple", "blue", "brown", "green", "red", "black"};
        WOODS = new String[]{"oak", "spruce", "birch", "jungle", "acacia", "big_oak"};
        for (String c : COLOURS) {
            BLOCKS.put("wool_colored_" + c, PackConverter.colour(c) + "_wool");
            BLOCKS.put("glass_" + c, PackConverter.colour(c) + "_stained_glass");
            BLOCKS.put("glass_pane_top_" + c, PackConverter.colour(c) + "_stained_glass_pane_top");
            BLOCKS.put("hardened_clay_stained_" + c, PackConverter.colour(c) + "_terracotta");
            ITEMS.put("dye_powder_" + c, PackConverter.colour(c) + "_dye");
        }
        for (String w : WOODS) {
            BLOCKS.put("planks_" + w, PackConverter.wood(w) + "_planks");
            BLOCKS.put("log_" + w, PackConverter.wood(w) + "_log");
            BLOCKS.put("log_" + w + "_top", PackConverter.wood(w) + "_log_top");
            BLOCKS.put("leaves_" + w, PackConverter.wood(w) + "_leaves");
            BLOCKS.put("leaves_" + w + "_opaque", null);
            BLOCKS.put("sapling_" + w, PackConverter.wood(w) + "_sapling");
        }
        BLOCKS.put("sapling_roofed_oak", "dark_oak_sapling");
        for (String w : new String[]{"spruce", "birch", "jungle", "acacia", "dark_oak"}) {
            BLOCKS.put("door_" + w + "_upper", w + "_door_top");
            BLOCKS.put("door_" + w + "_lower", w + "_door_bottom");
            ITEMS.put("door_" + w, w + "_door");
        }
        for (i = 0; i < 8; ++i) {
            BLOCKS.put("wheat_stage_" + i, "wheat_stage" + i);
        }
        for (i = 0; i < 4; ++i) {
            BLOCKS.put("potatoes_stage_" + i, "potatoes_stage" + i);
            BLOCKS.put("carrots_stage_" + i, "carrots_stage" + i);
        }
        for (i = 0; i < 3; ++i) {
            BLOCKS.put("cocoa_stage_" + i, "cocoa_stage" + i);
            BLOCKS.put("nether_wart_stage_" + i, "nether_wart_stage" + i);
        }
        for (i = 0; i < 4; ++i) {
            BLOCKS.put("beetroots_stage_" + i, "beetroots_stage" + i);
        }
        BLOCKS.put("planks_dark_oak", "dark_oak_planks");
        BLOCKS.put("red_nether_brick", "red_nether_bricks");
        BLOCKS.put("end_bricks", "end_stone_bricks");
        ITEMS.put("door_oak", "oak_door");
        ITEMS.put("armorstand", "armor_stand");
        ITEMS.put("fish_clownfish", "tropical_fish");
        for (i = 0; i < 16; ++i) {
            BLOCKS.put("clayHardenedStained_" + i, PackConverter.colour(COLOURS[i]) + "_terracotta");
        }
        PackConverter.pairs(BLOCKS, "stonebrick", "stone_bricks", "stonebrick_carved", "chiseled_stone_bricks", "stonebrick_mossy", "mossy_stone_bricks", "stonebrick_cracked", "cracked_stone_bricks", "grass_top", "grass_block_top", "grass_side", "grass_block_side", "grass_side_overlay", "grass_block_side_overlay", "grass_side_snowed", "grass_block_snow", "cobblestone_mossy", "mossy_cobblestone", "stone_slab_top", "smooth_stone", "stone_slab_side", "smooth_stone_slab_side", "quartz_ore", "nether_quartz_ore", "sandstone_carved", "chiseled_sandstone", "sandstone_normal", "sandstone", "sandstone_smooth", "cut_sandstone", "trapdoor", "oak_trapdoor", "redstone_lamp_off", "redstone_lamp", "pumpkin_face_on", "jack_o_lantern", "pumpkin_face_off", "carved_pumpkin", "furnace_front_off", "furnace_front", "dirt_podzol_top", "podzol_top", "dirt_podzol_side", "podzol_side", "brick", "bricks", "torch_on", "torch", "stone_granite", "granite", "stone_granite_smooth", "polished_granite", "stone_diorite", "diorite", "stone_diorite_smooth", "polished_diorite", "stone_andesite", "andesite", "stone_andesite_smooth", "polished_andesite", "redstone_torch_on", "redstone_torch", "nether_brick", "nether_bricks", "ice_packed", "packed_ice", "dropper_front_horizontal", "dropper_front", "dispenser_front_horizontal", "dispenser_front", "door_wood_upper", "oak_door_top", "door_wood_lower", "oak_door_bottom", "door_iron_upper", "iron_door_top", "door_iron_lower", "iron_door_bottom", "repeater_off", "repeater", "comparator_off", "comparator", "mushroom_block_skin_stem", "mushroom_stem", "mushroom_block_skin_red", "red_mushroom_block", "mushroom_block_skin_brown", "brown_mushroom_block", "itemframe_background", "item_frame", "trip_wire_source", "tripwire_hook", "trip_wire", "tripwire", "quartz_block_chiseled", "chiseled_quartz_block", "quartz_block_chiseled_top", "chiseled_quartz_block_top", "quartz_block_lines", "quartz_pillar", "quartz_block_lines_top", "quartz_pillar_top", "piston_top_normal", "piston_top", "mushroom_red", "red_mushroom", "mushroom_brown", "brown_mushroom", "melon_stem_disconnected", "melon_stem", "melon_stem_connected", "attached_melon_stem", "pumpkin_stem_disconnected", "pumpkin_stem", "pumpkin_stem_connected", "attached_pumpkin_stem", "endframe_top", "end_portal_frame_top", "endframe_side", "end_portal_frame_side", "endframe_eye", "end_portal_frame_eye", "web", "cobweb", "waterlily", "lily_pad", "rail_normal", "rail", "rail_normal_turned", "rail_corner", "rail_golden", "powered_rail", "rail_golden_powered", "powered_rail_on", "rail_detector", "detector_rail", "rail_detector_powered", "detector_rail_on", "rail_activator", "activator_rail", "rail_activator_powered", "activator_rail_on", "flower_dandelion", "dandelion", "flower_rose", "poppy", "flower_blue_orchid", "blue_orchid", "flower_allium", "allium", "flower_houstonia", "azure_bluet", "flower_tulip_red", "red_tulip", "flower_tulip_orange", "orange_tulip", "flower_tulip_white", "white_tulip", "flower_tulip_pink", "pink_tulip", "flower_oxeye_daisy", "oxeye_daisy", "flower_paeonia", null, "double_plant_sunflower_top", "sunflower_top", "double_plant_sunflower_bottom", "sunflower_bottom", "double_plant_sunflower_front", "sunflower_front", "double_plant_sunflower_back", "sunflower_back", "double_plant_paeonia_top", "peony_top", "double_plant_paeonia_bottom", "peony_bottom", "double_plant_rose_top", "rose_bush_top", "double_plant_rose_bottom", "rose_bush_bottom", "double_plant_syringa_top", "lilac_top", "double_plant_syringa_bottom", "lilac_bottom", "double_plant_grass_top", "tall_grass_top", "double_plant_grass_bottom", "tall_grass_bottom", "double_plant_fern_top", "large_fern_top", "double_plant_fern_bottom", "large_fern_bottom", "anvil_top_damaged_0", "anvil_top", "anvil_top_damaged_1", "chipped_anvil_top", "anvil_top_damaged_2", "damaged_anvil_top", "anvil_base", "anvil", "tallgrass", "short_grass", "deadbush", "dead_bush", "sponge_wet", "wet_sponge", "bed_head_top", null, "bed_head_side", null, "bed_head_end", null, "bed_feet_top", null, "bed_feet_side", null, "bed_feet_end", null, "farmland_dry", "farmland", "farmland_wet", "farmland_moist", "slime", "slime_block", "red_sandstone_normal", "red_sandstone", "red_sandstone_carved", "chiseled_red_sandstone", "red_sandstone_smooth", "cut_red_sandstone", "hardened_clay", "terracotta", "clayHardened", "terracotta", "reeds", "sugar_cane", "mob_spawner", "spawner", "noteblock", "note_block", "prismarine_rough", "prismarine", "prismarine_dark", "dark_prismarine", "portal", "nether_portal", "redstone_dust_line", "redstone_dust_line0,redstone_dust_line1", "redstone_dust_line_overlay", null, "redstone_dust_cross", null, "redstone_dust_cross_overlay", null, "fire_layer_0", "fire_0", "fire_layer_1", "fire_1", "command_block", "command_block_front", "whiteStone", "end_stone", "lava", null, "water", null, "grass_path_top", "dirt_path_top", "grass_path_side", "dirt_path_side", "flower_pot", "flower_pot", "melon_side", "melon_side", "smooth_sandstone", "sandstone_top", "farmland", "farmland", "piston_top", "piston_top", "dropped_front_vertical", null);
        PackConverter.pairs(ITEMS, "wood_sword", "wooden_sword", "wood_pickaxe", "wooden_pickaxe", "wood_axe", "wooden_axe", "wood_shovel", "wooden_shovel", "wood_hoe", "wooden_hoe", "gold_sword", "golden_sword", "gold_pickaxe", "golden_pickaxe", "gold_axe", "golden_axe", "gold_shovel", "golden_shovel", "gold_hoe", "golden_hoe", "gold_helmet", "golden_helmet", "gold_chestplate", "golden_chestplate", "gold_leggings", "golden_leggings", "gold_boots", "golden_boots", "apple_golden", "golden_apple", "bow_standby", "bow", "fishing_rod_uncast", "fishing_rod", "potion_bottle_splash", "splash_potion", "potion_bottle_drinkable", "potion", "potion_bottle_empty", "glass_bottle", "potion_bottle_lingering", "lingering_potion", "bucket_water", "water_bucket", "bucket_lava", "lava_bucket", "bucket_milk", "milk_bucket", "bucket_empty", "bucket", "beef_cooked", "cooked_beef", "beef_raw", "beef", "book_written", "written_book", "book_writable", "writable_book", "book_enchanted", "enchanted_book", "book_normal", "book", "carrot_golden", "golden_carrot", "potato_baked", "baked_potato", "potato_poisonous", "poisonous_potato", "empty_armor_slot_helmet", "gui/sprites/container/slot/helmet", "empty_armor_slot_chestplate", "gui/sprites/container/slot/chestplate", "empty_armor_slot_leggings", "gui/sprites/container/slot/leggings", "empty_armor_slot_boots", "gui/sprites/container/slot/boots", "empty_armor_slot_shield", "gui/sprites/container/slot/shield", "dye_powder_black", "ink_sac", "dye_powder_brown", "cocoa_beans", "dye_powder_blue", "lapis_lazuli", "dye_powder_white", "bone_meal", "redstone_dust", "redstone", "porkchop_raw", "porkchop", "porkchop_cooked", "cooked_porkchop", "gold_horse_armor", "golden_horse_armor", "chicken_raw", "chicken", "chicken_cooked", "cooked_chicken", "spawn_egg", null, "spawn_egg_overlay", null, "netherbrick", "nether_brick", "minecart_tnt", "tnt_minecart", "minecart_normal", "minecart", "minecart_hopper", "hopper_minecart", "minecart_chest", "chest_minecart", "minecart_furnace", "furnace_minecart", "minecart_command_block", "command_block_minecart", "fireworks", "firework_rocket", "fireworks_charge", "firework_star", "fireworks_charge_overlay", "firework_star_overlay", "seeds_wheat", "wheat_seeds", "seeds_pumpkin", "pumpkin_seeds", "seeds_melon", "melon_seeds", "fish_salmon_raw", "salmon", "fish_salmon_cooked", "cooked_salmon", "fish_cod_raw", "cod", "fish_cod_cooked", "cooked_cod", "fish_raw", "cod", "fish_cooked", "cooked_cod", "fish_pufferfish_raw", "pufferfish", "fish_clownfish_raw", "tropical_fish", "spider_eye_fermented", "fermented_spider_eye", "reeds", "sugar_cane", "map_empty", "map", "map_filled", "filled_map", "door_wood", "oak_door", "door_iron", "iron_door", "slimeball", "slime_ball", "boat", "oak_boat", "melon_speckled", "glistering_melon_slice", "melon", "melon_slice", "sign", "oak_sign", "mutton_raw", "mutton", "mutton_cooked", "cooked_mutton", "rabbit_raw", "rabbit", "rabbit_cooked", "cooked_rabbit", "bed", null, "wooden_armorstand", "armor_stand", "skull_wither", null, "skull_steve", null, "skull_skeleton", null, "skull_zombie", null, "skull_creeper", null, "fireball", "fire_charge", "compass", null, "clock", null, "banner_overlay", null, "banner_base", null, "quiver", null, "ruby", null, "filled_map_markings", "filled_map_markings", "record_13", "music_disc_13", "record_cat", "music_disc_cat", "record_blocks", "music_disc_blocks", "record_chirp", "music_disc_chirp", "record_far", "music_disc_far", "record_mall", "music_disc_mall", "record_mellohi", "music_disc_mellohi", "record_stal", "music_disc_stal", "record_strad", "music_disc_strad", "record_ward", "music_disc_ward", "record_11", "music_disc_11", "record_wait", "music_disc_wait", "carrot_on_a_stick", "carrot_on_a_stick");
        PackConverter.pairs(OTHER, "misc/enchanted_item_glint", "misc/enchanted_glint_item,misc/enchanted_glint_armor", "entity/steve", "entity/player/wide/steve", "entity/alex", "entity/player/slim/alex", "environment/sun", "environment/celestial/sun", "gui/options_background", null, "gui/container/creative_inventory/tabs", null);
    }

    public static final class Result {
        public final File file;
        public final int textures;
        public final int dropped;

        Result(File file, int textures, int dropped) {
            this.file = file;
            this.textures = textures;
            this.dropped = dropped;
        }
    }
}

