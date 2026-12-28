package com.rx.touch.ui;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.*;

public class RecognitionEditor {
    private final Context context;
    private final WindowManager wm;
    private final SharedPreferences prefs;
    private final Map<String, View> zoneViews = new HashMap<>();
    private LinearLayout controlBar;
    private View selectedView;
    private static final String[] ZONES = {"Weapon1", "Weapon2", "Scope", "Aiming", "FireBtn1", "Crouch", "Prone"};

    public RecognitionEditor(Context c) {
        this.context = c;
        this.wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE);
        this.prefs = c.getSharedPreferences("rx_vision_zones", Context.MODE_PRIVATE);
    }

    public void show() {
        if (controlBar != null) return;
        for (int i = 0; i < ZONES.length; i++) {
            boolean isWep = ZONES[i].startsWith("Weapon");
            addZoneBox(ZONES[i], 140 + (i * 75), 180 + (i * 35), isWep ? 220 : 110, isWep ? 90 : 110);
        }
        controlBar = new LinearLayout(context);
        controlBar.setOrientation(LinearLayout.HORIZONTAL);
        controlBar.setBackgroundColor(Color.parseColor("#E61E3A8A"));
        controlBar.setPadding(12, 8, 12, 8);
        controlBar.addView(makeBtn("◄", v -> nudge(-2, 0, 0)));
        controlBar.addView(makeBtn("▲", v -> nudge(0, -2, 0)));
        controlBar.addView(makeBtn("▼", v -> nudge(0, 2, 0)));
        controlBar.addView(makeBtn("►", v -> nudge(2, 0, 0)));
        controlBar.addView(makeBtn("+", v -> nudge(0, 0, 10)));
        controlBar.addView(makeBtn("-", v -> nudge(0, 0, -10)));
        controlBar.addView(makeBtn("SAVE", v -> { saveAllZones(); hide(); }));
        controlBar.addView(makeBtn("X", v -> hide()));
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(-2, -2,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL; p.y = 110;
        wm.addView(controlBar, p);
    }
    private Button makeBtn(String t, View.OnClickListener l) {
        Button b = new Button(context); b.setText(t); b.setTextColor(Color.WHITE); b.setTextSize(12f);
        b.setBackgroundColor(Color.TRANSPARENT); b.setPadding(14, 4, 14, 4); b.setOnClickListener(l); return b;
    }

    private void nudge(int dx, int dy, int dSize) {
        if (selectedView == null) return;
        WindowManager.LayoutParams lp = (WindowManager.LayoutParams) selectedView.getLayoutParams();
        lp.x += dx; lp.y += dy;
        if (dSize != 0 && lp.width + dSize > 40) { lp.width += dSize; lp.height += dSize; }
        wm.updateViewLayout(selectedView, lp);
    }

    private void addZoneBox(final String name, int defX, int defY, int defW, int defH) {
        final TextView tv = new TextView(context); tv.setText(name); tv.setTextColor(Color.WHITE); tv.setTextSize(11f); tv.setGravity(Gravity.CENTER);
        GradientDrawable gd = new GradientDrawable(); gd.setColor(Color.parseColor("#441E3A8A")); gd.setStroke(3, Color.parseColor("#00E5FF"));
        if (!name.startsWith("Weapon")) gd.setShape(GradientDrawable.OVAL);
        tv.setBackground(gd);
        final WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                prefs.getInt(name + "_w", defW), prefs.getInt(name + "_h", defH),
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START; lp.x = prefs.getInt(name + "_x", defX); lp.y = prefs.getInt(name + "_y", defY);
        tv.setOnTouchListener(new View.OnTouchListener() {
            int ix, iy; float tx, ty;
            public boolean onTouch(View v, MotionEvent e) {
                selectedView = tv;
                if (e.getAction() == MotionEvent.ACTION_DOWN) { ix = lp.x; iy = lp.y; tx = e.getRawX(); ty = e.getRawY(); return true; }
                if (e.getAction() == MotionEvent.ACTION_MOVE) { lp.x = ix + (int)(e.getRawX() - tx); lp.y = iy + (int)(e.getRawY() - ty); wm.updateViewLayout(tv, lp); return true; }
                return false;
            }
        });
        zoneViews.put(name, tv); if (selectedView == null) selectedView = tv; wm.addView(tv, lp);
    }

    private void saveAllZones() {
        SharedPreferences.Editor ed = prefs.edit();
        for (Map.Entry<String, View> entry : zoneViews.entrySet()) {
            WindowManager.LayoutParams lp = (WindowManager.LayoutParams) entry.getValue().getLayoutParams();
            ed.putInt(entry.getKey() + "_x", lp.x); ed.putInt(entry.getKey() + "_y", lp.y);
            ed.putInt(entry.getKey() + "_w", lp.width); ed.putInt(entry.getKey() + "_h", lp.height);
        }
        ed.apply();
    }

    public void hide() {
        for (View v : zoneViews.values()) wm.removeView(v);
        zoneViews.clear();
        if (controlBar != null) { wm.removeView(controlBar); controlBar = null; }
    }
}
