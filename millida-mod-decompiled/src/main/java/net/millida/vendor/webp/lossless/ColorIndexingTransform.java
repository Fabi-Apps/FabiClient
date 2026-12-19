package net.millida.vendor.webp.lossless;

import java.awt.image.WritableRaster;

final class ColorIndexingTransform implements Transform {
   private final byte[] colorTable;
   private final byte bits;

   public ColorIndexingTransform(byte[] colorTable, byte bits) {
      this.colorTable = colorTable;
      this.bits = bits;
   }

   @Override
   public void applyInverse(WritableRaster raster) {
      int width = raster.getWidth();
      int height = raster.getHeight();
      byte[] rgba = new byte[4];

      for (int y = 0; y < height; y++) {
         for (int x = width - 1; x >= 0; x--) {
            int componentSize = 8 >> this.bits;
            int packed = 1 << this.bits;
            int xC = x / packed;
            int componentOffset = componentSize * (x % packed);
            int sample = raster.getSample(xC, y, 1);
            int index = sample >> componentOffset & (1 << componentSize) - 1;
            System.arraycopy(this.colorTable, index * 4, rgba, 0, 4);
            raster.setDataElements(x, y, rgba);
         }
      }
   }
}
