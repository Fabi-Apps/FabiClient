/*
 * Decompiled with CFR 0.152.
 */
package net.millida.vendor.webp.lossless;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.DataBufferByte;
import java.awt.image.DataBufferInt;
import java.awt.image.Raster;
import java.awt.image.WritableRaster;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.IIOException;
import javax.imageio.ImageReadParam;
import javax.imageio.stream.ImageInputStream;
import net.millida.vendor.webp.LSBBitReader;
import net.millida.vendor.webp.RasterUtils;
import net.millida.vendor.webp.lossless.ColorCache;
import net.millida.vendor.webp.lossless.ColorIndexingTransform;
import net.millida.vendor.webp.lossless.ColorTransform;
import net.millida.vendor.webp.lossless.HuffmanCodeGroup;
import net.millida.vendor.webp.lossless.HuffmanInfo;
import net.millida.vendor.webp.lossless.PredictorTransform;
import net.millida.vendor.webp.lossless.SubtractGreenTransform;
import net.millida.vendor.webp.lossless.Transform;

public final class VP8LDecoder {
    private static final byte[] DISTANCES = new byte[]{24, 7, 23, 25, 40, 6, 39, 41, 22, 26, 38, 42, 56, 5, 55, 57, 21, 27, 54, 58, 37, 43, 72, 4, 71, 73, 20, 28, 53, 59, 70, 74, 36, 44, 88, 69, 75, 52, 60, 3, 87, 89, 19, 29, 86, 90, 35, 45, 68, 76, 85, 91, 51, 61, 104, 2, 103, 105, 18, 30, 102, 106, 34, 46, 84, 92, 67, 77, 101, 107, 50, 62, 120, 1, 119, 121, 83, 93, 17, 31, 100, 108, 66, 78, 118, 122, 33, 47, 117, 123, 49, 63, 99, 109, 82, 94, 0, 116, 124, 65, 79, 16, 32, 98, 110, 48, 115, 125, 81, 95, 64, 114, 126, 97, 111, 80, 113, 127, 96, 112};
    private final ImageInputStream imageInput;
    private final LSBBitReader lsbBitReader;

    public VP8LDecoder(ImageInputStream imageInput, boolean debug) {
        this.imageInput = imageInput;
        this.lsbBitReader = new LSBBitReader(imageInput);
    }

    public void readVP8Lossless(WritableRaster raster, boolean topLevel, ImageReadParam param, int width, int height) throws IOException {
        WritableRaster decodeRaster;
        WritableRaster fullSizeRaster;
        if (topLevel) {
            this.imageInput.seek(this.imageInput.getStreamPosition() + 5L);
        }
        int xSize = width;
        ArrayList<Transform> transforms = new ArrayList<Transform>();
        while (topLevel && this.lsbBitReader.readBit() == 1) {
            xSize = this.readTransform(xSize, height, transforms);
        }
        int colorCacheBits = 0;
        if (this.lsbBitReader.readBit() == 1 && ((colorCacheBits = (int)this.lsbBitReader.readBits(4)) < 1 || colorCacheBits > 11)) {
            throw new IIOException("Corrupt WebP stream, colorCacheBits < 1 || > 11: " + colorCacheBits);
        }
        HuffmanInfo huffmanInfo = this.readHuffmanCodes(xSize, height, colorCacheBits, topLevel);
        ColorCache colorCache = null;
        if (colorCacheBits > 0) {
            colorCache = new ColorCache(colorCacheBits);
        }
        if (topLevel) {
            Rectangle bounds = new Rectangle(width, height);
            fullSizeRaster = this.createDecodeRaster(raster, param, bounds);
            decodeRaster = fullSizeRaster.createWritableChild(0, 0, xSize, height, 0, 0, null);
        } else {
            decodeRaster = fullSizeRaster = raster;
        }
        this.decodeImage(decodeRaster, huffmanInfo, colorCache);
        for (Transform transform : transforms) {
            transform.applyInverse(fullSizeRaster);
        }
        if (fullSizeRaster != raster) {
            VP8LDecoder.copyIntoRasterWithParams(fullSizeRaster, raster, param);
        }
    }

    private WritableRaster createDecodeRaster(WritableRaster raster, ImageReadParam param, Rectangle bounds) {
        boolean originSet = false;
        if (param != null) {
            if (param.getSourceRegion() != null && !param.getSourceRegion().contains(bounds) || param.getSourceXSubsampling() != 1 || param.getSourceYSubsampling() != 1) {
                return Raster.createInterleavedRaster(0, bounds.width, bounds.height, 4 * bounds.width, 4, new int[]{0, 1, 2, 3}, null);
            }
            bounds.setLocation(param.getDestinationOffset());
            originSet = true;
        }
        if (!raster.getBounds().contains(bounds)) {
            return Raster.createInterleavedRaster(0, bounds.width, bounds.height, 4 * bounds.width, 4, new int[]{0, 1, 2, 3}, null);
        }
        return originSet ? raster.createWritableChild(bounds.x, bounds.y, bounds.width, bounds.height, 0, 0, null) : raster;
    }

