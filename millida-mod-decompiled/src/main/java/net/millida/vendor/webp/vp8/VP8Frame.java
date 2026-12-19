package net.millida.vendor.webp.vp8;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.awt.image.WritableRaster;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageReadParam;
import javax.imageio.event.IIOReadProgressListener;
import javax.imageio.stream.ImageInputStream;
import net.millida.vendor.webp.YCbCrConverter;

public final class VP8Frame {
   private static final int BLOCK_TYPES = 4;
   private static final int COEF_BANDS = 8;
   private static final int MAX_ENTROPY_TOKENS = 12;
   private static final int MAX_MODE_LF_DELTAS = 4;
   private static final int MAX_REF_LF_DELTAS = 4;
   private static final int PREV_COEF_CONTEXTS = 3;
   private IIOReadProgressListener listener = null;
   private final int[][][][] coefProbs;
   private int filterLevel;
   private final ImageInputStream frame;
   private final boolean debug;
   private int frameType;
   private int height;
   private int macroBlockCols;
   private int macroBlockNoCoeffSkip;
   private int macroBlockRows;
   private MacroBlock[][] macroBlocks;
   private int macroBlockSegementAbsoluteDelta;
   private int[] macroBlockSegmentTreeProbs;
   private final int[] modeLoopFilterDeltas = new int[4];
   private int modeRefLoopFilterDeltaEnabled;
   private int modeRefLoopFilterDeltaUpdate;
   private int multiTokenPartition = 0;
   private long offset;
   private final int[] refLoopFilterDeltas = new int[4];
   private int refreshEntropyProbs;
   private int refreshLastFrame;
   private int segmentationIsEnabled;
   private SegmentQuants segmentQuants;
   private int sharpnessLevel;
   private boolean simpleFilter;
   private BoolDecoder tokenBoolDecoder;
   private final List<BoolDecoder> tokenBoolDecoders;
   private int updateMacroBlockSegmentationMap;
   private int updateMacroBlockSegmentatonData;
   private int width;
   private final byte[] yuv = new byte[3];
   private final byte[] rgb = new byte[4];

   public VP8Frame(ImageInputStream stream, boolean debug) throws IOException {
      this.frame = stream;
      this.debug = debug;
      this.offset = this.frame.getStreamPosition();
      this.coefProbs = Globals.getDefaultCoefProbs();
      this.tokenBoolDecoders = new ArrayList<>();
   }

   public void setProgressListener(IIOReadProgressListener listener) {
      this.listener = listener;
   }

   private void createMacroBlocks() {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 00: aload 0
      // 01: aload 0
      // 02: getfield net/millida/vendor/webp/vp8/VP8Frame.macroBlockRows I
      // 05: bipush 2
      // 06: iadd
      // 07: aload 0
      // 08: getfield net/millida/vendor/webp/vp8/VP8Frame.macroBlockCols I
      // 0b: bipush 2
      // 0c: iadd
      // 0d: multianewarray 120 2
      // 11: putfield net/millida/vendor/webp/vp8/VP8Frame.macroBlocks [[Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 14: bipush 0
      // 15: istore 1
      // 16: iload 1
      // 17: aload 0
      // 18: getfield net/millida/vendor/webp/vp8/VP8Frame.macroBlockRows I
      // 1b: bipush 2
      // 1c: iadd
      // 1d: if_icmpge 4d
      // 20: bipush 0
      // 21: istore 2
      // 22: iload 2
      // 23: aload 0
      // 24: getfield net/millida/vendor/webp/vp8/VP8Frame.macroBlockCols I
      // 27: bipush 2
      // 28: iadd
      // 29: if_icmpge 47
      // 2c: aload 0
      // 2d: getfield net/millida/vendor/webp/vp8/VP8Frame.macroBlocks [[Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 30: iload 1
      // 31: aaload
      // 32: iload 2
      // 33: new net/millida/vendor/webp/vp8/MacroBlock
      // 36: dup
      // 37: iload 2
      // 38: iload 1
      // 39: aload 0
      // 3a: getfield net/millida/vendor/webp/vp8/VP8Frame.debug Z
      // 3d: invokespecial net/millida/vendor/webp/vp8/MacroBlock.<init> (IIZ)V
      // 40: aastore
      // 41: iinc 2 1
      // 44: goto 22
      // 47: iinc 1 1
      // 4a: goto 16
      // 4d: return
   }

