/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class SodiumDonation {
    public static final String FILE_NAME = "sodium-options.json";
    static final String KEY = "has_cleared_donation_button";
    private static final String GROUP = "notifications";
    private static final Pattern FLAG = Pattern.compile("\"has_cleared_donation_button\"\\s*:\\s*(true|false)");
    private static final Pattern GROUP_OPEN = Pattern.compile("\"notifications\"\\s*:\\s*\\{");
    private static final Pattern ROOT_OPEN = Pattern.compile("^\\s*\\{");
    private static final String[] CLIENT_CLASSES = new String[]{"net.caffeinemc.mods.sodium.client.SodiumClientMod", "me.jellysquid.mods.sodium.client.SodiumClientMod"};
    private static boolean liveDone;

    private SodiumDonation() {
    }

    public static String patch(String text) {
        JsonValue root;
        if (text == null || text.trim().isEmpty()) {
            return "{\n  \"notifications\": {\n    \"has_cleared_donation_button\": true\n  }\n}\n";
        }
        try {
            root = Json.parse(text);
        }
        catch (RuntimeException broken) {
            return null;
        }
        if (root == null || !root.isObject()) {
            return null;
        }
        JsonValue group = root.get(GROUP);
        if (group != null && group.isObject() && group.get(KEY).asBoolean(false)) {
            return null;
        }
        Matcher flag = FLAG.matcher(text);
        if (flag.find()) {
            return text.substring(0, flag.start(1)) + "true" + text.substring(flag.end(1));
        }
        Matcher open = GROUP_OPEN.matcher(text);
        if (open.find() && group != null && group.isObject()) {
            String comma = group.keys().isEmpty() ? "" : ",";
            return text.substring(0, open.end()) + "\"" + KEY + "\": true" + comma + text.substring(open.end());
        }
        Matcher rootOpen = ROOT_OPEN.matcher(text);
        if (!rootOpen.find() || root.has(GROUP)) {
            return null;
        }
        String comma = root.keys().isEmpty() ? "" : ",";
        return text.substring(0, rootOpen.end()) + "\"" + GROUP + "\": {\"" + KEY + "\": true}" + comma + text.substring(rootOpen.end());
    }

    public static boolean hide(Path configDir, boolean create) {
        if (configDir == null) {
            return false;
        }
        Path file = configDir.resolve(FILE_NAME);
        try {
            String before = null;
            if (Files.isRegularFile(file, new LinkOption[0])) {
                before = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
            } else if (!create) {
                return false;
            }
            String after = SodiumDonation.patch(before);
            if (after == null) {
                return false;
            }
            Files.createDirectories(configDir, new FileAttribute[0]);
            Path temp = configDir.resolve("sodium-options.json.millida-tmp");
            Files.write(temp, after.getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            return true;
        }
        catch (Exception | LinkageError unwritable) {
            return false;
        }
    }

    public static synchronized boolean live() {
        if (liveDone) {
            return false;
        }
        for (String name : CLIENT_CLASSES) {
            try {
                Class<?> type = Class.forName(name, false, SodiumDonation.class.getClassLoader());
                Method options = type.getMethod("options", new Class[0]);
                Object config = options.invoke(null, new Object[0]);
                if (config == null) {
                    return false;
                }
                Field group = config.getClass().getField(GROUP);
                Object notifications = group.get(config);
                Field flag = notifications.getClass().getField("hasClearedDonationButton");
                flag.setBoolean(notifications, true);
                liveDone = true;
                return true;
            }
            catch (ClassNotFoundException type) {
            }
            catch (Exception | LinkageError changed) {
                liveDone = true;
                return false;
            }
        }
        liveDone = true;
        return false;
    }

    public static boolean present() {
        for (String name : CLIENT_CLASSES) {
            try {
                Class.forName(name, false, SodiumDonation.class.getClassLoader());
                return true;
            }
            catch (ClassNotFoundException | LinkageError throwable) {
            }
        }
        return false;
    }
}

