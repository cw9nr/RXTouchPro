package com.rx.touch.ui;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;

public class HudOverlayManager {
    private final Context context;
    private final WindowManager wm;
    private final SharedPreferences prefs;
    private LinearLayout hudBox;
    private View editor;
    private TextView sPost, sWep, sScp, sAcc, sVal, dlgTxt;
    private SeekBar dlgSb;
    private String posture = "Stand", weapon = "M416", scope = "1x", acc = "Comp";
    private int val = 12;

    public HudOverlayManager(Context c) {
        this.context = c;
        this.wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE);
        this.prefs = c.getSharedPreferences("rx_hud", Context.MODE_PRIVATE);
        val = prefs.getInt(posture + "_" + weapon + "_" + scope, 12);
    }

    public void showHud() {
        if (hudBox != null) return;
        hudBox = new LinearLayout(context);
        hudBox.setOrientation(LinearLayout.HORIZONTAL);
        hudBox.setPadding(14, 8, 14, 8);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#CC1E3A8A")); bg.setCornerRadius(16f);
        hudBox.setBackground(bg);

        sPost = slot(posture); sWep = slot(weapon); sScp = slot(scope); sAcc = slot(acc); sVal = slot(fmt(val));
        hudBox.addView(sPost); hudBox.addView(sWep); hudBox.addView(sScp); hudBox.addView(sAcc); hudBox.addView(sVal);

        sPost.setOnClickListener(v -> {
            posture = posture.equals("Stand") ? "Crouch" : posture.equals("Crouch") ? "Prone" : "Stand";
            val = prefs.getInt(posture + "_" + weapon + "_" + scope, 12); refresh();
        });

        final GestureDetector gd = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            public boolean onDoubleTap(MotionEvent e) { toggleEditor(); return true; }
        });
        sVal.setOnTouchListener((v, e) -> { gd.onTouchEvent(e); return true; });

        WindowManager.LayoutParams p = new WindowManager.LayoutParams(-2, -2,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START; p.x = 50; p.y = 170;
        wm.addView(hudBox, p);
    }
    private TextView slot(String t) { TextView tv = new TextView(context); tv.setText(t); tv.setTextColor(Color.WHITE); tv.setPadding(12, 4, 12, 4); return tv; }
    private String fmt(int v) { return (v > 0 ? "+" : "") + v; }
    private void refresh() { sPost.setText(posture); sVal.setText(fmt(val)); if (dlgTxt != null) dlgTxt.setText(posture + " | " + fmt(val)); }
    private void save() { prefs.edit().putInt(posture + "_" + weapon + "_" + scope, val).apply(); refresh(); }

    private void toggleEditor() {
        if (editor != null) { wm.removeView(editor); editor = null; return; }
        LinearLayout p = new LinearLayout(context); p.setOrientation(LinearLayout.VERTICAL); p.setPadding(30, 25, 30, 25);
        GradientDrawable bg = new GradientDrawable(); bg.setColor(Color.parseColor("#F00D1117")); bg.setCornerRadius(25f); p.setBackground(bg);
        dlgTxt = new TextView(context); dlgTxt.setTextColor(Color.CYAN); p.addView(dlgTxt);

        LinearLayout row = new LinearLayout(context); row.setOrientation(LinearLayout.HORIZONTAL);
        Button m = new Button(context); m.setText("-"); m.setOnClickListener(v -> { if (val > -50) { val--; dlgSb.setProgress(val + 50); save(); } });
        dlgSb = new SeekBar(context); dlgSb.setMax(100); dlgSb.setProgress(val + 50);
        dlgSb.setLayoutParams(new LinearLayout.LayoutParams(380, -2));
        dlgSb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int pr, boolean u) { if (u) { val = pr - 50; save(); } }
            public void onStartTrackingTouch(SeekBar s) {} public void onStopTrackingTouch(SeekBar s) {}
        });
        Button pl = new Button(context); pl.setText("+"); pl.setOnClickListener(v -> { if (val < 50) { val++; dlgSb.setProgress(val + 50); save(); } });
        row.addView(m); row.addView(dlgSb); row.addView(pl); p.addView(row);

        Button cl = new Button(context); cl.setText("DONE"); cl.setOnClickListener(v -> toggleEditor()); p.addView(cl);
        refresh(); editor = p;
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(-2, -2,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.CENTER; wm.addView(editor, lp);
    }
}