    public static void copyIntoRasterWithParams(Raster srcRaster, WritableRaster dstRaster, ImageReadParam param) {
        Point destinationOffset;
        Rectangle sourceRegion = param != null && param.getSourceRegion() != null ? param.getSourceRegion() : srcRaster.getBounds();
        int sourceXSubsampling = param != null ? param.getSourceXSubsampling() : 1;
        int sourceYSubsampling = param != null ? param.getSourceYSubsampling() : 1;
        int subsamplingXOffset = param != null ? param.getSubsamplingXOffset() : 0;
        int subsamplingYOffset = param != null ? param.getSubsamplingYOffset() : 0;
        Point point = destinationOffset = param != null ? param.getDestinationOffset() : new Point(0, 0);
        if (sourceXSubsampling == 1 && sourceYSubsampling == 1) {
            dstRaster.setRect(destinationOffset.x, destinationOffset.y, srcRaster);
        } else {
            byte[] rgba = new byte[4];
            int xEnd = dstRaster.getWidth() + dstRaster.getMinX();
            int yEnd = dstRaster.getHeight() + dstRaster.getMinY();
            int yDst = destinationOffset.y;
            int ySrc = sourceRegion.y + subsamplingYOffset;
            while (yDst < yEnd) {
                int xDst = destinationOffset.x;
                int xSrc = sourceRegion.x + subsamplingXOffset;
                while (xDst < xEnd) {
                    srcRaster.getDataElements(xSrc, ySrc, rgba);
                    dstRaster.setDataElements(xDst, yDst, rgba);
                    ++xDst;
                    xSrc += sourceXSubsampling;
                }
                ++yDst;
                ySrc += sourceYSubsampling;
            }
        }
    }

