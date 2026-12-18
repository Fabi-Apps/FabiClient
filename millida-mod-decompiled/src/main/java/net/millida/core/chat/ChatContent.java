package net.millida.core.chat;

import java.util.HashMap;
import java.util.Map;

/*
 * Detecta caracteres emoji para el render de chat. Reconstruido sobre EmojiCodes:
 * mapea cada caracter emoji conocido a su id de recurso.
 */
public final class ChatContent {
    private static volatile Map<Character, String> byChar;

    private ChatContent() {
    }

    private static Map<Character, String> map() {
        Map<Character, String> m = byChar;
        if (m == null) {
            m = new HashMap<Character, String>();
            try {
                for (Map.Entry<String, String> e : EmojiCodes.codes().entrySet()) {
                    String emoji = e.getValue();
                    if (emoji != null && emoji.length() == 1 && !e.getKey().isEmpty()) {
                        m.put(emoji.charAt(0), e.getKey());
                    }
                }
            } catch (RuntimeException broken) {
                // sin datos de emojis: el chat se muestra en texto plano
            }
            byChar = m;
        }
        return m;
    }

    public static String emojiId(char c) {
        return map().get(c);
    }
}