   public boolean decode(WritableRaster raster, ImageReadParam param) throws IOException {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: aload 0
      // 001: new net/millida/vendor/webp/vp8/SegmentQuants
      // 004: dup
      // 005: invokespecial net/millida/vendor/webp/vp8/SegmentQuants.<init> ()V
      // 008: putfield net/millida/vendor/webp/vp8/VP8Frame.segmentQuants Lnet/millida/vendor/webp/vp8/SegmentQuants;
      // 00b: aload 0
      // 00c: getfield net/millida/vendor/webp/vp8/VP8Frame.frame Ljavax/imageio/stream/ImageInputStream;
      // 00f: invokeinterface javax/imageio/stream/ImageInputStream.readUnsignedByte ()I 1
      // 014: istore 3
      // 015: aload 0
      // 016: aload 0
      // 017: iload 3
      // 018: bipush 0
      // 019: invokespecial net/millida/vendor/webp/vp8/VP8Frame.getBitAsInt (II)I
      // 01c: putfield net/millida/vendor/webp/vp8/VP8Frame.frameType I
      // 01f: aload 0
      // 020: getfield net/millida/vendor/webp/vp8/VP8Frame.frameType I
      // 023: ifeq 028
      // 026: bipush 0
      // 027: ireturn
      // 028: aload 0
      // 029: iload 3
      // 02a: bipush 1
      // 02b: invokespecial net/millida/vendor/webp/vp8/VP8Frame.getBitAsInt (II)I
      // 02e: bipush 1
      // 02f: ishl
      // 030: istore 4
      // 032: iload 4
      // 034: aload 0
      // 035: iload 3
      // 036: bipush 2
      // 037: invokespecial net/millida/vendor/webp/vp8/VP8Frame.getBitAsInt (II)I
      // 03a: bipush 1
      // 03b: ishl
      // 03c: iadd
      // 03d: istore 4
      // 03f: iload 4
      // 041: aload 0
      // 042: iload 3
      // 043: bipush 3
      // 044: invokespecial net/millida/vendor/webp/vp8/VP8Frame.getBitAsInt (II)I
      // 047: iadd
      // 048: istore 4
      // 04a: aload 0
      // 04b: iload 3
      // 04c: bipush 5
      // 04d: invokespecial net/millida/vendor/webp/vp8/VP8Frame.getBitAsInt (II)I
      // 050: istore 5
      // 052: iload 5
      // 054: aload 0
      // 055: iload 3
      // 056: bipush 6
      // 058: invokespecial net/millida/vendor/webp/vp8/VP8Frame.getBitAsInt (II)I
      // 05b: bipush 1
      // 05c: ishl
      // 05d: iadd
      // 05e: istore 5
      // 060: iload 5
      // 062: aload 0
      // 063: iload 3
      // 064: bipush 7
      // 066: invokespecial net/millida/vendor/webp/vp8/VP8Frame.getBitAsInt (II)I
      // 069: bipush 2
      // 06a: ishl
      // 06b: iadd
      // 06c: istore 5
      // 06e: aload 0
      // 06f: getfield net/millida/vendor/webp/vp8/VP8Frame.frame Ljavax/imageio/stream/ImageInputStream;
      // 072: invokeinterface javax/imageio/stream/ImageInputStream.readUnsignedByte ()I 1
      // 077: istore 3
      // 078: iload 5
      // 07a: iload 3
      // 07b: bipush 3
      // 07c: ishl
      // 07d: iadd
      // 07e: istore 5
      // 080: aload 0
      // 081: getfield net/millida/vendor/webp/vp8/VP8Frame.frame Ljavax/imageio/stream/ImageInputStream;
      // 084: invokeinterface javax/imageio/stream/ImageInputStream.readUnsignedByte ()I 1
      // 089: istore 3
      // 08a: iload 5
      // 08c: iload 3
      // 08d: bipush 11
      // 08f: ishl
      // 090: iadd
      // 091: istore 5
      // 093: aload 0
      // 094: getfield net/millida/vendor/webp/vp8/VP8Frame.frame Ljavax/imageio/stream/ImageInputStream;
      // 097: invokeinterface javax/imageio/stream/ImageInputStream.readUnsignedByte ()I 1
      // 09c: istore 3
      // 09d: aload 0
      // 09e: getfield net/millida/vendor/webp/vp8/VP8Frame.frame Ljavax/imageio/stream/ImageInputStream;
      // 0a1: invokeinterface javax/imageio/stream/ImageInputStream.readUnsignedByte ()I 1
      // 0a6: istore 3
      // 0a7: aload 0
      // 0a8: getfield net/millida/vendor/webp/vp8/VP8Frame.frame Ljavax/imageio/stream/ImageInputStream;
      // 0ab: invokeinterface javax/imageio/stream/ImageInputStream.readUnsignedByte ()I 1
      // 0b0: istore 3
      // 0b1: aload 0
      // 0b2: getfield net/millida/vendor/webp/vp8/VP8Frame.frame Ljavax/imageio/stream/ImageInputStream;
      // 0b5: invokeinterface javax/imageio/stream/ImageInputStream.readUnsignedByte ()I 1
      // 0ba: istore 3
      // 0bb: iload 3
      // 0bc: istore 6
      // 0be: aload 0
      // 0bf: getfield net/millida/vendor/webp/vp8/VP8Frame.frame Ljavax/imageio/stream/ImageInputStream;
      // 0c2: invokeinterface javax/imageio/stream/ImageInputStream.readUnsignedByte ()I 1
      // 0c7: istore 3
      // 0c8: iload 6
      // 0ca: iload 3
      // 0cb: bipush 8
      // 0cd: ishl
      // 0ce: iadd
      // 0cf: istore 6
      // 0d1: aload 0
      // 0d2: iload 6
      // 0d4: sipush 16383
      // 0d7: iand
      // 0d8: putfield net/millida/vendor/webp/vp8/VP8Frame.width I
      // 0db: aload 0
      // 0dc: getfield net/millida/vendor/webp/vp8/VP8Frame.frame Ljavax/imageio/stream/ImageInputStream;
      // 0df: invokeinterface javax/imageio/stream/ImageInputStream.readUnsignedByte ()I 1
      // 0e4: istore 3
      // 0e5: iload 3
      // 0e6: istore 7
      // 0e8: aload 0
      // 0e9: getfield net/millida/vendor/webp/vp8/VP8Frame.frame Ljavax/imageio/stream/ImageInputStream;
      // 0ec: invokeinterface javax/imageio/stream/ImageInputStream.readUnsignedByte ()I 1
      // 0f1: istore 3
      // 0f2: iload 7
      // 0f4: iload 3
      // 0f5: bipush 8
      // 0f7: ishl
      // 0f8: iadd
      // 0f9: istore 7
      // 0fb: aload 0
      // 0fc: iload 7
      // 0fe: sipush 16383
      // 101: iand
      // 102: putfield net/millida/vendor/webp/vp8/VP8Frame.height I
      // 105: aload 0
      // 106: getfield net/millida/vendor/webp/vp8/VP8Frame.width I
      // 109: istore 8
      // 10b: aload 0
      // 10c: getfield net/millida/vendor/webp/vp8/VP8Frame.height I
      // 10f: istore 9
      // 111: iload 8
      // 113: bipush 15
      // 115: iand
      // 116: ifeq 126
      // 119: iload 8
      // 11b: bipush 16
      // 11d: iload 8
      // 11f: bipush 15
      // 121: iand
      // 122: isub
      // 123: iadd
      // 124: istore 8
      // 126: iload 9
      // 128: bipush 15
      // 12a: iand
      // 12b: ifeq 13b
      // 12e: iload 9
      // 130: bipush 16
      // 132: iload 9
      // 134: bipush 15
      // 136: iand
      // 137: isub
      // 138: iadd
      // 139: istore 9
      // 13b: aload 0
      // 13c: iload 9
      // 13e: bipush 4
      // 13f: ishr
      // 140: putfield net/millida/vendor/webp/vp8/VP8Frame.macroBlockRows I
      // 143: aload 0
      // 144: iload 8
      // 146: bipush 4
      // 147: ishr
      // 148: putfield net/millida/vendor/webp/vp8/VP8Frame.macroBlockCols I
      // 14b: aload 0
      // 14c: invokespecial net/millida/vendor/webp/vp8/VP8Frame.createMacroBlocks ()V
      // 14f: aload 0
      // 150: aload 0
      // 151: getfield net/millida/vendor/webp/vp8/VP8Frame.frame Ljavax/imageio/stream/ImageInputStream;
      // 154: invokeinterface javax/imageio/stream/ImageInputStream.getStreamPosition ()J 1
      // 159: putfield net/millida/vendor/webp/vp8/VP8Frame.offset J
      // 15c: new net/millida/vendor/webp/vp8/BoolDecoder
      // 15f: dup
      // 160: aload 0
      // 161: getfield net/millida/vendor/webp/vp8/VP8Frame.frame Ljavax/imageio/stream/ImageInputStream;
      // 164: aload 0
      // 165: getfield net/millida/vendor/webp/vp8/VP8Frame.offset J
      // 168: invokespecial net/millida/vendor/webp/vp8/BoolDecoder.<init> (Ljavax/imageio/stream/ImageInputStream;J)V
      // 16b: astore 10
      // 16d: aload 0
      // 16e: getfield net/millida/vendor/webp/vp8/VP8Frame.frameType I
      // 171: ifne 182
      // 174: aload 10
      // 176: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 179: istore 11
      // 17b: aload 10
      // 17d: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 180: istore 12
      // 182: aload 0
      // 183: aload 10
      // 185: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 188: putfield net/millida/vendor/webp/vp8/VP8Frame.segmentationIsEnabled I
      // 18b: aload 0
      // 18c: getfield net/millida/vendor/webp/vp8/VP8Frame.segmentationIsEnabled I
      // 18f: ifle 275
      // 192: aload 0
      // 193: aload 10
      // 195: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 198: putfield net/millida/vendor/webp/vp8/VP8Frame.updateMacroBlockSegmentationMap I
      // 19b: aload 0
      // 19c: aload 10
      // 19e: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 1a1: putfield net/millida/vendor/webp/vp8/VP8Frame.updateMacroBlockSegmentatonData I
      // 1a4: aload 0
      // 1a5: getfield net/millida/vendor/webp/vp8/VP8Frame.updateMacroBlockSegmentatonData I
      // 1a8: ifle 275
      // 1ab: aload 0
      // 1ac: aload 10
      // 1ae: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 1b1: putfield net/millida/vendor/webp/vp8/VP8Frame.macroBlockSegementAbsoluteDelta I
      // 1b4: bipush 0
      // 1b5: istore 11
      // 1b7: iload 11
      // 1b9: bipush 4
      // 1ba: if_icmpge 1f6
      // 1bd: bipush 0
      // 1be: istore 12
      // 1c0: aload 10
      // 1c2: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 1c5: ifle 1e1
      // 1c8: aload 10
      // 1ca: getstatic net/millida/vendor/webp/vp8/Globals.vp8MacroBlockFeatureDataBits [I
      // 1cd: bipush 0
      // 1ce: iaload
      // 1cf: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readLiteral (I)I
      // 1d2: istore 12
      // 1d4: aload 10
      // 1d6: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 1d9: ifle 1e1
      // 1dc: iload 12
      // 1de: ineg
      // 1df: istore 12
      // 1e1: aload 0
      // 1e2: getfield net/millida/vendor/webp/vp8/VP8Frame.segmentQuants Lnet/millida/vendor/webp/vp8/SegmentQuants;
      // 1e5: invokevirtual net/millida/vendor/webp/vp8/SegmentQuants.getSegQuants ()[Lnet/millida/vendor/webp/vp8/SegmentQuant;
      // 1e8: iload 11
      // 1ea: aaload
      // 1eb: iload 12
      // 1ed: invokevirtual net/millida/vendor/webp/vp8/SegmentQuant.setQindex (I)V
      // 1f0: iinc 11 1
      // 1f3: goto 1b7
      // 1f6: bipush 0
      // 1f7: istore 11
      // 1f9: iload 11
      // 1fb: bipush 4
      // 1fc: if_icmpge 238
      // 1ff: bipush 0
      // 200: istore 12
      // 202: aload 10
      // 204: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 207: ifle 223
      // 20a: aload 10
      // 20c: getstatic net/millida/vendor/webp/vp8/Globals.vp8MacroBlockFeatureDataBits [I
      // 20f: bipush 1
      // 210: iaload
      // 211: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readLiteral (I)I
      // 214: istore 12
      // 216: aload 10
      // 218: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 21b: ifle 223
      // 21e: iload 12
      // 220: ineg
      // 221: istore 12
      // 223: aload 0
      // 224: getfield net/millida/vendor/webp/vp8/VP8Frame.segmentQuants Lnet/millida/vendor/webp/vp8/SegmentQuants;
      // 227: invokevirtual net/millida/vendor/webp/vp8/SegmentQuants.getSegQuants ()[Lnet/millida/vendor/webp/vp8/SegmentQuant;
      // 22a: iload 11
      // 22c: aaload
      // 22d: iload 12
      // 22f: invokevirtual net/millida/vendor/webp/vp8/SegmentQuant.setFilterStrength (I)V
      // 232: iinc 11 1
      // 235: goto 1f9
      // 238: aload 0
      // 239: getfield net/millida/vendor/webp/vp8/VP8Frame.updateMacroBlockSegmentationMap I
      // 23c: ifle 275
      // 23f: aload 0
      // 240: bipush 3
      // 241: newarray 10
      // 243: putfield net/millida/vendor/webp/vp8/VP8Frame.macroBlockSegmentTreeProbs [I
      // 246: bipush 0
      // 247: istore 11
      // 249: iload 11
      // 24b: bipush 3
      // 24c: if_icmpge 275
      // 24f: aload 10
      // 251: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 254: ifle 261
      // 257: aload 10
      // 259: bipush 8
      // 25b: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readLiteral (I)I
      // 25e: goto 264
      // 261: sipush 255
      // 264: istore 12
      // 266: aload 0
      // 267: getfield net/millida/vendor/webp/vp8/VP8Frame.macroBlockSegmentTreeProbs [I
      // 26a: iload 11
      // 26c: iload 12
      // 26e: iastore
      // 26f: iinc 11 1
      // 272: goto 249
      // 275: aload 0
      // 276: aload 10
      // 278: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 27b: ifeq 282
      // 27e: bipush 1
      // 27f: goto 283
      // 282: bipush 0
      // 283: putfield net/millida/vendor/webp/vp8/VP8Frame.simpleFilter Z
      // 286: aload 0
      // 287: aload 10
      // 289: bipush 6
      // 28b: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readLiteral (I)I
      // 28e: putfield net/millida/vendor/webp/vp8/VP8Frame.filterLevel I
      // 291: aload 0
      // 292: aload 10
      // 294: bipush 3
      // 295: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readLiteral (I)I
      // 298: putfield net/millida/vendor/webp/vp8/VP8Frame.sharpnessLevel I
      // 29b: aload 0
      // 29c: aload 10
      // 29e: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 2a1: putfield net/millida/vendor/webp/vp8/VP8Frame.modeRefLoopFilterDeltaEnabled I
      // 2a4: aload 0
      // 2a5: getfield net/millida/vendor/webp/vp8/VP8Frame.modeRefLoopFilterDeltaEnabled I
      // 2a8: ifle 335
      // 2ab: aload 0
      // 2ac: aload 10
      // 2ae: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 2b1: putfield net/millida/vendor/webp/vp8/VP8Frame.modeRefLoopFilterDeltaUpdate I
      // 2b4: aload 0
      // 2b5: getfield net/millida/vendor/webp/vp8/VP8Frame.modeRefLoopFilterDeltaUpdate I
      // 2b8: ifle 335
      // 2bb: bipush 0
      // 2bc: istore 11
      // 2be: iload 11
      // 2c0: bipush 4
      // 2c1: if_icmpge 2f8
      // 2c4: aload 10
      // 2c6: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 2c9: ifle 2f2
      // 2cc: aload 0
      // 2cd: getfield net/millida/vendor/webp/vp8/VP8Frame.refLoopFilterDeltas [I
      // 2d0: iload 11
      // 2d2: aload 10
      // 2d4: bipush 6
      // 2d6: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readLiteral (I)I
      // 2d9: iastore
      // 2da: aload 10
      // 2dc: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 2df: ifle 2f2
      // 2e2: aload 0
      // 2e3: getfield net/millida/vendor/webp/vp8/VP8Frame.refLoopFilterDeltas [I
      // 2e6: iload 11
      // 2e8: aload 0
      // 2e9: getfield net/millida/vendor/webp/vp8/VP8Frame.refLoopFilterDeltas [I
      // 2ec: iload 11
      // 2ee: iaload
      // 2ef: bipush -1
      // 2f0: imul
      // 2f1: iastore
      // 2f2: iinc 11 1
      // 2f5: goto 2be
      // 2f8: bipush 0
      // 2f9: istore 11
      // 2fb: iload 11
      // 2fd: bipush 4
      // 2fe: if_icmpge 335
      // 301: aload 10
      // 303: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 306: ifle 32f
      // 309: aload 0
      // 30a: getfield net/millida/vendor/webp/vp8/VP8Frame.modeLoopFilterDeltas [I
      // 30d: iload 11
      // 30f: aload 10
      // 311: bipush 6
      // 313: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readLiteral (I)I
      // 316: iastore
      // 317: aload 10
      // 319: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 31c: ifle 32f
      // 31f: aload 0
      // 320: getfield net/millida/vendor/webp/vp8/VP8Frame.modeLoopFilterDeltas [I
      // 323: iload 11
      // 325: aload 0
      // 326: getfield net/millida/vendor/webp/vp8/VP8Frame.modeLoopFilterDeltas [I
      // 329: iload 11
      // 32b: iaload
      // 32c: bipush -1
      // 32d: imul
      // 32e: iastore
      // 32f: iinc 11 1
      // 332: goto 2fb
      // 335: aload 0
      // 336: aload 10
      // 338: iload 5
      // 33a: aload 0
      // 33b: getfield net/millida/vendor/webp/vp8/VP8Frame.offset J
      // 33e: invokespecial net/millida/vendor/webp/vp8/VP8Frame.setupTokenDecoder (Lnet/millida/vendor/webp/vp8/BoolDecoder;IJ)V
      // 341: aload 10
      // 343: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.seek ()V
      // 346: aload 0
      // 347: getfield net/millida/vendor/webp/vp8/VP8Frame.segmentQuants Lnet/millida/vendor/webp/vp8/SegmentQuants;
      // 34a: aload 10
      // 34c: aload 0
      // 34d: getfield net/millida/vendor/webp/vp8/VP8Frame.segmentationIsEnabled I
      // 350: bipush 1
      // 351: if_icmpne 358
      // 354: bipush 1
      // 355: goto 359
      // 358: bipush 0
      // 359: aload 0
      // 35a: getfield net/millida/vendor/webp/vp8/VP8Frame.macroBlockSegementAbsoluteDelta I
      // 35d: bipush 1
      // 35e: if_icmpne 365
      // 361: bipush 1
      // 362: goto 366
      // 365: bipush 0
      // 366: invokevirtual net/millida/vendor/webp/vp8/SegmentQuants.parse (Lnet/millida/vendor/webp/vp8/BoolDecoder;ZZ)V
      // 369: aload 0
      // 36a: getfield net/millida/vendor/webp/vp8/VP8Frame.frameType I
      // 36d: ifeq 37a
      // 370: new java/lang/IllegalArgumentException
      // 373: dup
      // 374: ldc "Bad input: Not an Intra frame"
      // 376: invokespecial java/lang/IllegalArgumentException.<init> (Ljava/lang/String;)V
      // 379: athrow
      // 37a: aload 0
      // 37b: aload 10
      // 37d: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 380: putfield net/millida/vendor/webp/vp8/VP8Frame.refreshEntropyProbs I
      // 383: aload 0
      // 384: getfield net/millida/vendor/webp/vp8/VP8Frame.refreshEntropyProbs I
      // 387: ifle 38a
      // 38a: aload 0
      // 38b: bipush 0
      // 38c: putfield net/millida/vendor/webp/vp8/VP8Frame.refreshLastFrame I
      // 38f: aload 0
      // 390: getfield net/millida/vendor/webp/vp8/VP8Frame.frameType I
      // 393: ifne 39e
      // 396: aload 0
      // 397: bipush 1
      // 398: putfield net/millida/vendor/webp/vp8/VP8Frame.refreshLastFrame I
      // 39b: goto 3a7
      // 39e: aload 0
      // 39f: aload 10
      // 3a1: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 3a4: putfield net/millida/vendor/webp/vp8/VP8Frame.refreshLastFrame I
      // 3a7: bipush 0
      // 3a8: istore 11
      // 3aa: iload 11
      // 3ac: bipush 4
      // 3ad: if_icmpge 417
      // 3b0: bipush 0
      // 3b1: istore 12
      // 3b3: iload 12
      // 3b5: bipush 8
      // 3b7: if_icmpge 411
      // 3ba: bipush 0
      // 3bb: istore 13
      // 3bd: iload 13
      // 3bf: bipush 3
      // 3c0: if_icmpge 40b
      // 3c3: bipush 0
      // 3c4: istore 14
      // 3c6: iload 14
      // 3c8: bipush 11
      // 3ca: if_icmpge 405
      // 3cd: aload 10
      // 3cf: getstatic net/millida/vendor/webp/vp8/Globals.vp8CoefUpdateProbs [[[[I
      // 3d2: iload 11
      // 3d4: aaload
      // 3d5: iload 12
      // 3d7: aaload
      // 3d8: iload 13
      // 3da: aaload
      // 3db: iload 14
      // 3dd: iaload
      // 3de: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBool (I)I
      // 3e1: ifle 3ff
      // 3e4: aload 10
      // 3e6: bipush 8
      // 3e8: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readLiteral (I)I
      // 3eb: istore 15
      // 3ed: aload 0
      // 3ee: getfield net/millida/vendor/webp/vp8/VP8Frame.coefProbs [[[[I
      // 3f1: iload 11
      // 3f3: aaload
      // 3f4: iload 12
      // 3f6: aaload
      // 3f7: iload 13
      // 3f9: aaload
      // 3fa: iload 14
      // 3fc: iload 15
      // 3fe: iastore
      // 3ff: iinc 14 1
      // 402: goto 3c6
      // 405: iinc 13 1
      // 408: goto 3bd
      // 40b: iinc 12 1
      // 40e: goto 3b3
      // 411: iinc 11 1
      // 414: goto 3aa
      // 417: aload 0
      // 418: aload 10
      // 41a: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBit ()I
      // 41d: putfield net/millida/vendor/webp/vp8/VP8Frame.macroBlockNoCoeffSkip I
      // 420: aload 0
      // 421: getfield net/millida/vendor/webp/vp8/VP8Frame.frameType I
      // 424: ifne 430
      // 427: aload 0
      // 428: aload 10
      // 42a: invokespecial net/millida/vendor/webp/vp8/VP8Frame.readModes (Lnet/millida/vendor/webp/vp8/BoolDecoder;)V
      // 42d: goto 43a
      // 430: new javax/imageio/IIOException
      // 433: dup
      // 434: ldc "Bad input: Not an Intra frame"
      // 436: invokespecial javax/imageio/IIOException.<init> (Ljava/lang/String;)V
      // 439: athrow
      // 43a: bipush 0
      // 43b: istore 11
      // 43d: bipush 1
      // 43e: aload 0
      // 43f: getfield net/millida/vendor/webp/vp8/VP8Frame.multiTokenPartition I
      // 442: ishl
      // 443: istore 12
      // 445: aload 2
      // 446: ifnull 457
      // 449: aload 2
      // 44a: invokevirtual javax/imageio/ImageReadParam.getSourceRegion ()Ljava/awt/Rectangle;
      // 44d: ifnull 457
      // 450: aload 2
      // 451: invokevirtual javax/imageio/ImageReadParam.getSourceRegion ()Ljava/awt/Rectangle;
      // 454: goto 45b
      // 457: aload 1
      // 458: invokevirtual java/awt/image/WritableRaster.getBounds ()Ljava/awt/Rectangle;
      // 45b: astore 13
      // 45d: aload 2
      // 45e: ifnull 468
      // 461: aload 2
      // 462: invokevirtual javax/imageio/ImageReadParam.getSourceXSubsampling ()I
      // 465: goto 469
      // 468: bipush 1
      // 469: istore 14
      // 46b: aload 2
      // 46c: ifnull 476
      // 46f: aload 2
      // 470: invokevirtual javax/imageio/ImageReadParam.getSourceYSubsampling ()I
      // 473: goto 477
      // 476: bipush 1
      // 477: istore 15
      // 479: bipush 0
      // 47a: istore 16
      // 47c: iload 16
      // 47e: aload 0
      // 47f: getfield net/millida/vendor/webp/vp8/VP8Frame.macroBlockRows I
      // 482: if_icmpge 4ca
      // 485: iload 12
      // 487: bipush 1
      // 488: if_icmple 4b1
      // 48b: aload 0
      // 48c: aload 0
      // 48d: getfield net/millida/vendor/webp/vp8/VP8Frame.tokenBoolDecoders Ljava/util/List;
      // 490: iload 11
      // 492: invokeinterface java/util/List.get (I)Ljava/lang/Object; 2
      // 497: checkcast net/millida/vendor/webp/vp8/BoolDecoder
      // 49a: putfield net/millida/vendor/webp/vp8/VP8Frame.tokenBoolDecoder Lnet/millida/vendor/webp/vp8/BoolDecoder;
      // 49d: aload 0
      // 49e: getfield net/millida/vendor/webp/vp8/VP8Frame.tokenBoolDecoder Lnet/millida/vendor/webp/vp8/BoolDecoder;
      // 4a1: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.seek ()V
      // 4a4: iinc 11 1
      // 4a7: iload 11
      // 4a9: iload 12
      // 4ab: if_icmpne 4b1
      // 4ae: bipush 0
      // 4af: istore 11
      // 4b1: aload 0
      // 4b2: iload 16
      // 4b4: aload 1
      // 4b5: aload 13
      // 4b7: iload 14
      // 4b9: iload 15
      // 4bb: invokespecial net/millida/vendor/webp/vp8/VP8Frame.decodeMacroBlockRow (ILjava/awt/image/WritableRaster;Ljava/awt/Rectangle;II)V
      // 4be: aload 0
      // 4bf: iload 16
      // 4c1: invokespecial net/millida/vendor/webp/vp8/VP8Frame.fireProgressUpdate (I)V
      // 4c4: iinc 16 1
      // 4c7: goto 47c
      // 4ca: bipush 1
      // 4cb: ireturn
   }

