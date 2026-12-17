/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import net.millida.core.friends.ChatContent;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;

final class ChatText {
    static final float EMOJI = 1.3f;
    static final String FOLDER = "emoji/";

    private ChatText() {
    }

    static float emojiSize(float size) {
        return size * 1.3f;
    }

    static boolean hasEmoji(String text) {
        if (text == null) {
            return false;
        }
        for (int i = 0; i < text.length(); ++i) {
            if (ChatContent.emojiId(text.charAt(i)) == null) continue;
            return true;
        }
        return false;
    }

    static float width(HudCanvas canvas, String text, Type.Face face, float size) {
        if (!ChatText.hasEmoji(text)) {
            return Type.width(canvas, text, face, size);
        }
        float width = 0.0f;
        int from = 0;
        for (int i = 0; i < text.length(); ++i) {
            if (ChatContent.emojiId(text.charAt(i)) == null) continue;
            if (i > from) {
                width += Type.width(canvas, text.substring(from, i), face, size);
            }
            width += ChatText.emojiSize(size);
            from = i + 1;
        }
        if (from < text.length()) {
            width += Type.width(canvas, text.substring(from), face, size);
        }
        return width;
    }

    static float draw(HudCanvas canvas, String text, float x, float y, Type.Face face, float size, int argb) {
        if (!ChatText.hasEmoji(text)) {
            return Type.draw(canvas, text, x, y, face, size, argb);
        }
        float cx = x;
        int from = 0;
        float picture = ChatText.emojiSize(size);
        float pictureY = y + (size * 1.2f - picture) / 2.0f;
        for (int i = 0; i < text.length(); ++i) {
            String id = ChatContent.emojiId(text.charAt(i));
            if (id == null) continue;
            if (i > from) {
                cx += Type.draw(canvas, text.substring(from, i), cx, y, face, size, argb);
            }
            ChatText.emoji(canvas, id, cx, pictureY, picture);
            cx += picture;
            from = i + 1;
        }
        if (from < text.length()) {
            cx += Type.draw(canvas, text.substring(from), cx, y, face, size, argb);
        }
        return cx - x;
    }

    static boolean emoji(HudCanvas canvas, String id, float x, float y, float size) {
        return PxArt.picture(canvas, FOLDER + id + ".png", x, y, size, size);
    }

    static String fit(HudCanvas canvas, String text, Type.Face face, float size, float width) {
        if (ChatText.width(canvas, text, face, size) <= width) {
            return text;
        }
        String cut = text;
        while (!cut.isEmpty()) {
            cut = cut.substring(0, cut.offsetByCodePoints(cut.length(), -1));
            StringBuilder stringBuilder = new StringBuilder();
            if (!(ChatText.width(canvas, stringBuilder.append(cut).append("\u2026").toString(), face, size) <= width)) continue;
            return cut + "\u2026";
        }
        return "";
    }
}

