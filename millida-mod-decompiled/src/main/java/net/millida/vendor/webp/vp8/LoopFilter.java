/*
 * Decompiled with CFR 0.152.
 */
package net.millida.vendor.webp.vp8;

import net.millida.vendor.webp.vp8.MacroBlock;
import net.millida.vendor.webp.vp8.Segment;
import net.millida.vendor.webp.vp8.SubBlock;

final class LoopFilter {
    LoopFilter() {
    }

    private static int clamp(int value) {
        return Math.max(Math.min(value, 127), -128);
    }

    private static int common_adjust(boolean use_outer_taps, Segment seg) {
        int p1 = LoopFilter.u2s(seg.P1);
        int p0 = LoopFilter.u2s(seg.P0);
        int q0 = LoopFilter.u2s(seg.Q0);
        int q1 = LoopFilter.u2s(seg.Q1);
        int a = LoopFilter.clamp((use_outer_taps ? LoopFilter.clamp(p1 - q1) : 0) + 3 * (q0 - p0));
        int b = LoopFilter.clamp(a + 3) >> 3;
        a = LoopFilter.clamp(a + 4) >> 3;
        seg.Q0 = LoopFilter.s2u(q0 - a);
        seg.P0 = LoopFilter.s2u(p0 + b);
        return a;
    }

    private static boolean filter_yes(int I, int E, int p3, int p2, int p1, int p0, int q0, int q1, int q2, int q3) {
        return Math.abs(p0 - q0) * 2 + Math.abs(p1 - q1) / 2 <= E && Math.abs(p3 - p2) <= I && Math.abs(p2 - p1) <= I && Math.abs(p1 - p0) <= I && Math.abs(q3 - q2) <= I && Math.abs(q2 - q1) <= I && Math.abs(q1 - q0) <= I;
    }

    private static Segment getSegH(SubBlock rsb, SubBlock lsb, int a) {
        Segment seg = new Segment();
        int[][] rdest = rsb.getDest();
        int[][] ldest = lsb.getDest();
        seg.P0 = ldest[3][a];
        seg.P1 = ldest[2][a];
        seg.P2 = ldest[1][a];
        seg.P3 = ldest[0][a];
        seg.Q0 = rdest[0][a];
        seg.Q1 = rdest[1][a];
        seg.Q2 = rdest[2][a];
        seg.Q3 = rdest[3][a];
        return seg;
    }

    private static Segment getSegV(SubBlock bsb, SubBlock tsb, int a) {
        Segment seg = new Segment();
        int[][] bdest = bsb.getDest();
        int[][] tdest = tsb.getDest();
        seg.P0 = tdest[a][3];
        seg.P1 = tdest[a][2];
        seg.P2 = tdest[a][1];
        seg.P3 = tdest[a][0];
        seg.Q0 = bdest[a][0];
        seg.Q1 = bdest[a][1];
        seg.Q2 = bdest[a][2];
        seg.Q3 = bdest[a][3];
        return seg;
    }

    private static boolean hev(int threshold, int p1, int p0, int q0, int q1) {
        return Math.abs(p1 - p0) > threshold || Math.abs(q1 - q0) > threshold;
    }

    static void loopFilterBlock(MacroBlock cmb, MacroBlock lmb, MacroBlock tmb, int frameType, boolean simpleFilter, int sharpness) {
        if (simpleFilter) {
            LoopFilter.loopFilterSimpleBlock(cmb, lmb, tmb, sharpness);
        } else {
            LoopFilter.loopFilterUVBlock(cmb, lmb, tmb, sharpness, frameType);
            LoopFilter.loopFilterYBlock(cmb, lmb, tmb, sharpness, frameType);
        }
    }

