package com.rx.touch.ui;

import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;

public class SettingsPanel {
    private final Context context;
    private final WindowManager wm;
    private final SharedPreferences prefs;
    private View panelView;
    private static final String[] SCOPES = {"Hippie", "1X", "2X", "3X", "4X", "6X", "8X"};
    private static final int[] DEF_SENS = {100, 50, 30, 22, 14, 12, 10};

    public SettingsPanel(Context context) {
        this.context = context;
        this.wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        this.prefs = context.getSharedPreferences("rx_global_settings", Context.MODE_PRIVATE);
    }
    public void toggle() {
        if (panelView != null) { wm.removeView(panelView); panelView = null; return; }
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(35, 25, 35, 25);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#F21E3A8A"));
        bg.setCornerRadius(25f);
        root.setBackground(bg);

        ScrollView sv = new ScrollView(context);
        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        addSlider(list, "Scatter Radius", "scatter_px", 6, 20);
        addSlider(list, "AI Threshold %", "ai_thresh", 68, 100);
        for (int i = 0; i < SCOPES.length; i++)
            addSlider(list, "Scope " + SCOPES[i], "sens_" + SCOPES[i], DEF_SENS[i], 150);

        sv.addView(list);
        root.addView(sv, new LinearLayout.LayoutParams(-1, 500));
        Button b = new Button(context); b.setText("DONE");
        b.setOnClickListener(v -> toggle());
        root.addView(b);

        panelView = root;
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                800, -2, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.CENTER;
        wm.addView(panelView, lp);
    }

    private void addSlider(LinearLayout p, String lbl, String k, int def, int max) {
        TextView tv = new TextView(context);
        int c = prefs.getInt(k, def);
        tv.setText(lbl + ": " + c); tv.setTextColor(Color.WHITE);
        p.addView(tv);
        SeekBar sb = new SeekBar(context); sb.setMax(max); sb.setProgress(c);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int v, boolean u) {
                if (u) { prefs.edit().putInt(k, v).apply(); tv.setText(lbl + ": " + v); }
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        p.addView(sb);
    }
}
