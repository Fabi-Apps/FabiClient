/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.Locale;
import java.util.Set;

public final class FirstSetup {
    static final long GRACE_MILLIS = 5000L;

    private FirstSetup() {
    }

    public static boolean fresh(long optionsCreated, long javaStarted) {
        return optionsCreated > 0L && javaStarted > 0L && optionsCreated >= javaStarted - 5000L;
    }

    public static String language(String osLanguage, String osCountry, Set<String> available) {
        String country;
        if (osLanguage == null || osLanguage.isEmpty()) {
            return null;
        }
        String lang = osLanguage.toLowerCase(Locale.ROOT);
        if ("en".equals(lang)) {
            return null;
        }
        String string = country = osCountry == null ? "" : osCountry.toLowerCase(Locale.ROOT);
        if (!country.isEmpty() && available.contains(lang + "_" + country)) {
            return lang + "_" + country;
        }
        String[] usual = new String[]{"ru_ru", "uk_ua", "be_by", "kk_kz", "de_de", "es_es", "pt_br", "fr_fr", "it_it", "pl_pl", "tr_tr", "ja_jp", "ko_kr", "zh_cn", "nl_nl", "cs_cz", "sv_se", "fi_fi", "hu_hu", "ro_ro", "vi_vn", "id_id", "ar_sa", "he_il", "el_gr", "bg_bg", "sr_sp", "hr_hr", "lt_lt", "lv_lv", "et_ee"};
        for (String code : usual) {
            if (!code.startsWith(lang + "_") || !available.contains(code)) continue;
            return code;
        }
        for (String code : available) {
            if (!code.startsWith(lang + "_")) continue;
            return code;
        }
        return null;
    }
}