    static void loopFilterSimpleBlock(MacroBlock cmb, MacroBlock lmb, MacroBlock tmb, int sharpnessLevel) {
        int loop_filter_level = cmb.getFilterLevel();
        if (loop_filter_level != 0) {
            Segment seg;
            int a;
            SubBlock lsb;
            int b;
            int sub_bedge_limit;
            int interior_limit = cmb.getFilterLevel();
            if (sharpnessLevel > 0 && (interior_limit >>= sharpnessLevel > 4 ? 2 : 1) > 9 - sharpnessLevel) {
                interior_limit = 9 - sharpnessLevel;
            }
            if (interior_limit == 0) {
                interior_limit = 1;
            }
            if ((sub_bedge_limit = loop_filter_level * 2 + interior_limit) < 1) {
                sub_bedge_limit = 1;
            }
            int mbedge_limit = sub_bedge_limit + 4;
            if (lmb != null) {
                for (b = 0; b < 4; ++b) {
                    SubBlock rsb = cmb.getSubBlock(SubBlock.Plane.Y1, 0, b);
                    lsb = lmb.getSubBlock(SubBlock.Plane.Y1, 3, b);
                    for (int a2 = 0; a2 < 4; ++a2) {
                        Segment seg2 = LoopFilter.getSegH(rsb, lsb, a2);
                        LoopFilter.simple_segment(mbedge_limit, seg2);
                        LoopFilter.setSegH(rsb, lsb, seg2, a2);
                    }
                }
            }
            if (!cmb.isSkip_inner_lf()) {
                for (a = 1; a < 4; ++a) {
                    for (int b2 = 0; b2 < 4; ++b2) {
                        lsb = cmb.getSubBlock(SubBlock.Plane.Y1, a - 1, b2);
                        SubBlock rsb = cmb.getSubBlock(SubBlock.Plane.Y1, a, b2);
                        for (int c = 0; c < 4; ++c) {
                            seg = LoopFilter.getSegH(rsb, lsb, c);
                            LoopFilter.simple_segment(sub_bedge_limit, seg);
                            LoopFilter.setSegH(rsb, lsb, seg, c);
                        }
                    }
                }
            }
            if (tmb != null) {
                for (b = 0; b < 4; ++b) {
                    SubBlock tsb = tmb.getSubBlock(SubBlock.Plane.Y1, b, 3);
                    SubBlock bsb = cmb.getSubBlock(SubBlock.Plane.Y1, b, 0);
                    for (int a3 = 0; a3 < 4; ++a3) {
                        Segment seg3 = LoopFilter.getSegV(bsb, tsb, a3);
                        LoopFilter.simple_segment(mbedge_limit, seg3);
                        LoopFilter.setSegV(bsb, tsb, seg3, a3);
                    }
                }
            }
            if (!cmb.isSkip_inner_lf()) {
                for (a = 1; a < 4; ++a) {
                    for (int b3 = 0; b3 < 4; ++b3) {
                        SubBlock tsb = cmb.getSubBlock(SubBlock.Plane.Y1, b3, a - 1);
                        SubBlock bsb = cmb.getSubBlock(SubBlock.Plane.Y1, b3, a);
                        for (int c = 0; c < 4; ++c) {
                            seg = LoopFilter.getSegV(bsb, tsb, c);
                            LoopFilter.simple_segment(sub_bedge_limit, seg);
                            LoopFilter.setSegV(bsb, tsb, seg, c);
                        }
                    }
                }
            }
        }
    }

