/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.quick;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class Flags {
    public static final int W = 48;
    public static final int H = 32;
    private static final Map<String, int[]> CACHE = new HashMap<String, int[]>();
    static final int WHITE = -1;
    static final int BLACK = -16777216;
    static final double[] MAPLE = new double[]{0.5, 0.0, 0.56, 0.12, 0.65, 0.09, 0.62, 0.29, 0.76, 0.19, 0.74, 0.26, 0.9, 0.22, 0.85, 0.35, 0.94, 0.41, 0.72, 0.6, 0.75, 0.69, 0.54, 0.65, 0.53, 0.88, 0.47, 0.88, 0.46, 0.65, 0.25, 0.69, 0.28, 0.6, 0.06, 0.41, 0.15, 0.35, 0.1, 0.22, 0.26, 0.26, 0.24, 0.19, 0.38, 0.29, 0.35, 0.09, 0.44, 0.12};
    static final double[] EAGLE = new double[]{0.5, 0.02, 0.6, 0.1, 0.56, 0.24, 0.75, 0.14, 1.0, 0.08, 0.92, 0.28, 0.98, 0.36, 0.84, 0.44, 0.9, 0.54, 0.68, 0.55, 0.6, 0.7, 0.7, 0.96, 0.5, 0.84, 0.3, 0.96, 0.4, 0.7, 0.32, 0.55, 0.1, 0.54, 0.16, 0.44, 0.02, 0.36, 0.08, 0.28, 0.0, 0.08, 0.25, 0.14, 0.44, 0.24, 0.4, 0.1};
    static final double[] DOUBLE_EAGLE = new double[]{0.36, 0.0, 0.46, 0.08, 0.5, 0.2, 0.54, 0.08, 0.64, 0.0, 0.62, 0.16, 0.56, 0.26, 0.75, 0.14, 1.0, 0.08, 0.92, 0.28, 0.98, 0.36, 0.84, 0.44, 0.9, 0.54, 0.68, 0.55, 0.6, 0.7, 0.7, 0.96, 0.5, 0.84, 0.3, 0.96, 0.4, 0.7, 0.32, 0.55, 0.1, 0.54, 0.16, 0.44, 0.02, 0.36, 0.08, 0.28, 0.0, 0.08, 0.25, 0.14, 0.44, 0.26, 0.38, 0.16};
    static final double[] LION = new double[]{0.3, 0.0, 0.55, 0.02, 0.62, 0.15, 0.55, 0.25, 0.7, 0.35, 0.8, 0.3, 0.95, 0.18, 0.9, 0.35, 0.75, 0.5, 0.7, 0.65, 0.85, 0.8, 0.8, 1.0, 0.62, 0.85, 0.45, 1.0, 0.4, 0.85, 0.45, 0.65, 0.3, 0.55, 0.1, 0.5, 0.15, 0.4, 0.32, 0.42, 0.3, 0.3, 0.12, 0.28, 0.05, 0.18, 0.22, 0.18};
    private static final Map<Character, String> GLYPHS = new HashMap<Character, String>();

    private Flags() {
    }

    public static synchronized int[] of(String code) {
        String key = code == null ? "" : code.toLowerCase(Locale.ROOT);
        int[] known = CACHE.get(key);
        if (known == null) {
            P p = new P();
            if (!Flags.paint(key, p)) {
                Flags.globe(p);
            }
            known = p.px;
            CACHE.put(key, known);
        }
        return known;
    }

    public static boolean known(String code) {
        return Flags.paint(code == null ? "" : code.toLowerCase(Locale.ROOT), new P());
    }

    private static boolean paint(String code, P p) {
        switch (code) {
            case "af_za": {
                Flags.southAfrica(p);
                return true;
            }
            case "ar_sa": {
                Flags.saudi(p);
                return true;
            }
            case "ast_es": {
                p.fill(-16750925);
                p.rect(18.0, 5.0, 3.0, 22.0, -12032);
                p.rect(13.0, 10.0, 13.0, 3.0, -12032);
                p.rect(13.0, 13.0, 2.0, 3.0, -12032);
                p.rect(24.0, 13.0, 2.0, 3.0, -12032);
                return true;
            }
            case "az_az": {
                p.h(-16730654, -1100992, -11493841);
                p.crescent(22.5, 16.0, 5.0, 1.6, -1, -1100992);
                p.star(28.0, 16.0, 2.6, 1.2, 8, -90.0, -1);
                return true;
            }
            case "ba_ru": {
                p.h(-16750925, -1, -16734639);
                p.star(24.0, 16.0, 4.2, 1.8, 7, -90.0, -14548);
                p.disc(24.0, 16.0, 1.2, -14548);
                return true;
            }
            case "bar": {
                for (int y = 0; y < 32; ++y) {
                    for (int x = 0; x < 48; ++x) {
                        double b;
                        double a = Math.floor(((double)x + 0.5) / 6.0 + ((double)y + 0.5) / 4.0);
                        p.set(x, y, ((long)(a + (b = Math.floor(((double)x + 0.5) / 6.0 - ((double)y + 0.5) / 4.0))) & 1L) == 0L ? -1 : -16738092);
                    }
                }
                return true;
            }
            case "be_by": 
            case "be_latn": {
                p.hw(new int[]{2, 1}, -3657410, -11884969);
                p.rect(0.0, 0.0, 6.0, 32.0, -1);
                for (int y = 1; y < 32; y += 6) {
                    p.poly(-3657410, 3.0, y, 5.5, (double)y + 2.5, 3.0, y + 5, 0.5, (double)y + 2.5);
                }
                return true;
            }
            case "bg_bg": {
                p.h(-1, -16738706, -2742766);
                return true;
            }
            case "br_fr": 
            case "go_fr": {
                Flags.brittany(p);
                return true;
            }
            case "brb": {
                for (int y = 0; y < 32; ++y) {
                    for (int x = 0; x < 48; ++x) {
                        p.set(x, y, (x / 8 + y / 8) % 2 == 0 ? -1898989 : -1);
                    }
                }
                return true;
            }
            case "bs_ba": {
                p.fill(-16768107);
                p.poly(-79104, 13.0, 0.0, 37.0, 0.0, 37.0, 32.0);
                for (int k = 0; k <= 8; ++k) {
                    double t = (double)k / 8.0;
                    p.star(8.5 + 24.0 * t, 32.0 * t, 2.1, 0.9, 5, -90.0, -1);
                }
                return true;
            }
            case "ca_es": {
                p.h(-205559, -2485734, -205559, -2485734, -205559, -2485734, -205559, -2485734, -205559);
                return true;
            }
            case "val_es": {
                p.h(-205559, -2485734, -205559, -2485734, -205559, -2485734, -205559, -2485734, -205559);
                p.rect(0.0, 0.0, 11.0, 32.0, -16750671);
                p.rect(3.0, 3.0, 5.0, 2.0, -205559);
                p.rect(3.0, 1.0, 1.0, 2.0, -205559);
                p.rect(5.0, 1.0, 1.0, 2.0, -205559);
                p.rect(7.0, 1.0, 1.0, 2.0, -205559);
                return true;
            }
            case "cs_cz": {
                p.h(-1, -2681830);
                p.poly(-15645314, 0.0, 0.0, 24.0, 16.0, 0.0, 32.0);
                return true;
            }
            case "cv_cu": {
                Flags.chuvashia(p);
                return true;
            }
            case "cy_gb": {
                Flags.wales(p);
                return true;
            }
            case "da_dk": {
                p.fill(-3665874);
                p.rect(15.6, 0.0, 5.2, 32.0, -1);
                p.rect(0.0, 13.7, 48.0, 4.6, -1);
                return true;
            }
            case "de_at": {
                p.h(-1234631, -1, -1234631);
                return true;
            }
            case "de_ch": 
            case "fr_ch": {
                p.fill(-2479844);
                p.rect(21.0, 6.0, 6.0, 20.0, -1);
                p.rect(14.0, 13.0, 20.0, 6.0, -1);
                return true;
            }
            case "de_de": 
            case "nds_de": {
                p.h(-16777216, -2293760, -12800);
                return true;
            }
            case "el_gr": {
                Flags.greece(p);
                return true;
            }
            case "en_au": {
                Flags.australia(p);
                return true;
            }
            case "en_ca": 
            case "fr_ca": {
                Flags.canada(p);
                return true;
            }
            case "en_gb": 
            case "enp": {
                Flags.unionJack(p, 0.0, 0.0, 48.0, 32.0);
                return true;
            }
            case "en_nz": {
                Flags.newZealand(p);
                return true;
            }
            case "en_pt": {
                Flags.jollyRoger(p);
                return true;
            }
            case "en_us": {
                Flags.usa(p);
                return true;
            }
            case "en_ud": {
                Flags.usa(p);
                p.rotate180();
                return true;
            }
            case "enws": {
                p.fill(-1);
                p.rect(21.0, 0.0, 6.0, 32.0, -3272412);
                p.rect(0.0, 13.0, 48.0, 6.0, -3272412);
                return true;
            }
            case "eo_uy": {
                p.fill(-16738048);
                p.rect(0.0, 0.0, 16.0, 16.0, -1);
                p.star(8.0, 8.6, 6.0, 2.4, 5, -90.0, -16738048);
                return true;
            }
            case "es_ar": {
                p.h(-9130785, -1, -9130785);
                p.star(24.0, 16.0, 5.0, 3.2, 16, -90.0, -609266);
                p.disc(24.0, 16.0, 2.8, -609266);
                return true;
            }
            case "es_cl": {
                p.h(-1, -2807010);
                p.rect(0.0, 0.0, 16.0, 16.0, -16762458);
                p.star(8.0, 8.5, 4.6, 1.8, 5, -90.0, -1);
                return true;
            }
            case "es_ec": {
                p.hw(new int[]{2, 1, 1}, -8960, -16560478, -1237980);
                p.ellipse(24.0, 15.5, 3.2, 4.2, -9655068);
                p.rect(17.0, 10.0, 14.0, 1.6, -9549021);
                p.poly(-9549021, 21.0, 10.0, 27.0, 10.0, 24.0, 7.5);
                p.rect(23.0, 18.0, 2.0, 3.0, -9549021);
                return true;
            }
            case "es_es": {
                p.hw(new int[]{1, 2, 1}, -5630693, -934144, -5630693);
                p.rect(12.0, 11.0, 7.0, 10.0, -5630693);
                p.rect(15.5, 11.0, 3.5, 5.0, -934144);
                p.rect(12.0, 16.0, 3.5, 5.0, -1);
                p.rect(12.0, 9.0, 7.0, 2.0, -3665874);
                p.rect(9.0, 11.0, 2.0, 10.0, -1513240);
                p.rect(20.0, 11.0, 2.0, 10.0, -1513240);
                return true;
            }
            case "es_mx": 
            case "nah": 
            case "tzo_mx": 
            case "pls": {
                p.v(-16750521, -1, -3272410);
                p.shape(EAGLE, 19.5, 9.5, 9.0, 9.0, -9549021);
                p.ring(24.0, 17.0, 6.0, 1.0, -12808913, true);
                return true;
            }
            case "es_uy": {
                p.h(-1, -16762712, -1, -16762712, -1, -16762712, -1, -16762712, -1);
                p.rect(0.0, 0.0, 17.8, 17.8, -1);
                p.star(8.9, 8.9, 6.0, 3.6, 16, -90.0, -208618);
                p.disc(8.9, 8.9, 3.2, -208618);
                return true;
            }
            case "es_ve": {
                p.h(-13312, -16767875, -3206101);
                for (int k = 0; k < 8; ++k) {
                    double a = Math.toRadians(200 + k * 20);
                    p.star(24.0 + Math.cos(a) * 8.0, 21.5 + Math.sin(a) * 8.0, 1.6, 0.7, 5, -90.0, -1);
                }
                return true;
            }
            case "esan": {
                p.h(-16745923, -1, -16745923);
                return true;
            }
            case "et_ee": 
            case "vro": {
                p.h(-16747826, -16777216, -1);
                return true;
            }
            case "eu_es": {
                p.fill(-2807010);
                p.line(0.0, 0.0, 48.0, 32.0, 5.0, -16737464);
                p.line(0.0, 32.0, 48.0, 0.0, 5.0, -16737464);
                p.rect(21.5, 0.0, 5.0, 32.0, -1);
                p.rect(0.0, 13.5, 48.0, 5.0, -1);
                return true;
            }
            case "fa_ir": {
                p.h(-14442688, -1, -2490368);
                for (int x = 1; x < 48; x += 2) {
                    p.set(x, 9, -1);
                    p.set(x, 22, -1);
                }
                p.rect(23.4, 12.0, 1.2, 8.0, -2490368);
                p.ring(24.0, 16.0, 3.4, 1.1, -2490368, false);
                p.rect(19.0, 12.0, 10.0, 1.0, -1);
                return true;
            }
            case "fi_fi": {
                p.fill(-1);
                p.rect(13.3, 0.0, 8.7, 32.0, -16765076);
                p.rect(0.0, 11.6, 48.0, 8.7, -16765076);
                return true;
            }
            case "fil_ph": 
            case "tl_ph": {
                Flags.philippines(p);
                return true;
            }
            case "fo_fo": {
                Flags.nordic(p, -1, -16751171, -1101762);
                return true;
            }
            case "fr_fr": {
                p.v(-16755292, -1, -1097419);
                return true;
            }
            case "fra_de": {
                p.h(-1898989, -1);
                p.poly(-10855846, 17.0, 7.0, 31.0, 7.0, 31.0, 18.0, 24.0, 26.0, 17.0, 18.0);
                p.poly(-1, 18.0, 8.0, 30.0, 8.0, 30.0, 17.6, 24.0, 24.6, 18.0, 17.6);
                p.poly(-1898989, 18.0, 8.0, 30.0, 8.0, 30.0, 15.0, 28.0, 11.0, 26.0, 15.0, 24.0, 11.0, 22.0, 15.0, 20.0, 11.0, 18.0, 15.0);
                return true;
            }
            case "fur_it": {
                p.fill(-12945980);
                p.shape(EAGLE, 14.0, 5.0, 20.0, 22.0, -12032);
                return true;
            }
            case "fy_nl": {
                Flags.friesland(p);
                return true;
            }
            case "ga_ie": {
                p.v(-15295646, -1, -30658);
                return true;
            }
            case "gd_gb": {
                p.fill(-16752968);
                p.line(0.0, 0.0, 48.0, 32.0, 6.0, -1);
                p.line(0.0, 32.0, 48.0, 0.0, 6.0, -1);
                return true;
            }
            case "gl_es": {
                p.fill(-1);
                p.line(0.0, 0.0, 48.0, 32.0, 7.0, -16736808);
                return true;
            }
            case "got_de": {
                p.fill(-990538);
                p.border(-7706054);
                p.rect(19.0, 8.0, 3.0, 17.0, -10798562);
                p.rect(19.0, 8.0, 11.0, 3.0, -10798562);
                p.rect(27.0, 8.0, 3.0, 6.0, -10798562);
                return true;
            }
            case "hal_ua": {
                p.fill(-16754761);
                p.shape(LION, 15.0, 4.0, 18.0, 24.0, -10496);
                return true;
            }
            case "haw_us": {
                Flags.hawaii(p);
                return true;
            }
            case "he_il": 
            case "yi_de": {
                Flags.israel(p);
                return true;
            }
            case "hi_in": 
            case "kn_in": 
            case "ta_in": {
                p.h(-26317, -1, -15497208);
                p.ring(24.0, 16.0, 4.4, 1.0, -16777088, false);
                for (int k = 0; k < 8; ++k) {
                    double a = Math.toRadians((double)k * 22.5);
                    p.line(24.0 - Math.cos(a) * 4.0, 16.0 - Math.sin(a) * 4.0, 24.0 + Math.cos(a) * 4.0, 16.0 + Math.sin(a) * 4.0, 0.6, -16777088);
                }
                return true;
            }
            case "hn_no": 
            case "nn_no": 
            case "no_no": {
                Flags.nordic(p, -4584401, -1, -16768933);
                return true;
            }
            case "hr_hr": {
                p.h(-65536, -1, -15263850);
                for (int y = 0; y < 5; ++y) {
                    for (int x = 0; x < 5; ++x) {
                        p.rect(19 + x * 2, 10 + y * 2, 2.0, 2.0, (x + y) % 2 == 0 ? -65536 : -1);
                    }
                }
                p.rect(19.0, 20.0, 10.0, 1.0, -65536);
                p.poly(-65536, 19.0, 21.0, 29.0, 21.0, 24.0, 23.5);
                p.rect(19.0, 7.0, 10.0, 2.0, -12748074);
                return true;
            }
            case "hu_hu": {
                p.h(-3331522, -1, -12357811);
                return true;
            }
            case "hy_am": {
                p.h(-2555886, -16764000, -874496);
                return true;
            }
            case "id_id": 
            case "qid": {
                p.h(-3272410, -1);
                return true;
            }
            case "ig_ng": 
            case "yo_ng": {
                p.v(-16742575, -1, -16742575);
                return true;
            }
            case "io_en": {
                p.fill(-9653010);
                p.star(24.0, 16.0, 11.0, 4.4, 6, -90.0, -1);
                return true;
            }
            case "is_is": {
                Flags.nordicAt(p, -16624996, -1, -2351563, 13.4, 15.4, 19.2, 21.1, 12.4, 14.2, 17.8, 19.6);
                return true;
            }
            case "isv": {
                p.fill(-1);
                p.rect(23.0, 12.0, 2.0, 10.0, -7661030);
                p.disc(24.0, 10.0, 5.0, -2807010);
                p.star(11.0, 16.0, 3.4, 1.4, 5, -90.0, -15970910);
                p.star(37.0, 16.0, 3.4, 1.4, 5, -90.0, -15970910);
                p.star(24.0, 26.5, 3.4, 1.4, 5, -90.0, -15970910);
                return true;
            }
            case "it_it": {
                p.v(-16739770, -1, -3265737);
                return true;
            }
            case "ja_jp": {
                p.fill(-1);
                p.disc(24.0, 16.0, 9.6, -4456403);
                return true;
            }
            case "jbo_en": {
                p.fill(-1);
                p.ring(20.0, 16.0, 7.5, 1.6, -15064194, false);
                p.ring(28.0, 16.0, 7.5, 1.6, -15064194, false);
                p.rect(8.0, 15.5, 32.0, 1.0, -2807010);
                p.rect(23.5, 3.0, 1.0, 26.0, -2807010);
                p.poly(-2807010, 42.0, 16.0, 38.0, 13.5, 38.0, 18.5);
                p.poly(-2807010, 24.0, 1.0, 21.5, 5.0, 26.5, 5.0);
                return true;
            }
            case "ka_ge": {
                p.fill(-1);
                p.rect(21.5, 0.0, 5.0, 32.0, -65536);
                p.rect(0.0, 13.5, 48.0, 5.0, -65536);
                for (double[] at : new double[][]{{10.75, 6.75}, {37.25, 6.75}, {10.75, 25.25}, {37.25, 25.25}}) {
                    p.rect(at[0] - 1.0, at[1] - 3.5, 2.0, 7.0, -65536);
                    p.rect(at[0] - 3.5, at[1] - 1.0, 7.0, 2.0, -65536);
                }
                return true;
            }
            case "kk_kz": {
                p.fill(-16732214);
                p.star(25.0, 13.0, 7.0, 4.6, 24, -90.0, -80628);
                p.disc(25.0, 13.0, 4.0, -80628);
                p.poly(-80628, 15.0, 20.0, 25.0, 18.5, 35.0, 20.0, 30.0, 22.5, 25.0, 21.5, 20.0, 22.5);
                for (int y = 2; y < 30; y += 4) {
                    p.rect(2.0, y, 3.0, 2.0, -80628);
                    p.rect(4.0, y + 1, 2.0, 2.0, -80628);
                }
                return true;
            }
            case "ko_kr": {
                Flags.korea(p);
                return true;
            }
            case "ksh": {
                int k;
                p.h(-1898989, -1);
                for (k = 0; k < 3; ++k) {
                    p.crown(16 + k * 8, 6.0, -12032);
                }
                for (k = 0; k < 11; ++k) {
                    p.rect(8 + k * 3, 22.0, 1.5, 3.0, -16777216);
                }
                return true;
            }
            case "kw_gb": {
                p.fill(-16777216);
                p.rect(21.0, 0.0, 6.0, 32.0, -1);
                p.rect(0.0, 13.0, 48.0, 6.0, -1);
                return true;
            }
            case "ky_kg": {
                p.fill(-1568467);
                p.star(24.0, 16.0, 10.0, 6.2, 40, -90.0, -4352);
                p.disc(24.0, 16.0, 6.0, -4352);
                p.ring(24.0, 16.0, 4.6, 1.0, -1568467, false);
                p.line(20.5, 13.0, 27.5, 19.0, 0.7, -1568467);
                p.line(20.5, 19.0, 27.5, 13.0, 0.7, -1568467);
                return true;
            }
            case "la_la": {
                p.fill(-7667712);
                p.border(-2838729);
                p.text("SPQR", 24.0, 14.0, -2838729);
                return true;
            }
            case "lb_lu": {
                p.h(-1100992, -1, -16735264);
                return true;
            }
            case "li_li": {
                p.hw(new int[]{2, 1, 2}, -1, -16748360, -10496);
                p.shape(LION, 3.0, 3.0, 12.0, 26.0, -1898989);
                return true;
            }
            case "lmo": {
                p.fill(-1);
                for (int y = 0; y < 3; ++y) {
                    for (int x = 0; x < 3; ++x) {
                        p.disc(20 + x * 4, 12 + y * 4, 1.3, -16739770);
                    }
                }
                p.ring(24.0, 16.0, 8.0, 1.2, -16739770, false);
                p.rect(16.0, 15.4, 4.0, 1.2, -1);
                p.rect(28.0, 15.4, 4.0, 1.2, -1);
                p.rect(23.4, 8.0, 1.2, 4.0, -1);
                p.rect(23.4, 20.0, 1.2, 4.0, -1);
                return true;
            }
            case "lo_la": {
                p.hw(new int[]{1, 2, 1}, -3272410, -16766872, -3272410);
                p.disc(24.0, 16.0, 6.4, -1);
                return true;
            }
            case "lol_us": {
                Flags.lolcat(p);
                return true;
            }
            case "lt_lt": {
                p.h(-149229, -16750012, -4118739);
                return true;
            }
            case "lv_lv": {
                p.hw(new int[]{2, 1, 2}, -6410183, -1, -6410183);
                return true;
            }
            case "lzh": {
                p.fill(-792892);
                p.border(-4679074);
                p.rect(17.0, 9.0, 14.0, 14.0, -4184275);
                p.rect(19.0, 11.0, 10.0, 1.0, -792892);
                p.rect(23.5, 11.0, 1.0, 10.0, -792892);
                p.rect(19.0, 16.0, 10.0, 1.0, -792892);
                p.rect(19.0, 20.0, 10.0, 1.0, -792892);
                return true;
            }
            case "mk_mk": {
                p.fill(-3014656);
                for (int k = 0; k < 8; ++k) {
                    double a = Math.toRadians(k * 45);
                    double side = Math.toRadians(7.0);
                    p.poly(-6656, 24.0, 16.0, 24.0 + Math.cos(a - side) * 40.0, 16.0 + Math.sin(a - side) * 40.0, 24.0 + Math.cos(a + side) * 40.0, 16.0 + Math.sin(a + side) * 40.0);
                }
                p.disc(24.0, 16.0, 5.6, -3014656);
                p.disc(24.0, 16.0, 4.6, -6656);
                return true;
            }
            case "mn_mn": {
                p.v(-3922129, -16690793, -3922129);
                Flags.soyombo(p, 8.0, -405758);
                return true;
            }
            case "ms_my": 
            case "zlm_arab": {
                Flags.malaysia(p);
                return true;
            }
            case "mt_mt": {
                p.v(-1, -3206101);
                p.rect(2.0, 2.0, 8.0, 8.0, -3881788);
                p.rect(5.0, 2.5, 2.0, 7.0, -6513508);
                p.rect(2.5, 5.0, 7.0, 2.0, -6513508);
                p.ring(6.0, 6.0, 4.3, 0.7, -3206101, false);
                return true;
            }
            case "nl_be": {
                p.v(-16777216, -140764, -1100992);
                return true;
            }
            case "nl_nl": {
                p.h(-5366744, -1, -14596469);
                return true;
            }
            case "oc_fr": {
                p.fill(-2807010);
                Flags.occitan(p, 24.0, 16.0, -12032);
                return true;
            }
            case "ovd": 
            case "sv_se": {
                Flags.nordicAt(p, -16749913, -78846, -78846, 15.0, 15.0, 21.0, 21.0, 12.8, 12.8, 19.2, 19.2);
                return true;
            }
            case "pl_pl": {
                p.h(-1, -2354116);
                return true;
            }
            case "pt_br": {
                Flags.brazil(p);
                return true;
            }
            case "pt_pt": {
                p.vw(new int[]{2, 3}, -16487880, -2479844);
                p.ring(19.2, 16.0, 6.0, 1.4, -5888, false);
                p.rect(16.4, 12.5, 5.6, 7.0, -1);
                p.rect(17.2, 13.2, 4.0, 5.6, -2479844);
                p.rect(18.4, 14.0, 1.6, 4.0, -1);
                return true;
            }
            case "qcb_es": {
                p.h(-1, -1237980);
                return true;
            }
            case "qya_aa": {
                p.fill(-16048577);
                p.star(24.0, 16.0, 10.0, 3.0, 8, -90.0, -724514);
                p.star(24.0, 16.0, 6.0, 2.4, 8, -67.5, -724514);
                p.disc(24.0, 16.0, 1.6, -16048577);
                return true;
            }
            case "ro_ro": {
                p.v(-16766081, -208618, -3272410);
                return true;
            }
            case "rpr": {
                p.h(-16777216, -12032, -1);
                return true;
            }
            case "ru_ru": {
                p.h(-1, -16762458, -2807010);
                return true;
            }
            case "ry_ua": {
                p.h(-14790496, -1, -2807010);
                p.rect(10.0, 9.0, 8.0, 10.0, -14790496);
                p.rect(14.0, 9.0, 4.0, 10.0, -1);
                for (int k = 0; k < 3; ++k) {
                    p.rect(10.0, 10.5 + (double)(k * 3), 4.0, 1.2, -12032);
                }
                p.rect(14.5, 12.0, 3.0, 3.0, -2807010);
                p.poly(-14790496, 10.0, 19.0, 18.0, 19.0, 14.0, 22.0);
                return true;
            }
            case "sah_sah": {
                p.hw(new int[]{12, 1, 1, 2}, -16737832, -1, -1100992, -16738741);
                p.disc(24.0, 12.0, 6.4, -1);
                return true;
            }
            case "se_no": {
                Flags.sami(p);
                return true;
            }
            case "sk_sk": {
                p.h(-1, -16036190, -1172443);
                Flags.shieldCross(p, 9.0, 6.0, 13.0, 20.0);
                return true;
            }
            case "sl_si": {
                p.h(-1, -16753244, -1237980);
                p.poly(-1237980, 8.0, 5.0, 18.0, 5.0, 18.0, 13.0, 13.0, 17.0, 8.0, 13.0);
                p.poly(-16753244, 9.0, 6.0, 17.0, 6.0, 17.0, 12.6, 13.0, 15.8, 9.0, 12.6);
                p.poly(-1, 9.0, 12.6, 11.0, 10.0, 13.0, 7.5, 15.0, 10.0, 17.0, 12.6, 13.0, 15.8);
                p.set(11, 7, -12032);
                p.set(13, 6, -12032);
                p.set(15, 7, -12032);
                return true;
            }
            case "so_so": {
                p.fill(-12482083);
                p.star(24.0, 16.8, 8.0, 3.1, 5, -90.0, -1);
                return true;
            }
            case "sq_al": {
                p.fill(-1827296);
                p.shape(DOUBLE_EAGLE, 13.0, 5.0, 22.0, 23.0, -16777216);
                return true;
            }
            case "sr_cs": 
            case "sr_sp": {
                p.h(-3787204, -15974282, -1);
                p.rect(12.0, 8.0, 9.0, 2.0, -12032);
                p.poly(-3787204, 12.0, 10.0, 21.0, 10.0, 21.0, 19.0, 16.5, 23.0, 12.0, 19.0);
                p.shape(DOUBLE_EAGLE, 12.6, 11.0, 7.8, 9.0, -1);
                return true;
            }
            case "sxu": {
                p.h(-1, -16738753);
                return true;
            }
            case "szl": {
                p.h(-12032, -16753748);
                return true;
            }
            case "th_th": {
                p.hw(new int[]{1, 1, 2, 1, 1}, -5957327, -723464, -13817270, -723464, -5957327);
                return true;
            }
            case "tlh_aa": {
                p.fill(-15658735);
                p.ring(24.0, 16.0, 7.0, 1.6, -4118739, false);
                p.poly(-4118739, 24.0, 2.0, 26.0, 13.0, 22.0, 13.0);
                p.poly(-4118739, 11.0, 25.0, 21.0, 17.0, 23.0, 20.5);
                p.poly(-4118739, 37.0, 25.0, 27.0, 17.0, 25.0, 20.5);
                return true;
            }
            case "tok": {
                p.fill(-13378066);
                p.disc(24.0, 16.0, 9.0, -15658599);
                p.disc(24.0, 16.0, 7.6, -137);
                p.rect(19.0, 18.0, 10.0, 1.4, -15658599);
                p.rect(20.5, 12.0, 1.6, 3.0, -15658599);
                p.rect(26.0, 12.0, 1.6, 3.0, -15658599);
                return true;
            }
            case "tr_tr": {
                p.fill(-1897961);
                p.crescent(17.0, 16.0, 8.0, 2.0, -1, -1897961);
                p.star(27.5, 16.0, 4.0, 1.6, 5, 180.0, -1);
                return true;
            }
            case "tt_ru": {
                p.hw(new int[]{7, 1, 7}, -16732314, -1, -1172443);
                return true;
            }
            case "uk_ua": {
                p.h(-16754761, -10496);
                return true;
            }
            case "uz_uz": {
                Flags.uzbekistan(p);
                return true;
            }
            case "vec_it": {
                p.fill(-6612194);
                p.shape(LION, 11.0, 5.0, 22.0, 22.0, -14548);
                for (int k = 0; k < 7; ++k) {
                    p.rect(42.0, (double)(k * 32) / 7.0 + 1.0, 6.0, 2.6, -14548);
                }
                return true;
            }
            case "vi_vn": {
                p.fill(-2480867);
                p.star(24.0, 16.8, 9.6, 3.8, 5, -90.0, -256);
                return true;
            }
            case "vp_vl": {
                p.fill(-16729089);
                p.disc(24.0, 16.0, 10.0, -1);
                p.line(16.0, 11.0, 24.0, 21.0, 2.2, -16729089);
                p.line(24.0, 21.0, 32.0, 11.0, 2.2, -16729089);
                p.disc(24.0, 19.5, 2.2, -16729089);
                return true;
            }
            case "zh_cn": {
                p.fill(-1172443);
                p.star(8.0, 8.0, 4.8, 1.9, 5, -90.0, -256);
                p.star(16.0, 3.2, 2.1, 0.95, 5, -60.0, -256);
                p.star(19.4, 6.6, 2.1, 0.95, 5, -80.0, -256);
                p.star(19.4, 11.2, 2.1, 0.95, 5, -100.0, -256);
                p.star(16.0, 14.6, 2.1, 0.95, 5, -120.0, -256);
                return true;
            }
            case "zh_hk": {
                p.fill(-2217712);
                for (int k = 0; k < 5; ++k) {
                    double a = Math.toRadians(-90 + k * 72);
                    p.ellipseAt(24.0 + Math.cos(a) * 4.2, 16.0 + Math.sin(a) * 4.2, 4.3, 2.6, a, -1);
                }
                p.disc(24.0, 16.0, 1.4, -1);
                return true;
            }
            case "zh_tw": {
                p.fill(-131072);
                p.rect(0.0, 0.0, 24.0, 16.0, -16777067);
                p.star(12.0, 8.0, 6.0, 3.6, 12, -90.0, -1);
                p.disc(12.0, 8.0, 3.6, -16777067);
                p.disc(12.0, 8.0, 3.0, -1);
                return true;
            }
        }
        return false;
    }

    private static void globe(P p) {
        p.fill(-13947341);
        p.disc(24.0, 16.0, 10.0, -11563048);
        p.ring(24.0, 16.0, 10.0, 1.0, -2234640, false);
        p.rect(14.0, 15.5, 20.0, 1.0, -2234640);
        p.rect(23.5, 6.0, 1.0, 20.0, -2234640);
        p.ring(24.0, 16.0, 5.0, 0.8, -2234640, false);
    }

    private static void southAfrica(P p) {
        p.h(-2081743, -16771959);
        p.line(-2.0, -2.0, 19.0, 16.0, 11.0, -1);
        p.line(-2.0, 34.0, 19.0, 16.0, 11.0, -1);
        p.rect(19.0, 10.7, 48.0, 10.6, -1);
        p.line(-2.0, -2.0, 19.0, 16.0, 6.4, -16746679);
        p.line(-2.0, 34.0, 19.0, 16.0, 6.4, -16746679);
        p.rect(19.0, 12.8, 48.0, 6.4, -16746679);
        p.poly(-18404, 0.0, 4.0, 14.0, 16.0, 0.0, 28.0);
        p.poly(-16777216, 0.0, 7.5, 10.0, 16.0, 0.0, 24.5);
    }

    private static void saudi(P p) {
        p.fill(-16749515);
        p.rect(13.0, 14.0, 22.0, 1.0, -1);
        int[] tall = new int[]{4, 2, 5, 3, 2, 4, 5, 2, 3, 4};
        for (int k = 0; k < tall.length; ++k) {
            p.rect(14 + k * 2, 14 - tall[k], 1.0, tall[k], -1);
        }
        p.set(17, 8, -1);
        p.set(24, 7, -1);
        p.set(30, 8, -1);
        p.rect(13.0, 21.0, 20.0, 1.0, -1);
        p.poly(-1, 11.0, 21.5, 13.0, 20.5, 13.0, 22.5);
        p.rect(33.0, 19.5, 1.0, 4.0, -1);
        p.rect(34.0, 20.5, 3.0, 2.0, -1);
    }

    private static void brittany(P p) {
        for (int k = 0; k < 9; ++k) {
            p.rect(0.0, (double)(k * 32) / 9.0, 48.0, 4.055555555555555, k % 2 == 0 ? -16777216 : -1);
        }
        p.rect(0.0, 0.0, 19.0, 17.8, -1);
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < (row == 1 ? 3 : 4); ++col) {
                double x = (row == 1 ? 4.5 : 2.2) + (double)col * 4.6;
                double y = 3 + row * 5;
                p.rect(x, y, 1.0, 3.0, -16777216);
                p.rect(x - 1.0, y + 1.0, 3.0, 1.0, -16777216);
                p.rect(x - 1.0, y + 3.0, 1.0, 1.0, -16777216);
                p.rect(x + 1.0, y + 3.0, 1.0, 1.0, -16777216);
            }
        }
    }

    private static void chuvashia(P p) {
        p.fill(-867840);
        p.rect(0.0, 26.0, 48.0, 6.0, -8574118);
        int red = -5826256;
        p.rect(23.0, 11.0, 2.0, 15.0, red);
        p.line(24.0, 20.0, 17.0, 13.0, 1.6, red);
        p.line(24.0, 20.0, 31.0, 13.0, 1.6, red);
        p.line(24.0, 16.0, 19.0, 11.0, 1.4, red);
        p.line(24.0, 16.0, 29.0, 11.0, 1.4, red);
        p.line(17.0, 13.0, 17.0, 10.0, 1.4, red);
        p.line(31.0, 13.0, 31.0, 10.0, 1.4, red);
        p.star(16.0, 5.5, 2.6, 1.2, 8, -90.0, red);
        p.star(24.0, 4.5, 2.6, 1.2, 8, -90.0, red);
        p.star(32.0, 5.5, 2.6, 1.2, 8, -90.0, red);
    }

    private static void wales(P p) {
        p.h(-1, -16731840);
        int red = -3665874;
        p.ellipse(25.0, 18.0, 9.0, 3.6, red);
        p.line(17.0, 17.0, 13.0, 11.0, 2.4, red);
        p.ellipse(12.5, 10.0, 2.6, 1.8, red);
        p.poly(red, 10.0, 9.0, 8.0, 10.5, 10.5, 11.0);
        p.poly(red, 20.0, 15.0, 26.0, 5.0, 31.0, 6.0, 28.0, 15.0);
        p.line(33.0, 18.0, 39.0, 15.0, 1.6, red);
        p.line(39.0, 15.0, 41.0, 10.0, 1.6, red);
        p.poly(red, 41.0, 8.0, 43.0, 10.0, 40.0, 11.0);
        p.line(19.0, 20.0, 18.0, 25.0, 1.6, red);
        p.line(30.0, 20.0, 32.0, 25.0, 1.6, red);
        p.line(23.0, 20.0, 24.0, 25.0, 1.4, red);
    }

    private static void greece(P p) {
        for (int k = 0; k < 9; ++k) {
            p.rect(0.0, (double)(k * 32) / 9.0, 48.0, 4.055555555555555, k % 2 == 0 ? -15901009 : -1);
        }
        p.rect(0.0, 0.0, 17.8, 17.8, -15901009);
        p.rect(7.1, 0.0, 3.6, 17.8, -1);
        p.rect(0.0, 7.1, 17.8, 3.6, -1);
    }

    private static void australia(P p) {
        p.fill(-16703127);
        Flags.unionJack(p, 0.0, 0.0, 24.0, 16.0);
        p.star(12.0, 24.0, 4.6, 2.2, 7, -90.0, -1);
        p.star(36.0, 6.5, 2.1, 1.0, 7, -90.0, -1);
        p.star(30.0, 15.0, 2.1, 1.0, 7, -90.0, -1);
        p.star(41.5, 12.5, 2.1, 1.0, 7, -90.0, -1);
        p.star(36.0, 26.0, 2.1, 1.0, 7, -90.0, -1);
        p.star(39.0, 18.5, 1.3, 0.6, 5, -90.0, -1);
    }

    private static void canada(P p) {
        p.vw(new int[]{1, 2, 1}, -2807010, -1, -2807010);
        p.shape(MAPLE, 16.5, 8.0, 15.0, 15.0, -2807010);
    }

    private static void newZealand(P p) {
        double[][] stars;
        p.fill(-16703127);
        Flags.unionJack(p, 0.0, 0.0, 24.0, 16.0);
        for (double[] at : stars = new double[][]{{36.0, 7.0}, {31.0, 15.0}, {41.0, 13.0}, {36.0, 26.0}}) {
            p.star(at[0], at[1], 2.8, 1.2, 5, -90.0, -1);
            p.star(at[0], at[1], 2.0, 0.8, 5, -90.0, -3665874);
        }
    }

    private static void jollyRoger(P p) {
        p.fill(-15658735);
        p.line(15.0, 18.0, 33.0, 28.0, 2.0, -1);
        p.line(33.0, 18.0, 15.0, 28.0, 2.0, -1);
        for (double[] end : new double[][]{{15.0, 18.0}, {33.0, 28.0}, {33.0, 18.0}, {15.0, 28.0}}) {
            p.disc(end[0], end[1] - 0.6, 1.2, -1);
            p.disc(end[0], end[1] + 0.6, 1.2, -1);
        }
        p.disc(24.0, 11.0, 6.0, -1);
        p.rect(20.5, 14.0, 7.0, 5.0, -1);
        p.disc(21.6, 11.0, 1.6, -15658735);
        p.disc(26.4, 11.0, 1.6, -15658735);
        p.poly(-15658735, 24.0, 13.4, 23.0, 15.0, 25.0, 15.0);
        p.rect(21.5, 17.0, 1.0, 2.0, -15658735);
        p.rect(23.5, 17.0, 1.0, 2.0, -15658735);
        p.rect(25.5, 17.0, 1.0, 2.0, -15658735);
    }

    private static void usa(P p) {
        for (int k = 0; k < 13; ++k) {
            p.rect(0.0, (double)(k * 32) / 13.0, 48.0, 2.9615384615384617, k % 2 == 0 ? -5103052 : -1);
        }
        p.rect(0.0, 0.0, 19.2, 17.2, -12829842);
        for (int row = 0; row < 9; ++row) {
            int count = row % 2 == 0 ? 6 : 5;
            for (int col = 0; col < count; ++col) {
                double x = (row % 2 == 0 ? 1.6 : 3.2) + (double)col * 3.2;
                p.set((int)Math.floor(x), (int)Math.floor(1.2 + (double)row * 1.8), -1);
            }
        }
    }

    private static void philippines(P p) {
        p.h(-16762712, -3272410);
        p.poly(-1, 0.0, 0.0, 27.7, 16.0, 0.0, 32.0);
        p.star(9.0, 16.0, 4.6, 2.4, 8, -90.0, -208618);
        p.disc(9.0, 16.0, 2.4, -208618);
        p.star(2.8, 3.6, 1.5, 0.65, 5, -90.0, -208618);
        p.star(2.8, 28.4, 1.5, 0.65, 5, -90.0, -208618);
        p.star(23.4, 16.0, 1.5, 0.65, 5, -90.0, -208618);
    }

    private static void friesland(P p) {
        double s;
        double width = 9.142857142857142;
        for (int y = 0; y < 32; ++y) {
            for (int x = 0; x < 48; ++x) {
                s = (double)y + 0.5 - ((double)x + 0.5) * 0.6666666666666666 + 32.0;
                int band = Math.min(6, Math.max(0, (int)Math.floor(s / width)));
                p.set(x, y, band % 2 == 0 ? -16751960 : -1);
            }
        }
        int[] per = new int[]{0, 2, 0, 3, 0, 2, 0};
        for (int band = 1; band < 7; band += 2) {
            s = ((double)band + 0.5) * width - 32.0;
            for (int k = 0; k < per[band]; ++k) {
                double x = 48.0 * (double)(k + 1) / (double)(per[band] + 1);
                double y = s + x * 0.6666666666666666;
                if (!(y > 1.0) || !(y < 31.0)) continue;
                p.disc(x, y - 0.4, 1.4, -1898989);
                p.poly(-1898989, x - 1.3, y, x + 1.3, y, x, y + 2.0);
            }
        }
    }

    private static void hawaii(P p) {
        int[] colours = new int[]{-1, -3665874, -16703127, -1, -3665874, -16703127, -1, -3665874};
        for (int k = 0; k < 8; ++k) {
            p.rect(0.0, k * 4, 48.0, 4.0, colours[k]);
        }
        Flags.unionJack(p, 0.0, 0.0, 24.0, 16.0);
    }

    private static void israel(P p) {
        int blue = -16762696;
        p.fill(-1);
        p.rect(0.0, 3.0, 48.0, 4.0, blue);
        p.rect(0.0, 25.0, 48.0, 4.0, blue);
        double r = 6.6;
        double[] up = new double[6];
        double[] down = new double[6];
        for (int k = 0; k < 3; ++k) {
            double a = Math.toRadians(-90 + k * 120);
            double b = Math.toRadians(90 + k * 120);
            up[k * 2] = 24.0 + Math.cos(a) * r;
            up[k * 2 + 1] = 16.0 + Math.sin(a) * r;
            down[k * 2] = 24.0 + Math.cos(b) * r;
            down[k * 2 + 1] = 16.0 + Math.sin(b) * r;
        }
        for (double[] tri : new double[][]{up, down}) {
            for (int k = 0; k < 3; ++k) {
                int n = (k + 1) % 3;
                p.line(tri[k * 2], tri[k * 2 + 1], tri[n * 2], tri[n * 2 + 1], 1.2, blue);
            }
        }
    }

    private static void korea(P p) {
        p.fill(-1);
        int red = -3330502;
        int blue = -16758880;
        double r = 8.0;
        for (int y = 0; y < 32; ++y) {
            for (int x = 0; x < 48; ++x) {
                double dx = (double)x + 0.5 - 24.0;
                double dy = (double)y + 0.5 - 16.0;
                if (dx * dx + dy * dy > r * r) continue;
                boolean top = dy < 0.0;
                double lx = dx + r / 2.0;
                double rx = dx - r / 2.0;
                if (lx * lx + dy * dy < r / 2.0 * (r / 2.0)) {
                    top = true;
                } else if (rx * rx + dy * dy < r / 2.0 * (r / 2.0)) {
                    top = false;
                }
                p.set(x, y, top ? red : blue);
            }
        }
        Flags.trigram(p, 8.0, 7.0, 45.0, new boolean[]{true, true, true});
        Flags.trigram(p, 40.0, 25.0, 45.0, new boolean[]{false, false, false});
        Flags.trigram(p, 40.0, 7.0, -45.0, new boolean[]{false, true, false});
        Flags.trigram(p, 8.0, 25.0, -45.0, new boolean[]{true, false, true});
    }

    private static void trigram(P p, double cx, double cy, double angle, boolean[] whole) {
        double a = Math.toRadians(angle);
        double along = Math.cos(a);
        double across = Math.sin(a);
        for (int k = -1; k <= 1; ++k) {
            double ox = cx + along * (double)k * 2.2;
            double oy = cy + across * (double)k * 2.2;
            double dx = -across * 3.6;
            double dy = along * 3.6;
            if (whole[k + 1]) {
                p.line(ox - dx, oy - dy, ox + dx, oy + dy, 1.3, -16777216);
                continue;
            }
            p.line(ox - dx, oy - dy, ox - dx * 0.25, oy - dy * 0.25, 1.3, -16777216);
            p.line(ox + dx * 0.25, oy + dy * 0.25, ox + dx, oy + dy, 1.3, -16777216);
        }
    }

    private static void lolcat(P p) {
        p.fill(-6488);
        int grey = -7566196;
        p.poly(grey, 14.0, 6.0, 19.0, 12.0, 13.0, 14.0);
        p.poly(grey, 34.0, 6.0, 29.0, 12.0, 35.0, 14.0);
        p.ellipse(24.0, 17.0, 10.5, 8.5, grey);
        p.disc(20.0, 15.0, 2.0, -8464041);
        p.disc(28.0, 15.0, 2.0, -8464041);
        p.rect(19.6, 13.6, 0.8, 2.8, -16777216);
        p.rect(27.6, 13.6, 0.8, 2.8, -16777216);
        p.poly(-24907, 22.6, 18.5, 25.4, 18.5, 24.0, 20.0);
        p.rect(10.0, 18.0, 7.0, 0.7, -11184811);
        p.rect(31.0, 18.0, 7.0, 0.7, -11184811);
        p.rect(10.0, 20.0, 7.0, 0.7, -11184811);
        p.rect(31.0, 20.0, 7.0, 0.7, -11184811);
    }

    private static void soyombo(P p, double cx, int colour) {
        p.poly(colour, cx, 2.5, cx - 1.6, 5.5, cx + 1.6, 5.5);
        p.disc(cx, 8.0, 1.6, colour);
        p.crescent(cx, 10.6, 1.8, -0.9, colour, -3922129);
        p.poly(colour, cx - 2.4, 12.5, cx + 2.4, 12.5, cx, 14.5);
        p.rect(cx - 2.4, 15.0, 4.8, 1.0, colour);
        p.disc(cx, 19.0, 2.2, colour);
        p.rect(cx - 2.4, 22.0, 4.8, 1.0, colour);
        p.poly(colour, cx - 2.4, 24.0, cx + 2.4, 24.0, cx, 26.0);
        p.rect(cx - 4.4, 13.0, 1.2, 14.0, colour);
        p.rect(cx + 3.2, 13.0, 1.2, 14.0, colour);
    }

    private static void malaysia(P p) {
        for (int k = 0; k < 14; ++k) {
            p.rect(0.0, (double)(k * 32) / 14.0, 48.0, 2.7857142857142856, k % 2 == 0 ? -3407871 : -1);
        }
        p.rect(0.0, 0.0, 24.0, 18.3, -16711578);
        p.crescent(9.0, 9.1, 5.6, 1.6, -13312, -16711578);
        p.star(17.5, 9.1, 3.8, 1.6, 14, -90.0, -13312);
    }

    private static void occitan(P p, double cx, double cy, int colour) {
        p.poly(colour, cx - 1.6, cy - 1.6, cx - 3.0, cy - 9.0, cx + 3.0, cy - 9.0, cx + 1.6, cy - 1.6, cx + 9.0, cy - 3.0, cx + 9.0, cy + 3.0, cx + 1.6, cy + 1.6, cx + 3.0, cy + 9.0, cx - 3.0, cy + 9.0, cx - 1.6, cy + 1.6, cx - 9.0, cy + 3.0, cx - 9.0, cy - 3.0);
        for (int k = 0; k < 4; ++k) {
            double a = Math.toRadians(k * 90);
            double ux = Math.cos(a);
            double uy = Math.sin(a);
            for (int s = -1; s <= 1; ++s) {
                p.disc(cx + ux * 10.0 - uy * (double)s * 2.8, cy + uy * 10.0 + ux * (double)s * 2.8, 1.0, colour);
            }
        }
    }

    private static void brazil(P p) {
        int[][] stars;
        p.fill(-16737221);
        p.poly(-8448, 24.0, 4.0, 44.0, 16.0, 24.0, 28.0, 4.0, 16.0);
        p.disc(24.0, 16.0, 7.2, -16767114);
        for (int y = 0; y < 32; ++y) {
            for (int x = 0; x < 48; ++x) {
                double dx = (double)x + 0.5 - 24.0;
                double dy = (double)y + 0.5 - 16.0;
                double ax = (double)x + 0.5 - 21.0;
                double ay = (double)y + 0.5 - 34.0;
                double d = Math.sqrt(ax * ax + ay * ay);
                if (!(dx * dx + dy * dy < 51.84) || !(d > 19.6) || !(d < 21.0)) continue;
                p.set(x, y, -1);
            }
        }
        for (int[] at : stars = new int[][]{{20, 19}, {24, 21}, {27, 18}, {22, 22}, {26, 20}, {29, 17}, {24, 18}}) {
            p.set(at[0], at[1], -1);
        }
    }

    private static void sami(P p) {
        p.vw(new int[]{645, 140, 140, 1095}, -2807010, -16743363, -12032, -16754761);
        double cx = 18.653465346534652;
        for (int y = 0; y < 32; ++y) {
            for (int x = 0; x < 48; ++x) {
                double dx = (double)x + 0.5 - cx;
                double dy = (double)y + 0.5 - 16.0;
                double d = Math.sqrt(dx * dx + dy * dy);
                if (!(d > 8.4) || !(d < 10.4)) continue;
                p.set(x, y, dx < 0.0 ? -16754761 : -2807010);
            }
        }
    }

    private static void shieldCross(P p, double x, double y, double w, double h) {
        double cx = x + w / 2.0;
        p.poly(-1, x, y, x + w, y, x + w, y + h * 0.62, cx, y + h, x, y + h * 0.62);
        p.poly(-1172443, x + 1.0, y + 1.0, x + w - 1.0, y + 1.0, x + w - 1.0, y + h * 0.6, cx, y + h - 1.6, x + 1.0, y + h * 0.6);
        p.disc(cx - 2.6, y + h - 4.4, 2.2, -16036190);
        p.disc(cx + 2.6, y + h - 4.4, 2.2, -16036190);
        p.disc(cx, y + h - 5.6, 2.4, -16036190);
        p.rect(cx - 0.8, y + 2.5, 1.6, h - 9.0, -1);
        p.rect(cx - 3.0, y + 5.0, 6.0, 1.4, -1);
        p.rect(cx - 4.0, y + 8.0, 8.0, 1.4, -1);
    }

    private static void uzbekistan(P p) {
        p.rect(0.0, 0.0, 48.0, 10.0, -16737867);
        p.rect(0.0, 10.0, 48.0, 1.0, -3272410);
        p.rect(0.0, 11.0, 48.0, 10.0, -1);
        p.rect(0.0, 21.0, 48.0, 1.0, -3272410);
        p.rect(0.0, 22.0, 48.0, 10.0, -14764742);
        p.crescent(7.5, 5.0, 3.8, 1.3, -1, -16737867);
        int[] counts = new int[]{3, 4, 5};
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < counts[row]; ++col) {
                p.set(28 - (counts[row] - col) * 3 + 3, 2 + row * 3, -1);
            }
        }
    }

    private static void nordic(P p, int field, int outer, int inner) {
        Flags.nordicAt(p, field, outer, inner, 13.1, 15.3, 19.6, 21.8, 12.0, 14.0, 18.0, 20.0);
    }

    private static void nordicAt(P p, int field, int outer, int inner, double x0, double x1, double x2, double x3, double y0, double y1, double y2, double y3) {
        p.fill(field);
        p.rect(x0, 0.0, x3 - x0, 32.0, outer);
        p.rect(0.0, y0, 48.0, y3 - y0, outer);
        p.rect(x1, 0.0, x2 - x1, 32.0, inner);
        p.rect(0.0, y1, 48.0, y2 - y1, inner);
    }

    static void unionJack(P p, double x, double y, double w, double h) {
        P box = p.clip(x, y, w, h);
        box.rect(x, y, w, h, -16703127);
        box.line(x, y, x + w, y + h, h * 0.2, -1);
        box.line(x, y + h, x + w, y, h * 0.2, -1);
        box.line(x, y, x + w, y + h, h * 0.067, -3665874);
        box.line(x, y + h, x + w, y, h * 0.067, -3665874);
        box.rect(x + w / 2.0 - h / 6.0, y, h / 3.0, h, -1);
        box.rect(x, y + h / 3.0, w, h / 3.0, -1);
        box.rect(x + w / 2.0 - h / 10.0, y, h / 5.0, h, -3665874);
        box.rect(x, y + h / 2.0 - h / 10.0, w, h / 5.0, -3665874);
        p.unclip();
    }

    static {
        GLYPHS.put(Character.valueOf('S'), "####..###..####");
        GLYPHS.put(Character.valueOf('P'), "####.####..#...");
        GLYPHS.put(Character.valueOf('Q'), "####.##.####..#");
        GLYPHS.put(Character.valueOf('R'), "####.###.#.##.#");
    }

    static final class P {
        final int[] px = new int[1536];
        private double cx0;
        private double cy0;
        private double cx1 = 48.0;
        private double cy1 = 32.0;

        P() {
        }

        P clip(double x, double y, double w, double h) {
            this.cx0 = x;
            this.cy0 = y;
            this.cx1 = x + w;
            this.cy1 = y + h;
            return this;
        }

        void unclip() {
            this.cx0 = 0.0;
            this.cy0 = 0.0;
            this.cx1 = 48.0;
            this.cy1 = 32.0;
        }

        void set(int x, int y, int c) {
            if (x >= 0 && y >= 0 && x < 48 && y < 32 && (double)x + 0.5 >= this.cx0 && (double)x + 0.5 < this.cx1 && (double)y + 0.5 >= this.cy0 && (double)y + 0.5 < this.cy1) {
                this.px[y * 48 + x] = c;
            }
        }

        void fill(int c) {
            this.rect(0.0, 0.0, 48.0, 32.0, c);
        }

        void rect(double x, double y, double w, double h, int c) {
            for (int py = 0; py < 32; ++py) {
                double my = (double)py + 0.5;
                if (my < y || my >= y + h) continue;
                for (int pxl = 0; pxl < 48; ++pxl) {
                    double mx = (double)pxl + 0.5;
                    if (!(mx >= x) || !(mx < x + w)) continue;
                    this.set(pxl, py, c);
                }
            }
        }

        void border(int c) {
            this.rect(0.0, 0.0, 48.0, 1.0, c);
            this.rect(0.0, 31.0, 48.0, 1.0, c);
            this.rect(0.0, 0.0, 1.0, 32.0, c);
            this.rect(47.0, 0.0, 1.0, 32.0, c);
        }

        void h(int ... colours) {
            int[] weights = new int[colours.length];
            Arrays.fill(weights, 1);
            this.hw(weights, colours);
        }

        void hw(int[] weights, int ... colours) {
            double total = 0.0;
            for (int w : weights) {
                total += (double)w;
            }
            double y = 0.0;
            for (int k = 0; k < colours.length; ++k) {
                double h = (double)(32 * weights[k]) / total;
                this.rect(0.0, y, 48.0, h + (double)(k == colours.length - 1 ? 1 : 0), colours[k]);
                y += h;
            }
        }

        void v(int ... colours) {
            int[] weights = new int[colours.length];
            Arrays.fill(weights, 1);
            this.vw(weights, colours);
        }

        void vw(int[] weights, int ... colours) {
            double total = 0.0;
            for (int w : weights) {
                total += (double)w;
            }
            double x = 0.0;
            for (int k = 0; k < colours.length; ++k) {
                double w = (double)(48 * weights[k]) / total;
                this.rect(x, 0.0, w + (double)(k == colours.length - 1 ? 1 : 0), 32.0, colours[k]);
                x += w;
            }
        }

        void disc(double cx, double cy, double r, int c) {
            this.ellipse(cx, cy, r, r, c);
        }

        void ellipse(double cx, double cy, double rx, double ry, int c) {
            for (int y = 0; y < 32; ++y) {
                for (int x = 0; x < 48; ++x) {
                    double dx = ((double)x + 0.5 - cx) / rx;
                    double dy = ((double)y + 0.5 - cy) / ry;
                    if (!(dx * dx + dy * dy <= 1.0)) continue;
                    this.set(x, y, c);
                }
            }
        }

        void ellipseAt(double cx, double cy, double rx, double ry, double angle, int c) {
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            for (int y = 0; y < 32; ++y) {
                for (int x = 0; x < 48; ++x) {
                    double dx = (double)x + 0.5 - cx;
                    double dy = (double)y + 0.5 - cy;
                    double u = (dx * cos + dy * sin) / rx;
                    double v = (-dx * sin + dy * cos) / ry;
                    if (!(u * u + v * v <= 1.0)) continue;
                    this.set(x, y, c);
                }
            }
        }

        void ring(double cx, double cy, double r, double thick, int c, boolean lowerHalf) {
            for (int y = 0; y < 32; ++y) {
                for (int x = 0; x < 48; ++x) {
                    double dx = (double)x + 0.5 - cx;
                    double dy = (double)y + 0.5 - cy;
                    double d = Math.sqrt(dx * dx + dy * dy);
                    if (!(d <= r) || !(d >= r - thick) || lowerHalf && !(dy > 0.0)) continue;
                    this.set(x, y, c);
                }
            }
        }

        void crescent(double cx, double cy, double r, double shift, int c, int field) {
            this.disc(cx, cy, r, c);
            this.disc(cx + shift, cy, r * 0.8, field);
        }

        void star(double cx, double cy, double r, double inner, int points, double rotation, int c) {
            double[] xy = new double[points * 4];
            for (int k = 0; k < points * 2; ++k) {
                double a = Math.toRadians(rotation + (double)k * 180.0 / (double)points);
                double rr = k % 2 == 0 ? r : inner;
                xy[k * 2] = cx + Math.cos(a) * rr;
                xy[k * 2 + 1] = cy + Math.sin(a) * rr;
            }
            this.poly(c, xy);
        }

        void poly(int c, double ... xy) {
            int n = xy.length / 2;
            for (int y = 0; y < 32; ++y) {
                double my = (double)y + 0.5;
                for (int x = 0; x < 48; ++x) {
                    double mx = (double)x + 0.5;
                    boolean inside = false;
                    int i = 0;
                    int j = n - 1;
                    while (i < n) {
                        double yj;
                        double xi = xy[i * 2];
                        double yi = xy[i * 2 + 1];
                        double xj = xy[j * 2];
                        if (yi > my != (yj = xy[j * 2 + 1]) > my && mx < (xj - xi) * (my - yi) / (yj - yi) + xi) {
                            inside = !inside;
                        }
                        j = i++;
                    }
                    if (!inside) continue;
                    this.set(x, y, c);
                }
            }
        }

        void shape(double[] unit, double x, double y, double w, double h, int c) {
            double[] xy = new double[unit.length];
            for (int i = 0; i < unit.length; i += 2) {
                xy[i] = x + unit[i] * w;
                xy[i + 1] = y + unit[i + 1] * h;
            }
            this.poly(c, xy);
        }

        void line(double x0, double y0, double x1, double y1, double thick, int c) {
            double vx = x1 - x0;
            double vy = y1 - y0;
            double len2 = vx * vx + vy * vy;
            double half = thick / 2.0;
            for (int y = 0; y < 32; ++y) {
                for (int x = 0; x < 48; ++x) {
                    double dy;
                    double my;
                    double mx = (double)x + 0.5 - x0;
                    double t = len2 == 0.0 ? 0.0 : Math.max(0.0, Math.min(1.0, (mx * vx + my * vy) / len2));
                    double dx = mx - vx * t;
                    if (!(dx * dx + (dy = (my = (double)y + 0.5 - y0) - vy * t) * dy <= half * half)) continue;
                    this.set(x, y, c);
                }
            }
        }

        void crown(double cx, double y, int c) {
            this.rect(cx - 2.5, y + 2.0, 5.0, 1.6, c);
            this.poly(c, cx - 2.5, y + 2.0, cx - 2.5, y - 0.5, cx - 1.2, y + 1.0, cx, y - 1.0, cx + 1.2, y + 1.0, cx + 2.5, y - 0.5, cx + 2.5, y + 2.0);
        }

        void text(String text, double cx, double y, int c) {
            int width = text.length() * 4 - 1;
            int x0 = (int)Math.round(cx - (double)width / 2.0);
            for (int i = 0; i < text.length(); ++i) {
                String rows = (String)GLYPHS.get(Character.valueOf(text.charAt(i)));
                if (rows == null) continue;
                for (int r = 0; r < 5; ++r) {
                    for (int k = 0; k < 3; ++k) {
                        if (rows.charAt(r * 3 + k) != '#') continue;
                        this.set(x0 + i * 4 + k, (int)y + r, c);
                    }
                }
            }
        }

        void rotate180() {
            int i = 0;
            for (int j = this.px.length - 1; i < j; ++i, --j) {
                int keep = this.px[i];
                this.px[i] = this.px[j];
                this.px[j] = keep;
            }
        }
    }
}

