package net.millida.vendor.webp.lossless;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.Raster;
import java.awt.image.WritableRaster;
import java.io.IOException;
import java.util.List;
import javax.imageio.ImageReadParam;
import javax.imageio.stream.ImageInputStream;
import net.millida.vendor.webp.LSBBitReader;

public final class VP8LDecoder {
   private static final byte[] DISTANCES = new byte[]{
      24,
      7,
      23,
      25,
      40,
      6,
      39,
      41,
      22,
      26,
      38,
      42,
      56,
      5,
      55,
      57,
      21,
      27,
      54,
      58,
      37,
      43,
      72,
      4,
      71,
      73,
      20,
      28,
      53,
      59,
      70,
      74,
      36,
      44,
      88,
      69,
      75,
      52,
      60,
      3,
      87,
      89,
      19,
      29,
      86,
      90,
      35,
      45,
      68,
      76,
      85,
      91,
      51,
      61,
      104,
      2,
      103,
      105,
      18,
      30,
      102,
      106,
      34,
      46,
      84,
      92,
      67,
      77,
      101,
      107,
      50,
      62,
      120,
      1,
      119,
      121,
      83,
      93,
      17,
      31,
      100,
      108,
      66,
      78,
      118,
      122,
      33,
      47,
      117,
      123,
      49,
      63,
      99,
      109,
      82,
      94,
      0,
      116,
      124,
      65,
      79,
      16,
      32,
      98,
      110,
      48,
      115,
      125,
      81,
      95,
      64,
      114,
      126,
      97,
      111,
      80,
      113,
      127,
      96,
      112
   };
   private final ImageInputStream imageInput;
   private final LSBBitReader lsbBitReader;

   public VP8LDecoder(ImageInputStream imageInput, boolean debug) {
      this.imageInput = imageInput;
      this.lsbBitReader = new LSBBitReader(imageInput);
   }