    static void loopFilterUVBlock(MacroBlock cmb, MacroBlock lmb, MacroBlock tmb, int sharpnessLevel, int frameType) {
        int loop_filter_level = cmb.getFilterLevel();
        if (loop_filter_level != 0) {
            Segment seg;
            int a;
            SubBlock lsbV;
            SubBlock lsbU;
            int b;
            int interior_limit = cmb.getFilterLevel();
            if (sharpnessLevel > 0 && (interior_limit >>= sharpnessLevel > 4 ? 2 : 1) > 9 - sharpnessLevel) {
                interior_limit = 9 - sharpnessLevel;
            }
            if (interior_limit == 0) {
                interior_limit = 1;
            }
            int hev_threshold = 0;
            if (frameType == 0) {
                if (loop_filter_level >= 40) {
                    hev_threshold = 2;
                } else if (loop_filter_level >= 15) {
                    hev_threshold = 1;
                }
            } else if (loop_filter_level >= 40) {
                hev_threshold = 3;
            } else if (loop_filter_level >= 20) {
                hev_threshold = 2;
            } else if (loop_filter_level >= 15) {
                hev_threshold = 1;
            }
            int mbedge_limit = (loop_filter_level + 2) * 2 + interior_limit;
            int sub_bedge_limit = loop_filter_level * 2 + interior_limit;
            if (lmb != null) {
                for (b = 0; b < 2; ++b) {
                    SubBlock rsbU = cmb.getSubBlock(SubBlock.Plane.U, 0, b);
                    lsbU = lmb.getSubBlock(SubBlock.Plane.U, 1, b);
                    SubBlock rsbV = cmb.getSubBlock(SubBlock.Plane.V, 0, b);
                    lsbV = lmb.getSubBlock(SubBlock.Plane.V, 1, b);
                    for (int a2 = 0; a2 < 4; ++a2) {
                        Segment seg2 = LoopFilter.getSegH(rsbU, lsbU, a2);
                        LoopFilter.MBfilter(hev_threshold, interior_limit, mbedge_limit, seg2);
                        LoopFilter.setSegH(rsbU, lsbU, seg2, a2);
                        seg2 = LoopFilter.getSegH(rsbV, lsbV, a2);
                        LoopFilter.MBfilter(hev_threshold, interior_limit, mbedge_limit, seg2);
                        LoopFilter.setSegH(rsbV, lsbV, seg2, a2);
                    }
                }
            }
            if (!cmb.isSkip_inner_lf()) {
                for (a = 1; a < 2; ++a) {
                    for (int b2 = 0; b2 < 2; ++b2) {
                        lsbU = cmb.getSubBlock(SubBlock.Plane.U, a - 1, b2);
                        SubBlock rsbU = cmb.getSubBlock(SubBlock.Plane.U, a, b2);
                        lsbV = cmb.getSubBlock(SubBlock.Plane.V, a - 1, b2);
                        SubBlock rsbV = cmb.getSubBlock(SubBlock.Plane.V, a, b2);
                        for (int c = 0; c < 4; ++c) {
                            seg = LoopFilter.getSegH(rsbU, lsbU, c);
                            LoopFilter.subblock_filter(hev_threshold, interior_limit, sub_bedge_limit, seg);
                            LoopFilter.setSegH(rsbU, lsbU, seg, c);
                            seg = LoopFilter.getSegH(rsbV, lsbV, c);
                            LoopFilter.subblock_filter(hev_threshold, interior_limit, sub_bedge_limit, seg);
                            LoopFilter.setSegH(rsbV, lsbV, seg, c);
                        }
                    }
                }
            }
            if (tmb != null) {
                for (b = 0; b < 2; ++b) {
                    SubBlock tsbU = tmb.getSubBlock(SubBlock.Plane.U, b, 1);
                    SubBlock bsbU = cmb.getSubBlock(SubBlock.Plane.U, b, 0);
                    SubBlock tsbV = tmb.getSubBlock(SubBlock.Plane.V, b, 1);
                    SubBlock bsbV = cmb.getSubBlock(SubBlock.Plane.V, b, 0);
                    for (int a3 = 0; a3 < 4; ++a3) {
                        Segment seg3 = LoopFilter.getSegV(bsbU, tsbU, a3);
                        LoopFilter.MBfilter(hev_threshold, interior_limit, mbedge_limit, seg3);
                        LoopFilter.setSegV(bsbU, tsbU, seg3, a3);
                        seg3 = LoopFilter.getSegV(bsbV, tsbV, a3);
                        LoopFilter.MBfilter(hev_threshold, interior_limit, mbedge_limit, seg3);
                        LoopFilter.setSegV(bsbV, tsbV, seg3, a3);
                    }
                }
            }
            if (!cmb.isSkip_inner_lf()) {
                for (a = 1; a < 2; ++a) {
                    for (int b3 = 0; b3 < 2; ++b3) {
                        SubBlock tsbU = cmb.getSubBlock(SubBlock.Plane.U, b3, a - 1);
                        SubBlock bsbU = cmb.getSubBlock(SubBlock.Plane.U, b3, a);
                        SubBlock tsbV = cmb.getSubBlock(SubBlock.Plane.V, b3, a - 1);
                        SubBlock bsbV = cmb.getSubBlock(SubBlock.Plane.V, b3, a);
                        for (int c = 0; c < 4; ++c) {
                            seg = LoopFilter.getSegV(bsbU, tsbU, c);
                            LoopFilter.subblock_filter(hev_threshold, interior_limit, sub_bedge_limit, seg);
                            LoopFilter.setSegV(bsbU, tsbU, seg, c);
                            seg = LoopFilter.getSegV(bsbV, tsbV, c);
                            LoopFilter.subblock_filter(hev_threshold, interior_limit, sub_bedge_limit, seg);
                            LoopFilter.setSegV(bsbV, tsbV, seg, c);
                        }
                    }
                }
            }
        }
    }

