package com.mc88.keyboard;

import android.app.Activity;
import android.content.*;
import android.graphics.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;

public class Buttons extends Activity {
    private static final String[][] ICONS = {{"🔢", "#️⃣"}, {"🔤", "✨"}, {"⬆️", "🔠"}, {"🌍", "🗣️"}, {"➖", "✋"}, {"🔵", "⏺️"}, {"🗑️", "❌"}, {"✅", "📨"}};
    private SharedPreferences p;
    private LinearLayout page;
    private String selected = "space";
    private int ui;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        p = Config.prefs(this);
        ui = p.getInt("ui", Locale.getDefault().getLanguage().equals("ar") ? 2 : Locale.getDefault().getLanguage().equals("fr") ? 0 : 1);
        ScrollView scroll = new ScrollView(this);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(14), dp(40), dp(14), dp(40));
        scroll.addView(page);
        setContentView(scroll);
        render();
    }

    private String L(String fr, String en, String ar) { return ui == 0 ? fr : ui == 2 ? ar : en; }

    private void render() {
        page.removeAllViews();
        page.setBackgroundColor(Config.COLORS[Config.theme(this)][0]);
        text(L("Touchez un bouton, puis modifiez-le", "Tap a button, then change it", "المس زرًا ثم عدّله"));
        List<String> order = Bottom.order(p);
        String[] labels = {"?123", "éñ…", "⇧", "🌐", L("Espace", "Space", "مسافة"), ".", "⌫", "⏎"};
        LinearLayout row = row();
        for (String id : order) {
            if (id.equals("|")) { row = row(); continue; }
            TextView v = Config.key(this, labels[Arrays.asList(Bottom.IDS).indexOf(id)], id.equals(selected));
            v.setTextSize(15);
            Bottom.decorate(this, v, id);
            v.setOnClickListener(x -> { selected = id; render(); });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(52 * p.getInt("fk_h", 100) / 100), Bottom.weight(p, id));
            lp.setMargins(dp(3), dp(3), dp(3), dp(3));
            row.addView(v, lp);
        }
        text(L("Position", "Position", "الموضع"));
        LinearLayout move = row();
        button(move, "◀", () -> move(-1));
        button(move, "▶", () -> move(1));
        text(L("Largeur du bouton", "Button width", "عرض الزر"));
        LinearLayout width = row();
        button(width, "−", () -> step("fk_w_" + selected, -20));
        button(width, "+", () -> step("fk_w_" + selected, 20));
        text(L("Hauteur de ces rangées", "Height of these rows", "ارتفاع هذه الصفوف"));
        LinearLayout height = row();
        button(height, "−", () -> step("fk_h", -10));
        button(height, "+", () -> step("fk_h", 10));
        text(L("Image du bouton", "Button picture", "صورة الزر"));
        LinearLayout icons = row();
        button(icons, "Abc", () -> icon(""));
        for (String s : ICONS[Arrays.asList(Bottom.IDS).indexOf(selected)]) button(icons, s, () -> icon(s));
        button(icons, "📷", () -> startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).setType("image/*"), 2));
        text(" ");
        button(row(), L("Tout remettre par défaut", "Reset to default", "إعادة الوضع الافتراضي"), () -> {
            SharedPreferences.Editor e = p.edit();
            for (String key : p.getAll().keySet()) if (key.startsWith("fk_")) e.remove(key);
            for (String id : Bottom.IDS) Bottom.picture(this, id).delete();
            e.apply();
        });
    }

    private void move(int by) {
        List<String> order = Bottom.order(p);
        int from = order.indexOf(selected), to = from + by;
        if (to < 0 || to >= order.size()) return;
        Collections.swap(order, from, to);
        p.edit().putString("fk_order", String.join(",", order)).apply();
    }

    private void step(String key, int by) {
        int max = key.equals("fk_h") ? 150 : 200;
        int min = key.equals("fk_h") ? 80 : 60;
        p.edit().putInt(key, Math.max(min, Math.min(max, p.getInt(key, 100) + by))).apply();
    }

    private void icon(String value) { p.edit().putString("fk_i_" + selected, value).apply(); }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        super.onActivityResult(code, result, data);
        if (code != 2 || result != RESULT_OK || data == null || data.getData() == null) return;
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            try (InputStream in = getContentResolver().openInputStream(data.getData())) { BitmapFactory.decodeStream(in, null, o); }
            o.inSampleSize = Math.max(1, Math.min(o.outWidth, o.outHeight) / 256);
            o.inJustDecodeBounds = false;
            Bitmap source;
            try (InputStream in = getContentResolver().openInputStream(data.getData())) { source = BitmapFactory.decodeStream(in, null, o); }
            if (source == null) throw new IOException("not an image");
            int side = Math.min(source.getWidth(), source.getHeight());
            Bitmap square = Bitmap.createBitmap(source, (source.getWidth() - side) / 2, (source.getHeight() - side) / 2, side, side);
            try (OutputStream out = new FileOutputStream(Bottom.picture(this, selected))) {
                Bitmap.createScaledBitmap(square, 128, 128, true).compress(Bitmap.CompressFormat.PNG, 100, out);
            }
            icon("img");
            render();
        } catch (IOException | RuntimeException e) {
            Toast.makeText(this, L("Impossible d'ouvrir l'image", "Could not open the image", "تعذّر فتح الصورة"), Toast.LENGTH_SHORT).show();
        }
    }

    private void text(String s) {
        TextView v = new TextView(this);
        v.setText(s);
        v.setTextSize(17);
        v.setTextColor(Config.COLORS[Config.theme(this)][2]);
        v.setPadding(dp(4), dp(18), dp(4), dp(6));
        page.addView(v);
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        page.addView(r, new LinearLayout.LayoutParams(-1, -2));
        return r;
    }

    private void button(LinearLayout r, String label, Runnable action) {
        TextView v = Config.key(this, label, false);
        v.setTextSize(20);
        v.setOnClickListener(x -> { action.run(); render(); });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(56), 1);
        lp.setMargins(dp(3), dp(3), dp(3), dp(3));
        r.addView(v, lp);
    }

    private int dp(int n) { return Config.dp(this, n); }
}
