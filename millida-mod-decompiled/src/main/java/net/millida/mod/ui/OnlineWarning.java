/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_124
 *  net.minecraft.class_2561
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 *  net.minecraft.class_5244
 *  net.minecraft.class_7065
 *  net.minecraft.class_8021
 *  net.minecraft.class_8133
 *  net.minecraft.class_8667
 */
package net.millida.mod.ui;

import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_5244;
import net.minecraft.class_7065;
import net.minecraft.class_8021;
import net.minecraft.class_8133;
import net.minecraft.class_8667;

final class OnlineWarning
extends class_7065 {
    private static final int CHECK_COLOR = -2039584;
    private static final class_2561 TITLE = class_2561.method_43471((String)"multiplayerWarning.header").method_27692(class_124.field_1067);
    private static final class_2561 CONTENT = class_2561.method_43471((String)"multiplayerWarning.message");
    private static final class_2561 CHECK = class_2561.method_43471((String)"multiplayerWarning.check").method_54663(-2039584);
    private static final class_2561 NARRATION = TITLE.method_27661().method_27693("\n").method_10852(CONTENT);
    private final class_437 previous;
    private final Runnable proceed;

    OnlineWarning(class_437 previous, Runnable proceed) {
        super(TITLE, CONTENT, CHECK, NARRATION);
        this.previous = previous;
        this.proceed = proceed;
    }

    protected class_8133 method_57750() {
        class_8667 row = class_8667.method_52742().method_52735(8);
        row.method_52736((class_8021)class_4185.method_46430((class_2561)class_5244.field_24338, button -> {
            if (this.field_37217.method_20372()) {
                this.field_22787.field_1690.field_21840 = true;
                this.field_22787.field_1690.method_1640();
            }
            this.proceed.run();
        }).method_46431());
        row.method_52736((class_8021)class_4185.method_46430((class_2561)class_5244.field_24339, button -> this.method_25419()).method_46431());
        return row;
    }

    public void method_25419() {
        this.field_22787.method_1507(this.previous);
    }
}

