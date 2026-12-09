package com.mc88.keyboard;

import android.content.*;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.text.*;
import android.text.style.ImageSpan;
import android.widget.TextView;
import java.io.File;
import java.util.*;

final class Bottom {
    static final String[] IDS = {"sym", "acc", "shift", "lang", "space", "dot", "del", "enter"};
    static final String[] SPACE = {"Espace", "Space", "Espacio", "مسافة"};
    static final String DEFAULT = "sym,acc,|,shift,lang,space,dot,del,enter";
    private static final float[] WEIGHTS = {1, 1, 1.8f, 1.1f, 2.8f, 0.9f, 1.4f, 1.4f};

    static List<String> order(SharedPreferences p) {
        List<String> list = new ArrayList<>(Arrays.asList(p.getString("fk_order", DEFAULT).split(",")));
        boolean valid = list.size() == IDS.length + 1 && list.contains("|") && list.containsAll(Arrays.asList(IDS));
        return valid ? list : new ArrayList<>(Arrays.asList(DEFAULT.split(",")));
    }

    static float weight(SharedPreferences p, String id) {
        return WEIGHTS[Arrays.asList(IDS).indexOf(id)] * p.getInt("fk_w_" + id, 100) / 100f;
    }

    static File picture(Context c, String id) { return new File(c.getFilesDir(), "icon_" + id); }

    static void decorate(Context c, TextView v, String id) {
        String icon = Config.prefs(c).getString("fk_i_" + id, "");
        v.setContentDescription(v.getText());
        if (icon.equals("img")) {
            android.graphics.Bitmap b = BitmapFactory.decodeFile(picture(c, id).getPath());
            if (b == null) return;
            BitmapDrawable d = new BitmapDrawable(c.getResources(), b);
            int size = Config.dp(c, 30);
            d.setBounds(0, 0, size, size);
            SpannableString s = new SpannableString(" ");
            s.setSpan(new ImageSpan(d), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            v.setText(s);
        } else if (!icon.isEmpty()) {
            v.setText(icon);
            v.setTextSize(24);
        }
    }
}