   public void readVP8Lossless(WritableRaster raster, boolean topLevel, ImageReadParam param, int width, int height) throws IOException {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: iload 2
      // 001: ifeq 01a
      // 004: aload 0
      // 005: getfield net/millida/vendor/webp/lossless/VP8LDecoder.imageInput Ljavax/imageio/stream/ImageInputStream;
      // 008: aload 0
      // 009: getfield net/millida/vendor/webp/lossless/VP8LDecoder.imageInput Ljavax/imageio/stream/ImageInputStream;
      // 00c: invokeinterface javax/imageio/stream/ImageInputStream.getStreamPosition ()J 1
      // 011: ldc2_w 5
      // 014: ladd
      // 015: invokeinterface javax/imageio/stream/ImageInputStream.seek (J)V 3
      // 01a: iload 4
      // 01c: istore 6
      // 01e: new java/util/ArrayList
      // 021: dup
      // 022: invokespecial java/util/ArrayList.<init> ()V
      // 025: astore 7
      // 027: iload 2
      // 028: ifeq 045
      // 02b: aload 0
      // 02c: getfield net/millida/vendor/webp/lossless/VP8LDecoder.lsbBitReader Lnet/millida/vendor/webp/LSBBitReader;
      // 02f: invokevirtual net/millida/vendor/webp/LSBBitReader.readBit ()I
      // 032: bipush 1
      // 033: if_icmpne 045
      // 036: aload 0
      // 037: iload 6
      // 039: iload 5
      // 03b: aload 7
      // 03d: invokespecial net/millida/vendor/webp/lossless/VP8LDecoder.readTransform (IILjava/util/List;)I
      // 040: istore 6
      // 042: goto 027
      // 045: bipush 0
      // 046: istore 8
      // 048: aload 0
      // 049: getfield net/millida/vendor/webp/lossless/VP8LDecoder.lsbBitReader Lnet/millida/vendor/webp/LSBBitReader;
      // 04c: invokevirtual net/millida/vendor/webp/LSBBitReader.readBit ()I
      // 04f: bipush 1
      // 050: if_icmpne 087
      // 053: aload 0
      // 054: getfield net/millida/vendor/webp/lossless/VP8LDecoder.lsbBitReader Lnet/millida/vendor/webp/LSBBitReader;
      // 057: bipush 4
      // 058: invokevirtual net/millida/vendor/webp/LSBBitReader.readBits (I)J
      // 05b: l2i
      // 05c: istore 8
      // 05e: iload 8
      // 060: bipush 1
      // 061: if_icmplt 06b
      // 064: iload 8
      // 066: bipush 11
      // 068: if_icmple 087
      // 06b: new javax/imageio/IIOException
      // 06e: dup
      // 06f: new java/lang/StringBuilder
      // 072: dup
      // 073: invokespecial java/lang/StringBuilder.<init> ()V
      // 076: ldc "Corrupt WebP stream, colorCacheBits < 1 || > 11: "
      // 078: invokevirtual java/lang/StringBuilder.append (Ljava/lang/String;)Ljava/lang/StringBuilder;
      // 07b: iload 8
      // 07d: invokevirtual java/lang/StringBuilder.append (I)Ljava/lang/StringBuilder;
      // 080: invokevirtual java/lang/StringBuilder.toString ()Ljava/lang/String;
      // 083: invokespecial javax/imageio/IIOException.<init> (Ljava/lang/String;)V
      // 086: athrow
      // 087: aload 0
      // 088: iload 6
      // 08a: iload 5
      // 08c: iload 8
      // 08e: iload 2
      // 08f: invokespecial net/millida/vendor/webp/lossless/VP8LDecoder.readHuffmanCodes (IIIZ)Lnet/millida/vendor/webp/lossless/HuffmanInfo;
      // 092: astore 9
      // 094: aconst_null
      // 095: astore 10
      // 097: iload 8
      // 099: ifle 0a7
      // 09c: new net/millida/vendor/webp/lossless/ColorCache
      // 09f: dup
      // 0a0: iload 8
      // 0a2: invokespecial net/millida/vendor/webp/lossless/ColorCache.<init> (I)V
      // 0a5: astore 10
      // 0a7: iload 2
      // 0a8: ifeq 0d5
      // 0ab: new java/awt/Rectangle
      // 0ae: dup
      // 0af: iload 4
      // 0b1: iload 5
      // 0b3: invokespecial java/awt/Rectangle.<init> (II)V
      // 0b6: astore 13
      // 0b8: aload 0
      // 0b9: aload 1
      // 0ba: aload 3
      // 0bb: aload 13
      // 0bd: invokespecial net/millida/vendor/webp/lossless/VP8LDecoder.createDecodeRaster (Ljava/awt/image/WritableRaster;Ljavax/imageio/ImageReadParam;Ljava/awt/Rectangle;)Ljava/awt/image/WritableRaster;
      // 0c0: astore 11
      // 0c2: aload 11
      // 0c4: bipush 0
      // 0c5: bipush 0
      // 0c6: iload 6
      // 0c8: iload 5
      // 0ca: bipush 0
      // 0cb: bipush 0
      // 0cc: aconst_null
      // 0cd: invokevirtual java/awt/image/WritableRaster.createWritableChild (IIIIII[I)Ljava/awt/image/WritableRaster;
      // 0d0: astore 12
      // 0d2: goto 0db
      // 0d5: aload 1
      // 0d6: dup
      // 0d7: astore 11
      // 0d9: astore 12
      // 0db: aload 0
      // 0dc: aload 12
      // 0de: aload 9
      // 0e0: aload 10
      // 0e2: invokespecial net/millida/vendor/webp/lossless/VP8LDecoder.decodeImage (Ljava/awt/image/WritableRaster;Lnet/millida/vendor/webp/lossless/HuffmanInfo;Lnet/millida/vendor/webp/lossless/ColorCache;)V
      // 0e5: aload 7
      // 0e7: invokevirtual java/util/ArrayList.iterator ()Ljava/util/Iterator;
      // 0ea: astore 13
      // 0ec: aload 13
      // 0ee: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 0f3: ifeq 10e
      // 0f6: aload 13
      // 0f8: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 0fd: checkcast net/millida/vendor/webp/lossless/Transform
      // 100: astore 14
      // 102: aload 14
      // 104: aload 11
      // 106: invokeinterface net/millida/vendor/webp/lossless/Transform.applyInverse (Ljava/awt/image/WritableRaster;)V 2
      // 10b: goto 0ec
      // 10e: aload 11
      // 110: aload 1
      // 111: if_acmpeq 11b
      // 114: aload 11
      // 116: aload 1
      // 117: aload 3
      // 118: invokestatic net/millida/vendor/webp/lossless/VP8LDecoder.copyIntoRasterWithParams (Ljava/awt/image/Raster;Ljava/awt/image/WritableRaster;Ljavax/imageio/ImageReadParam;)V
      // 11b: return
   }

