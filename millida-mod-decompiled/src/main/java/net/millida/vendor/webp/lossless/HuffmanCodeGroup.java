package net.millida.vendor.webp.lossless;

import java.io.IOException;
import net.millida.vendor.webp.LSBBitReader;

final class HuffmanCodeGroup {
   public final HuffmanTable mainCode;
   public final HuffmanTable redCode;
   public final HuffmanTable blueCode;
   public final HuffmanTable alphaCode;
   public final HuffmanTable distanceCode;

   public HuffmanCodeGroup(LSBBitReader lsbBitReader, int colorCacheBits) throws IOException {
      this.mainCode = new HuffmanTable(lsbBitReader, 280 + (colorCacheBits > 0 ? 1 << colorCacheBits : 0));
      this.redCode = new HuffmanTable(lsbBitReader, 256);
      this.blueCode = new HuffmanTable(lsbBitReader, 256);
      this.alphaCode = new HuffmanTable(lsbBitReader, 256);
      this.distanceCode = new HuffmanTable(lsbBitReader, 40);
   }
}
