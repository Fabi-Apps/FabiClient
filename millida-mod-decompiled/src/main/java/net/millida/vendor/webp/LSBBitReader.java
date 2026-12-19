package net.millida.vendor.webp;

import java.io.EOFException;
import java.io.IOException;
import javax.imageio.stream.ImageInputStream;

public final class LSBBitReader {
   private final ImageInputStream imageInput;
   private int bitOffset = 64;
   private long streamPosition = -1L;
   private long buffer;

   public LSBBitReader(ImageInputStream imageInput) {
      this.imageInput = Validate.notNull(imageInput);
   }

   public long readBits(int bits) throws IOException {
      return this.readBits(bits, false);
   }

   public long peekBits(int bits) throws IOException {
      if (bits > 56) {
         throw new IllegalArgumentException("Tried peeking over 56");
      } else {
         return this.readBits(bits, true);
      }
   }

   private long readBits(int bits, boolean peek) throws IOException {
      if (bits <= 56) {
         if (this.streamPosition != this.imageInput.getStreamPosition()) {
            this.resetBuffer();
         }

         long ret = this.buffer >>> this.bitOffset & (1L << bits) - 1L;
         if (!peek) {
            this.bitOffset += bits;
            if (this.bitOffset >= 8) {
               this.refillBuffer();
            }
         }

         return ret;
      } else {
         long lower = this.readBits(56);
         return this.readBits(bits - 56) << 56 | lower;
      }
   }

   private void refillBuffer() throws IOException {
      this.imageInput.readLong();

      for (; this.bitOffset >= 8; this.bitOffset -= 8) {
         try {
            byte b = this.imageInput.readByte();
            this.buffer = (long)b << 56 | this.buffer >>> 8;
            this.streamPosition++;
         } catch (EOFException var2) {
            this.imageInput.seek(this.streamPosition);
            return;
         }
      }

      this.imageInput.seek(this.streamPosition);
   }

   private void resetBuffer() throws IOException {
      long inputStreamPosition = this.imageInput.getStreamPosition();

      try {
         this.buffer = this.imageInput.readLong();
         this.bitOffset = 0;
         this.streamPosition = inputStreamPosition;
         this.imageInput.seek(inputStreamPosition);
      } catch (EOFException var4) {
         this.streamPosition = inputStreamPosition - 8L;
         this.bitOffset = 64;
         this.refillBuffer();
      }
   }

   public int readBit() throws IOException {
      return (int)this.readBits(1);
   }
}
