package net.millida.vendor.webp.lossless;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.millida.vendor.webp.LSBBitReader;

final class HuffmanTable {
   private static final int LEVEL1_BITS = 8;
   private static final int[] L_CODE_ORDER = new int[]{17, 18, 0, 1, 2, 3, 4, 5, 16, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15};
   private final int[] level1 = new int[256];
   private final List<int[]> level2 = new ArrayList<>();

   public HuffmanTable(LSBBitReader lsbBitReader, int alphabetSize) throws IOException {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 00: aload 0
      // 01: invokespecial java/lang/Object.<init> ()V
      // 04: aload 0
      // 05: sipush 256
      // 08: newarray 10
      // 0a: putfield net/millida/vendor/webp/lossless/HuffmanTable.level1 [I
      // 0d: aload 0
      // 0e: new java/util/ArrayList
      // 11: dup
      // 12: invokespecial java/util/ArrayList.<init> ()V
      // 15: putfield net/millida/vendor/webp/lossless/HuffmanTable.level2 Ljava/util/List;
      // 18: aload 1
      // 19: invokevirtual net/millida/vendor/webp/LSBBitReader.readBit ()I
      // 1c: bipush 1
      // 1d: if_icmpne 24
      // 20: bipush 1
      // 21: goto 25
      // 24: bipush 0
      // 25: istore 3
      // 26: iload 3
      // 27: ifeq 9e
      // 2a: aload 1
      // 2b: invokevirtual net/millida/vendor/webp/LSBBitReader.readBit ()I
      // 2e: bipush 1
      // 2f: iadd
      // 30: istore 4
      // 32: aload 1
      // 33: invokevirtual net/millida/vendor/webp/LSBBitReader.readBit ()I
      // 36: bipush 1
      // 37: if_icmpne 3e
      // 3a: bipush 1
      // 3b: goto 3f
      // 3e: bipush 0
      // 3f: istore 5
      // 41: aload 1
      // 42: iload 5
      // 44: ifeq 4c
      // 47: bipush 8
      // 49: goto 4d
      // 4c: bipush 1
      // 4d: invokevirtual net/millida/vendor/webp/LSBBitReader.readBits (I)J
      // 50: l2i
      // 51: i2s
      // 52: istore 6
      // 54: iload 4
      // 56: bipush 2
      // 57: if_icmpne 92
      // 5a: aload 1
      // 5b: bipush 8
      // 5d: invokevirtual net/millida/vendor/webp/LSBBitReader.readBits (I)J
      // 60: l2i
      // 61: i2s
      // 62: istore 7
      // 64: bipush 0
      // 65: istore 8
      // 67: iload 8
      // 69: sipush 256
      // 6c: if_icmpge 8f
      // 6f: aload 0
      // 70: getfield net/millida/vendor/webp/lossless/HuffmanTable.level1 [I
      // 73: iload 8
      // 75: ldc 65536
      // 77: iload 6
      // 79: ior
      // 7a: iastore
      // 7b: aload 0
      // 7c: getfield net/millida/vendor/webp/lossless/HuffmanTable.level1 [I
      // 7f: iload 8
      // 81: bipush 1
      // 82: iadd
      // 83: ldc 65536
      // 85: iload 7
      // 87: ior
      // 88: iastore
      // 89: iinc 8 2
      // 8c: goto 67
      // 8f: goto 9b
      // 92: aload 0
      // 93: getfield net/millida/vendor/webp/lossless/HuffmanTable.level1 [I
      // 96: iload 6
      // 98: invokestatic java/util/Arrays.fill ([II)V
      // 9b: goto f2
      // 9e: aload 1
      // 9f: bipush 4
      // a0: invokevirtual net/millida/vendor/webp/LSBBitReader.readBits (I)J
      // a3: ldc2_w 4
      // a6: ladd
      // a7: l2i
      // a8: istore 4
      // aa: getstatic net/millida/vendor/webp/lossless/HuffmanTable.L_CODE_ORDER [I
      // ad: arraylength
      // ae: newarray 9
      // b0: astore 5
      // b2: bipush 0
      // b3: istore 6
      // b5: bipush 0
      // b6: istore 7
      // b8: iload 7
      // ba: iload 4
      // bc: if_icmpge e1
      // bf: aload 1
      // c0: bipush 3
      // c1: invokevirtual net/millida/vendor/webp/LSBBitReader.readBits (I)J
      // c4: l2i
      // c5: i2s
      // c6: istore 8
      // c8: aload 5
      // ca: getstatic net/millida/vendor/webp/lossless/HuffmanTable.L_CODE_ORDER [I
      // cd: iload 7
      // cf: iaload
      // d0: iload 8
      // d2: sastore
      // d3: iload 8
      // d5: ifle db
      // d8: iinc 6 1
      // db: iinc 7 1
      // de: goto b8
      // e1: aload 1
      // e2: aload 5
      // e4: iload 2
      // e5: iload 6
      // e7: invokestatic net/millida/vendor/webp/lossless/HuffmanTable.readCodeLengths (Lnet/millida/vendor/webp/LSBBitReader;[SII)[S
      // ea: astore 7
      // ec: aload 0
      // ed: aload 7
      // ef: invokespecial net/millida/vendor/webp/lossless/HuffmanTable.buildFromLengths ([S)V
      // f2: return
   }