   private WritableRaster createDecodeRaster(WritableRaster raster, ImageReadParam param, Rectangle bounds) {
      boolean originSet = false;
      if (param != null) {
         if (param.getSourceRegion() != null && !param.getSourceRegion().contains(bounds)
            || param.getSourceXSubsampling() != 1
            || param.getSourceYSubsampling() != 1) {
            return Raster.createInterleavedRaster(0, bounds.width, bounds.height, 4 * bounds.width, 4, new int[]{0, 1, 2, 3}, null);
         }

         bounds.setLocation(param.getDestinationOffset());
         originSet = true;
      }

      if (!raster.getBounds().contains(bounds)) {
         return Raster.createInterleavedRaster(0, bounds.width, bounds.height, 4 * bounds.width, 4, new int[]{0, 1, 2, 3}, null);
      } else {
         return originSet ? raster.createWritableChild(bounds.x, bounds.y, bounds.width, bounds.height, 0, 0, null) : raster;
      }
   }

   public static void copyIntoRasterWithParams(Raster srcRaster, WritableRaster dstRaster, ImageReadParam param) {
      Rectangle sourceRegion = param != null && param.getSourceRegion() != null ? param.getSourceRegion() : srcRaster.getBounds();
      int sourceXSubsampling = param != null ? param.getSourceXSubsampling() : 1;
      int sourceYSubsampling = param != null ? param.getSourceYSubsampling() : 1;
      int subsamplingXOffset = param != null ? param.getSubsamplingXOffset() : 0;
      int subsamplingYOffset = param != null ? param.getSubsamplingYOffset() : 0;
      Point destinationOffset = param != null ? param.getDestinationOffset() : new Point(0, 0);
      if (sourceXSubsampling == 1 && sourceYSubsampling == 1) {
         dstRaster.setRect(destinationOffset.x, destinationOffset.y, srcRaster);
      } else {
         byte[] rgba = new byte[4];
         int xEnd = dstRaster.getWidth() + dstRaster.getMinX();
         int yEnd = dstRaster.getHeight() + dstRaster.getMinY();
         int yDst = destinationOffset.y;

         for (int ySrc = sourceRegion.y + subsamplingYOffset; yDst < yEnd; ySrc += sourceYSubsampling) {
            int xDst = destinationOffset.x;

            for (int xSrc = sourceRegion.x + subsamplingXOffset; xDst < xEnd; xSrc += sourceXSubsampling) {
               srcRaster.getDataElements(xSrc, ySrc, rgba);
               dstRaster.setDataElements(xDst, yDst, rgba);
               xDst++;
            }

            yDst++;
         }
      }
   }

   private void decodeImage(WritableRaster raster, HuffmanInfo huffmanInfo, ColorCache colorCache) throws IOException {
      int width = raster.getWidth();
      int height = raster.getHeight();
      int huffmanMask = huffmanInfo.metaCodeBits == 0 ? -1 : (1 << huffmanInfo.metaCodeBits) - 1;
      HuffmanCodeGroup curCodeGroup = huffmanInfo.huffmanGroups[0];
      byte[] rgba = new byte[4];

      for (int y = 0; y < height; y++) {
         for (int x = 0; x < width; x++) {
            if ((x & huffmanMask) == 0 && huffmanInfo.huffmanMetaCodes != null) {
               int index = huffmanInfo.huffmanMetaCodes.getSample(x >> huffmanInfo.metaCodeBits, y >> huffmanInfo.metaCodeBits, 0);
               curCodeGroup = huffmanInfo.huffmanGroups[index];
            }

            short code = curCodeGroup.mainCode.readSymbol(this.lsbBitReader);
            if (code < 256) {
               this.decodeLiteral(raster, colorCache, curCodeGroup, rgba, y, x, code);
            } else if (code < 280) {
               int length = this.decodeBwRef(raster, colorCache, width, curCodeGroup, rgba, code, x, y);
               x--;
               y += (x + length) / width;
               x = (x + length) % width;
               if (y < height && x < width && huffmanInfo.huffmanMetaCodes != null) {
                  int index = huffmanInfo.huffmanMetaCodes.getSample(x >> huffmanInfo.metaCodeBits, y >> huffmanInfo.metaCodeBits, 0);
                  curCodeGroup = huffmanInfo.huffmanGroups[index];
               }
            } else {
               this.decodeCached(raster, colorCache, rgba, y, x, code);
            }
         }
      }
   }

