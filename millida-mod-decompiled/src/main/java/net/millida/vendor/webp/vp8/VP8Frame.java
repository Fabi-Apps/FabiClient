/*
 * Decompiled with CFR 0.152.
 */
package net.millida.vendor.webp.vp8;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.awt.image.WritableRaster;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.IIOException;
import javax.imageio.ImageReadParam;
import javax.imageio.event.IIOReadProgressListener;
import javax.imageio.stream.ImageInputStream;
import net.millida.vendor.webp.YCbCrConverter;
import net.millida.vendor.webp.vp8.BoolDecoder;
import net.millida.vendor.webp.vp8.Globals;
import net.millida.vendor.webp.vp8.LoopFilter;
import net.millida.vendor.webp.vp8.MacroBlock;
import net.millida.vendor.webp.vp8.SegmentQuants;
import net.millida.vendor.webp.vp8.SubBlock;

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
        this.tokenBoolDecoders = new ArrayList<BoolDecoder>();
    }

    public void setProgressListener(IIOReadProgressListener listener) {
        this.listener = listener;
    }

    private void createMacroBlocks() {
        this.macroBlocks = new MacroBlock[this.macroBlockRows + 2][this.macroBlockCols + 2];
        for (int y = 0; y < this.macroBlockRows + 2; ++y) {
            for (int x = 0; x < this.macroBlockCols + 2; ++x) {
                this.macroBlocks[y][x] = new MacroBlock(x, y, this.debug);
            }
        }
    }

    public boolean decode(WritableRaster raster, ImageReadParam param) throws IOException {
        int i;
        this.segmentQuants = new SegmentQuants();
        int c = this.frame.readUnsignedByte();
        this.frameType = this.getBitAsInt(c, 0);
        if (this.frameType != 0) {
            return false;
        }
        int versionNumber = this.getBitAsInt(c, 1) << 1;
        versionNumber += this.getBitAsInt(c, 2) << 1;
        versionNumber += this.getBitAsInt(c, 3);
        int firstPartitionLengthInBytes = this.getBitAsInt(c, 5);
        firstPartitionLengthInBytes += this.getBitAsInt(c, 6) << 1;
        firstPartitionLengthInBytes += this.getBitAsInt(c, 7) << 2;
        c = this.frame.readUnsignedByte();
        firstPartitionLengthInBytes += c << 3;
        c = this.frame.readUnsignedByte();
        firstPartitionLengthInBytes += c << 11;
        c = this.frame.readUnsignedByte();
        c = this.frame.readUnsignedByte();
        c = this.frame.readUnsignedByte();
        int hBytes = c = this.frame.readUnsignedByte();
        c = this.frame.readUnsignedByte();
        this.width = (hBytes += c << 8) & 0x3FFF;
        int vBytes = c = this.frame.readUnsignedByte();
        c = this.frame.readUnsignedByte();
        this.height = (vBytes += c << 8) & 0x3FFF;
        int tWidth = this.width;
        int tHeight = this.height;
        if ((tWidth & 0xF) != 0) {
            tWidth += 16 - (tWidth & 0xF);
        }
        if ((tHeight & 0xF) != 0) {
            tHeight += 16 - (tHeight & 0xF);
        }
        this.macroBlockRows = tHeight >> 4;
        this.macroBlockCols = tWidth >> 4;
        this.createMacroBlocks();
        this.offset = this.frame.getStreamPosition();
        BoolDecoder bc = new BoolDecoder(this.frame, this.offset);
        if (this.frameType == 0) {
            int clr_type = bc.readBit();
            int n = bc.readBit();
        }
        this.segmentationIsEnabled = bc.readBit();
        if (this.segmentationIsEnabled > 0) {
            this.updateMacroBlockSegmentationMap = bc.readBit();
            this.updateMacroBlockSegmentatonData = bc.readBit();
            if (this.updateMacroBlockSegmentatonData > 0) {
                int value;
                this.macroBlockSegementAbsoluteDelta = bc.readBit();
                for (i = 0; i < 4; ++i) {
                    value = 0;
                    if (bc.readBit() > 0) {
                        value = bc.readLiteral(Globals.vp8MacroBlockFeatureDataBits[0]);
                        if (bc.readBit() > 0) {
                            value = -value;
                        }
                    }
                    this.segmentQuants.getSegQuants()[i].setQindex(value);
                }
                for (i = 0; i < 4; ++i) {
                    value = 0;
                    if (bc.readBit() > 0) {
                        value = bc.readLiteral(Globals.vp8MacroBlockFeatureDataBits[1]);
                        if (bc.readBit() > 0) {
                            value = -value;
                        }
                    }
                    this.segmentQuants.getSegQuants()[i].setFilterStrength(value);
                }
                if (this.updateMacroBlockSegmentationMap > 0) {
                    this.macroBlockSegmentTreeProbs = new int[3];
                    for (i = 0; i < 3; ++i) {
                        this.macroBlockSegmentTreeProbs[i] = value = bc.readBit() > 0 ? bc.readLiteral(8) : 255;
                    }
                }
            }
        }
        this.simpleFilter = bc.readBit() != 0;
        this.filterLevel = bc.readLiteral(6);
        this.sharpnessLevel = bc.readLiteral(3);
        this.modeRefLoopFilterDeltaEnabled = bc.readBit();
        if (this.modeRefLoopFilterDeltaEnabled > 0) {
            this.modeRefLoopFilterDeltaUpdate = bc.readBit();
            if (this.modeRefLoopFilterDeltaUpdate > 0) {
                for (i = 0; i < 4; ++i) {
                    if (bc.readBit() <= 0) continue;
                    this.refLoopFilterDeltas[i] = bc.readLiteral(6);
                    if (bc.readBit() <= 0) continue;
                    this.refLoopFilterDeltas[i] = this.refLoopFilterDeltas[i] * -1;
                }
                for (i = 0; i < 4; ++i) {
                    if (bc.readBit() <= 0) continue;
                    this.modeLoopFilterDeltas[i] = bc.readLiteral(6);
                    if (bc.readBit() <= 0) continue;
                    this.modeLoopFilterDeltas[i] = this.modeLoopFilterDeltas[i] * -1;
                }
            }
        }
        this.setupTokenDecoder(bc, firstPartitionLengthInBytes, this.offset);
        bc.seek();
        this.segmentQuants.parse(bc, this.segmentationIsEnabled == 1, this.macroBlockSegementAbsoluteDelta == 1);
        if (this.frameType != 0) {
            throw new IllegalArgumentException("Bad input: Not an Intra frame");
        }
        this.refreshEntropyProbs = bc.readBit();
        if (this.refreshEntropyProbs > 0) {
            // empty if block
        }
        this.refreshLastFrame = 0;
        this.refreshLastFrame = this.frameType == 0 ? 1 : bc.readBit();
        for (i = 0; i < 4; ++i) {
            for (int j = 0; j < 8; ++j) {
                for (int k = 0; k < 3; ++k) {
                    for (int l = 0; l < 11; ++l) {
                        int newp;
                        if (bc.readBool(Globals.vp8CoefUpdateProbs[i][j][k][l]) <= 0) continue;
                        this.coefProbs[i][j][k][l] = newp = bc.readLiteral(8);
                    }
                }
            }
        }
        this.macroBlockNoCoeffSkip = bc.readBit();
        if (this.frameType != 0) {
            throw new IIOException("Bad input: Not an Intra frame");
        }
        this.readModes(bc);
        int ibc = 0;
        int parts = 1 << this.multiTokenPartition;
        Rectangle region = param != null && param.getSourceRegion() != null ? param.getSourceRegion() : raster.getBounds();
        int sourceXSubsampling = param != null ? param.getSourceXSubsampling() : 1;
        int sourceYSubsampling = param != null ? param.getSourceYSubsampling() : 1;
        for (int row = 0; row < this.macroBlockRows; ++row) {
            if (parts > 1) {
                this.tokenBoolDecoder = this.tokenBoolDecoders.get(ibc);
                this.tokenBoolDecoder.seek();
                if (++ibc == parts) {
                    ibc = 0;
                }
            }
            this.decodeMacroBlockRow(row, raster, region, sourceXSubsampling, sourceYSubsampling);
            this.fireProgressUpdate(row);
        }
        return true;
    }

    private void decodeMacroBlockRow(int mbRow, WritableRaster raster, Rectangle region, int xSubsampling, int ySubsampling) throws IOException {
        boolean filter = this.filterLevel != 0;
        MacroBlock left = null;
        MacroBlock[] prevRow = this.macroBlocks[mbRow];
        MacroBlock[] currRow = this.macroBlocks[mbRow + 1];
        for (int mbCol = 0; mbCol < this.macroBlockCols; ++mbCol) {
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
        if (this.listener != null) {
            float percentageDone = 100.0f * ((float)(mbRow + 1) / (float)this.getMacroBlockRows());
            this.listener.imageProgress(null, percentageDone);
        }
    }

    public SubBlock getAboveRightSubBlock(SubBlock sb, SubBlock.Plane plane) {
        MacroBlock mb = sb.getMacroBlock();
        int x = mb.getSubblockX(sb);
        int y = mb.getSubblockY(sb);
        if (plane == SubBlock.Plane.Y1) {
            if (y == 0 && x < 3) {
                MacroBlock mb2 = this.getMacroBlock(mb.getX(), mb.getY() - 1);
                SubBlock r = mb2.getSubBlock(plane, x + 1, 3);
                return r;
            }
            if (y == 0 && x == 3) {
                MacroBlock mb2 = this.getMacroBlock(mb.getX() + 1, mb.getY() - 1);
                SubBlock r = mb2.getSubBlock(plane, 0, 3);
                if (mb2.getX() == this.getMacroBlockCols()) {
                    int[][] dest = new int[4][4];
                    for (int b = 0; b < 4; ++b) {
                        for (int a = 0; a < 4; ++a) {
                            dest[a][b] = mb2.getY() < 0 ? 127 : this.getMacroBlock(mb.getX(), mb.getY() - 1).getSubBlock(SubBlock.Plane.Y1, 3, 3).getDest()[3][3];
                        }
                    }
                    r = new SubBlock(mb2, null, null, SubBlock.Plane.Y1);
                    r.setDest(dest);
                }
                return r;
            }
            if (y > 0 && x < 3) {
                SubBlock r = mb.getSubBlock(plane, x + 1, y - 1);
                return r;
            }
            SubBlock sb2 = mb.getSubBlock(sb.getPlane(), 3, 0);
            return this.getAboveRightSubBlock(sb2, plane);
        }
        throw new IllegalArgumentException("bad input: getAboveRightSubBlock()");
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
        if (r != 0) {
            return 1;
        }
        return 0;
    }

    int[][][][] getCoefProbs() {
        return this.coefProbs;
    }

    public BufferedImage getDebugImageDiff() {
        BufferedImage bi = new BufferedImage(this.getWidth(), this.getHeight(), 1);
        WritableRaster imRas = bi.getWritableTile(0, 0);
        for (int x = 0; x < this.getWidth(); ++x) {
            for (int y = 0; y < this.getHeight(); ++y) {
                int[] c = new int[3];
                int yy = 127 + this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.Y1, x % 16 / 4, y % 16 / 4).getDiff()[x % 4][y % 4];
                int u = 127 + this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.U, x / 2 % 8 / 4, y / 2 % 8 / 4).getDiff()[x / 2 % 4][y / 2 % 4];
                int v = 127 + this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.V, x / 2 % 8 / 4, y / 2 % 8 / 4).getDiff()[x / 2 % 4][y / 2 % 4];
                c[0] = (int)(1.164 * (double)(yy - 16) + 1.596 * (double)(v - 128));
                c[1] = (int)(1.164 * (double)(yy - 16) - 0.813 * (double)(v - 128) - 0.391 * (double)(u - 128));
                c[2] = (int)(1.164 * (double)(yy - 16) + 2.018 * (double)(u - 128));
                for (int z = 0; z < 3; ++z) {
                    if (c[z] < 0) {
                        c[z] = 0;
                    }
                    if (c[z] <= 255) continue;
                    c[z] = 255;
                }
                imRas.setPixel(x, y, c);
            }
        }
        return bi;
    }

    public BufferedImage getDebugImagePredict() {
        BufferedImage bi = new BufferedImage(this.getWidth(), this.getHeight(), 1);
        WritableRaster imRas = bi.getWritableTile(0, 0);
        for (int x = 0; x < this.getWidth(); ++x) {
            for (int y = 0; y < this.getHeight(); ++y) {
                int[] c = new int[3];
                int yy = this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.Y1, x % 16 / 4, y % 16 / 4).getPredict()[x % 4][y % 4];
                int u = this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.U, x / 2 % 8 / 4, y / 2 % 8 / 4).getPredict()[x / 2 % 4][y / 2 % 4];
                int v = this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.V, x / 2 % 8 / 4, y / 2 % 8 / 4).getPredict()[x / 2 % 4][y / 2 % 4];
                c[0] = (int)(1.164 * (double)(yy - 16) + 1.596 * (double)(v - 128));
                c[1] = (int)(1.164 * (double)(yy - 16) - 0.813 * (double)(v - 128) - 0.391 * (double)(u - 128));
                c[2] = (int)(1.164 * (double)(yy - 16) + 2.018 * (double)(u - 128));
                for (int z = 0; z < 3; ++z) {
                    if (c[z] < 0) {
                        c[z] = 0;
                    }
                    if (c[z] <= 255) continue;
                    c[z] = 255;
                }
                imRas.setPixel(x, y, c);
            }
        }
        return bi;
    }

    public BufferedImage getDebugImageUBuffer() {
        BufferedImage bi = new BufferedImage(this.getWidth(), this.getHeight(), 1);
        WritableRaster imRas = bi.getWritableTile(0, 0);
        for (int x = 0; x < this.getWidth(); ++x) {
            for (int y = 0; y < this.getHeight(); ++y) {
                int u = this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.U, x / 2 % 8 / 4, y / 2 % 8 / 4).getDest()[x / 2 % 4][y / 2 % 4];
                int[] c = new int[]{u, u, u};
                for (int z = 0; z < 3; ++z) {
                    if (c[z] < 0) {
                        c[z] = 0;
                    }
                    if (c[z] <= 255) continue;
                    c[z] = 255;
                }
                imRas.setPixel(x, y, c);
            }
        }
        return bi;
    }

    public BufferedImage getDebugImageUDiffBuffer() {
        BufferedImage bi = new BufferedImage(this.getWidth(), this.getHeight(), 1);
        WritableRaster imRas = bi.getWritableTile(0, 0);
        for (int x = 0; x < this.getWidth(); ++x) {
            for (int y = 0; y < this.getHeight(); ++y) {
                int u = 127 + this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.U, x / 2 % 8 / 4, y / 2 % 8 / 4).getDiff()[x / 2 % 4][y / 2 % 4];
                int[] c = new int[]{u, u, u};
                for (int z = 0; z < 3; ++z) {
                    if (c[z] < 0) {
                        c[z] = 0;
                    }
                    if (c[z] <= 255) continue;
                    c[z] = 255;
                }
                imRas.setPixel(x, y, c);
            }
        }
        return bi;
    }

    public BufferedImage getDebugImageUPredBuffer() {
        BufferedImage bi = new BufferedImage(this.getWidth(), this.getHeight(), 1);
        WritableRaster imRas = bi.getWritableTile(0, 0);
        for (int x = 0; x < this.getWidth(); ++x) {
            for (int y = 0; y < this.getHeight(); ++y) {
                int u = this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.U, x / 2 % 8 / 4, y / 2 % 8 / 4).getPredict()[x / 2 % 4][y / 2 % 4];
                int[] c = new int[]{u, u, u};
                for (int z = 0; z < 3; ++z) {
                    if (c[z] < 0) {
                        c[z] = 0;
                    }
                    if (c[z] <= 255) continue;
                    c[z] = 255;
                }
                imRas.setPixel(x, y, c);
            }
        }
        return bi;
    }

    public BufferedImage getDebugImageVBuffer() {
        BufferedImage bi = new BufferedImage(this.getWidth(), this.getHeight(), 1);
        WritableRaster imRas = bi.getWritableTile(0, 0);
        for (int x = 0; x < this.getWidth(); ++x) {
            for (int y = 0; y < this.getHeight(); ++y) {
                int v = this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.V, x / 2 % 8 / 4, y / 2 % 8 / 4).getDest()[x / 2 % 4][y / 2 % 4];
                int[] c = new int[]{v, v, v};
                for (int z = 0; z < 3; ++z) {
                    if (c[z] < 0) {
                        c[z] = 0;
                    }
                    if (c[z] <= 255) continue;
                    c[z] = 255;
                }
                imRas.setPixel(x, y, c);
            }
        }
        return bi;
    }

    public BufferedImage getDebugImageVDiffBuffer() {
        BufferedImage bi = new BufferedImage(this.getWidth(), this.getHeight(), 1);
        WritableRaster imRas = bi.getWritableTile(0, 0);
        for (int x = 0; x < this.getWidth(); ++x) {
            for (int y = 0; y < this.getHeight(); ++y) {
                int v = 127 + this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.V, x / 2 % 8 / 4, y / 2 % 8 / 4).getDiff()[x / 2 % 4][y / 2 % 4];
                int[] c = new int[]{v, v, v};
                for (int z = 0; z < 3; ++z) {
                    if (c[z] < 0) {
                        c[z] = 0;
                    }
                    if (c[z] <= 255) continue;
                    c[z] = 255;
                }
                imRas.setPixel(x, y, c);
            }
        }
        return bi;
    }

    public BufferedImage getDebugImageVPredBuffer() {
        BufferedImage bi = new BufferedImage(this.getWidth(), this.getHeight(), 1);
        WritableRaster imRas = bi.getWritableTile(0, 0);
        for (int x = 0; x < this.getWidth(); ++x) {
            for (int y = 0; y < this.getHeight(); ++y) {
                int v = this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.V, x / 2 % 8 / 4, y / 2 % 8 / 4).getPredict()[x / 2 % 4][y / 2 % 4];
                int[] c = new int[]{v, v, v};
                for (int z = 0; z < 3; ++z) {
                    if (c[z] < 0) {
                        c[z] = 0;
                    }
                    if (c[z] <= 255) continue;
                    c[z] = 255;
                }
                imRas.setPixel(x, y, c);
            }
        }
        return bi;
    }

    public BufferedImage getDebugImageYBuffer() {
        BufferedImage bi = new BufferedImage(this.getWidth(), this.getHeight(), 1);
        WritableRaster imRas = bi.getWritableTile(0, 0);
        for (int x = 0; x < this.getWidth(); ++x) {
            for (int y = 0; y < this.getHeight(); ++y) {
                int yy = this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.Y1, x % 16 / 4, y % 16 / 4).getDest()[x % 4][y % 4];
                int[] c = new int[]{yy, yy, yy};
                for (int z = 0; z < 3; ++z) {
                    if (c[z] < 0) {
                        c[z] = 0;
                    }
                    if (c[z] <= 255) continue;
                    c[z] = 255;
                }
                imRas.setPixel(x, y, c);
            }
        }
        return bi;
    }

    public BufferedImage getDebugImageYDiffBuffer() {
        BufferedImage bi = new BufferedImage(this.getWidth(), this.getHeight(), 1);
        WritableRaster imRas = bi.getWritableTile(0, 0);
        for (int x = 0; x < this.getWidth(); ++x) {
            for (int y = 0; y < this.getHeight(); ++y) {
                int yy = 127 + this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.Y1, x % 16 / 4, y % 16 / 4).getDiff()[x % 4][y % 4];
                int[] c = new int[]{yy, yy, yy};
                for (int z = 0; z < 3; ++z) {
                    if (c[z] < 0) {
                        c[z] = 0;
                    }
                    if (c[z] <= 255) continue;
                    c[z] = 255;
                }
                imRas.setPixel(x, y, c);
            }
        }
        return bi;
    }

    public BufferedImage getDebugImageYPredBuffer() {
        BufferedImage bi = new BufferedImage(this.getWidth(), this.getHeight(), 1);
        WritableRaster imRas = bi.getWritableTile(0, 0);
        for (int x = 0; x < this.getWidth(); ++x) {
            for (int y = 0; y < this.getHeight(); ++y) {
                int yy = this.getMacroBlock(x / 16, y / 16).getSubBlock(SubBlock.Plane.Y1, x % 16 / 4, y % 16 / 4).getPredict()[x % 4][y % 4];
                int[] c = new int[]{yy, yy, yy};
                for (int z = 0; z < 3; ++z) {
                    if (c[z] < 0) {
                        c[z] = 0;
                    }
                    if (c[z] <= 255) continue;
                    c[z] = 255;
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
        return this.height;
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
        int mb_row = -1;
        int prob_skip_false = 0;
        if (this.macroBlockNoCoeffSkip > 0) {
            prob_skip_false = bc.readLiteral(8);
        }
        while (++mb_row < this.macroBlockRows) {
            int mb_col = -1;
            while (++mb_col < this.macroBlockCols) {
                MacroBlock mb = this.getMacroBlock(mb_col, mb_row);
                if (this.segmentationIsEnabled > 0 && this.updateMacroBlockSegmentationMap > 0) {
                    int value = bc.readTree(Globals.macroBlockSegmentTree, this.macroBlockSegmentTreeProbs, 0);
                    mb.setSegmentId(value);
                }
                if (this.modeRefLoopFilterDeltaEnabled > 0) {
                    int level = this.filterLevel;
                    level = (level += this.refLoopFilterDeltas[0]) < 0 ? 0 : Math.min(level, 63);
                    mb.setFilterLevel(level);
                } else {
                    mb.setFilterLevel(this.segmentQuants.getSegQuants()[mb.getSegmentId()].getFilterStrength());
                }
                int mb_skip_coeff = this.macroBlockNoCoeffSkip > 0 ? bc.readBool(prob_skip_false) : 0;
                mb.setSkipCoeff(mb_skip_coeff);
                int y_mode = this.readYMode(bc);
                mb.setYMode(y_mode);
                if (y_mode == 4) {
                    for (int i = 0; i < 4; ++i) {
                        for (int j = 0; j < 4; ++j) {
                            SubBlock sb = mb.getYSubBlock(j, i);
                            SubBlock A = this.getAboveSubBlock(sb, SubBlock.Plane.Y1);
                            SubBlock L = this.getLeftSubBlock(sb, SubBlock.Plane.Y1);
                            int mode = this.readSubBlockMode(bc, A.getMode(), L.getMode());
                            sb.setMode(mode);
                        }
                    }
                    if (this.modeRefLoopFilterDeltaEnabled > 0) {
                        int level = mb.getFilterLevel();
                        level = (level += this.modeLoopFilterDeltas[0]) < 0 ? 0 : Math.min(level, 63);
                        mb.setFilterLevel(level);
                    }
                } else {
                    int BMode;
                    switch (y_mode) {
                        case 1: {
                            BMode = 2;
                            break;
                        }
                        case 2: {
                            BMode = 3;
                            break;
                        }
                        case 3: {
                            BMode = 1;
                            break;
                        }
                        default: {
                            BMode = 0;
                        }
                    }
                    for (int x = 0; x < 4; ++x) {
                        for (int y = 0; y < 4; ++y) {
                            SubBlock sb = mb.getYSubBlock(x, y);
                            sb.setMode(BMode);
                        }
                    }
                }
                int mode = this.readUvMode(bc);
                mb.setUvMode(mode);
            }
        }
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
        long partitionsStart;
        long partition = partitionsStart = offset + (long)first_partition_length_in_bytes;
        this.multiTokenPartition = bc.readLiteral(2);
        int num_part = 1 << this.multiTokenPartition;
        if (num_part > 1) {
            partition += 3L * (long)(num_part - 1);
        }
        for (int i = 0; i < num_part; ++i) {
            long partitionSize;
            if (i < num_part - 1) {
                partitionSize = this.readPartitionSize(partitionsStart + (long)i * 3L);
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
            if (dstY < 0) continue;
            for (int x = 0; x < xEnd; x += xSubsampling) {
                int dstX = (xStart + x) / xSubsampling;
                if (dstX < 0) continue;
                this.yuv[0] = (byte)macroBlock.getSubBlock(SubBlock.Plane.Y1, x / 4, y / 4).getDest()[x % 4][y % 4];
                this.yuv[1] = (byte)macroBlock.getSubBlock(SubBlock.Plane.U, x / 2 / 4, y / 2 / 4).getDest()[x / 2 % 4][y / 2 % 4];
                this.yuv[2] = (byte)macroBlock.getSubBlock(SubBlock.Plane.V, x / 2 / 4, y / 2 / 4).getDest()[x / 2 % 4][y / 2 % 4];
                YCbCrConverter.convertRec601YCbCr2RGB(this.yuv, this.rgb, 0);
                byteRGBRaster.setDataElements(dstX, dstY, this.rgb);
            }
        }
    }
}

