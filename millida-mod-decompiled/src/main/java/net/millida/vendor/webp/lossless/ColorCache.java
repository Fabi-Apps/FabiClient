package net.millida.vendor.webp.lossless;

final class ColorCache {
   private final int[] colors;
   private final int hashShift;
   private static final long K_HASH_MUL = 506832829L;

   private static int hashPix(int argb, int shift) {
      return (int)((argb * 506832829L & 4294967295L) >> shift);
   }

   ColorCache(int hashBits) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 00: aload 0
      // 01: invokespecial java/lang/Object.<init> ()V
      // 04: iload 1
      // 05: ifle 0c
      // 08: bipush 1
      // 09: goto 0d
      // 0c: bipush 0
      // 0d: ldc "hasBits must > 0"
      // 0f: invokestatic net/millida/vendor/webp/Validate.isTrue (ZLjava/lang/String;)V
      // 12: bipush 1
      // 13: iload 1
      // 14: ishl
      // 15: istore 2
      // 16: aload 0
      // 17: iload 2
      // 18: newarray 10
      // 1a: putfield net/millida/vendor/webp/lossless/ColorCache.colors [I
      // 1d: aload 0
      // 1e: bipush 32
      // 20: iload 1
      // 21: isub
      // 22: putfield net/millida/vendor/webp/lossless/ColorCache.hashShift I
      // 25: return
   }

   int lookup(int key) {
      return this.colors[key];
   }

   void set(int key, int argb) {
      this.colors[key] = argb;
   }

   void insert(int argb) {
      this.colors[this.index(argb)] = argb;
   }

   int index(int argb) {
      return hashPix(argb, this.hashShift);
   }

   int contains(int argb) {
      int key = this.index(argb);
      return this.colors[key] == argb ? key : -1;
   }
}
