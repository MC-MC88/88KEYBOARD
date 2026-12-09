package com.mc88.keyboard;

import android.content.*;
import android.graphics.drawable.*;
import android.inputmethodservice.InputMethodService;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.graphics.BitmapFactory;
import java.io.File;
import android.os.*;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import java.util.*;

public class Keys extends InputMethodService {
    private SharedPreferences p;
    private LinearLayout root;
    private int lang;
    private String mode = "abc";
    private boolean shift;
    private LinearLayout suggestions;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<String> clips = new ArrayList<>();

    private ToneGenerator tone;
    private Cover photo;
    private float tall = 1;
    private final Runnable later = this::suggest;
    private final Runnable repeat = new Runnable() {
        @Override public void run() {
            erase();
            handler.postDelayed(this, 55);
        }
    };

    @Override public View onCreateInputView() {
        p = getSharedPreferences("k", MODE_PRIVATE);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        draw();
        return root;
    }

    @Override public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        mode = "abc";
        File image = new File(getFilesDir(), "photo");
        photo = null;
        if (image.exists()) {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(image.getPath(), o);
            o.inSampleSize = Math.max(1, Math.max(o.outWidth, o.outHeight) / 1200);
            o.inJustDecodeBounds = false;
            android.graphics.Bitmap bitmap = BitmapFactory.decodeFile(image.getPath(), o);
            if (bitmap != null) photo = new Cover(bitmap);
        }
        draw();
    }

    @Override public boolean onEvaluateFullscreenMode() { return false; }

    @Override public void onFinishInputView(boolean finishing) {
        handler.removeCallbacksAndMessages(null);
        super.onFinishInputView(finishing);
    }

    private boolean enabled(int i) { return p.getBoolean("lang_" + Config.CODES[i], true); }

    private void nextLang() {
        for (int n = 1; n <= 4; n++) {
            int i = (lang + n) % 4;
            if (enabled(i)) { lang = i; break; }
        }
    }

    private void draw() {
        handler.removeCallbacksAndMessages(null);
        if (!enabled(lang)) nextLang();
        root.removeAllViews();
        root.setBackgroundColor(Config.COLORS[Config.theme(this)][0]);
        if (photo != null) root.setBackground(photo);
        root.setPadding(dp(3), dp(4), dp(3), dp(8));
        boolean abc = mode.equals("abc");
        suggestions = null;
        tall = 1;
        if (abc && p.getBoolean("suggest", true) && !secret()) {
            suggestions = row(false);
            suggest();
        }
        String accents = Config.ACCENTS[lang];
        boolean separate = p.getBoolean("separate", false);
        if (mode.equals("clip")) {
            readClip();
            if (clips.isEmpty()) key(row(false), "Presse-papiers vide", 1, false, () -> show("abc"));
            for (String s : clips) {
                String label = s.replace('\n', ' ');
                key(row(false), label.length() > 28 ? label.substring(0, 28) + "…" : label, 1, false, () -> type(s));
            }
        } else if (mode.equals("accents")) for (String group : Config.GROUPS[lang].split("\n")) grid(group, 6, false);
        else if (mode.equals("harakat")) grid(Config.HARAKAT, 4, true);
        else if (abc) {
            String rows = Config.letters(this, lang);
            int width = 7;
            for (String line : rows.split("\n")) width = Math.max(width, line.length());
            for (String line : rows.split("\n")) grid(line, width, lang == 3);
            if (separate && !accents.isEmpty()) grid(accents, Math.max(width, 7), false);
        } else for (String line : Config.SYMBOLS[mode.equals("sym0") ? 0 : 1].split("\n")) grid(line, 7, false);

        tall = p.getInt("fk_h", 100) / 100f;
        List<String> order = Bottom.order(p);
        int split = order.indexOf("|");
        for (int part = 0; part < 2; part++) {
            LinearLayout r = row(false);
            for (String id : part == 0 ? order.subList(0, split) : order.subList(split + 1, order.size())) special(r, id, abc, separate, accents);
            if (part == 0 && p.getBoolean("clip", true)) key(r, "Coller", 1, false, () -> show("clip"));
            if (part == 0 && p.getBoolean("gear", true)) key(r, "Réglages", 1, false, () -> startActivity(new Intent(this, Setup.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));
            if (r.getChildCount() == 0) root.removeView(r);
        }
    }

    private void special(LinearLayout r, String id, boolean abc, boolean separate, String accents) {
        float w = Bottom.weight(p, id);
        View v = null;
        if (id.equals("sym")) {
            v = key(r, abc ? "?123" : "ABC", w, false, () -> show(abc ? "sym0" : "abc"));
        } else if (id.equals("acc")) {
            if (lang == 3) v = key(r, "ـَـّ", w, false, () -> show("harakat"));
            else if (!separate && !accents.isEmpty()) v = key(r, "éñ…", w, false, () -> show("accents"));
        } else if (id.equals("shift")) {
            if (lang != 3) v = key(r, shift ? "⬆ MAJ" : "⇧ Maj", w, shift, () -> { shift = !shift; draw(); });
        } else if (id.equals("lang")) {
            v = key(r, "🌐", w, false, () -> { nextLang(); shift = false; show("abc"); });
        } else if (id.equals("space")) {
            Runnable space = () -> { remember(word()); type(" "); };
            v = key(r, Bottom.SPACE[lang], w, false, space);
            instant(v, space);
        } else if (id.equals("dot")) {
            v = key(r, ".", w, false, () -> type("."));
            instant(v, () -> type("."));
        } else if (id.equals("del")) {
            v = key(r, "⌫", w, true, this::erase);
            eraser(v);
        } else if (id.equals("enter")) {
            v = key(r, "⏎", w, true, () -> sendKeyChar('\n'));
        }
        if (v != null) Bottom.decorate(this, (TextView) v, id);
        if (id.equals("sym") && mode.startsWith("sym")) key(r, mode.equals("sym0") ? "1/2" : "2/2", 1, false, () -> show(mode.equals("sym0") ? "sym1" : "sym0"));
    }

    private boolean fast() { return p.getBoolean("fast", false); }

    private void erase() {
        sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
        handler.removeCallbacks(later);
        handler.postDelayed(later, fast() ? 150 : 0);
    }

    private void instant(View v, Runnable action) {
        if (!fast()) return;
        v.setOnTouchListener((x, e) -> {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) {
                x.setAlpha(0.6f);
                feedback();
                action.run();
            } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) x.setAlpha(1);
            return true;
        });
    }

    private void eraser(View v) {
        if (!fast()) {
            v.setOnLongClickListener(x -> {
                handler.post(new Runnable() {
                    @Override public void run() {
                        if (!x.isPressed()) return;
                        erase();
                        handler.postDelayed(this, 120);
                    }
                });
                return true;
            });
            return;
        }
        v.setOnTouchListener((x, e) -> {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) {
                x.setAlpha(0.6f);
                feedback();
                erase();
                handler.postDelayed(repeat, 300);
            } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                x.setAlpha(1);
                handler.removeCallbacks(repeat);
            }
            return true;
        });
    }

    private void grid(String line, int width, boolean rtl) {
        String hidden = p.getString("hidden", "");
        List<String> list = new ArrayList<>();
        line.codePoints().forEach(cp -> {
            String s = new String(Character.toChars(cp));
            if (!hidden.contains(s)) list.add(s);
        });
        for (int i = 0; i < list.size(); i += width) {
            LinearLayout r = row(rtl);
            r.setGravity(Gravity.CENTER_HORIZONTAL);
            r.setWeightSum(width);
            for (String raw : list.subList(i, Math.min(i + width, list.size()))) {
                String s = shift && (mode.equals("abc") || mode.equals("accents")) ? raw.toUpperCase(Locale.ROOT) : raw;
                instant(key(r, mode.equals("harakat") ? "ـ" + s : s, 1, false, () -> type(s)), () -> type(s));
            }
        }
    }

    private boolean secret() {
        EditorInfo e = getCurrentInputEditorInfo();
        if (e == null) return false;
        int v = e.inputType & 0xfff;
        return v == 0x81 || v == 0x91 || v == 0xe1 || v == 0x12;
    }

    private String word() {
        if (getCurrentInputConnection() == null) return "";
        CharSequence t = getCurrentInputConnection().getTextBeforeCursor(30, 0);
        if (t == null) return "";
        String[] parts = t.toString().split("[\\s.,!?؟،]+", -1);
        return parts.length == 0 ? "" : parts[parts.length - 1];
    }

    private void remember(String w) {
        if (secret() || !p.getBoolean("suggest", true) || w.length() < 2 || !w.matches("[\\p{L}\\p{M}']+")) return;
        String key = "learned_" + Config.CODES[lang];
        String old = (" " + p.getString(key, "") + " ").replace(" " + w + " ", " ").trim();
        String all = w + " " + old;
        p.edit().putString(key, all.length() > 2000 ? all.substring(0, all.lastIndexOf(' ', 2000)) : all).apply();
    }

    private void suggest() {
        if (suggestions == null) return;
        suggestions.removeAllViews();
        String w = word();
        String low = w.toLowerCase(Locale.ROOT);
        LinkedHashSet<String> found = new LinkedHashSet<>();
        for (String s : (p.getString("learned_" + Config.CODES[lang], "") + " " + Config.WORDS[lang]).split(" ")) {
            if (found.size() < 3 && !s.isEmpty() && s.toLowerCase(Locale.ROOT).startsWith(low) && !s.equalsIgnoreCase(w)) found.add(s);
        }
        if (found.isEmpty()) found.add(w);
        for (String s : found) key(suggestions, s, 1, false, () -> {
            if (getCurrentInputConnection() == null) return;
            getCurrentInputConnection().deleteSurroundingText(word().length(), 0);
            remember(s);
            type(s + " ");
        });
    }

    private void show(String m) { mode = m; draw(); }

    private void type(String s) {
        if (getCurrentInputConnection() != null) getCurrentInputConnection().commitText(s, 1);
        handler.removeCallbacks(later);
        handler.postDelayed(later, fast() ? 150 : 0);
    }

    private void readClip() {
        ClipData d = getSystemService(ClipboardManager.class).getPrimaryClip();
        if (d == null || d.getItemCount() == 0) return;
        CharSequence t = d.getItemAt(0).coerceToText(this);
        if (t == null || t.length() == 0) return;
        clips.remove(t.toString());
        clips.add(0, t.toString());
        if (clips.size() > 4) clips.remove(4);
    }

    private LinearLayout row(boolean rtl) {
        LinearLayout r = new LinearLayout(this);
        r.setLayoutDirection(rtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        r.setBaselineAligned(false);
        root.addView(r, new LinearLayout.LayoutParams(-1, -2));
        return r;
    }

    private View key(LinearLayout r, String label, float weight, boolean accent, Runnable action) {
        TextView v = Config.key(this, label, accent);
        int scale = p.getInt("scale", 100);
        v.setTextSize((label.codePointCount(0, label.length()) > 2 ? 15 : p.getInt("font", 24)) * Math.min(scale, 110) / 100f);
        v.setOnClickListener(x -> { feedback(); action.run(); });
        if (photo != null) v.getBackground().setAlpha(215);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Math.round(dp((r == suggestions ? 42 : 52) * scale / 100) * tall), weight);
        int gap = dp(p.getInt("gap", 3));
        lp.setMargins(gap, gap, gap, gap);
        r.addView(v, lp);
        return v;
    }

    private void feedback() {
        int s = p.getInt("son", 1);
        if (s == 1) getSystemService(AudioManager.class).playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD, 0.7f);
        if (s == 2) {
            if (tone == null) tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 50);
            tone.startTone(ToneGenerator.TONE_PROP_BEEP, 40);
        }
        if (p.getBoolean("vib", true)) getSystemService(Vibrator.class).vibrate(VibrationEffect.createOneShot(fast() ? 8 : 20, VibrationEffect.DEFAULT_AMPLITUDE));
    }

    private int dp(int n) { return Config.dp(this, n); }
}
