package net.millida.core.chat;

/*
 * Los globos de chat en el mundo eran parte del chat social (amigos), que fue
 * eliminado del mod. La clase se conserva como no-op para que el módulo
 * SpeechBubbles compile; any() devuelve siempre false y el módulo no dibuja.
 */
public final class ChatBubbles {
    private ChatBubbles() {
    }

    public static boolean any(long now, long show) {
        return false;
    }
}
