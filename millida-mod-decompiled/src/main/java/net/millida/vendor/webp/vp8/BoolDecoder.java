package net.millida.vendor.webp.vp8;

import java.io.IOException;
import javax.imageio.stream.ImageInputStream;

final class BoolDecoder {
   private int bitCount;
   ImageInputStream data;
   private long offset;
   private int range;
   private int value;

   BoolDecoder(ImageInputStream frame, long offset) throws IOException {
      this.data = frame;
      this.offset = offset;
      this.initBoolDecoder();
   }

   private void initBoolDecoder() throws IOException {
      this.value = 0;
      this.data.seek(this.offset);
      this.value = this.data.readUnsignedByte() << 8;
      this.offset++;
      this.range = 255;
      this.bitCount = 0;
   }

   public int readBit() throws IOException {
      return this.readBool(128);
   }

   public int readBool(int probability) throws IOException {
      int bit = 0;
      int range = this.range;
      int value = this.value;
      int split = 1 + ((range - 1) * probability >> 8);
      int bigSplit = split << 8;
      range = split;
      if (value >= bigSplit) {
         range = this.range - split;
         value -= bigSplit;
         bit = 1;
      }

      int count = this.bitCount;
      int shift = Globals.vp8dxBitreaderNorm[range];
      range <<= shift;
      value <<= shift;
      count -= shift;
      if (count <= 0) {
         value |= this.data.readUnsignedByte() << -count;
         this.offset++;
         count += 8;
      }

      this.bitCount = count;
      this.value = value;
      this.range = range;
      return bit;
   }

   public int readLiteral(int numBits) throws IOException {
      int v = 0;

      while (numBits-- > 0) {
         v = (v << 1) + this.readBool(128);
      }

      return v;
   }

   int readTree(int[] t, int[] p, int skipBranches) throws IOException {
      int i = skipBranches * 2;

      while ((i = t[i + this.readBool(p[i >> 1])]) > 0) {
      }

      return -i;
   }

   public void seek() throws IOException {
      this.data.seek(this.offset);
   }

   @Override
   public String toString() {
      return "bc: " + this.value;
   }
}
