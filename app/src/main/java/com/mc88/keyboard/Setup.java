package com.mc88.keyboard;

import android.app.Activity;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.io.*;
import java.util.Locale;

/**
 * KEYBOARD88 setup screen.
 * Built with plain views (no libraries). Every preference key is shared with Keys.java,
 * so anything changed here is applied by the keyboard the next time it opens.
 */
public class Setup extends Activity {
    private static final int CREAM = 0xFFF6F4EF, AMBER = 0xFFE0A100;

    private SharedPreferences p;
    private LinearLayout page, setupBox, previewBox;
    private ScrollView scroll;
    private int[] t;
    private int ui, editing, picked = -1, border, delay;
    private boolean intro = true;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        p = Config.prefs(this);
        String sys = Locale.getDefault().getLanguage();
        ui = p.getInt("ui", sys.equals("ar") ? 2 : sys.equals("fr") ? 0 : 1);
        scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setFillViewport(true);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(page);
        setContentView(scroll);
        render();
    }

    @Override public void onWindowFocusChanged(boolean focus) {
        super.onWindowFocusChanged(focus);
        if (focus && setupBox != null) renderSetup();
    }

    // ------------------------------------------------------------------ page

    private void render() {
        final int y = scroll.getScrollY();
        page.removeAllViews();
        delay = 0;
        int theme = Config.theme(this);
        t = Config.COLORS[theme];
        border = theme == 5 ? a(t[2], 0xAA) : a(t[2], 0x22);
        scroll.setBackgroundColor(t[0]);
        Window w = getWindow();
        w.setStatusBarColor(0xFF000000);
        w.setNavigationBarColor(t[0]);
        View decor = w.getDecorView();
        int flags = decor.getSystemUiVisibility();
        decor.setSystemUiVisibility(Color.luminance(t[0]) > 0.5f
            ? flags | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            : flags & ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        page.setLayoutDirection(ui == 2 ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);

        hero();

        section(L("Démarrage", "Get started", "البداية"));
        setupBox = card();
        renderSetup();
        tryCard();

        section(L("Profils rapides", "Quick profiles", "أنماط سريعة"));
        profiles();

        section(L("Aperçu en direct", "Live preview", "معاينة مباشرة"));
        preview();

        section(L("Taille et espacement", "Size and spacing", "الحجم والتباعد"));
        LinearLayout size = card();
        slider(size, L("Hauteur des touches", "Key height", "ارتفاع المفاتيح"), "scale", 70, 130, 100, 5, "%");
        slider(size, L("Taille des lettres", "Letter size", "حجم الحروف"), "font", 18, 32, 24, 1, "");
        slider(size, L("Espace entre les touches", "Space between keys", "المسافة بين المفاتيح"), "gap", 1, 6, 3, 1, "");

        section(L("Apparence", "Look", "المظهر"));
        LinearLayout look = card();
        sub(look, L("Couleurs", "Colors", "الألوان"));
        themes(look);
        sub(look, L("Forme des touches", "Key shape", "شكل المفاتيح"));
        choices(look, names(new String[]{"Arrondies", "Carrées", "Rondes"}, new String[]{"Rounded", "Square", "Round"}, new String[]{"ناعمة", "مربعة", "دائرية"}), "shape", 0);
        sub(look, L("Photo de fond", "Background photo", "صورة الخلفية"));
        photo(look);

        section(L("Disposition", "Layout", "التخطيط"));
        LinearLayout lay = card();
        choices(lay, names(new String[]{"Alphabet", "AZERTY", "QWERTY"}, new String[]{"Alphabet", "AZERTY", "QWERTY"}, new String[]{"أبجدي", "AZERTY", "QWERTY"}), "layout", 0);
        toggle(lay, L("Accents en touches séparées", "Accents as separate keys", "الحروف المشكّلة كمفاتيح منفصلة"),
            L("Au lieu d'un panneau à part", "Instead of a separate panel", "بدلاً من لوحة منفصلة"), "separate", false, null);
        sub(lay, L("Langues du clavier", "Keyboard languages", "لغات لوحة المفاتيح"));
        for (int i = 0; i < 4; i++) {
            final int n = i;
            toggle(lay, Config.LANGS[i], null, "lang_" + Config.CODES[i], true, () -> {
                boolean any = false;
                for (int j = 0; j < 4; j++) any |= p.getBoolean("lang_" + Config.CODES[j], true);
                if (!any) {
                    p.edit().putBoolean("lang_" + Config.CODES[n], true).apply();
                    render();
                }
            });
        }

        section(L("Son et options", "Sound and options", "الصوت والخيارات"));
        LinearLayout opt = card();
        choices(opt, names(new String[]{"Sans son", "Clic", "Bip"}, new String[]{"Silent", "Click", "Beep"}, new String[]{"صامت", "نقرة", "صفير"}), "son", 1);
        toggle(opt, L("Vibration", "Vibration", "الاهتزاز"), null, "vib", true, null);
        toggle(opt, L("Suggestions de mots", "Word suggestions", "اقتراح الكلمات"), null, "suggest", true, null);
        toggle(opt, L("Bouton Coller", "Paste button", "زر اللصق"), null, "clip", true, null);
        toggle(opt, L("Bouton Réglages sur le clavier", "Settings button on keyboard", "زر الإعدادات على لوحة المفاتيح"), null, "gear", true, null);

        String ver = "";
        try { ver = " · v" + getPackageManager().getPackageInfo(getPackageName(), 0).versionName; } catch (Exception e) { }
        TextView foot = tv("KEYBOARD88" + ver + "\n© 2026 MC88. " + L("Tous droits réservés.", "All rights reserved.", "جميع الحقوق محفوظة."), 13, a(t[2], 0x80), 0);
        foot.setGravity(Gravity.CENTER);
        foot.setLineSpacing(0, 1.3f);
        put(foot, mp(24, 32, 24, 40));

        intro = false;
        if (y > 0) scroll.post(() -> scroll.scrollTo(0, y));
    }

    private void hero() {
        LinearLayout h = new LinearLayout(this);
        h.setOrientation(LinearLayout.VERTICAL);
        h.setGravity(Gravity.CENTER_HORIZONTAL);
        h.setPadding(dp(20), dp(14), dp(20), dp(34));
        GradientDrawable g = new GradientDrawable();
        g.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        g.setGradientRadius(dp(320));
        g.setGradientCenter(0.5f, 0.38f);
        g.setColors(new int[]{0xFF3A2A00, 0xFF000000});
        g.setCornerRadii(new float[]{0, 0, 0, 0, dp(36), dp(36), dp(36), dp(36)});
        h.setBackground(g);

        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.END);
        String[] codes = {"FR", "EN", "عربي"};
        for (int i = 0; i < 3; i++) {
            final int n = i;
            boolean sel = ui == i;
            TextView c = tv(codes[i], 13, sel ? 0xFF000000 : a(CREAM, 0xCC), 1);
            c.setGravity(Gravity.CENTER);
            c.setMinWidth(dp(48));
            c.setMinHeight(dp(40));
            c.setPadding(dp(12), 0, dp(12), 0);
            c.setBackground(sel ? box(CREAM, 20, 0, 0) : box(0, 20, a(CREAM, 0x40), 1));
            c.setOnClickListener(v -> { p.edit().putInt("ui", n).apply(); ui = n; render(); });
            press(c);
            LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-2, -2);
            cl.setMargins(dp(3), 0, dp(3), 0);
            bar.addView(c, cl);
        }
        h.addView(bar, new LinearLayout.LayoutParams(-1, -2));

        FrameLayout tile = new FrameLayout(this);
        tile.setBackground(box(0xFF121212, 34, a(CREAM, 0x26), 1));
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.logo_fg);
        tile.addView(logo, new FrameLayout.LayoutParams(dp(176), dp(176), Gravity.CENTER));
        LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(dp(128), dp(128));
        tl.topMargin = dp(8);
        h.addView(tile, tl);
        if (intro) {
            tile.setScaleX(0.6f);
            tile.setScaleY(0.6f);
            tile.setAlpha(0);
            tile.animate().scaleX(1).scaleY(1).alpha(1).setDuration(650).setInterpolator(new OvershootInterpolator(1.3f)).start();
        }

        TextView title = tv("KEYBOARD88", 34, CREAM, 2);
        title.setLetterSpacing(0.03f);
        LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(-2, -2);
        ml.topMargin = dp(20);
        h.addView(title, ml);

        TextView tag = tv(L("Grand, clair et privé.\nSans publicité, sans internet.", "Big, clear and private.\nNo ads, no internet.", "كبيرة وواضحة وخاصة.\nبلا إعلانات وبلا إنترنت."), 16, a(CREAM, 0xB3), 0);
        tag.setGravity(Gravity.CENTER);
        tag.setLineSpacing(0, 1.2f);
        LinearLayout.LayoutParams gl = new LinearLayout.LayoutParams(-2, -2);
        gl.topMargin = dp(8);
        h.addView(tag, gl);

        LinearLayout pills = new LinearLayout(this);
        String[] labels = {L("Sans pub", "Ad-free", "بلا إعلانات"), L("Hors ligne", "Offline", "بدون إنترنت"), L("Privé", "Private", "خاص")};
        for (String label : labels) {
            TextView c = tv(label, 12, AMBER, 1);
            c.setPadding(dp(12), dp(6), dp(12), dp(6));
            c.setBackground(box(0, 14, a(AMBER, 0x70), 1));
            LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(-2, -2);
            pl.setMargins(dp(4), 0, dp(4), 0);
            pills.addView(c, pl);
        }
        LinearLayout.LayoutParams pg = new LinearLayout.LayoutParams(-2, -2);
        pg.topMargin = dp(18);
        h.addView(pills, pg);

        page.addView(h, new LinearLayout.LayoutParams(-1, -2));
    }

    // ----------------------------------------------------------------- setup

    private void renderSetup() {
        setupBox.removeAllViews();
        InputMethodManager m = getSystemService(InputMethodManager.class);
        boolean on = m.getEnabledInputMethodList().stream().anyMatch(info -> info.getPackageName().equals(getPackageName()));
        String cur = Settings.Secure.getString(getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
        boolean chosen = cur != null && cur.startsWith(getPackageName() + "/");
        int done = (on ? 1 : 0) + (chosen ? 1 : 0);

        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(tv(done == 2 ? L("Votre clavier est prêt ✓", "Your keyboard is ready ✓", "لوحة المفاتيح جاهزة ✓")
            : L("Prêt en 2 étapes", "Ready in 2 steps", "جاهزة في خطوتين"), 22, t[2], 1), new LinearLayout.LayoutParams(0, -2, 1));
        TextView count = tv(done + "/2", 14, t[4], 1);
        count.setPadding(dp(12), dp(5), dp(12), dp(5));
        count.setBackground(box(t[3], 14, 0, 0));
        head.addView(count);
        setupBox.addView(head, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout bar = new LinearLayout(this);
        bar.setBackground(box(a(t[2], 0x1A), 4, 0, 0));
        View fill = new View(this);
        fill.setBackground(box(t[3], 4, 0, 0));
        bar.addView(fill, new LinearLayout.LayoutParams(0, -1, done));
        bar.addView(new View(this), new LinearLayout.LayoutParams(0, -1, 2 - done));
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(-1, dp(8));
        bl.topMargin = dp(14);
        setupBox.addView(bar, bl);

        step(1, on, !on,
            on ? L("Clavier activé", "Keyboard enabled", "تم التفعيل") : L("Activer le clavier", "Enable the keyboard", "فعّل لوحة المفاتيح"),
            L("Dans la liste, activez KEYBOARD88", "Switch on KEYBOARD88 in the list", "شغّل KEYBOARD88 في القائمة"),
            L("Ouvrir les réglages", "Open settings", "فتح الإعدادات"),
            () -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        step(2, chosen, on && !chosen,
            chosen ? L("Clavier choisi", "Keyboard selected", "تم الاختيار") : L("Choisir KEYBOARD88", "Choose KEYBOARD88", "اختر KEYBOARD88"),
            L("Sélectionnez-le comme clavier actif", "Pick it as your active keyboard", "اجعلها لوحة المفاتيح الحالية"),
            L("Choisir le clavier", "Choose keyboard", "اختيار لوحة المفاتيح"),
            m::showInputMethodPicker);
    }

    private void step(int n, boolean done, boolean active, String title, String sub, String button, Runnable action) {
        boolean locked = !done && !active;
        LinearLayout row = new LinearLayout(this);
        row.setAlpha(locked ? 0.5f : 1f);
        TextView badge = tv(done ? "✓" : String.valueOf(n), 17, done ? t[4] : t[2], 2);
        badge.setGravity(Gravity.CENTER);
        GradientDrawable g = oval(done ? t[3] : 0);
        if (!done) g.setStroke(dp(2), active ? t[3] : a(t[2], 0x55));
        badge.setBackground(g);
        row.addView(badge, new LinearLayout.LayoutParams(dp(40), dp(40)));
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(tv(title, 18, t[2], 1));
        TextView s = tv(sub, 14, a(t[2], 0xA6), 0);
        s.setPadding(0, dp(2), 0, 0);
        col.addView(s);
        if (active) col.addView(btn(button, true, action), mp(0, 12, 0, 0));
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(0, -2, 1);
        cl.setMarginStart(dp(14));
        row.addView(col, cl);
        setupBox.addView(row, mp(0, 18, 0, 0));
    }

    private void tryCard() {
        LinearLayout c = card();
        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView badge = tv("3", 17, t[2], 2);
        badge.setGravity(Gravity.CENTER);
        GradientDrawable g = oval(0);
        g.setStroke(dp(2), a(t[2], 0x55));
        badge.setBackground(g);
        head.addView(badge, new LinearLayout.LayoutParams(dp(40), dp(40)));
        LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(0, -2, 1);
        tl.setMarginStart(dp(14));
        head.addView(tv(L("Essayez-le", "Try it out", "جرّبها الآن"), 18, t[2], 1), tl);
        c.addView(head, new LinearLayout.LayoutParams(-1, -2));
        EditText test = new EditText(this);
        test.setHint(L("Écrivez ici pour essayer", "Type here to try it", "اكتب هنا للتجربة"));
        test.setTextSize(20);
        test.setTextColor(t[2]);
        test.setHintTextColor(a(t[2], 0x80));
        test.setMinLines(2);
        test.setPadding(dp(16), dp(14), dp(16), dp(14));
        test.setBackground(box(a(t[2], 0x0F), 16, border, 1));
        c.addView(test, mp(0, 14, 0, 0));
    }

    // -------------------------------------------------------------- profiles

    private void profiles() {
        LinearLayout c = card();
        int scale = p.getInt("scale", 100), font = p.getInt("font", 24), gap = p.getInt("gap", 3);
        Object[][] data = {
            {"🙂", L("Standard", "Standard", "قياسي"), L("Équilibré", "Balanced", "متوازن"), 100, 24, 3, -1},
            {"🤏", L("Compact", "Compact", "مدمج"), L("Petit et léger", "Small and light", "صغير وخفيف"), 85, 20, 2, -1},
            {"🖐️", L("Grandes mains", "Big hands", "أصابع كبيرة"), L("Touches grandes et espacées", "Large, spaced keys", "مفاتيح كبيرة ومتباعدة"), 125, 30, 4, -1},
            {"👓", L("Vue faible", "Low vision", "ضعف البصر"), L("Taille max, contraste élevé", "Max size, high contrast", "أكبر حجم وتباين عالٍ"), 130, 32, 5, 5}
        };
        LinearLayout row = null;
        for (int i = 0; i < data.length; i++) {
            Object[] d = data[i];
            if (i % 2 == 0) {
                row = new LinearLayout(this);
                row.setBaselineAligned(false);
                c.addView(row, mp(0, i == 0 ? 0 : 10, 0, 0));
            }
            final int ps = (Integer) d[3], pf = (Integer) d[4], pg = (Integer) d[5], pt = (Integer) d[6];
            boolean sel = ps == scale && pf == font && pg == gap;
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setPadding(dp(14), dp(14), dp(14), dp(14));
            cell.setBackground(box(a(t[2], 0x0A), 18, sel ? t[3] : border, sel ? 2 : 1));
            cell.addView(tv((String) d[0], 24, t[2], 0));
            cell.addView(tv((String) d[1], 16, t[2], 1));
            cell.addView(tv((String) d[2], 13, a(t[2], 0xA6), 0));
            cell.setOnClickListener(v -> {
                SharedPreferences.Editor e = p.edit().putInt("scale", ps).putInt("font", pf).putInt("gap", pg);
                if (pt >= 0) e.putInt("th", pt);
                e.apply();
                render();
            });
            press(cell);
            LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(0, -1, 1);
            cl.setMargins(i % 2 == 0 ? 0 : dp(5), 0, i % 2 == 0 ? dp(5) : 0, 0);
            row.addView(cell, cl);
        }
    }

    // --------------------------------------------------------------- preview

    private void preview() {
        LinearLayout c = card();
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = new LinearLayout(this);
        hs.addView(chips);
        for (int i = 0; i < 4; i++) {
            final int n = i;
            TextView ch = chip(Config.LANGS[i], editing == i, () -> { editing = n; picked = -1; render(); });
            LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-2, -2);
            cl.setMarginEnd(dp(8));
            chips.addView(ch, cl);
        }
        c.addView(hs, new LinearLayout.LayoutParams(-1, -2));
        c.addView(tv(L("Touchez deux touches pour les échanger. Appui long pour masquer.",
            "Tap two keys to swap them. Long-press to hide a key.",
            "المس مفتاحين لتبديل مكانيهما. اضغط مطولاً لإخفاء مفتاح."), 14, a(t[2], 0xA6), 0), mp(0, 14, 0, 12));

        previewBox = new LinearLayout(this);
        previewBox.setOrientation(LinearLayout.VERTICAL);
        previewBox.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        previewBox.setPadding(dp(8), dp(8), dp(8), dp(8));
        previewBox.setBackground(box(t[0], 18, border, 1));
        c.addView(previewBox, new LinearLayout.LayoutParams(-1, -2));
        renderPreview();

        LinearLayout acts = new LinearLayout(this);
        TextView show = btn(L("Afficher les masquées", "Show hidden keys", "إظهار المخفية"), false, () -> { p.edit().remove("hidden").apply(); renderPreview(); });
        TextView reset = btn(L("Ordre d'origine", "Reset order", "الترتيب الأصلي"), false, () -> { p.edit().remove(Config.slot(this, editing)).apply(); picked = -1; renderPreview(); });
        show.setTextSize(15);
        reset.setTextSize(15);
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, -2, 1), l2 = new LinearLayout.LayoutParams(0, -2, 1);
        l1.setMarginEnd(dp(6));
        l2.setMarginStart(dp(6));
        acts.addView(show, l1);
        acts.addView(reset, l2);
        c.addView(acts, mp(0, 14, 0, 0));
    }

    /** Mirrors Keys.java sizing (scaled to the card width) so what you see is what you get. */
    private void renderPreview() {
        previewBox.removeAllViews();
        int scale = p.getInt("scale", 100);
        int screen = getResources().getConfiguration().screenWidthDp;
        float ratio = Math.min(1f, (screen - 84) / (float) screen);
        float density = getResources().getDisplayMetrics().density;
        char[] all = Config.letters(this, editing).toCharArray();
        String hidden = p.getString("hidden", "");
        int width = 7;
        for (String line : new String(all).split("\n")) width = Math.max(width, line.length());
        float size = p.getInt("font", 24) * Math.min(scale, 110) / 100f * ratio;
        int keyH = Math.round(52 * scale / 100f * ratio * density);
        int gap = Math.round(p.getInt("gap", 3) * ratio * density);
        boolean rtl = editing == 3;

        LinearLayout row = null;
        for (int i = 0; i < all.length; i++) {
            if (all[i] == '\n') { row = null; continue; }
            if (row == null) {
                row = new LinearLayout(this);
                row.setLayoutDirection(rtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
                row.setGravity(Gravity.CENTER_HORIZONTAL);
                row.setWeightSum(width);
                previewBox.addView(row, new LinearLayout.LayoutParams(-1, -2));
            }
            final int at = i;
            final String s = String.valueOf(all[i]);
            final boolean off = hidden.contains(s);
            TextView v = Config.key(this, s, picked == i);
            v.setTextSize(size);
            v.setAlpha(off ? 0.3f : 1f);
            v.setOnClickListener(x -> {
                if (picked < 0 || picked >= all.length || all[picked] == '\n') picked = at;
                else {
                    char swap = all[picked];
                    all[picked] = all[at];
                    all[at] = swap;
                    picked = -1;
                    p.edit().putString(Config.slot(this, editing), new String(all)).apply();
                }
                renderPreview();
            });
            v.setOnLongClickListener(x -> {
                p.edit().putString("hidden", off ? hidden.replace(s, "") : hidden + s).apply();
                renderPreview();
                return true;
            });
            LinearLayout.LayoutParams kl = new LinearLayout.LayoutParams(0, keyH, 1);
            kl.setMargins(gap, gap, gap, gap);
            row.addView(v, kl);
        }

        LinearLayout bottom = new LinearLayout(this);
        previewBox.addView(bottom, new LinearLayout.LayoutParams(-1, -2));
        String[] labels = {"⇧", "🌐", Config.LANGS[editing], ".", "⌫", "⏎"};
        float[] weights = {1.8f, 1.1f, 2.8f, 0.9f, 1.4f, 1.4f};
        for (int i = 0; i < 6; i++) {
            if (i == 0 && editing == 3) continue;
            TextView v = Config.key(this, labels[i], i >= 4);
            boolean small = labels[i].codePointCount(0, labels[i].length()) > 2;
            v.setTextSize(small ? 15 * Math.min(scale, 110) / 100f * ratio : size);
            LinearLayout.LayoutParams kl = new LinearLayout.LayoutParams(0, keyH, weights[i]);
            kl.setMargins(gap, gap, gap, gap);
            bottom.addView(v, kl);
        }
    }

    // ------------------------------------------------------------ components

    private void slider(LinearLayout parent, String name, String key, int min, int max, int def, int step, String unit) {
        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(tv(name, 16, t[2], 1), new LinearLayout.LayoutParams(0, -2, 1));
        TextView val = tv(p.getInt(key, def) + unit, 15, t[4], 1);
        val.setPadding(dp(12), dp(4), dp(12), dp(4));
        val.setBackground(box(t[3], 12, 0, 0));
        head.addView(val);
        parent.addView(head, mp(0, 16, 0, 0));

        LinearLayout ctl = new LinearLayout(this);
        ctl.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        ctl.setGravity(Gravity.CENTER_VERTICAL);
        SeekBar s = new SeekBar(this);
        s.setMin(min);
        s.setMax(max);
        s.setProgress(p.getInt(key, def));
        ColorStateList accent = ColorStateList.valueOf(t[3]);
        s.setProgressTintList(accent);
        s.setThumbTintList(accent);
        s.setProgressBackgroundTintList(ColorStateList.valueOf(a(t[2], 0x40)));
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar bar, int value, boolean user) {
                p.edit().putInt(key, value).apply();
                val.setText(value + unit);
                if (previewBox != null) renderPreview();
            }
            public void onStartTrackingTouch(SeekBar bar) {}
            public void onStopTrackingTouch(SeekBar bar) {}
        });
        ctl.addView(stepper("−", () -> s.setProgress(s.getProgress() - step)), new LinearLayout.LayoutParams(dp(48), dp(48)));
        ctl.addView(s, new LinearLayout.LayoutParams(0, dp(48), 1));
        ctl.addView(stepper("+", () -> s.setProgress(s.getProgress() + step)), new LinearLayout.LayoutParams(dp(48), dp(48)));
        parent.addView(ctl, mp(0, 4, 0, 0));
    }

    private TextView stepper(String s, Runnable r) {
        TextView b = tv(s, 24, t[2], 1);
        b.setGravity(Gravity.CENTER);
        GradientDrawable g = oval(a(t[2], 0x0F));
        g.setStroke(dp(1), border);
        b.setBackground(g);
        b.setOnClickListener(v -> r.run());
        press(b);
        return b;
    }

    private void toggle(LinearLayout parent, String name, String sub, String key, boolean def, Runnable after) {
        if (parent.getChildCount() > 0 && "row".equals(parent.getChildAt(parent.getChildCount() - 1).getTag())) {
            View rule = new View(this);
            rule.setBackgroundColor(a(t[2], 0x14));
            parent.addView(rule, new LinearLayout.LayoutParams(-1, dp(1)));
        }
        final boolean[] on = {p.getBoolean(key, def)};
        final boolean[] anim = {false};
        LinearLayout row = new LinearLayout(this);
        row.setTag("row");
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(60));
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(tv(name, 17, t[2], 1));
        if (sub != null) col.addView(tv(sub, 13, a(t[2], 0xA6), 0));
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(0, -2, 1);
        cl.setMarginEnd(dp(12));
        row.addView(col, cl);
        FrameLayout track = new FrameLayout(this);
        track.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        View knob = new View(this);
        FrameLayout.LayoutParams kl = new FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER_VERTICAL);
        kl.leftMargin = dp(3);
        track.addView(knob, kl);
        row.addView(track, new LinearLayout.LayoutParams(dp(56), dp(32)));
        Runnable paint = () -> {
            track.setBackground(box(on[0] ? t[3] : a(t[2], 0x33), 16, 0, 0));
            knob.setBackground(oval(on[0] ? t[4] : a(t[2], 0xCC)));
            float to = on[0] ? dp(24) : 0;
            if (anim[0]) knob.animate().translationX(to).setDuration(160).start();
            else knob.setTranslationX(to);
        };
        paint.run();
        row.setOnClickListener(v -> {
            on[0] = !on[0];
            p.edit().putBoolean(key, on[0]).apply();
            anim[0] = true;
            paint.run();
            if (after != null) after.run();
        });
        parent.addView(row, new LinearLayout.LayoutParams(-1, -2));
    }

    private void choices(LinearLayout parent, String[] names, String key, int def) {
        LinearLayout r = new LinearLayout(this);
        r.setBaselineAligned(false);
        int cur = p.getInt(key, def);
        for (int i = 0; i < names.length; i++) {
            final int n = i;
            TextView c = chip(names[i], cur == i, () -> { p.edit().putInt(key, n).apply(); picked = -1; render(); });
            c.setPadding(dp(6), dp(8), dp(6), dp(8));
            LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(0, -2, 1);
            cl.setMargins(i == 0 ? 0 : dp(4), 0, i == names.length - 1 ? 0 : dp(4), 0);
            r.addView(c, cl);
        }
        parent.addView(r, mp(0, 12, 0, 0));
    }

    private void themes(LinearLayout parent) {
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout r = new LinearLayout(this);
        hs.addView(r);
        int cur = Config.theme(this);
        String[] label = names(new String[]{"Clair", "Sombre", "Sable", "Bleu", "Vert", "Contraste"},
            new String[]{"Light", "Dark", "Sand", "Blue", "Green", "Contrast"},
            new String[]{"فاتح", "داكن", "رملي", "أزرق", "أخضر", "تباين"});
        for (int i = 0; i < 6; i++) {
            final int n = i;
            int[] c = Config.COLORS[i];
            boolean sel = cur == i;
            LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER_HORIZONTAL);
            FrameLayout sw = new FrameLayout(this);
            sw.setBackground(box(c[0], 16, sel ? t[3] : border, sel ? 3 : 1));
            LinearLayout keys = new LinearLayout(this);
            keys.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            keys.setGravity(Gravity.CENTER);
            for (int k = 0; k < 3; k++) {
                View key = new View(this);
                key.setBackground(box(k == 2 ? c[3] : c[1], 5, a(c[2], i == 5 ? 0xFF : 0x40), 1));
                LinearLayout.LayoutParams kl = new LinearLayout.LayoutParams(dp(15), dp(18));
                kl.setMargins(dp(2), 0, dp(2), 0);
                keys.addView(key, kl);
            }
            sw.addView(keys, new FrameLayout.LayoutParams(-1, -1));
            tile.addView(sw, new LinearLayout.LayoutParams(dp(78), dp(58)));
            LinearLayout.LayoutParams nl = new LinearLayout.LayoutParams(-2, -2);
            nl.topMargin = dp(6);
            tile.addView(tv(label[i], 13, t[2], sel ? 1 : 0), nl);
            tile.setOnClickListener(v -> { p.edit().putInt("th", n).apply(); render(); });
            press(tile);
            LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(-2, -2);
            tl.setMarginEnd(dp(10));
            r.addView(tile, tl);
        }
        parent.addView(hs, mp(0, 12, 0, 0));
    }

    private void photo(LinearLayout parent) {
        boolean has = new File(getFilesDir(), "photo").exists();
        LinearLayout r = new LinearLayout(this);
        TextView pick = btn(has ? L("Changer la photo", "Change photo", "تغيير الصورة") : L("Choisir une photo", "Choose a photo", "اختيار صورة"), false,
            () -> startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"), 1));
        pick.setTextSize(15);
        r.addView(pick, new LinearLayout.LayoutParams(0, -2, 1));
        if (has) {
            TextView rm = btn(L("Retirer", "Remove", "إزالة"), false, () -> { new File(getFilesDir(), "photo").delete(); render(); });
            rm.setTextSize(15);
            LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(-2, -2);
            rl.setMarginStart(dp(8));
            r.addView(rm, rl);
        }
        parent.addView(r, mp(0, 12, 0, 0));
    }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        super.onActivityResult(code, result, data);
        if (code != 1 || result != RESULT_OK || data == null || data.getData() == null) return;
        File target = new File(getFilesDir(), "photo");
        try (InputStream in = getContentResolver().openInputStream(data.getData());
             OutputStream out = new FileOutputStream(target)) {
            if (in == null) throw new IOException("no stream");
            byte[] buffer = new byte[8192];
            for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
            render();
        } catch (IOException e) {
            target.delete();
            Toast.makeText(this, L("Impossible d'ouvrir l'image", "Could not open the image", "تعذّر فتح الصورة"), Toast.LENGTH_SHORT).show();
        }
    }

    // --------------------------------------------------------------- helpers

    private TextView btn(String s, boolean primary, Runnable r) {
        TextView b = tv(s, 17, primary ? t[4] : t[2], 1);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(56));
        b.setPadding(dp(20), dp(12), dp(20), dp(12));
        b.setBackground(primary ? box(t[3], 18, 0, 0) : box(a(t[2], 0x0F), 18, border, 1));
        b.setOnClickListener(v -> r.run());
        press(b);
        return b;
    }

    private TextView chip(String s, boolean sel, Runnable r) {
        TextView b = tv(s, 15, sel ? t[4] : t[2], 1);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(48));
        b.setPadding(dp(16), dp(8), dp(16), dp(8));
        b.setBackground(sel ? box(t[3], 16, 0, 0) : box(a(t[2], 0x0F), 16, border, 1));
        b.setOnClickListener(v -> r.run());
        press(b);
        return b;
    }

    private void press(View view) {
        view.setOnTouchListener((x, e) -> {
            int act = e.getActionMasked();
            if (act == MotionEvent.ACTION_DOWN) x.animate().scaleX(0.96f).scaleY(0.96f).setDuration(80).start();
            else if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) x.animate().scaleX(1f).scaleY(1f).setDuration(140).start();
            return false;
        });
    }

    private void section(String s) {
        TextView v = tv(s.toUpperCase(Locale.ROOT), 12, a(t[2], 0x99), 1);
        v.setLetterSpacing(0.14f);
        put(v, mp(26, 30, 26, 0));
    }

    private void sub(LinearLayout parent, String s) {
        parent.addView(tv(s, 15, a(t[2], 0xB3), 1), mp(0, 22, 0, 0));
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(18), dp(18), dp(18), dp(18));
        c.setBackground(box(t[1], 24, border, 1));
        put(c, mp(16, 10, 16, 0));
        return c;
    }

    private void put(View v, LinearLayout.LayoutParams lp) {
        page.addView(v, lp);
        if (!intro) return;
        v.setAlpha(0);
        v.setTranslationY(dp(26));
        v.animate().alpha(1).translationY(0).setStartDelay(Math.min(delay++, 7) * 70L + 150).setDuration(480)
            .setInterpolator(new DecelerateInterpolator(1.6f)).start();
    }

    private TextView tv(String s, int sp, int color, int weight) {
        TextView v = new TextView(this);
        v.setText(s);
        v.setTextSize(sp);
        v.setTextColor(color);
        v.setTypeface(Typeface.create(weight == 2 ? "sans-serif-black" : weight == 1 ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        return v;
    }

    private GradientDrawable box(int fill, int radius, int stroke, int strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(radius));
        if (stroke != 0) g.setStroke(dp(strokeDp), stroke);
        return g;
    }

    private GradientDrawable oval(int fill) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(fill);
        return g;
    }

    private LinearLayout.LayoutParams mp(int ml, int mt, int mr, int mb) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(dp(ml), dp(mt), dp(mr), dp(mb));
        return lp;
    }

    private String L(String fr, String en, String ar) { return ui == 0 ? fr : ui == 2 ? ar : en; }

    private String[] names(String[] fr, String[] en, String[] ar) { return ui == 0 ? fr : ui == 2 ? ar : en; }

    private static int a(int color, int alpha) { return (color & 0x00FFFFFF) | (alpha << 24); }

    private int dp(int n) { return Config.dp(this, n); }
}