   private void decodeCached(WritableRaster raster, ColorCache colorCache, byte[] rgba, int y, int x, short code) {
      int argb = colorCache.lookup(code - 256 - 24);
      rgba[0] = (byte)(argb >> 16 & 0xFF);
      rgba[1] = (byte)(argb >> 8 & 0xFF);
      rgba[2] = (byte)(argb & 0xFF);
      rgba[3] = (byte)(argb >>> 24);
      raster.setDataElements(x, y, rgba);
   }

   private void decodeLiteral(WritableRaster raster, ColorCache colorCache, HuffmanCodeGroup curCodeGroup, byte[] rgba, int y, int x, short code) throws IOException {
      byte red = (byte)curCodeGroup.redCode.readSymbol(this.lsbBitReader);
      byte blue = (byte)curCodeGroup.blueCode.readSymbol(this.lsbBitReader);
      byte alpha = (byte)curCodeGroup.alphaCode.readSymbol(this.lsbBitReader);
      rgba[0] = red;
      rgba[1] = (byte)code;
      rgba[2] = blue;
      rgba[3] = alpha;
      raster.setDataElements(x, y, rgba);
      if (colorCache != null) {
         colorCache.insert((alpha & 255) << 24 | (red & 255) << 16 | (code & 255) << 8 | blue & 255);
      }
   }

   private int decodeBwRef(WritableRaster raster, ColorCache colorCache, int width, HuffmanCodeGroup curCodeGroup, byte[] rgba, short code, int x, int y) throws IOException {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 00: aload 0
      // 01: iload 6
      // 03: sipush 256
      // 06: isub
      // 07: invokespecial net/millida/vendor/webp/lossless/VP8LDecoder.lz77decode (I)I
      // 0a: istore 9
      // 0c: aload 4
      // 0e: getfield net/millida/vendor/webp/lossless/HuffmanCodeGroup.distanceCode Lnet/millida/vendor/webp/lossless/HuffmanTable;
      // 11: aload 0
      // 12: getfield net/millida/vendor/webp/lossless/VP8LDecoder.lsbBitReader Lnet/millida/vendor/webp/LSBBitReader;
      // 15: invokevirtual net/millida/vendor/webp/lossless/HuffmanTable.readSymbol (Lnet/millida/vendor/webp/LSBBitReader;)S
      // 18: istore 10
      // 1a: aload 0
      // 1b: iload 10
      // 1d: invokespecial net/millida/vendor/webp/lossless/VP8LDecoder.lz77decode (I)I
      // 20: istore 11
      // 22: iload 11
      // 24: bipush 120
      // 26: if_icmple 45
      // 29: iload 11
      // 2b: bipush 120
      // 2d: isub
      // 2e: istore 14
      // 30: iload 8
      // 32: iload 14
      // 34: iload 3
      // 35: idiv
      // 36: isub
      // 37: istore 13
      // 39: iload 7
      // 3b: iload 14
      // 3d: iload 3
      // 3e: irem
      // 3f: isub
      // 40: istore 12
      // 42: goto 67
      // 45: iload 7
      // 47: bipush 8
      // 49: getstatic net/millida/vendor/webp/lossless/VP8LDecoder.DISTANCES [B
      // 4c: iload 11
      // 4e: bipush 1
      // 4f: isub
      // 50: baload
      // 51: bipush 15
      // 53: iand
      // 54: isub
      // 55: isub
      // 56: istore 12
      // 58: iload 8
      // 5a: getstatic net/millida/vendor/webp/lossless/VP8LDecoder.DISTANCES [B
      // 5d: iload 11
      // 5f: bipush 1
      // 60: isub
      // 61: baload
      // 62: bipush 4
      // 63: ishr
      // 64: isub
      // 65: istore 13
      // 67: iload 12
      // 69: ifge 78
      // 6c: iinc 13 -1
      // 6f: iload 12
      // 71: iload 3
      // 72: iadd
      // 73: istore 12
      // 75: goto 87
      // 78: iload 12
      // 7a: iload 3
      // 7b: if_icmplt 87
      // 7e: iload 12
      // 80: iload 3
      // 81: isub
      // 82: istore 12
      // 84: iinc 13 1
      // 87: iload 9
      // 89: istore 14
      // 8b: iload 14
      // 8d: ifle fd
      // 90: iload 7
      // 92: iload 3
      // 93: if_icmpne 9c
      // 96: bipush 0
      // 97: istore 7
      // 99: iinc 8 1
      // 9c: aload 1
      // 9d: iload 12
      // 9f: iinc 12 1
      // a2: iload 13
      // a4: aload 5
      // a6: invokevirtual java/awt/image/WritableRaster.getDataElements (IILjava/lang/Object;)Ljava/lang/Object;
      // a9: pop
      // aa: aload 1
      // ab: iload 7
      // ad: iload 8
      // af: aload 5
      // b1: invokevirtual java/awt/image/WritableRaster.setDataElements (IILjava/lang/Object;)V
      // b4: iload 12
      // b6: iload 3
      // b7: if_icmpne c0
      // ba: bipush 0
      // bb: istore 12
      // bd: iinc 13 1
      // c0: aload 2
      // c1: ifnull f4
      // c4: aload 2
      // c5: aload 5
      // c7: bipush 3
      // c8: baload
      // c9: sipush 255
      // cc: iand
      // cd: bipush 24
      // cf: ishl
      // d0: aload 5
      // d2: bipush 0
      // d3: baload
      // d4: sipush 255
      // d7: iand
      // d8: bipush 16
      // da: ishl
      // db: ior
      // dc: aload 5
      // de: bipush 1
      // df: baload
      // e0: sipush 255
      // e3: iand
      // e4: bipush 8
      // e6: ishl
      // e7: ior
      // e8: aload 5
      // ea: bipush 2
      // eb: baload
      // ec: sipush 255
      // ef: iand
      // f0: ior
      // f1: invokevirtual net/millida/vendor/webp/lossless/ColorCache.insert (I)V
      // f4: iinc 7 1
      // f7: iinc 14 -1
      // fa: goto 8b
      // fd: iload 9
      // ff: ireturn
   }