   private void decodeMacroBlockRow(int mbRow, WritableRaster raster, Rectangle region, int xSubsampling, int ySubsampling) throws IOException {
      boolean filter = this.filterLevel != 0;
      MacroBlock left = null;
      MacroBlock[] prevRow = this.macroBlocks[mbRow];
      MacroBlock[] currRow = this.macroBlocks[mbRow + 1];

      for (int mbCol = 0; mbCol < this.macroBlockCols; mbCol++) {
         MacroBlock mb = currRow[mbCol + 1];
         mb.decodeMacroBlock(this);
         mb.dequantMacroBlock(this);
         if (filter) {
            MacroBlock top = mbRow > 0 ? prevRow[mbCol + 1] : null;
            LoopFilter.loopFilterBlock(mb, left, top, this.frameType, this.simpleFilter, this.sharpnessLevel);
         }

         this.copyBlock(mb, raster, region, xSubsampling, ySubsampling);
         left = mb;
      }
   }

   private void fireProgressUpdate(int mbRow) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 00: aload 0
      // 01: getfield net/millida/vendor/webp/vp8/VP8Frame.listener Ljavax/imageio/event/IIOReadProgressListener;
      // 04: ifnull 21
      // 07: ldc_w 100.0
      // 0a: iload 1
      // 0b: bipush 1
      // 0c: iadd
      // 0d: i2f
      // 0e: aload 0
      // 0f: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getMacroBlockRows ()I
      // 12: i2f
      // 13: fdiv
      // 14: fmul
      // 15: fstore 2
      // 16: aload 0
      // 17: getfield net/millida/vendor/webp/vp8/VP8Frame.listener Ljavax/imageio/event/IIOReadProgressListener;
      // 1a: aconst_null
      // 1b: fload 2
      // 1c: invokeinterface javax/imageio/event/IIOReadProgressListener.imageProgress (Ljavax/imageio/ImageReader;F)V 3
      // 21: return
   }

   public SubBlock getAboveRightSubBlock(SubBlock sb, SubBlock.Plane plane) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: aload 1
      // 001: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMacroBlock ()Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 004: astore 4
      // 006: aload 4
      // 008: aload 1
      // 009: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubblockX (Lnet/millida/vendor/webp/vp8/SubBlock;)I
      // 00c: istore 5
      // 00e: aload 4
      // 010: aload 1
      // 011: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubblockY (Lnet/millida/vendor/webp/vp8/SubBlock;)I
      // 014: istore 6
      // 016: aload 2
      // 017: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.Y1 Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 01a: if_acmpne 126
      // 01d: iload 6
      // 01f: ifne 048
      // 022: iload 5
      // 024: bipush 3
      // 025: if_icmpge 048
      // 028: aload 0
      // 029: aload 4
      // 02b: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getX ()I
      // 02e: aload 4
      // 030: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getY ()I
      // 033: bipush 1
      // 034: isub
      // 035: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getMacroBlock (II)Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 038: astore 7
      // 03a: aload 7
      // 03c: aload 2
      // 03d: iload 5
      // 03f: bipush 1
      // 040: iadd
      // 041: bipush 3
      // 042: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 045: astore 3
      // 046: aload 3
      // 047: areturn
      // 048: iload 6
      // 04a: ifne 0f5
      // 04d: iload 5
      // 04f: bipush 3
      // 050: if_icmpne 0f5
      // 053: aload 0
      // 054: aload 4
      // 056: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getX ()I
      // 059: bipush 1
      // 05a: iadd
      // 05b: aload 4
      // 05d: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getY ()I
      // 060: bipush 1
      // 061: isub
      // 062: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getMacroBlock (II)Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 065: astore 7
      // 067: aload 7
      // 069: aload 2
      // 06a: bipush 0
      // 06b: bipush 3
      // 06c: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 06f: astore 3
      // 070: aload 7
      // 072: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getX ()I
      // 075: aload 0
      // 076: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getMacroBlockCols ()I
      // 079: if_icmpne 0f3
      // 07c: bipush 4
      // 07d: bipush 4
      // 07e: multianewarray 376 2
      // 082: astore 8
      // 084: bipush 0
      // 085: istore 9
      // 087: iload 9
      // 089: bipush 4
      // 08a: if_icmpge 0de
      // 08d: bipush 0
      // 08e: istore 10
      // 090: iload 10
      // 092: bipush 4
      // 093: if_icmpge 0d8
      // 096: aload 7
      // 098: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getY ()I
      // 09b: ifge 0ab
      // 09e: aload 8
      // 0a0: iload 10
      // 0a2: aaload
      // 0a3: iload 9
      // 0a5: bipush 127
      // 0a7: iastore
      // 0a8: goto 0d2
      // 0ab: aload 8
      // 0ad: iload 10
      // 0af: aaload
      // 0b0: iload 9
      // 0b2: aload 0
      // 0b3: aload 4
      // 0b5: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getX ()I
      // 0b8: aload 4
      // 0ba: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getY ()I
      // 0bd: bipush 1
      // 0be: isub
      // 0bf: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getMacroBlock (II)Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 0c2: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.Y1 Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 0c5: bipush 3
      // 0c6: bipush 3
      // 0c7: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 0ca: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDest ()[[I
      // 0cd: bipush 3
      // 0ce: aaload
      // 0cf: bipush 3
      // 0d0: iaload
      // 0d1: iastore
      // 0d2: iinc 10 1
      // 0d5: goto 090
      // 0d8: iinc 9 1
      // 0db: goto 087
      // 0de: new net/millida/vendor/webp/vp8/SubBlock
      // 0e1: dup
      // 0e2: aload 7
      // 0e4: aconst_null
      // 0e5: aconst_null
      // 0e6: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.Y1 Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 0e9: invokespecial net/millida/vendor/webp/vp8/SubBlock.<init> (Lnet/millida/vendor/webp/vp8/MacroBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock$Plane;)V
      // 0ec: astore 3
      // 0ed: aload 3
      // 0ee: aload 8
      // 0f0: invokevirtual net/millida/vendor/webp/vp8/SubBlock.setDest ([[I)V
      // 0f3: aload 3
      // 0f4: areturn
      // 0f5: iload 6
      // 0f7: ifle 111
      // 0fa: iload 5
      // 0fc: bipush 3
      // 0fd: if_icmpge 111
      // 100: aload 4
      // 102: aload 2
      // 103: iload 5
      // 105: bipush 1
      // 106: iadd
      // 107: iload 6
      // 109: bipush 1
      // 10a: isub
      // 10b: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 10e: astore 3
      // 10f: aload 3
      // 110: areturn
      // 111: aload 4
      // 113: aload 1
      // 114: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPlane ()Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 117: bipush 3
      // 118: bipush 0
      // 119: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 11c: astore 7
      // 11e: aload 0
      // 11f: aload 7
      // 121: aload 2
      // 122: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getAboveRightSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock$Plane;)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 125: areturn
      // 126: new java/lang/IllegalArgumentException
      // 129: dup
      // 12a: ldc_w "bad input: getAboveRightSubBlock()"
      // 12d: invokespecial java/lang/IllegalArgumentException.<init> (Ljava/lang/String;)V
      // 130: athrow
   }

   public SubBlock getAboveSubBlock(SubBlock sb, SubBlock.Plane plane) {
      SubBlock above = sb.getAbove();
      if (above == null) {
         MacroBlock mb = sb.getMacroBlock();
         int x = mb.getSubblockX(sb);
         MacroBlock mb2 = this.getMacroBlock(mb.getX(), mb.getY() - 1);

         while (plane == SubBlock.Plane.Y2 && mb2.getYMode() == 4) {
            mb2 = this.getMacroBlock(mb2.getX(), mb2.getY() - 1);
         }

         above = mb2.getBottomSubBlock(x, sb.getPlane());
      }

      return above;
   }

   private int getBitAsInt(int data, int bit) {
      int r = data & 1 << bit;
      return r != 0 ? 1 : 0;
   }

   int[][][][] getCoefProbs() {
      return this.coefProbs;
   }

   public BufferedImage getDebugImageDiff() {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: new java/awt/image/BufferedImage
      // 003: dup
      // 004: aload 0
      // 005: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getWidth ()I
      // 008: aload 0
      // 009: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getHeight ()I
      // 00c: bipush 1
      // 00d: invokespecial java/awt/image/BufferedImage.<init> (III)V
      // 010: astore 1
      // 011: aload 1
      // 012: bipush 0
      // 013: bipush 0
      // 014: invokevirtual java/awt/image/BufferedImage.getWritableTile (II)Ljava/awt/image/WritableRaster;
      // 017: astore 2
      // 018: bipush 0
      // 019: istore 3
      // 01a: iload 3
      // 01b: aload 0
      // 01c: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getWidth ()I
      // 01f: if_icmpge 178
      // 022: bipush 0
      // 023: istore 4
      // 025: iload 4
      // 027: aload 0
      // 028: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getHeight ()I
      // 02b: if_icmpge 172
      // 02e: bipush 3
      // 02f: newarray 10
      // 031: astore 5
      // 033: bipush 127
      // 035: aload 0
      // 036: iload 3
      // 037: bipush 16
      // 039: idiv
      // 03a: iload 4
      // 03c: bipush 16
      // 03e: idiv
      // 03f: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getMacroBlock (II)Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 042: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.Y1 Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 045: iload 3
      // 046: bipush 16
      // 048: irem
      // 049: bipush 4
      // 04a: idiv
      // 04b: iload 4
      // 04d: bipush 16
      // 04f: irem
      // 050: bipush 4
      // 051: idiv
      // 052: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 055: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDiff ()[[I
      // 058: iload 3
      // 059: bipush 4
      // 05a: irem
      // 05b: aaload
      // 05c: iload 4
      // 05e: bipush 4
      // 05f: irem
      // 060: iaload
      // 061: iadd
      // 062: istore 6
      // 064: bipush 127
      // 066: aload 0
      // 067: iload 3
      // 068: bipush 16
      // 06a: idiv
      // 06b: iload 4
      // 06d: bipush 16
      // 06f: idiv
      // 070: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getMacroBlock (II)Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 073: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.U Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 076: iload 3
      // 077: bipush 2
      // 078: idiv
      // 079: bipush 8
      // 07b: irem
      // 07c: bipush 4
      // 07d: idiv
      // 07e: iload 4
      // 080: bipush 2
      // 081: idiv
      // 082: bipush 8
      // 084: irem
      // 085: bipush 4
      // 086: idiv
      // 087: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 08a: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDiff ()[[I
      // 08d: iload 3
      // 08e: bipush 2
      // 08f: idiv
      // 090: bipush 4
      // 091: irem
      // 092: aaload
      // 093: iload 4
      // 095: bipush 2
      // 096: idiv
      // 097: bipush 4
      // 098: irem
      // 099: iaload
      // 09a: iadd
      // 09b: istore 7
      // 09d: bipush 127
      // 09f: aload 0
      // 0a0: iload 3
      // 0a1: bipush 16
      // 0a3: idiv
      // 0a4: iload 4
      // 0a6: bipush 16
      // 0a8: idiv
      // 0a9: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getMacroBlock (II)Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 0ac: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.V Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 0af: iload 3
      // 0b0: bipush 2
      // 0b1: idiv
      // 0b2: bipush 8
      // 0b4: irem
      // 0b5: bipush 4
      // 0b6: idiv
      // 0b7: iload 4
      // 0b9: bipush 2
      // 0ba: idiv
      // 0bb: bipush 8
      // 0bd: irem
      // 0be: bipush 4
      // 0bf: idiv
      // 0c0: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 0c3: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDiff ()[[I
      // 0c6: iload 3
      // 0c7: bipush 2
      // 0c8: idiv
      // 0c9: bipush 4
      // 0ca: irem
      // 0cb: aaload
      // 0cc: iload 4
      // 0ce: bipush 2
      // 0cf: idiv
      // 0d0: bipush 4
      // 0d1: irem
      // 0d2: iaload
      // 0d3: iadd
      // 0d4: istore 8
      // 0d6: aload 5
      // 0d8: bipush 0
      // 0d9: ldc2_w 1.164
      // 0dc: iload 6
      // 0de: bipush 16
      // 0e0: isub
      // 0e1: i2d
      // 0e2: dmul
      // 0e3: ldc2_w 1.596
      // 0e6: iload 8
      // 0e8: sipush 128
      // 0eb: isub
      // 0ec: i2d
      // 0ed: dmul
      // 0ee: dadd
      // 0ef: d2i
      // 0f0: iastore
      // 0f1: aload 5
      // 0f3: bipush 1
      // 0f4: ldc2_w 1.164
      // 0f7: iload 6
      // 0f9: bipush 16
      // 0fb: isub
      // 0fc: i2d
      // 0fd: dmul
      // 0fe: ldc2_w 0.813
      // 101: iload 8
      // 103: sipush 128
      // 106: isub
      // 107: i2d
      // 108: dmul
      // 109: dsub
      // 10a: ldc2_w 0.391
      // 10d: iload 7
      // 10f: sipush 128
      // 112: isub
      // 113: i2d
      // 114: dmul
      // 115: dsub
      // 116: d2i
      // 117: iastore
      // 118: aload 5
      // 11a: bipush 2
      // 11b: ldc2_w 1.164
      // 11e: iload 6
      // 120: bipush 16
      // 122: isub
      // 123: i2d
      // 124: dmul
      // 125: ldc2_w 2.018
      // 128: iload 7
      // 12a: sipush 128
      // 12d: isub
      // 12e: i2d
      // 12f: dmul
      // 130: dadd
      // 131: d2i
      // 132: iastore
      // 133: bipush 0
      // 134: istore 9
      // 136: iload 9
      // 138: bipush 3
      // 139: if_icmpge 163
      // 13c: aload 5
      // 13e: iload 9
      // 140: iaload
      // 141: ifge 14a
      // 144: aload 5
      // 146: iload 9
      // 148: bipush 0
      // 149: iastore
      // 14a: aload 5
      // 14c: iload 9
      // 14e: iaload
      // 14f: sipush 255
      // 152: if_icmple 15d
      // 155: aload 5
      // 157: iload 9
      // 159: sipush 255
      // 15c: iastore
      // 15d: iinc 9 1
      // 160: goto 136
      // 163: aload 2
      // 164: iload 3
      // 165: iload 4
      // 167: aload 5
      // 169: invokevirtual java/awt/image/WritableRaster.setPixel (II[I)V
      // 16c: iinc 4 1
      // 16f: goto 025
      // 172: iinc 3 1
      // 175: goto 01a
      // 178: aload 1
      // 179: areturn
   }

   public BufferedImage getDebugImagePredict() {
      BufferedImage bi = new BufferedImage(this.getWidth(), this.getHeight(), 1);
      WritableRaster imRas = bi.getWritableTile(0, 0);

      for (int x = 0; x < this.getWidth(); x++) {
         for (int y = 0; y < this.getHeight(); y++) {
            int[] c = new int[3];
            int yy = this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.Y1, x % 16 / 4, y % 16 / 4).getPredict()[x % 4][y % 4];
            int u = this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.U, x / 2 % 8 / 4, y / 2 % 8 / 4).getPredict()[x / 2 % 4][y / 2 % 4];
            int v = this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.V, x / 2 % 8 / 4, y / 2 % 8 / 4).getPredict()[x / 2 % 4][y / 2 % 4];
            c[0] = (int)(1.164 * (yy - 16) + 1.596 * (v - 128));
            c[1] = (int)(1.164 * (yy - 16) - 0.813 * (v - 128) - 0.391 * (u - 128));
            c[2] = (int)(1.164 * (yy - 16) + 2.018 * (u - 128));

            for (int z = 0; z < 3; z++) {
               if (c[z] < 0) {
                  c[z] = 0;
               }

               if (c[z] > 255) {
                  c[z] = 255;
               }
            }

            imRas.setPixel(x, y, c);
         }
      }

      return bi;
   }

   public BufferedImage getDebugImageUBuffer() {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 00: new java/awt/image/BufferedImage
      // 03: dup
      // 04: aload 0
      // 05: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getWidth ()I
      // 08: aload 0
      // 09: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getHeight ()I
      // 0c: bipush 1
      // 0d: invokespecial java/awt/image/BufferedImage.<init> (III)V
      // 10: astore 1
      // 11: aload 1
      // 12: bipush 0
      // 13: bipush 0
      // 14: invokevirtual java/awt/image/BufferedImage.getWritableTile (II)Ljava/awt/image/WritableRaster;
      // 17: astore 2
      // 18: bipush 0
      // 19: istore 3
      // 1a: iload 3
      // 1b: aload 0
      // 1c: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getWidth ()I
      // 1f: if_icmpge c0
      // 22: bipush 0
      // 23: istore 4
      // 25: iload 4
      // 27: aload 0
      // 28: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getHeight ()I
      // 2b: if_icmpge ba
      // 2e: bipush 3
      // 2f: newarray 10
      // 31: astore 5
      // 33: aload 0
      // 34: iload 3
      // 35: bipush 16
      // 37: idiv
      // 38: iload 4
      // 3a: bipush 16
      // 3c: idiv
      // 3d: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getMacroBlock (II)Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 40: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.U Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 43: iload 3
      // 44: bipush 2
      // 45: idiv
      // 46: bipush 8
      // 48: irem
      // 49: bipush 4
      // 4a: idiv
      // 4b: iload 4
      // 4d: bipush 2
      // 4e: idiv
      // 4f: bipush 8
      // 51: irem
      // 52: bipush 4
      // 53: idiv
      // 54: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 57: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDest ()[[I
      // 5a: iload 3
      // 5b: bipush 2
      // 5c: idiv
      // 5d: bipush 4
      // 5e: irem
      // 5f: aaload
      // 60: iload 4
      // 62: bipush 2
      // 63: idiv
      // 64: bipush 4
      // 65: irem
      // 66: iaload
      // 67: istore 6
      // 69: aload 5
      // 6b: bipush 0
      // 6c: iload 6
      // 6e: iastore
      // 6f: aload 5
      // 71: bipush 1
      // 72: iload 6
      // 74: iastore
      // 75: aload 5
      // 77: bipush 2
      // 78: iload 6
      // 7a: iastore
      // 7b: bipush 0
      // 7c: istore 7
      // 7e: iload 7
      // 80: bipush 3
      // 81: if_icmpge ab
      // 84: aload 5
      // 86: iload 7
      // 88: iaload
      // 89: ifge 92
      // 8c: aload 5
      // 8e: iload 7
      // 90: bipush 0
      // 91: iastore
      // 92: aload 5
      // 94: iload 7
      // 96: iaload
      // 97: sipush 255
      // 9a: if_icmple a5
      // 9d: aload 5
      // 9f: iload 7
      // a1: sipush 255
      // a4: iastore
      // a5: iinc 7 1
      // a8: goto 7e
      // ab: aload 2
      // ac: iload 3
      // ad: iload 4
      // af: aload 5
      // b1: invokevirtual java/awt/image/WritableRaster.setPixel (II[I)V
      // b4: iinc 4 1
      // b7: goto 25
      // ba: iinc 3 1
      // bd: goto 1a
      // c0: aload 1
      // c1: areturn
   }

   public BufferedImage getDebugImageUDiffBuffer() {
      BufferedImage bi = new BufferedImage(this.getWidth(), this.getHeight(), 1);
      WritableRaster imRas = bi.getWritableTile(0, 0);

      for (int x = 0; x < this.getWidth(); x++) {
         for (int y = 0; y < this.getHeight(); y++) {
            int[] c = new int[3];
            int u = 127 + this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.U, x / 2 % 8 / 4, y / 2 % 8 / 4).getDiff()[x / 2 % 4][y / 2 % 4];
            c[0] = u;
            c[1] = u;
            c[2] = u;

            for (int z = 0; z < 3; z++) {
               if (c[z] < 0) {
                  c[z] = 0;
               }

               if (c[z] > 255) {
                  c[z] = 255;
               }
            }

            imRas.setPixel(x, y, c);
         }
      }

      return bi;
   }

   public BufferedImage getDebugImageUPredBuffer() {
      BufferedImage bi = new BufferedImage(this.getWidth(), this.getHeight(), 1);
      WritableRaster imRas = bi.getWritableTile(0, 0);

      for (int x = 0; x < this.getWidth(); x++) {
         for (int y = 0; y < this.getHeight(); y++) {
            int[] c = new int[3];
            int u = this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.U, x / 2 % 8 / 4, y / 2 % 8 / 4).getPredict()[x / 2 % 4][y / 2 % 4];
            c[0] = u;
            c[1] = u;
            c[2] = u;

            for (int z = 0; z < 3; z++) {
               if (c[z] < 0) {
                  c[z] = 0;
               }

               if (c[z] > 255) {
                  c[z] = 255;
               }
            }

            imRas.setPixel(x, y, c);
         }
      }

      return bi;
   }

   public BufferedImage getDebugImageVBuffer() {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 00: new java/awt/image/BufferedImage
      // 03: dup
      // 04: aload 0
      // 05: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getWidth ()I
      // 08: aload 0
      // 09: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getHeight ()I
      // 0c: bipush 1
      // 0d: invokespecial java/awt/image/BufferedImage.<init> (III)V
      // 10: astore 1
      // 11: aload 1
      // 12: bipush 0
      // 13: bipush 0
      // 14: invokevirtual java/awt/image/BufferedImage.getWritableTile (II)Ljava/awt/image/WritableRaster;
      // 17: astore 2
      // 18: bipush 0
      // 19: istore 3
      // 1a: iload 3
      // 1b: aload 0
      // 1c: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getWidth ()I
      // 1f: if_icmpge c0
      // 22: bipush 0
      // 23: istore 4
      // 25: iload 4
      // 27: aload 0
      // 28: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getHeight ()I
      // 2b: if_icmpge ba
      // 2e: bipush 3
      // 2f: newarray 10
      // 31: astore 5
      // 33: aload 0
      // 34: iload 3
      // 35: bipush 16
      // 37: idiv
      // 38: iload 4
      // 3a: bipush 16
      // 3c: idiv
      // 3d: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getMacroBlock (II)Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 40: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.V Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 43: iload 3
      // 44: bipush 2
      // 45: idiv
      // 46: bipush 8
      // 48: irem
      // 49: bipush 4
      // 4a: idiv
      // 4b: iload 4
      // 4d: bipush 2
      // 4e: idiv
      // 4f: bipush 8
      // 51: irem
      // 52: bipush 4
      // 53: idiv
      // 54: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 57: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDest ()[[I
      // 5a: iload 3
      // 5b: bipush 2
      // 5c: idiv
      // 5d: bipush 4
      // 5e: irem
      // 5f: aaload
      // 60: iload 4
      // 62: bipush 2
      // 63: idiv
      // 64: bipush 4
      // 65: irem
      // 66: iaload
      // 67: istore 6
      // 69: aload 5
      // 6b: bipush 0
      // 6c: iload 6
      // 6e: iastore
      // 6f: aload 5
      // 71: bipush 1
      // 72: iload 6
      // 74: iastore
      // 75: aload 5
      // 77: bipush 2
      // 78: iload 6
      // 7a: iastore
      // 7b: bipush 0
      // 7c: istore 7
      // 7e: iload 7
      // 80: bipush 3
      // 81: if_icmpge ab
      // 84: aload 5
      // 86: iload 7
      // 88: iaload
      // 89: ifge 92
      // 8c: aload 5
      // 8e: iload 7
      // 90: bipush 0
      // 91: iastore
      // 92: aload 5
      // 94: iload 7
      // 96: iaload
      // 97: sipush 255
      // 9a: if_icmple a5
      // 9d: aload 5
      // 9f: iload 7
      // a1: sipush 255
      // a4: iastore
      // a5: iinc 7 1
      // a8: goto 7e
      // ab: aload 2
      // ac: iload 3
      // ad: iload 4
      // af: aload 5
      // b1: invokevirtual java/awt/image/WritableRaster.setPixel (II[I)V
      // b4: iinc 4 1
      // b7: goto 25
      // ba: iinc 3 1
      // bd: goto 1a
      // c0: aload 1
      // c1: areturn
   }

   public BufferedImage getDebugImageVDiffBuffer() {
      BufferedImage bi = new BufferedImage(this.getWidth(), this.getHeight(), 1);
      WritableRaster imRas = bi.getWritableTile(0, 0);

      for (int x = 0; x < this.getWidth(); x++) {
         for (int y = 0; y < this.getHeight(); y++) {
            int[] c = new int[3];
            int v = 127 + this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.V, x / 2 % 8 / 4, y / 2 % 8 / 4).getDiff()[x / 2 % 4][y / 2 % 4];
            c[0] = v;
            c[1] = v;
            c[2] = v;

            for (int z = 0; z < 3; z++) {
               if (c[z] < 0) {
                  c[z] = 0;
               }

               if (c[z] > 255) {
                  c[z] = 255;
               }
            }

            imRas.setPixel(x, y, c);
         }
      }

      return bi;
   }

   public BufferedImage getDebugImageVPredBuffer() {
      BufferedImage bi = new BufferedImage(this.getWidth(), this.getHeight(), 1);
      WritableRaster imRas = bi.getWritableTile(0, 0);

      for (int x = 0; x < this.getWidth(); x++) {
         for (int y = 0; y < this.getHeight(); y++) {
            int[] c = new int[3];
            int v = this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.V, x / 2 % 8 / 4, y / 2 % 8 / 4).getPredict()[x / 2 % 4][y / 2 % 4];
            c[0] = v;
            c[1] = v;
            c[2] = v;

            for (int z = 0; z < 3; z++) {
               if (c[z] < 0) {
                  c[z] = 0;
               }

               if (c[z] > 255) {
                  c[z] = 255;
               }
            }

            imRas.setPixel(x, y, c);
         }
      }

      return bi;
   }

   public BufferedImage getDebugImageYBuffer() {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 00: new java/awt/image/BufferedImage
      // 03: dup
      // 04: aload 0
      // 05: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getWidth ()I
      // 08: aload 0
      // 09: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getHeight ()I
      // 0c: bipush 1
      // 0d: invokespecial java/awt/image/BufferedImage.<init> (III)V
      // 10: astore 1
      // 11: aload 1
      // 12: bipush 0
      // 13: bipush 0
      // 14: invokevirtual java/awt/image/BufferedImage.getWritableTile (II)Ljava/awt/image/WritableRaster;
      // 17: astore 2
      // 18: bipush 0
      // 19: istore 3
      // 1a: iload 3
      // 1b: aload 0
      // 1c: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getWidth ()I
      // 1f: if_icmpge b8
      // 22: bipush 0
      // 23: istore 4
      // 25: iload 4
      // 27: aload 0
      // 28: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getHeight ()I
      // 2b: if_icmpge b2
      // 2e: bipush 3
      // 2f: newarray 10
      // 31: astore 5
      // 33: aload 0
      // 34: iload 3
      // 35: bipush 16
      // 37: idiv
      // 38: iload 4
      // 3a: bipush 16
      // 3c: idiv
      // 3d: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getMacroBlock (II)Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 40: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.Y1 Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 43: iload 3
      // 44: bipush 16
      // 46: irem
      // 47: bipush 4
      // 48: idiv
      // 49: iload 4
      // 4b: bipush 16
      // 4d: irem
      // 4e: bipush 4
      // 4f: idiv
      // 50: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 53: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDest ()[[I
      // 56: iload 3
      // 57: bipush 4
      // 58: irem
      // 59: aaload
      // 5a: iload 4
      // 5c: bipush 4
      // 5d: irem
      // 5e: iaload
      // 5f: istore 6
      // 61: aload 5
      // 63: bipush 0
      // 64: iload 6
      // 66: iastore
      // 67: aload 5
      // 69: bipush 1
      // 6a: iload 6
      // 6c: iastore
      // 6d: aload 5
      // 6f: bipush 2
      // 70: iload 6
      // 72: iastore
      // 73: bipush 0
      // 74: istore 7
      // 76: iload 7
      // 78: bipush 3
      // 79: if_icmpge a3
      // 7c: aload 5
      // 7e: iload 7
      // 80: iaload
      // 81: ifge 8a
      // 84: aload 5
      // 86: iload 7
      // 88: bipush 0
      // 89: iastore
      // 8a: aload 5
      // 8c: iload 7
      // 8e: iaload
      // 8f: sipush 255
      // 92: if_icmple 9d
      // 95: aload 5
      // 97: iload 7
      // 99: sipush 255
      // 9c: iastore
      // 9d: iinc 7 1
      // a0: goto 76
      // a3: aload 2
      // a4: iload 3
      // a5: iload 4
      // a7: aload 5
      // a9: invokevirtual java/awt/image/WritableRaster.setPixel (II[I)V
      // ac: iinc 4 1
      // af: goto 25
      // b2: iinc 3 1
      // b5: goto 1a
      // b8: aload 1
      // b9: areturn
   }

   public BufferedImage getDebugImageYDiffBuffer() {
      BufferedImage bi = new BufferedImage(this.getWidth(), this.getHeight(), 1);
      WritableRaster imRas = bi.getWritableTile(0, 0);

      for (int x = 0; x < this.getWidth(); x++) {
         for (int y = 0; y < this.getHeight(); y++) {
            int[] c = new int[3];
            int yy = 127 + this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.Y1, x % 16 / 4, y % 16 / 4).getDiff()[x % 4][y % 4];
            c[0] = yy;
            c[1] = yy;
            c[2] = yy;

            for (int z = 0; z < 3; z++) {
               if (c[z] < 0) {
                  c[z] = 0;
               }

               if (c[z] > 255) {
                  c[z] = 255;
               }
            }

            imRas.setPixel(x, y, c);
         }
      }

      return bi;
   }

   public BufferedImage getDebugImageYPredBuffer() {
      BufferedImage bi = new BufferedImage(this.getWidth(), this.getHeight(), 1);
      WritableRaster imRas = bi.getWritableTile(0, 0);

      for (int x = 0; x < this.getWidth(); x++) {
         for (int y = 0; y < this.getHeight(); y++) {
            int[] c = new int[3];
            int yy = this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.Y1, x % 16 / 4, y % 16 / 4).getPredict()[x % 4][y % 4];
            c[0] = yy;
            c[1] = yy;
            c[2] = yy;

            for (int z = 0; z < 3; z++) {
               if (c[z] < 0) {
                  c[z] = 0;
               }

               if (c[z] > 255) {
                  c[z] = 255;
               }
            }

            imRas.setPixel(x, y, c);
         }
      }

      return bi;
   }

   public int getFrameType() {
      return this.frameType;
   }

   public int getWidth() {
      return this.width;
   }

   public int getHeight() {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 0: aload 0
      // 1: getfield net/millida/vendor/webp/vp8/VP8Frame.height I
      // 4: ireturn
   }

   public SubBlock getLeftSubBlock(SubBlock sb, SubBlock.Plane plane) {
      SubBlock r = sb.getLeft();
      if (r == null) {
         MacroBlock mb = sb.getMacroBlock();
         int y = mb.getSubblockY(sb);
         MacroBlock mb2 = this.getMacroBlock(mb.getX() - 1, mb.getY());

         while (plane == SubBlock.Plane.Y2 && mb2.getYMode() == 4) {
            mb2 = this.getMacroBlock(mb2.getX() - 1, mb2.getY());
         }

         r = mb2.getRightSubBlock(y, sb.getPlane());
      }

      return r;
   }

   public MacroBlock getMacroBlock(int mbCol, int mbRow) {
      return this.macroBlocks[mbRow + 1][mbCol + 1];
   }

   public int getMacroBlockCols() {
      return this.macroBlockCols;
   }

   public String getMacroBlockDebugString(int mbx, int mby, int sbx, int sby) {
      String r = "";
      if (mbx < this.macroBlockCols && mby < this.getMacroBlockRows()) {
         MacroBlock mb = this.getMacroBlock(mbx, mby);
         r = r + mb.getDebugString();
         if (sbx < 4 && sby < 4) {
            SubBlock sb = mb.getSubBlock(SubBlock.Plane.Y1, sbx, sby);
            r = r + "\n SubBlock " + sbx + ", " + sby + "\n  " + sb.getDebugString();
            sb = mb.getSubBlock(SubBlock.Plane.Y2, sbx, sby);
            r = r + "\n SubBlock " + sbx + ", " + sby + "\n  " + sb.getDebugString();
            sb = mb.getSubBlock(SubBlock.Plane.U, sbx / 2, sby / 2);
            r = r + "\n SubBlock " + sbx / 2 + ", " + sby / 2 + "\n  " + sb.getDebugString();
            sb = mb.getSubBlock(SubBlock.Plane.V, sbx / 2, sby / 2);
            r = r + "\n SubBlock " + sbx / 2 + ", " + sby / 2 + "\n  " + sb.getDebugString();
         }
      }

      return r;
   }

   public int getMacroBlockRows() {
      return this.macroBlockRows;
   }

   public int getQIndex() {
      return this.segmentQuants.getqIndex();
   }

   public SegmentQuants getSegmentQuants() {
      return this.segmentQuants;
   }

   public int getSharpnessLevel() {
      return this.sharpnessLevel;
   }

   public BoolDecoder getTokenBoolDecoder() throws IOException {
      this.tokenBoolDecoder.seek();
      return this.tokenBoolDecoder;
   }

   private void readModes(BoolDecoder bc) throws IOException {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: bipush -1
      // 001: istore 2
      // 002: bipush 0
      // 003: istore 3
      // 004: aload 0
      // 005: getfield net/millida/vendor/webp/vp8/VP8Frame.macroBlockNoCoeffSkip I
      // 008: ifle 012
      // 00b: aload 1
      // 00c: bipush 8
      // 00e: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readLiteral (I)I
      // 011: istore 3
      // 012: iinc 2 1
      // 015: iload 2
      // 016: aload 0
      // 017: getfield net/millida/vendor/webp/vp8/VP8Frame.macroBlockRows I
      // 01a: if_icmpge 1d5
      // 01d: bipush -1
      // 01e: istore 4
      // 020: iinc 4 1
      // 023: iload 4
      // 025: aload 0
      // 026: getfield net/millida/vendor/webp/vp8/VP8Frame.macroBlockCols I
      // 029: if_icmpge 1d2
      // 02c: aload 0
      // 02d: iload 4
      // 02f: iload 2
      // 030: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getMacroBlock (II)Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 033: astore 5
      // 035: aload 0
      // 036: getfield net/millida/vendor/webp/vp8/VP8Frame.segmentationIsEnabled I
      // 039: ifle 058
      // 03c: aload 0
      // 03d: getfield net/millida/vendor/webp/vp8/VP8Frame.updateMacroBlockSegmentationMap I
      // 040: ifle 058
      // 043: aload 1
      // 044: getstatic net/millida/vendor/webp/vp8/Globals.macroBlockSegmentTree [I
      // 047: aload 0
      // 048: getfield net/millida/vendor/webp/vp8/VP8Frame.macroBlockSegmentTreeProbs [I
      // 04b: bipush 0
      // 04c: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readTree ([I[II)I
      // 04f: istore 6
      // 051: aload 5
      // 053: iload 6
      // 055: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.setSegmentId (I)V
      // 058: aload 0
      // 059: getfield net/millida/vendor/webp/vp8/VP8Frame.modeRefLoopFilterDeltaEnabled I
      // 05c: ifle 08c
      // 05f: aload 0
      // 060: getfield net/millida/vendor/webp/vp8/VP8Frame.filterLevel I
      // 063: istore 6
      // 065: iload 6
      // 067: aload 0
      // 068: getfield net/millida/vendor/webp/vp8/VP8Frame.refLoopFilterDeltas [I
      // 06b: bipush 0
      // 06c: iaload
      // 06d: iadd
      // 06e: istore 6
      // 070: iload 6
      // 072: ifge 079
      // 075: bipush 0
      // 076: goto 080
      // 079: iload 6
      // 07b: bipush 63
      // 07d: invokestatic java/lang/Math.min (II)I
      // 080: istore 6
      // 082: aload 5
      // 084: iload 6
      // 086: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.setFilterLevel (I)V
      // 089: goto 0a1
      // 08c: aload 5
      // 08e: aload 0
      // 08f: getfield net/millida/vendor/webp/vp8/VP8Frame.segmentQuants Lnet/millida/vendor/webp/vp8/SegmentQuants;
      // 092: invokevirtual net/millida/vendor/webp/vp8/SegmentQuants.getSegQuants ()[Lnet/millida/vendor/webp/vp8/SegmentQuant;
      // 095: aload 5
      // 097: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSegmentId ()I
      // 09a: aaload
      // 09b: invokevirtual net/millida/vendor/webp/vp8/SegmentQuant.getFilterStrength ()I
      // 09e: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.setFilterLevel (I)V
      // 0a1: aload 0
      // 0a2: getfield net/millida/vendor/webp/vp8/VP8Frame.macroBlockNoCoeffSkip I
      // 0a5: ifle 0b0
      // 0a8: aload 1
      // 0a9: iload 3
      // 0aa: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBool (I)I
      // 0ad: goto 0b1
      // 0b0: bipush 0
      // 0b1: istore 6
      // 0b3: aload 5
      // 0b5: iload 6
      // 0b7: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.setSkipCoeff (I)V
      // 0ba: aload 0
      // 0bb: aload 1
      // 0bc: invokespecial net/millida/vendor/webp/vp8/VP8Frame.readYMode (Lnet/millida/vendor/webp/vp8/BoolDecoder;)I
      // 0bf: istore 7
      // 0c1: aload 5
      // 0c3: iload 7
      // 0c5: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.setYMode (I)V
      // 0c8: iload 7
      // 0ca: bipush 4
      // 0cb: if_icmpne 15a
      // 0ce: bipush 0
      // 0cf: istore 8
      // 0d1: iload 8
      // 0d3: bipush 4
      // 0d4: if_icmpge 125
      // 0d7: bipush 0
      // 0d8: istore 9
      // 0da: iload 9
      // 0dc: bipush 4
      // 0dd: if_icmpge 11f
      // 0e0: aload 5
      // 0e2: iload 9
      // 0e4: iload 8
      // 0e6: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getYSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 0e9: astore 10
      // 0eb: aload 0
      // 0ec: aload 10
      // 0ee: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.Y1 Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 0f1: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getAboveSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock$Plane;)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 0f4: astore 11
      // 0f6: aload 0
      // 0f7: aload 10
      // 0f9: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.Y1 Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 0fc: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getLeftSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock$Plane;)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 0ff: astore 12
      // 101: aload 0
      // 102: aload 1
      // 103: aload 11
      // 105: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMode ()I
      // 108: aload 12
      // 10a: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMode ()I
      // 10d: invokespecial net/millida/vendor/webp/vp8/VP8Frame.readSubBlockMode (Lnet/millida/vendor/webp/vp8/BoolDecoder;II)I
      // 110: istore 13
      // 112: aload 10
      // 114: iload 13
      // 116: invokevirtual net/millida/vendor/webp/vp8/SubBlock.setMode (I)V
      // 119: iinc 9 1
      // 11c: goto 0da
      // 11f: iinc 8 1
      // 122: goto 0d1
      // 125: aload 0
      // 126: getfield net/millida/vendor/webp/vp8/VP8Frame.modeRefLoopFilterDeltaEnabled I
      // 129: ifle 1c1
      // 12c: aload 5
      // 12e: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getFilterLevel ()I
      // 131: istore 8
      // 133: iload 8
      // 135: aload 0
      // 136: getfield net/millida/vendor/webp/vp8/VP8Frame.modeLoopFilterDeltas [I
      // 139: bipush 0
      // 13a: iaload
      // 13b: iadd
      // 13c: istore 8
      // 13e: iload 8
      // 140: ifge 147
      // 143: bipush 0
      // 144: goto 14e
      // 147: iload 8
      // 149: bipush 63
      // 14b: invokestatic java/lang/Math.min (II)I
      // 14e: istore 8
      // 150: aload 5
      // 152: iload 8
      // 154: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.setFilterLevel (I)V
      // 157: goto 1c1
      // 15a: iload 7
      // 15c: tableswitch 50 0 3 50 32 38 44
      // 17c: bipush 2
      // 17d: istore 8
      // 17f: goto 191
      // 182: bipush 3
      // 183: istore 8
      // 185: goto 191
      // 188: bipush 1
      // 189: istore 8
      // 18b: goto 191
      // 18e: bipush 0
      // 18f: istore 8
      // 191: bipush 0
      // 192: istore 9
      // 194: iload 9
      // 196: bipush 4
      // 197: if_icmpge 1c1
      // 19a: bipush 0
      // 19b: istore 10
      // 19d: iload 10
      // 19f: bipush 4
      // 1a0: if_icmpge 1bb
      // 1a3: aload 5
      // 1a5: iload 9
      // 1a7: iload 10
      // 1a9: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getYSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 1ac: astore 11
      // 1ae: aload 11
      // 1b0: iload 8
      // 1b2: invokevirtual net/millida/vendor/webp/vp8/SubBlock.setMode (I)V
      // 1b5: iinc 10 1
      // 1b8: goto 19d
      // 1bb: iinc 9 1
      // 1be: goto 194
      // 1c1: aload 0
      // 1c2: aload 1
      // 1c3: invokespecial net/millida/vendor/webp/vp8/VP8Frame.readUvMode (Lnet/millida/vendor/webp/vp8/BoolDecoder;)I
      // 1c6: istore 8
      // 1c8: aload 5
      // 1ca: iload 8
      // 1cc: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.setUvMode (I)V
      // 1cf: goto 020
      // 1d2: goto 012
      // 1d5: return
   }

   private int readPartitionSize(long l) throws IOException {
      this.frame.seek(l);
      return this.frame.readUnsignedByte() + (this.frame.readUnsignedByte() << 8) + (this.frame.readUnsignedByte() << 16);
   }

   private int readSubBlockMode(BoolDecoder bc, int A, int L) throws IOException {
      return bc.readTree(Globals.vp8SubBlockModeTree, Globals.vp8KeyFrameSubBlockModeProb[A][L], 0);
   }

   private int readUvMode(BoolDecoder bc) throws IOException {
      return bc.readTree(Globals.vp8UVModeTree, Globals.vp8KeyFrameUVModeProb, 0);
   }

   private int readYMode(BoolDecoder bc) throws IOException {
      return bc.readTree(Globals.vp8KeyFrameYModeTree, Globals.vp8KeyFrameYModeProb, 0);
   }

   private void setupTokenDecoder(BoolDecoder bc, int first_partition_length_in_bytes, long offset) throws IOException {
      long partitionsStart = offset + first_partition_length_in_bytes;
      long partition = partitionsStart;
      this.multiTokenPartition = bc.readLiteral(2);
      int num_part = 1 << this.multiTokenPartition;
      if (num_part > 1) {
         partition = partitionsStart + 3L * (num_part - 1);
      }

      for (int i = 0; i < num_part; i++) {
         long partitionSize;
         if (i < num_part - 1) {
            partitionSize = this.readPartitionSize(partitionsStart + i * 3L);
            bc.seek();
         } else {
            partitionSize = this.frame.length() - partition;
         }

         this.tokenBoolDecoders.add(new BoolDecoder(this.frame, partition));
         partition += partitionSize;
      }

      this.tokenBoolDecoder = this.tokenBoolDecoders.get(0);
   }

   private void copyBlock(MacroBlock macroBlock, WritableRaster byteRGBRaster, Rectangle region, int xSubsampling, int ySubsampling) {
      int yStart = macroBlock.getY() * 16 - region.y;
      int yEnd = Math.min(16, byteRGBRaster.getHeight() * ySubsampling - yStart);
      int xStart = macroBlock.getX() * 16 - region.x;
      int xEnd = Math.min(16, byteRGBRaster.getWidth() * xSubsampling - xStart);

      for (int y = 0; y < yEnd; y += ySubsampling) {
         int dstY = (yStart + y) / ySubsampling;
         if (dstY >= 0) {
            for (int x = 0; x < xEnd; x += xSubsampling) {
               int dstX = (xStart + x) / xSubsampling;
               if (dstX >= 0) {
                  this.yuv[0] = (byte)macroBlock.getSubBlock(SubBlock.Plane.Y1, x / 4, y / 4).getDest()[x % 4][y % 4];
                  this.yuv[1] = (byte)macroBlock.getSubBlock(SubBlock.Plane.U, x / 2 / 4, y / 2 / 4).getDest()[x / 2 % 4][y / 2 % 4];
                  this.yuv[2] = (byte)macroBlock.getSubBlock(SubBlock.Plane.V, x / 2 / 4, y / 2 / 4).getDest()[x / 2 % 4][y / 2 % 4];
                  YCbCrConverter.convertRec601YCbCr2RGB(this.yuv, this.rgb, 0);
                  byteRGBRaster.setDataElements(dstX, dstY, this.rgb);
               }
            }
         }
      }
   }
}