    static void loopFilterYBlock(MacroBlock cmb, MacroBlock lmb, MacroBlock tmb, int sharpnessLevel, int frameType) {
        int loop_filter_level = cmb.getFilterLevel();
        if (loop_filter_level != 0) {
            Segment seg;
            int a;
            SubBlock lsb;
            int b;
            int interior_limit = cmb.getFilterLevel();
            if (sharpnessLevel > 0 && (interior_limit >>= sharpnessLevel > 4 ? 2 : 1) > 9 - sharpnessLevel) {
                interior_limit = 9 - sharpnessLevel;
            }
            if (interior_limit == 0) {
                interior_limit = 1;
            }
            int hev_threshold = 0;
            if (frameType == 0) {
                if (loop_filter_level >= 40) {
                    hev_threshold = 2;
                } else if (loop_filter_level >= 15) {
                    hev_threshold = 1;
                }
            } else if (loop_filter_level >= 40) {
                hev_threshold = 3;
            } else if (loop_filter_level >= 20) {
                hev_threshold = 2;
            } else if (loop_filter_level >= 15) {
                hev_threshold = 1;
            }
            int mbedge_limit = (loop_filter_level + 2) * 2 + interior_limit;
            int sub_bedge_limit = loop_filter_level * 2 + interior_limit;
            if (lmb != null) {
                for (b = 0; b < 4; ++b) {
                    SubBlock rsb = cmb.getSubBlock(SubBlock.Plane.Y1, 0, b);
                    lsb = lmb.getSubBlock(SubBlock.Plane.Y1, 3, b);
                    for (int a2 = 0; a2 < 4; ++a2) {
                        Segment seg2 = LoopFilter.getSegH(rsb, lsb, a2);
                        LoopFilter.MBfilter(hev_threshold, interior_limit, mbedge_limit, seg2);
                        LoopFilter.setSegH(rsb, lsb, seg2, a2);
                    }
                }
            }
            if (!cmb.isSkip_inner_lf()) {
                for (a = 1; a < 4; ++a) {
                    for (int b2 = 0; b2 < 4; ++b2) {
                        lsb = cmb.getSubBlock(SubBlock.Plane.Y1, a - 1, b2);
                        SubBlock rsb = cmb.getSubBlock(SubBlock.Plane.Y1, a, b2);
                        for (int c = 0; c < 4; ++c) {
                            seg = LoopFilter.getSegH(rsb, lsb, c);
                            LoopFilter.subblock_filter(hev_threshold, interior_limit, sub_bedge_limit, seg);
                            LoopFilter.setSegH(rsb, lsb, seg, c);
                        }
                    }
                }
            }
            if (tmb != null) {
                for (b = 0; b < 4; ++b) {
                    SubBlock tsb = tmb.getSubBlock(SubBlock.Plane.Y1, b, 3);
                    SubBlock bsb = cmb.getSubBlock(SubBlock.Plane.Y1, b, 0);
                    for (int a3 = 0; a3 < 4; ++a3) {
                        Segment seg3 = LoopFilter.getSegV(bsb, tsb, a3);
                        LoopFilter.MBfilter(hev_threshold, interior_limit, mbedge_limit, seg3);
                        LoopFilter.setSegV(bsb, tsb, seg3, a3);
                    }
                }
            }
            if (!cmb.isSkip_inner_lf()) {
                for (a = 1; a < 4; ++a) {
                    for (int b3 = 0; b3 < 4; ++b3) {
                        SubBlock tsb = cmb.getSubBlock(SubBlock.Plane.Y1, b3, a - 1);
                        SubBlock bsb = cmb.getSubBlock(SubBlock.Plane.Y1, b3, a);
                        for (int c = 0; c < 4; ++c) {
                            seg = LoopFilter.getSegV(bsb, tsb, c);
                            LoopFilter.subblock_filter(hev_threshold, interior_limit, sub_bedge_limit, seg);
                            LoopFilter.setSegV(bsb, tsb, seg, c);
                        }
                    }
                }
            }
        }
    }