   private int lz77decode(int prefixCode) throws IOException {
      if (prefixCode < 4) {
         return prefixCode + 1;
      } else {
         int extraBits = prefixCode - 2 >> 1;
         int offset = 2 + (prefixCode & 1) << extraBits;
         return offset + (int)this.lsbBitReader.readBits(extraBits) + 1;
      }
   }

   private int readTransform(int xSize, int ySize, List<Transform> transforms) throws IOException {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: aload 0
      // 001: getfield net/millida/vendor/webp/lossless/VP8LDecoder.lsbBitReader Lnet/millida/vendor/webp/LSBBitReader;
      // 004: bipush 2
      // 005: invokevirtual net/millida/vendor/webp/LSBBitReader.readBits (I)J
      // 008: l2i
      // 009: istore 4
      // 00b: iload 4
      // 00d: tableswitch 382 0 3 31 31 157 174
      // 02c: aload 0
      // 02d: getfield net/millida/vendor/webp/lossless/VP8LDecoder.lsbBitReader Lnet/millida/vendor/webp/LSBBitReader;
      // 030: bipush 3
      // 031: invokevirtual net/millida/vendor/webp/LSBBitReader.readBits (I)J
      // 034: ldc2_w 2
      // 037: ladd
      // 038: l2i
      // 039: i2b
      // 03a: istore 5
      // 03c: iload 1
      // 03d: iload 5
      // 03f: invokestatic net/millida/vendor/webp/lossless/VP8LDecoder.subSampleSize (II)I
      // 042: istore 6
      // 044: iload 2
      // 045: iload 5
      // 047: invokestatic net/millida/vendor/webp/lossless/VP8LDecoder.subSampleSize (II)I
      // 04a: istore 7
      // 04c: bipush 0
      // 04d: iload 6
      // 04f: iload 7
      // 051: bipush 4
      // 052: iload 6
      // 054: imul
      // 055: bipush 4
      // 056: bipush 4
      // 057: newarray 10
      // 059: dup
      // 05a: bipush 0
      // 05b: bipush 0
      // 05c: iastore
      // 05d: dup
      // 05e: bipush 1
      // 05f: bipush 1
      // 060: iastore
      // 061: dup
      // 062: bipush 2
      // 063: bipush 2
      // 064: iastore
      // 065: dup
      // 066: bipush 3
      // 067: bipush 3
      // 068: iastore
      // 069: aconst_null
      // 06a: invokestatic java/awt/image/Raster.createInterleavedRaster (IIIII[ILjava/awt/Point;)Ljava/awt/image/WritableRaster;
      // 06d: astore 8
      // 06f: aload 0
      // 070: aload 8
      // 072: bipush 0
      // 073: aconst_null
      // 074: iload 6
      // 076: iload 7
      // 078: invokevirtual net/millida/vendor/webp/lossless/VP8LDecoder.readVP8Lossless (Ljava/awt/image/WritableRaster;ZLjavax/imageio/ImageReadParam;II)V
      // 07b: iload 4
      // 07d: ifne 095
      // 080: aload 3
      // 081: bipush 0
      // 082: new net/millida/vendor/webp/lossless/PredictorTransform
      // 085: dup
      // 086: aload 8
      // 088: iload 5
      // 08a: invokespecial net/millida/vendor/webp/lossless/PredictorTransform.<init> (Ljava/awt/image/Raster;B)V
      // 08d: invokeinterface java/util/List.add (ILjava/lang/Object;)V 3
      // 092: goto 1a8
      // 095: aload 3
      // 096: bipush 0
      // 097: new net/millida/vendor/webp/lossless/ColorTransform
      // 09a: dup
      // 09b: aload 8
      // 09d: iload 5
      // 09f: invokespecial net/millida/vendor/webp/lossless/ColorTransform.<init> (Ljava/awt/image/Raster;B)V
      // 0a2: invokeinterface java/util/List.add (ILjava/lang/Object;)V 3
      // 0a7: goto 1a8
      // 0aa: aload 3
      // 0ab: bipush 0
      // 0ac: new net/millida/vendor/webp/lossless/SubtractGreenTransform
      // 0af: dup
      // 0b0: invokespecial net/millida/vendor/webp/lossless/SubtractGreenTransform.<init> ()V
      // 0b3: invokeinterface java/util/List.add (ILjava/lang/Object;)V 3
      // 0b8: goto 1a8
      // 0bb: aload 0
      // 0bc: getfield net/millida/vendor/webp/lossless/VP8LDecoder.lsbBitReader Lnet/millida/vendor/webp/LSBBitReader;
      // 0bf: bipush 8
      // 0c1: invokevirtual net/millida/vendor/webp/LSBBitReader.readBits (I)J
      // 0c4: l2i
      // 0c5: bipush 1
      // 0c6: iadd
      // 0c7: istore 5
      // 0c9: iload 5
      // 0cb: bipush 16
      // 0cd: if_icmple 0d6
      // 0d0: sipush 256
      // 0d3: goto 0ec
      // 0d6: iload 5
      // 0d8: bipush 4
      // 0d9: if_icmple 0e1
      // 0dc: bipush 16
      // 0de: goto 0ec
      // 0e1: iload 5
      // 0e3: bipush 2
      // 0e4: if_icmple 0eb
      // 0e7: bipush 4
      // 0e8: goto 0ec
      // 0eb: bipush 2
      // 0ec: istore 6
      // 0ee: iload 6
      // 0f0: bipush 4
      // 0f1: imul
      // 0f2: newarray 8
      // 0f4: astore 7
      // 0f6: aload 0
      // 0f7: new java/awt/image/DataBufferByte
      // 0fa: dup
      // 0fb: aload 7
      // 0fd: iload 5
      // 0ff: bipush 4
      // 100: imul
      // 101: invokespecial java/awt/image/DataBufferByte.<init> ([BI)V
      // 104: iload 5
      // 106: bipush 1
      // 107: iload 5
      // 109: bipush 4
      // 10a: imul
      // 10b: bipush 4
      // 10c: bipush 4
      // 10d: newarray 10
      // 10f: dup
      // 110: bipush 0
      // 111: bipush 0
      // 112: iastore
      // 113: dup
      // 114: bipush 1
      // 115: bipush 1
      // 116: iastore
      // 117: dup
      // 118: bipush 2
      // 119: bipush 2
      // 11a: iastore
      // 11b: dup
      // 11c: bipush 3
      // 11d: bipush 3
      // 11e: iastore
      // 11f: aconst_null
      // 120: invokestatic java/awt/image/Raster.createInterleavedRaster (Ljava/awt/image/DataBuffer;IIII[ILjava/awt/Point;)Ljava/awt/image/WritableRaster;
      // 123: bipush 0
      // 124: aconst_null
      // 125: iload 5
      // 127: bipush 1
      // 128: invokevirtual net/millida/vendor/webp/lossless/VP8LDecoder.readVP8Lossless (Ljava/awt/image/WritableRaster;ZLjavax/imageio/ImageReadParam;II)V
      // 12b: bipush 4
      // 12c: istore 8
      // 12e: iload 8
      // 130: aload 7
      // 132: arraylength
      // 133: if_icmpge 14c
      // 136: aload 7
      // 138: iload 8
      // 13a: dup2
      // 13b: baload
      // 13c: aload 7
      // 13e: iload 8
      // 140: bipush 4
      // 141: isub
      // 142: baload
      // 143: iadd
      // 144: i2b
      // 145: bastore
      // 146: iinc 8 1
      // 149: goto 12e
      // 14c: iload 5
      // 14e: bipush 16
      // 150: if_icmple 157
      // 153: bipush 0
      // 154: goto 16c
      // 157: iload 5
      // 159: bipush 4
      // 15a: if_icmple 161
      // 15d: bipush 1
      // 15e: goto 16c
      // 161: iload 5
      // 163: bipush 2
      // 164: if_icmple 16b
      // 167: bipush 2
      // 168: goto 16c
      // 16b: bipush 3
      // 16c: i2b
      // 16d: istore 8
      // 16f: iload 1
      // 170: iload 8
      // 172: invokestatic net/millida/vendor/webp/lossless/VP8LDecoder.subSampleSize (II)I
      // 175: istore 1
      // 176: aload 3
      // 177: bipush 0
      // 178: new net/millida/vendor/webp/lossless/ColorIndexingTransform
      // 17b: dup
      // 17c: aload 7
      // 17e: iload 8
      // 180: invokespecial net/millida/vendor/webp/lossless/ColorIndexingTransform.<init> ([BB)V
      // 183: invokeinterface java/util/List.add (ILjava/lang/Object;)V 3
      // 188: goto 1a8
      // 18b: new java/lang/AssertionError
      // 18e: dup
      // 18f: new java/lang/StringBuilder
      // 192: dup
      // 193: invokespecial java/lang/StringBuilder.<init> ()V
      // 196: ldc_w "Invalid transformType: "
      // 199: invokevirtual java/lang/StringBuilder.append (Ljava/lang/String;)Ljava/lang/StringBuilder;
      // 19c: iload 4
      // 19e: invokevirtual java/lang/StringBuilder.append (I)Ljava/lang/StringBuilder;
      // 1a1: invokevirtual java/lang/StringBuilder.toString ()Ljava/lang/String;
      // 1a4: invokespecial java/lang/AssertionError.<init> (Ljava/lang/Object;)V
      // 1a7: athrow
      // 1a8: iload 1
      // 1a9: ireturn
   }

