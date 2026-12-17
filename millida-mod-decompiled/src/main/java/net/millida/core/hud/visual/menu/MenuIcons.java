/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.menu;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.visual.menu.MenuLogo;

public enum MenuIcons {
    SERVER(new String[]{"................", "..oooooooooooo..", "..ohhhhhhhhhho..", "..oggggggggygo..", "..oooooooooooo..", "..ohhhhhhhhhho..", "..oggggggggygo..", "..oooooooooooo..", "..ohhhhhhhhhho..", "..oggggggggygo..", "..oooooooooooo..", "...od......do...", "...oo......oo...", "................", "................", "................"}, null),
    WARDROBE(new String[]{"................", "................", "....LLL..LLL....", "..LLLLLLLLLLLL..", ".LLLLLLLLLLLLLL.", ".LLLLLLLLLLLLLLk", "LLLLkLLLLLLkLLLL", ".LLLkLLLLLLkLLLk", "..kkLLLLLLLL.kkk", "....LLLLLLLLk...", "....LLLLLLLLk...", "....LLLLLLLLk...", "....LLLLLLLLk...", ".....kkkkkkkk...", "................", "................"}, null),
    FRIENDS(new String[]{"................", ".........LLLL...", ".........LLLLk..", ".........LLLLk..", "...LLLL..LLLLk..", "...LLLLk..LLkk..", "...LLLLkLLLLLLL.", "...LLLLkLLLLLLLk", "....LLkkLLLLLLLk", ".LLLLLLL.LLLLLLk", ".LLLLLLLL.kkkkkk", ".LLLLLLLLk......", ".LLLLLLLLk......", ".LLLLLLLLk......", "..kkkkkkkk......", "................"}, null),
    GEAR(new String[]{"......LLL.......", "......LLLk......", "..LL...kkk.LL...", "..LLkLLLLL.LLk..", "...kLLLLLLL.kk..", "...LLLLLLLLL....", "LL.LLLkkkLLLkLL.", "LLkLLLk..LLLkLLk", "LLkLLLk..LLLkLLk", ".kkLLLLLLLLLk.kk", "....LLLLLLLkk...", "..LL.LLLLLkLL...", "..LLk.kkkkkLLk..", "...kk.LLL...kk..", "......LLLk......", ".......kkk......"}, null),
    GLOBE(new String[]{"................", ".....LLLLLL.....", "...LLLkLLkLLL...", "..LLkkkLLk.kLL..", ".LLkk..LLk...LL.", ".Lkk...LLk....Lk", ".Lk....LLk....Lk", ".LLLLLLLLLLLLLLk", ".LLLLLLLLLLLLLLk", ".LkkkkkLLkkkkkLk", ".Lk....LLk....Lk", ".LL....LLk...LLk", "..LL...LLk..LLkk", "...LLL.LLkLLLkk.", "....kLLLLLLkkk..", "......kkkkkk...."}, null),
    GRASS(new String[]{"................", ".oooooooooooooo.", ".ogghggggghgggo.", ".ogggggggggggdo.", ".oghggggghggddo.", ".odddddddddddoo.", ".obbbbbcbbbbbbo.", ".obcbbbbbbcbbbo.", ".obbbbbbcbbbbco.", ".obbcbbbbbbbbbo.", ".obbbbbbbcbbcbo.", ".obcbbbcbbbbbbo.", ".obbbbbbbbbcbco.", ".occcccccccccco.", ".oooooooooooooo.", "................"}, null),
    EXIT(new String[]{"................", ".LLLLLLLL.......", ".LkkkkkkLk......", ".Lk.....Lk......", ".Lk.....Lk......", ".Lk.....Lk.L....", ".Lk.....Lk.LL...", ".Lk.LLLLLLLLLLL.", ".Lk.LLLLLLLLLLLk", ".Lk..kkkLkkLLkkk", ".Lk.....Lk.Lkk..", ".Lk.....Lk..k...", ".Lk.....Lk......", ".Lk.....Lk......", ".LLLLLLLLk......", "..kkkkkkkk......"}, null),
    MODS(new String[]{"................", "................", "................", "......LLLL......", ".....LLLLLL.....", "...LLLLLLLLLL...", "....LLLLLLLLLL..", ".....LLLLLLLLLL.", ".....LLLLLLLLLL.", "....LLLLLLLLLL..", "...LLLLLLLLLL...", "...kkkkkkkkkk...", "...kkkkkkkkkk...", "................", "................", "................"}, null),
    MENU(new String[]{"wwwwwwwww...www.", "wwwwwwwwwe..wwwe", "wwwwwwwwwe..wwwe", "wwweeeeeewww.eee", "wwwe.....wwwe...", "wwwe.....wwwe...", "wwwe..www.eewww.", "wwwe..wwwe..wwwe", "wwwe..wwwe..wwwe", "wwwe...eee..wwwe", "wwwe........wwwe", "wwwe........wwwe", "wwwwwwwwwwwwwwwe", "wwwwwwwwwwwwwwwe", "wwwwwwwwwwwwwwwe", ".eeeeeeeeeeeeeee"}, null);

    final String[] rows;
    public final String item;

    private MenuIcons(String[] rows, String item) {
        this.rows = rows;
        this.item = item;
    }

    static int colour(char c) {
        switch (c) {
            case 'o': {
                return -16051698;
            }
            case 'g': {
                return -10826138;
            }
            case 'h': {
                return -6491995;
            }
            case 'd': {
                return -13731270;
            }
            case 'w': {
                return -1;
            }
            case 'y': {
                return -2051510;
            }
            case 'n': {
                return -12878890;
            }
            case 'e': {
                return -13989314;
            }
            case 'p': {
                return -2514835;
            }
            case 'u': {
                return -11915749;
            }
            case 'q': {
                return -7709496;
            }
            case 'x': {
                return -14013910;
            }
            case 'r': {
                return -5741508;
            }
            case 'L': {
                return -1907998;
            }
            case 'm': {
                return -6513508;
            }
            case 'k': {
                return -12696512;
            }
            case 'b': {
                return -7710150;
            }
            case 'c': {
                return -9485015;
            }
        }
        return 0;
    }

    public void paint(HudCanvas canvas, int x, int y, int scale, float alpha) {
        for (int row = 0; row < this.rows.length; ++row) {
            String line = this.rows[row];
            for (int column = 0; column < line.length(); ++column) {
                int argb = MenuIcons.colour(line.charAt(column));
                if (argb == 0) continue;
                canvas.fill(x + column * scale, y + row * scale, x + (column + 1) * scale, y + (row + 1) * scale, MenuLogo.withAlpha(argb, alpha));
            }
        }
    }
}

