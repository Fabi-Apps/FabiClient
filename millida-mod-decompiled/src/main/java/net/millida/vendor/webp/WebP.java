package net.millida.vendor.webp;

import java.awt.image.BufferedImage;

/**
 * STUB empaquetado del decodificador WebP vendido en el jar original.
 *
 * is() detecta la cabecera RIFF/WEBP real; read() devuelve null (el
 * llamador, PackCatalog.decode, ya tolera null y salta la imagen).
 */
public final class WebP {

    private WebP() {
    }

    public static boolean is(byte[] bytes) {
        if (bytes == null || bytes.length < 12) {
            return false;
        }
        return bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
            && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P';
    }

    public static BufferedImage read(byte[] bytes) {
        return null;
    }
}