   private HuffmanInfo readHuffmanCodes(int xSize, int ySize, int colorCacheBits, boolean readMetaCodes) throws IOException {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: bipush 1
      // 001: istore 5
      // 003: bipush 0
      // 004: istore 8
      // 006: aconst_null
      // 007: astore 9
      // 009: iload 4
      // 00b: ifeq 0ca
      // 00e: aload 0
      // 00f: getfield net/millida/vendor/webp/lossless/VP8LDecoder.lsbBitReader Lnet/millida/vendor/webp/LSBBitReader;
      // 012: invokevirtual net/millida/vendor/webp/LSBBitReader.readBit ()I
      // 015: bipush 1
      // 016: if_icmpne 0ca
      // 019: aload 0
      // 01a: getfield net/millida/vendor/webp/lossless/VP8LDecoder.lsbBitReader Lnet/millida/vendor/webp/LSBBitReader;
      // 01d: bipush 3
      // 01e: invokevirtual net/millida/vendor/webp/LSBBitReader.readBits (I)J
      // 021: l2i
      // 022: bipush 2
      // 023: iadd
      // 024: istore 8
      // 026: iload 1
      // 027: iload 8
      // 029: invokestatic net/millida/vendor/webp/lossless/VP8LDecoder.subSampleSize (II)I
      // 02c: istore 6
      // 02e: iload 2
      // 02f: iload 8
      // 031: invokestatic net/millida/vendor/webp/lossless/VP8LDecoder.subSampleSize (II)I
      // 034: istore 7
      // 036: bipush 3
      // 037: iload 6
      // 039: iload 7
      // 03b: bipush 4
      // 03c: newarray 10
      // 03e: dup
      // 03f: bipush 0
      // 040: ldc_w 65280
      // 043: iastore
      // 044: dup
      // 045: bipush 1
      // 046: sipush 255
      // 049: iastore
      // 04a: dup
      // 04b: bipush 2
      // 04c: ldc_w -16777216
      // 04f: iastore
      // 050: dup
      // 051: bipush 3
      // 052: ldc_w 16711680
      // 055: iastore
      // 056: aconst_null
      // 057: invokestatic java/awt/image/Raster.createPackedRaster (III[ILjava/awt/Point;)Ljava/awt/image/WritableRaster;
      // 05a: astore 10
      // 05c: aload 0
      // 05d: aload 10
      // 05f: invokestatic net/millida/vendor/webp/RasterUtils.asByteRaster (Ljava/awt/image/WritableRaster;)Ljava/awt/image/WritableRaster;
      // 062: bipush 0
      // 063: aconst_null
      // 064: iload 6
      // 066: iload 7
      // 068: invokevirtual net/millida/vendor/webp/lossless/VP8LDecoder.readVP8Lossless (Ljava/awt/image/WritableRaster;ZLjavax/imageio/ImageReadParam;II)V
      // 06b: aload 10
      // 06d: invokevirtual java/awt/image/WritableRaster.getDataBuffer ()Ljava/awt/image/DataBuffer;
      // 070: checkcast java/awt/image/DataBufferInt
      // 073: invokevirtual java/awt/image/DataBufferInt.getData ()[I
      // 076: astore 11
      // 078: ldc_w -2147483648
      // 07b: istore 12
      // 07d: aload 11
      // 07f: astore 13
      // 081: aload 13
      // 083: arraylength
      // 084: istore 14
      // 086: bipush 0
      // 087: istore 15
      // 089: iload 15
      // 08b: iload 14
      // 08d: if_icmpge 0aa
      // 090: aload 13
      // 092: iload 15
      // 094: iaload
      // 095: istore 16
      // 097: iload 12
      // 099: iload 16
      // 09b: ldc_w 65535
      // 09e: iand
      // 09f: invokestatic java/lang/Math.max (II)I
      // 0a2: istore 12
      // 0a4: iinc 15 1
      // 0a7: goto 089
      // 0aa: iload 12
      // 0ac: bipush 1
      // 0ad: iadd
      // 0ae: istore 5
      // 0b0: aload 10
      // 0b2: invokevirtual java/awt/image/WritableRaster.getDataBuffer ()Ljava/awt/image/DataBuffer;
      // 0b5: iload 6
      // 0b7: iload 7
      // 0b9: iload 6
      // 0bb: bipush 1
      // 0bc: newarray 10
      // 0be: dup
      // 0bf: bipush 0
      // 0c0: ldc_w 65535
      // 0c3: iastore
      // 0c4: aconst_null
      // 0c5: invokestatic java/awt/image/Raster.createPackedRaster (Ljava/awt/image/DataBuffer;III[ILjava/awt/Point;)Ljava/awt/image/WritableRaster;
      // 0c8: astore 9
      // 0ca: iload 5
      // 0cc: anewarray 265
      // 0cf: astore 10
      // 0d1: bipush 0
      // 0d2: istore 11
      // 0d4: iload 11
      // 0d6: aload 10
      // 0d8: arraylength
      // 0d9: if_icmpge 0f3
      // 0dc: aload 10
      // 0de: iload 11
      // 0e0: new net/millida/vendor/webp/lossless/HuffmanCodeGroup
      // 0e3: dup
      // 0e4: aload 0
      // 0e5: getfield net/millida/vendor/webp/lossless/VP8LDecoder.lsbBitReader Lnet/millida/vendor/webp/LSBBitReader;
      // 0e8: iload 3
      // 0e9: invokespecial net/millida/vendor/webp/lossless/HuffmanCodeGroup.<init> (Lnet/millida/vendor/webp/LSBBitReader;I)V
      // 0ec: aastore
      // 0ed: iinc 11 1
      // 0f0: goto 0d4
      // 0f3: new net/millida/vendor/webp/lossless/HuffmanInfo
      // 0f6: dup
      // 0f7: aload 9
      // 0f9: iload 8
      // 0fb: aload 10
      // 0fd: invokespecial net/millida/vendor/webp/lossless/HuffmanInfo.<init> (Ljava/awt/image/Raster;I[Lnet/millida/vendor/webp/lossless/HuffmanCodeGroup;)V
      // 100: areturn
   }

   private static int subSampleSize(int size, int samplingBits) {
      return size + (1 << samplingBits) - 1 >> samplingBits;
   }
}
