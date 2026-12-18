/*
 * FabiClient — capa de compatibilidad multi-versión.
 *
 * El mod se compila contra 1.21.11 usando nombres intermediary (class_/method_/field_),
 * que Fabric mantiene estables entre versiones. Esta clase detecta la versión del
 * juego en runtime y expone banderas para que mixins y features degraden con
 * elegancia: el rango declarado va de 1.7 a 26.4+.
 */
package net.millida.mod.compat;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;

public final class GameVersion {
    public static final int[] TARGET_BUILD = {1, 21, 11};
    private static final Pattern NUMBER_PREFIX = Pattern.compile("^(\\d+)\\.(\\d+)(?:\\.(\\d+))?");
    private static volatile int[] cached;

    private GameVersion() {
    }

    /** Versión cruda del juego ("1.21.11", "26.4", "26.4-snapshot-3", ...). */
    public static String raw() {
        try {
            return FabricLoader.getInstance().getRawGameVersion();
        }
        catch (Throwable broken) {
            return "unknown";
        }
    }

    /** [major, minor, patch] del prefijo numérico; {0,0,0} si no se pudo parsear. */
    public static int[] parsed() {
        int[] local = cached;
        if (local == null) {
            Matcher matcher = NUMBER_PREFIX.matcher(raw());
            local = matcher.find() ? new int[]{Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)), matcher.group(3) == null ? 0 : Integer.parseInt(matcher.group(3))} : new int[]{0, 0, 0};
            cached = local;
        }
        return local;
    }

    public static boolean atLeast(int major, int minor, int patch) {
        int[] v = parsed();
        if (v[0] != major) {
            return v[0] > major;
        }
        if (v[1] != minor) {
            return v[1] > minor;
        }
        return v[2] >= patch;
    }

    /** Antes de 1.14 no existe intermediary: los mixins no pueden mapear nada. */
    public static boolean isPreIntermediary() {
        int[] v = parsed();
        return v[0] == 1 && v[1] < 14 || v[0] == 0;
    }

    /** Serie 26.x (nueva numeración): mayor que 1.x. */
    public static boolean isFutureSeries() {
        return parsed()[0] > 1;
    }

    /** La versión en ejecución es exactamente la del build. */
    public static boolean isTargetBuild() {
        int[] v = parsed();
        return v[0] == TARGET_BUILD[0] && v[1] == TARGET_BUILD[1] && v[2] == TARGET_BUILD[2];
    }
}
