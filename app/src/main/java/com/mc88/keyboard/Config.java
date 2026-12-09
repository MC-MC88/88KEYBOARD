package com.mc88.keyboard;

import android.content.*;
import android.graphics.drawable.*;
import android.view.Gravity;
import android.widget.TextView;

final class Config {
    static final String[] CODES = {"fr", "en", "es", "ar"};
    static final String[] LANGS = {"Français", "English", "Español", "العربية"};
    static final String[] LAYOUTS = {"Alphabétique", "AZERTY", "QWERTY"};
    static final String[] ACCENTS = {"éèêàâùûîôçëï", "", "ñáéíóúü¿¡", ""};
    static final String[] GROUPS = {"éèêë\nàâæ\nùûü\nîï\nôœç", "", "áéíóúü\nñ¿¡", ""};
    static final String HARAKAT = "\u064E\u064B\u064F\u064C\u0650\u064D\u0652\u0651";
    static final String[] WORDS = {"bonjour bonsoir merci comment bien très famille maison demain aujourd'hui oui médecin bisous", "hello how are you thank good morning night love family please today tomorrow yes", "hola cómo estás gracias buenos días noches bien familia casa mañana hoy", "السلام عليكم كيف حالك الحمد لله شكرا صباح الخير مساء إن شاء اليوم غدا"};
    static final String[] SYMBOLS = {"1234567\n890.,?!\n@#&-+()\n'\":;/_*", "$€£%=<>\n[]{}\\|~\n^°•«»§…\n؟،؛"};
    static final String[] THEMES = {"Clair", "Sombre", "Sable", "Bleu", "Vert", "Contraste"};
    static final int[][] COLORS = {
        {0xFFE9E7E2, 0xFFFFFFFF, 0xFF161616, 0xFF161616, 0xFFFFFFFF},
        {0xFF171717, 0xFF2C2C2C, 0xFFF5F5F5, 0xFFE0A100, 0xFF111111},
        {0xFFE8DFCF, 0xFFFBF7EE, 0xFF2E261B, 0xFF7C5A2C, 0xFFFFFFFF},
        {0xFFDCE4EC, 0xFFFFFFFF, 0xFF10263D, 0xFF1D4E7E, 0xFFFFFFFF},
        {0xFFDEE6DE, 0xFFFFFFFF, 0xFF162B1C, 0xFF2F6040, 0xFFFFFFFF},
        {0xFF000000, 0xFF000000, 0xFFFFFF00, 0xFFFFFF00, 0xFF000000}
    };
    static final String[] SHAPES = {"Arrondies", "Carrées", "Rondes"};
    static final String[] SOUNDS = {"Sans son", "Clic", "Bip"};

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("k", 0); }

    static int theme(Context c) { return prefs(c).getInt("th", 0); }

    static int dp(Context c, int n) { return Math.round(n * c.getResources().getDisplayMetrics().density); }

    static String letters(Context c, int lang) {
        int layout = prefs(c).getInt("layout", 0);
        String base = lang == 3 ? "ابتثجحخ\nدذرزسشص\nضطظعغفق\nكلمنهوي\nءأإآةىئ\nؤ"
            : layout == 1 ? "azertyuiop\nqsdfghjklm\nwxcvbn'"
            : layout == 2 ? "qwertyuiop\nasdfghjkl" + (lang == 2 ? "ñ" : "") + "\nzxcvbnm'"
            : "abcdefg\nhijklmn\nopqrstu\nvwxyz'";
        return prefs(c).getString(slot(c, lang), base);
    }

    static String slot(Context c, int lang) { return "r6_" + CODES[lang] + (lang == 3 ? 0 : prefs(c).getInt("layout", 0)); }

    static Drawable face(Context c, int fill, int radius, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(c, radius));
        if (stroke != 0) g.setStroke(dp(c, 1), stroke);
        return g;
    }

    static TextView key(Context c, String label, boolean accent) {
        int[] t = COLORS[theme(c)];
        TextView v = new TextView(c);
        v.setText(label);
        v.setGravity(Gravity.CENTER);
        v.setSingleLine();
        v.setTextColor(accent ? t[4] : t[2]);
        v.setBackground(face(c, accent ? t[3] : t[1], new int[]{9, 2, 30}[prefs(c).getInt("shape", 0)], theme(c) == 5 ? t[3] : 0));
        return v;
    }
}