    private void decodeImage(WritableRaster raster, HuffmanInfo huffmanInfo, ColorCache colorCache) throws IOException {
        int width = raster.getWidth();
        int height = raster.getHeight();
        int huffmanMask = huffmanInfo.metaCodeBits == 0 ? -1 : (1 << huffmanInfo.metaCodeBits) - 1;
        HuffmanCodeGroup curCodeGroup = huffmanInfo.huffmanGroups[0];
        byte[] rgba = new byte[4];
        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                short code;
                if ((x & huffmanMask) == 0 && huffmanInfo.huffmanMetaCodes != null) {
                    int index = huffmanInfo.huffmanMetaCodes.getSample(x >> huffmanInfo.metaCodeBits, y >> huffmanInfo.metaCodeBits, 0);
                    curCodeGroup = huffmanInfo.huffmanGroups[index];
                }
                if ((code = curCodeGroup.mainCode.readSymbol(this.lsbBitReader)) < 256) {
                    this.decodeLiteral(raster, colorCache, curCodeGroup, rgba, y, x, code);
                    continue;
                }
                if (code < 280) {
                    int length = this.decodeBwRef(raster, colorCache, width, curCodeGroup, rgba, code, x, y);
                    y += (--x + length) / width;
                    x = (x + length) % width;
                    if (y >= height || x >= width || huffmanInfo.huffmanMetaCodes == null) continue;
                    int index = huffmanInfo.huffmanMetaCodes.getSample(x >> huffmanInfo.metaCodeBits, y >> huffmanInfo.metaCodeBits, 0);
                    curCodeGroup = huffmanInfo.huffmanGroups[index];
                    continue;
                }
                this.decodeCached(raster, colorCache, rgba, y, x, code);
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
            colorCache.insert((alpha & 0xFF) << 24 | (red & 0xFF) << 16 | (code & 0xFF) << 8 | blue & 0xFF);
        }
    }

    private int decodeBwRef(WritableRaster raster, ColorCache colorCache, int width, HuffmanCodeGroup curCodeGroup, byte[] rgba, short code, int x, int y) throws IOException {
        int xSrc;
        int ySrc;
        int length = this.lz77decode(code - 256);
        short distancePrefix = curCodeGroup.distanceCode.readSymbol(this.lsbBitReader);
        int distanceCode = this.lz77decode(distancePrefix);
        if (distanceCode > 120) {
            int distance = distanceCode - 120;
            ySrc = y - distance / width;
            xSrc = x - distance % width;
        } else {
            xSrc = x - (8 - (DISTANCES[distanceCode - 1] & 0xF));
            ySrc = y - (DISTANCES[distanceCode - 1] >> 4);
        }
        if (xSrc < 0) {
            --ySrc;
            xSrc += width;
        } else if (xSrc >= width) {
            xSrc -= width;
            ++ySrc;
        }
        for (int l = length; l > 0; --l) {
            if (x == width) {
                x = 0;
                ++y;
            }
            raster.getDataElements(xSrc++, ySrc, rgba);
            raster.setDataElements(x, y, rgba);
            if (xSrc == width) {
                xSrc = 0;
                ++ySrc;
            }
            if (colorCache != null) {
                colorCache.insert((rgba[3] & 0xFF) << 24 | (rgba[0] & 0xFF) << 16 | (rgba[1] & 0xFF) << 8 | rgba[2] & 0xFF);
            }
            ++x;
        }
        return length;
    }

    private int lz77decode(int prefixCode) throws IOException {
        if (prefixCode < 4) {
            return prefixCode + 1;
        }
        int extraBits = prefixCode - 2 >> 1;
        int offset = 2 + (prefixCode & 1) << extraBits;
        return offset + (int)this.lsbBitReader.readBits(extraBits) + 1;
    }

    private int readTransform(int xSize, int ySize, List<Transform> transforms) throws IOException {
        int transformType = (int)this.lsbBitReader.readBits(2);
        switch (transformType) {
            case 0: 
            case 1: {
                byte sizeBits = (byte)(this.lsbBitReader.readBits(3) + 2L);
                int blockWidth = VP8LDecoder.subSampleSize(xSize, sizeBits);
                int blockHeight = VP8LDecoder.subSampleSize(ySize, sizeBits);
                WritableRaster raster = Raster.createInterleavedRaster(0, blockWidth, blockHeight, 4 * blockWidth, 4, new int[]{0, 1, 2, 3}, null);
                this.readVP8Lossless(raster, false, null, blockWidth, blockHeight);
                if (transformType == 0) {
                    transforms.add(0, new PredictorTransform(raster, sizeBits));
                    break;
                }
                transforms.add(0, new ColorTransform(raster, sizeBits));
                break;
            }
            case 2: {
                transforms.add(0, new SubtractGreenTransform());
                break;
            }
            case 3: {
                int colorTableSize = (int)this.lsbBitReader.readBits(8) + 1;
                int safeColorTableSize = colorTableSize > 16 ? 256 : (colorTableSize > 4 ? 16 : (colorTableSize > 2 ? 4 : 2));
                byte[] colorTable = new byte[safeColorTableSize * 4];
                this.readVP8Lossless(Raster.createInterleavedRaster(new DataBufferByte(colorTable, colorTableSize * 4), colorTableSize, 1, colorTableSize * 4, 4, new int[]{0, 1, 2, 3}, null), false, null, colorTableSize, 1);
                for (int i = 4; i < colorTable.length; ++i) {
                    int n = i;
                    colorTable[n] = (byte)(colorTable[n] + colorTable[i - 4]);
                }
                byte widthBits = (byte)(colorTableSize > 16 ? 0 : (colorTableSize > 4 ? 1 : (colorTableSize > 2 ? 2 : 3)));
                xSize = VP8LDecoder.subSampleSize(xSize, widthBits);
                transforms.add(0, new ColorIndexingTransform(colorTable, widthBits));
                break;
            }
            default: {
                throw new AssertionError((Object)("Invalid transformType: " + transformType));
            }
        }
        return xSize;
    }

    private HuffmanInfo readHuffmanCodes(int xSize, int ySize, int colorCacheBits, boolean readMetaCodes) throws IOException {
        int huffmanGroupNum = 1;
        int metaCodeBits = 0;
        WritableRaster huffmanMetaCodes = null;
        if (readMetaCodes && this.lsbBitReader.readBit() == 1) {
            metaCodeBits = (int)this.lsbBitReader.readBits(3) + 2;
            int huffmanXSize = VP8LDecoder.subSampleSize(xSize, metaCodeBits);
            int huffmanYSize = VP8LDecoder.subSampleSize(ySize, metaCodeBits);
            WritableRaster packedRaster = Raster.createPackedRaster(3, huffmanXSize, huffmanYSize, new int[]{65280, 255, -16777216, 0xFF0000}, null);
            this.readVP8Lossless(RasterUtils.asByteRaster(packedRaster), false, null, huffmanXSize, huffmanYSize);
            int[] data = ((DataBufferInt)packedRaster.getDataBuffer()).getData();
            int maxCode = Integer.MIN_VALUE;
            for (int code : data) {
                maxCode = Math.max(maxCode, code & 0xFFFF);
            }
            huffmanGroupNum = maxCode + 1;
            huffmanMetaCodes = Raster.createPackedRaster(packedRaster.getDataBuffer(), huffmanXSize, huffmanYSize, huffmanXSize, new int[]{65535}, null);
        }
        HuffmanCodeGroup[] huffmanGroups = new HuffmanCodeGroup[huffmanGroupNum];
        for (int i = 0; i < huffmanGroups.length; ++i) {
            huffmanGroups[i] = new HuffmanCodeGroup(this.lsbBitReader, colorCacheBits);
        }
        return new HuffmanInfo(huffmanMetaCodes, metaCodeBits, huffmanGroups);
    }

    private static int subSampleSize(int size, int samplingBits) {
        return size + (1 << samplingBits) - 1 >> samplingBits;
    }
}

