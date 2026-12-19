package net.millida.vendor.webp.lossless;

import java.awt.image.Raster;

final class HuffmanInfo {
   public final Raster huffmanMetaCodes;
   public final int metaCodeBits;
   public final HuffmanCodeGroup[] huffmanGroups;

   public HuffmanInfo(Raster huffmanMetaCodes, int metaCodeBits, HuffmanCodeGroup[] huffmanGroups) {
      this.huffmanMetaCodes = huffmanMetaCodes;
      this.metaCodeBits = metaCodeBits;
      this.huffmanGroups = huffmanGroups;
   }
}
