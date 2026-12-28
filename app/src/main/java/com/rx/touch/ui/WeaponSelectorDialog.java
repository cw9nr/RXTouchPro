package com.rx.touch.ui;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import com.rx.touch.vision.WeaponDatabase;
import java.util.*;

public class WeaponSelectorDialog {
    private final Context context;
    private final WindowManager wm;
    private final WeaponDatabase db;
    private View dialog;

    public WeaponSelectorDialog(Context c) {
        this.context = c;
        this.wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE);
        this.db = new WeaponDatabase(c);
    }

    public void toggle() {
        if (dialog != null) { wm.removeView(dialog); dialog = null; return; }
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(30, 25, 30, 25);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#F20D1117")); bg.setCornerRadius(25f);
        root.setBackground(bg);

        ScrollView sv = new ScrollView(context);
        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        for (Map.Entry<String, List<String>> e : WeaponDatabase.ALL.entrySet()) {
            TextView h = new TextView(context); h.setText(e.getKey()); h.setTextColor(Color.CYAN);
            list.addView(h);
            for (String w : e.getValue()) {
                CheckBox cb = new CheckBox(context); cb.setText(w); cb.setTextColor(Color.WHITE);
                cb.setChecked(db.isAllowed(w));
                cb.setOnCheckedChangeListener((b, chk) -> db.setAllowed(w, chk));
                list.addView(cb);
            }
        }
        sv.addView(list);
        root.addView(sv, new LinearLayout.LayoutParams(-1, 500));
        Button done = new Button(context); done.setText("DONE"); done.setOnClickListener(v -> toggle());
        root.addView(done);
        dialog = root;
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(750, -2,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.CENTER;
        wm.addView(dialog, p);
    }
}