   private HuffmanTable(short[] codeLengths, int numPosCodeLens) {
      this.buildFromLengths(codeLengths, numPosCodeLens);
   }

   private void buildFromLengths(short[] codeLengths) {
      int numPosCodeLens = 0;

      for (short codeLength : codeLengths) {
         if (codeLength != 0) {
            numPosCodeLens++;
         }
      }

      this.buildFromLengths(codeLengths, numPosCodeLens);
   }

   private void buildFromLengths(short[] codeLengths, int numPosCodeLens) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: iload 2
      // 001: newarray 10
      // 003: astore 3
      // 004: bipush 0
      // 005: istore 4
      // 007: bipush 0
      // 008: istore 5
      // 00a: iload 5
      // 00c: aload 1
      // 00d: arraylength
      // 00e: if_icmpge 02f
      // 011: aload 1
      // 012: iload 5
      // 014: saload
      // 015: ifeq 029
      // 018: aload 3
      // 019: iload 4
      // 01b: iinc 4 1
      // 01e: aload 1
      // 01f: iload 5
      // 021: saload
      // 022: bipush 16
      // 024: ishl
      // 025: iload 5
      // 027: ior
      // 028: iastore
      // 029: iinc 5 1
      // 02c: goto 00a
      // 02f: iload 2
      // 030: bipush 1
      // 031: if_icmpne 041
      // 034: aload 0
      // 035: getfield net/millida/vendor/webp/lossless/HuffmanTable.level1 [I
      // 038: aload 3
      // 039: bipush 0
      // 03a: iaload
      // 03b: ldc 65535
      // 03d: iand
      // 03e: invokestatic java/util/Arrays.fill ([II)V
      // 041: aload 3
      // 042: invokestatic java/util/Arrays.sort ([I)V
      // 045: bipush 0
      // 046: istore 5
      // 048: bipush -1
      // 049: istore 6
      // 04b: aconst_null
      // 04c: astore 7
      // 04e: bipush 0
      // 04f: istore 8
      // 051: iload 8
      // 053: aload 3
      // 054: arraylength
      // 055: if_icmpge 15e
      // 058: aload 3
      // 059: iload 8
      // 05b: iaload
      // 05c: istore 9
      // 05e: iload 9
      // 060: bipush 16
      // 062: iushr
      // 063: istore 10
      // 065: iload 10
      // 067: bipush 8
      // 069: if_icmpgt 092
      // 06c: iload 5
      // 06e: istore 11
      // 070: iload 11
      // 072: aload 0
      // 073: getfield net/millida/vendor/webp/lossless/HuffmanTable.level1 [I
      // 076: arraylength
      // 077: if_icmpge 08f
      // 07a: aload 0
      // 07b: getfield net/millida/vendor/webp/lossless/HuffmanTable.level1 [I
      // 07e: iload 11
      // 080: iload 9
      // 082: iastore
      // 083: iload 11
      // 085: bipush 1
      // 086: iload 10
      // 088: ishl
      // 089: iadd
      // 08a: istore 11
      // 08c: goto 070
      // 08f: goto 14e
      // 092: iload 5
      // 094: sipush 255
      // 097: iand
      // 098: iload 6
      // 09a: if_icmpeq 11d
      // 09d: iload 10
      // 09f: istore 11
      // 0a1: iload 8
      // 0a3: istore 12
      // 0a5: bipush 1
      // 0a6: iload 10
      // 0a8: bipush 8
      // 0aa: isub
      // 0ab: ishl
      // 0ac: istore 13
      // 0ae: iload 12
      // 0b0: aload 3
      // 0b1: arraylength
      // 0b2: if_icmpge 0df
      // 0b5: iload 13
      // 0b7: ifle 0df
      // 0ba: aload 3
      // 0bb: iload 12
      // 0bd: iaload
      // 0be: bipush 16
      // 0c0: iushr
      // 0c1: istore 14
      // 0c3: iload 14
      // 0c5: iload 11
      // 0c7: if_icmpeq 0d6
      // 0ca: iinc 11 1
      // 0cd: iload 13
      // 0cf: bipush 1
      // 0d0: ishl
      // 0d1: istore 13
      // 0d3: goto 0c3
      // 0d6: iinc 12 1
      // 0d9: iinc 13 -1
      // 0dc: goto 0ae
      // 0df: iload 11
      // 0e1: bipush 8
      // 0e3: isub
      // 0e4: istore 12
      // 0e6: bipush 1
      // 0e7: iload 12
      // 0e9: ishl
      // 0ea: newarray 10
      // 0ec: astore 7
      // 0ee: iload 5
      // 0f0: sipush 255
      // 0f3: iand
      // 0f4: istore 6
      // 0f6: aload 0
      // 0f7: getfield net/millida/vendor/webp/lossless/HuffmanTable.level2 Ljava/util/List;
      // 0fa: aload 7
      // 0fc: invokeinterface java/util/List.add (Ljava/lang/Object;)Z 2
      // 101: pop
      // 102: aload 0
      // 103: getfield net/millida/vendor/webp/lossless/HuffmanTable.level1 [I
      // 106: iload 6
      // 108: bipush 8
      // 10a: iload 12
      // 10c: iadd
      // 10d: bipush 16
      // 10f: ishl
      // 110: aload 0
      // 111: getfield net/millida/vendor/webp/lossless/HuffmanTable.level2 Ljava/util/List;
      // 114: invokeinterface java/util/List.size ()I 1
      // 119: bipush 1
      // 11a: isub
      // 11b: ior
      // 11c: iastore
      // 11d: iload 5
      // 11f: bipush 8
      // 121: iushr
      // 122: istore 11
      // 124: iload 11
      // 126: aload 7
      // 128: arraylength
      // 129: if_icmpge 14e
      // 12c: aload 7
      // 12e: iload 11
      // 130: iload 10
      // 132: bipush 8
      // 134: isub
      // 135: bipush 16
      // 137: ishl
      // 138: iload 9
      // 13a: ldc 65535
      // 13c: iand
      // 13d: ior
      // 13e: iastore
      // 13f: iload 11
      // 141: bipush 1
      // 142: iload 10
      // 144: bipush 8
      // 146: isub
      // 147: ishl
      // 148: iadd
      // 149: istore 11
      // 14b: goto 124
      // 14e: aload 0
      // 14f: iload 5
      // 151: iload 10
      // 153: invokespecial net/millida/vendor/webp/lossless/HuffmanTable.nextCode (II)I
      // 156: istore 5
      // 158: iinc 8 1
      // 15b: goto 051
      // 15e: return
   }

   private int nextCode(int code, int length) {
      int a = ~code & (1 << length) - 1;
      int step = Integer.highestOneBit(a);
      return code & step - 1 | step;
   }

   private static short[] readCodeLengths(LSBBitReader lsbBitReader, short[] aCodeLengths, int alphabetSize, int numPosCodeLens) throws IOException {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: new net/millida/vendor/webp/lossless/HuffmanTable
      // 003: dup
      // 004: aload 1
      // 005: iload 3
      // 006: invokespecial net/millida/vendor/webp/lossless/HuffmanTable.<init> ([SI)V
      // 009: astore 4
      // 00b: aload 0
      // 00c: invokevirtual net/millida/vendor/webp/LSBBitReader.readBit ()I
      // 00f: bipush 1
      // 010: if_icmpne 033
      // 013: ldc2_w 2
      // 016: ldc2_w 2
      // 019: aload 0
      // 01a: bipush 3
      // 01b: invokevirtual net/millida/vendor/webp/LSBBitReader.readBits (I)J
      // 01e: lmul
      // 01f: ladd
      // 020: l2i
      // 021: istore 6
      // 023: ldc2_w 2
      // 026: aload 0
      // 027: iload 6
      // 029: invokevirtual net/millida/vendor/webp/LSBBitReader.readBits (I)J
      // 02c: ladd
      // 02d: l2i
      // 02e: istore 5
      // 030: goto 036
      // 033: iload 2
      // 034: istore 5
      // 036: iload 2
      // 037: newarray 9
      // 039: astore 6
      // 03b: bipush 8
      // 03d: istore 7
      // 03f: bipush 0
      // 040: istore 8
      // 042: iload 8
      // 044: iload 2
      // 045: if_icmpge 119
      // 048: iload 5
      // 04a: ifle 119
      // 04d: aload 4
      // 04f: aload 0
      // 050: invokevirtual net/millida/vendor/webp/lossless/HuffmanTable.readSymbol (Lnet/millida/vendor/webp/LSBBitReader;)S
      // 053: istore 9
      // 055: iload 9
      // 057: bipush 16
      // 059: if_icmpge 06f
      // 05c: aload 6
      // 05e: iload 8
      // 060: iload 9
      // 062: sastore
      // 063: iload 9
      // 065: ifeq 110
      // 068: iload 9
      // 06a: istore 7
      // 06c: goto 110
      // 06f: bipush 0
      // 070: istore 10
      // 072: iload 9
      // 074: tableswitch 61 16 18 28 41 50
      // 090: iload 7
      // 092: istore 10
      // 094: bipush 2
      // 095: istore 11
      // 097: bipush 3
      // 098: istore 12
      // 09a: goto 0bb
      // 09d: bipush 3
      // 09e: istore 11
      // 0a0: bipush 3
      // 0a1: istore 12
      // 0a3: goto 0bb
      // 0a6: bipush 7
      // 0a8: istore 11
      // 0aa: bipush 11
      // 0ac: istore 12
      // 0ae: goto 0bb
      // 0b1: new javax/imageio/IIOException
      // 0b4: dup
      // 0b5: ldc "Huffman: Unreachable: Decoded Code Length > 18."
      // 0b7: invokespecial javax/imageio/IIOException.<init> (Ljava/lang/String;)V
      // 0ba: athrow
      // 0bb: aload 0
      // 0bc: iload 11
      // 0be: invokevirtual net/millida/vendor/webp/LSBBitReader.readBits (I)J
      // 0c1: iload 12
      // 0c3: i2l
      // 0c4: ladd
      // 0c5: l2i
      // 0c6: istore 13
      // 0c8: iload 8
      // 0ca: iload 13
      // 0cc: iadd
      // 0cd: iload 2
      // 0ce: if_icmple 0f9
      // 0d1: new javax/imageio/IIOException
      // 0d4: dup
      // 0d5: ldc "Huffman: Code length repeat count overflows alphabet: Start index: %d, count: %d, alphabet size: %d"
      // 0d7: bipush 3
      // 0d8: anewarray 4
      // 0db: dup
      // 0dc: bipush 0
      // 0dd: iload 8
      // 0df: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
      // 0e2: aastore
      // 0e3: dup
      // 0e4: bipush 1
      // 0e5: iload 13
      // 0e7: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
      // 0ea: aastore
      // 0eb: dup
      // 0ec: bipush 2
      // 0ed: iload 2
      // 0ee: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
      // 0f1: aastore
      // 0f2: invokestatic java/lang/String.format (Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;
      // 0f5: invokespecial javax/imageio/IIOException.<init> (Ljava/lang/String;)V
      // 0f8: athrow
      // 0f9: aload 6
      // 0fb: iload 8
      // 0fd: iload 8
      // 0ff: iload 13
      // 101: iadd
      // 102: iload 10
      // 104: invokestatic java/util/Arrays.fill ([SIIS)V
      // 107: iload 8
      // 109: iload 13
      // 10b: bipush 1
      // 10c: isub
      // 10d: iadd
      // 10e: istore 8
      // 110: iinc 8 1
      // 113: iinc 5 -1
      // 116: goto 042
      // 119: aload 6
      // 11b: areturn
   }

   public short readSymbol(LSBBitReader lsbBitReader) throws IOException {
      int index = (int)lsbBitReader.peekBits(8);
      int lengthAndSymbol = this.level1[index];
      int length = lengthAndSymbol >>> 16;
      if (length > 8) {
         lsbBitReader.readBits(8);
         int level2Index = (int)lsbBitReader.peekBits(length - 8);
         lengthAndSymbol = this.level2.get(lengthAndSymbol & 65535)[level2Index];
         length = lengthAndSymbol >>> 16;
      }

      lsbBitReader.readBits(length);
      return (short)(lengthAndSymbol & 65535);
   }
}