    private static void MBfilter(int hev_threshold, int interior_limit, int edge_limit, Segment seg) {
        int p3 = LoopFilter.u2s(seg.P3);
        int p2 = LoopFilter.u2s(seg.P2);
        int p1 = LoopFilter.u2s(seg.P1);
        int p0 = LoopFilter.u2s(seg.P0);
        int q0 = LoopFilter.u2s(seg.Q0);
        int q1 = LoopFilter.u2s(seg.Q1);
        int q2 = LoopFilter.u2s(seg.Q2);
        int q3 = LoopFilter.u2s(seg.Q3);
        if (LoopFilter.filter_yes(interior_limit, edge_limit, q3, q2, q1, q0, p0, p1, p2, p3)) {
            if (!LoopFilter.hev(hev_threshold, p1, p0, q0, q1)) {
                int w = LoopFilter.clamp(LoopFilter.clamp(p1 - q1) + 3 * (q0 - p0));
                int a = 27 * w + 63 >> 7;
                seg.Q0 = LoopFilter.s2u(q0 - a);
                seg.P0 = LoopFilter.s2u(p0 + a);
                a = 18 * w + 63 >> 7;
                seg.Q1 = LoopFilter.s2u(q1 - a);
                seg.P1 = LoopFilter.s2u(p1 + a);
                a = 9 * w + 63 >> 7;
                seg.Q2 = LoopFilter.s2u(q2 - a);
                seg.P2 = LoopFilter.s2u(p2 + a);
            } else {
                LoopFilter.common_adjust(true, seg);
            }
        }
    }

    private static int s2u(int v) {
        return LoopFilter.clamp(v) + 128;
    }

    private static void setSegH(SubBlock rsb, SubBlock lsb, Segment seg, int a) {
        int[][] rdest = rsb.getDest();
        int[][] ldest = lsb.getDest();
        ldest[3][a] = seg.P0;
        ldest[2][a] = seg.P1;
        ldest[1][a] = seg.P2;
        ldest[0][a] = seg.P3;
        rdest[0][a] = seg.Q0;
        rdest[1][a] = seg.Q1;
        rdest[2][a] = seg.Q2;
        rdest[3][a] = seg.Q3;
    }

    private static void setSegV(SubBlock bsb, SubBlock tsb, Segment seg, int a) {
        int[][] bdest = bsb.getDest();
        int[][] tdest = tsb.getDest();
        tdest[a][3] = seg.P0;
        tdest[a][2] = seg.P1;
        tdest[a][1] = seg.P2;
        tdest[a][0] = seg.P3;
        bdest[a][0] = seg.Q0;
        bdest[a][1] = seg.Q1;
        bdest[a][2] = seg.Q2;
        bdest[a][3] = seg.Q3;
    }

    private static void simple_segment(int edge_limit, Segment seg) {
        if (Math.abs(seg.P0 - seg.Q0) * 2 + Math.abs(seg.P1 - seg.Q1) / 2 <= edge_limit) {
            LoopFilter.common_adjust(true, seg);
        }
    }

    private static void subblock_filter(int hev_threshold, int interior_limit, int edge_limit, Segment seg) {
        int p3 = LoopFilter.u2s(seg.P3);
        int p2 = LoopFilter.u2s(seg.P2);
        int p1 = LoopFilter.u2s(seg.P1);
        int p0 = LoopFilter.u2s(seg.P0);
        int q0 = LoopFilter.u2s(seg.Q0);
        int q1 = LoopFilter.u2s(seg.Q1);
        int q2 = LoopFilter.u2s(seg.Q2);
        int q3 = LoopFilter.u2s(seg.Q3);
        if (LoopFilter.filter_yes(interior_limit, edge_limit, q3, q2, q1, q0, p0, p1, p2, p3)) {
            boolean hv = LoopFilter.hev(hev_threshold, p1, p0, q0, q1);
            int a = LoopFilter.common_adjust(hv, seg) + 1 >> 1;
            if (!hv) {
                seg.Q1 = LoopFilter.s2u(q1 - a);
                seg.P1 = LoopFilter.s2u(p1 + a);
            }
        }
    }

    private static int u2s(int v) {
        return v - 128;
    }
}

