/*
 * Decompiled with CFR 0.152.
 */
package net.millida.vendor.webp.lossless;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.imageio.IIOException;
import net.millida.vendor.webp.LSBBitReader;

final class HuffmanTable {
    private static final int LEVEL1_BITS = 8;
    private static final int[] L_CODE_ORDER = new int[]{17, 18, 0, 1, 2, 3, 4, 5, 16, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15};
    private final int[] level1 = new int[256];
    private final List<int[]> level2 = new ArrayList<int[]>();

    public HuffmanTable(LSBBitReader lsbBitReader, int alphabetSize) throws IOException {
        boolean simpleLengthCode;
        boolean bl = simpleLengthCode = lsbBitReader.readBit() == 1;
        if (simpleLengthCode) {
            int symbolNum = lsbBitReader.readBit() + 1;
            boolean first8Bits = lsbBitReader.readBit() == 1;
            short symbol1 = (short)lsbBitReader.readBits(first8Bits ? 8 : 1);
            if (symbolNum == 2) {
                short symbol2 = (short)lsbBitReader.readBits(8);
                for (int i = 0; i < 256; i += 2) {
                    this.level1[i] = 0x10000 | symbol1;
                    this.level1[i + 1] = 0x10000 | symbol2;
                }
            } else {
                Arrays.fill(this.level1, (int)symbol1);
            }
        } else {
            int numLCodeLengths = (int)(lsbBitReader.readBits(4) + 4L);
            short[] lCodeLengths = new short[L_CODE_ORDER.length];
            int numPosCodeLens = 0;
            for (int i = 0; i < numLCodeLengths; ++i) {
                short len;
                lCodeLengths[HuffmanTable.L_CODE_ORDER[i]] = len = (short)lsbBitReader.readBits(3);
                if (len <= 0) continue;
                ++numPosCodeLens;
            }
            short[] codeLengths = HuffmanTable.readCodeLengths(lsbBitReader, lCodeLengths, alphabetSize, numPosCodeLens);
            this.buildFromLengths(codeLengths);
        }
    }

    private HuffmanTable(short[] codeLengths, int numPosCodeLens) {
        this.buildFromLengths(codeLengths, numPosCodeLens);
    }

    private void buildFromLengths(short[] codeLengths) {
        int numPosCodeLens = 0;
        for (short codeLength : codeLengths) {
            if (codeLength == 0) continue;
            ++numPosCodeLens;
        }
        this.buildFromLengths(codeLengths, numPosCodeLens);
    }

    private void buildFromLengths(short[] codeLengths, int numPosCodeLens) {
        int[] lengthsAndSymbols = new int[numPosCodeLens];
        int index = 0;
        for (int i = 0; i < codeLengths.length; ++i) {
            if (codeLengths[i] == 0) continue;
            lengthsAndSymbols[index++] = codeLengths[i] << 16 | i;
        }
        if (numPosCodeLens == 1) {
            Arrays.fill(this.level1, lengthsAndSymbols[0] & 0xFFFF);
        }
        Arrays.sort(lengthsAndSymbols);
        int code = 0;
        int rootEntry = -1;
        int[] currentTable = null;
        for (int i = 0; i < lengthsAndSymbols.length; ++i) {
            int j;
            int lengthAndSymbol = lengthsAndSymbols[i];
            int length = lengthAndSymbol >>> 16;
            if (length <= 8) {
                for (j = code; j < this.level1.length; j += 1 << length) {
                    this.level1[j] = lengthAndSymbol;
                }
            } else {
                if ((code & 0xFF) != rootEntry) {
                    int maxLength = length;
                    int j2 = i;
                    for (int openSlots = 1 << length - 8; j2 < lengthsAndSymbols.length && openSlots > 0; ++j2, --openSlots) {
                        int innerLength = lengthsAndSymbols[j2] >>> 16;
                        while (innerLength != maxLength) {
                            ++maxLength;
                            openSlots <<= 1;
                        }
                    }
                    int level2Size = maxLength - 8;
                    currentTable = new int[1 << level2Size];
                    rootEntry = code & 0xFF;
                    this.level2.add(currentTable);
                    this.level1[rootEntry] = 8 + level2Size << 16 | this.level2.size() - 1;
                }
                for (j = code >>> 8; j < currentTable.length; j += 1 << length - 8) {
                    currentTable[j] = length - 8 << 16 | lengthAndSymbol & 0xFFFF;
                }
            }
            code = this.nextCode(code, length);
        }
    }

    private int nextCode(int code, int length) {
        int a = ~code & (1 << length) - 1;
        int step = Integer.highestOneBit(a);
        return code & step - 1 | step;
    }

    private static short[] readCodeLengths(LSBBitReader lsbBitReader, short[] aCodeLengths, int alphabetSize, int numPosCodeLens) throws IOException {
        int codedSymbols;
        HuffmanTable huffmanTable = new HuffmanTable(aCodeLengths, numPosCodeLens);
        if (lsbBitReader.readBit() == 1) {
            int maxSymbolBitLength = (int)(2L + 2L * lsbBitReader.readBits(3));
            codedSymbols = (int)(2L + lsbBitReader.readBits(maxSymbolBitLength));
        } else {
            codedSymbols = alphabetSize;
        }
        short[] codeLengths = new short[alphabetSize];
        short prevLength = 8;
        for (int i = 0; i < alphabetSize && codedSymbols > 0; ++i, --codedSymbols) {
            int repeatOffset;
            int extraBits;
            short len = huffmanTable.readSymbol(lsbBitReader);
            if (len < 16) {
                codeLengths[i] = len;
                if (len == 0) continue;
                prevLength = len;
                continue;
            }
            short repeatSymbol = 0;
            switch (len) {
                case 16: {
                    repeatSymbol = prevLength;
                    extraBits = 2;
                    repeatOffset = 3;
                    break;
                }
                case 17: {
                    extraBits = 3;
                    repeatOffset = 3;
                    break;
                }
                case 18: {
                    extraBits = 7;
                    repeatOffset = 11;
                    break;
                }
                default: {
                    throw new IIOException("Huffman: Unreachable: Decoded Code Length > 18.");
                }
            }
            int repeatCount = (int)(lsbBitReader.readBits(extraBits) + (long)repeatOffset);
            if (i + repeatCount > alphabetSize) {
                throw new IIOException(String.format("Huffman: Code length repeat count overflows alphabet: Start index: %d, count: %d, alphabet size: %d", i, repeatCount, alphabetSize));
            }
            Arrays.fill(codeLengths, i, i + repeatCount, repeatSymbol);
            i += repeatCount - 1;
        }
        return codeLengths;
    }

    public short readSymbol(LSBBitReader lsbBitReader) throws IOException {
        int index = (int)lsbBitReader.peekBits(8);
        int lengthAndSymbol = this.level1[index];
        int length = lengthAndSymbol >>> 16;
        if (length > 8) {
            lsbBitReader.readBits(8);
            int level2Index = (int)lsbBitReader.peekBits(length - 8);
            lengthAndSymbol = this.level2.get(lengthAndSymbol & 0xFFFF)[level2Index];
            length = lengthAndSymbol >>> 16;
        }
        lsbBitReader.readBits(length);
        return (short)(lengthAndSymbol & 0xFFFF);
    }
}

