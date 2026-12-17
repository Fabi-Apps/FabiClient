/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice;

import java.util.UUID;
import java.util.regex.Pattern;

public final class VoiceGroup {
    public static final int TYPE_NORMAL = 0;
    public static final int TYPE_OPEN = 1;
    public static final int TYPE_ISOLATED = 2;
    public static final int MAX_NAME_CHARS = 24;
    private static final Pattern ALLOWED = Pattern.compile("^[^\\p{C}\\s][^\\p{C}]{0,23}$");
    public final UUID id;
    public final String name;
    public final boolean hasPassword;
    public final boolean persistent;
    public final boolean hidden;
    public final int type;

    public VoiceGroup(UUID id, String name, boolean hasPassword, boolean persistent, boolean hidden, int type) {
        this.id = id;
        this.name = name;
        this.hasPassword = hasPassword;
        this.persistent = persistent;
        this.hidden = hidden;
        this.type = type == 1 || type == 2 ? type : 0;
    }

    public static boolean validName(String value) {
        return value != null && ALLOWED.matcher(value).matches();
    }

    public static boolean validPassword(String value) {
        return value == null || value.isEmpty() || ALLOWED.matcher(value).matches();
    }
}

