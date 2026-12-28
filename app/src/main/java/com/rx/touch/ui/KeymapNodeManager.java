package com.rx.touch.ui;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.TextView;
import java.util.*;

public class KeymapNodeManager {
    private final Context context;
    private final WindowManager wm;
    private final List<View> nodes = new ArrayList<>();
    private final Random random = new Random();
    private boolean isEdit = false;
    private int scatter = 6;

    public KeymapNodeManager(Context c) {
        this.context = c;
        this.wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE);
    }

    public void setScatterRadius(int r) { this.scatter = r; }
    public void setEditMode(boolean e) { this.isEdit = e; }

    public void addTouchNode() {
        int idx = nodes.size() + 1;
        TextView tv = new TextView(context);
        tv.setText(String.valueOf(idx)); tv.setTextColor(Color.WHITE); tv.setGravity(Gravity.CENTER);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL); g.setColor(Color.parseColor("#551E3A8A")); g.setStroke(3, Color.GREEN);
        tv.setBackground(g);

        final WindowManager.LayoutParams p = new WindowManager.LayoutParams(110, 110,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START; p.x = 300 + idx * 40; p.y = 300;
        tv.setOnTouchListener(new View.OnTouchListener() {
            int ix, iy; float tx, ty;
            public boolean onTouch(View v, MotionEvent e) {
                if (!isEdit) return false;
                if (e.getAction() == MotionEvent.ACTION_DOWN) { ix = p.x; iy = p.y; tx = e.getRawX(); ty = e.getRawY(); return true; }
                if (e.getAction() == MotionEvent.ACTION_MOVE) { p.x = ix + (int)(e.getRawX() - tx); p.y = iy + (int)(e.getRawY() - ty); wm.updateViewLayout(tv, p); return true; }
                return false;
            }
        });
        nodes.add(tv); wm.addView(tv, p);
    }

    public void clearAll() { for (View v : nodes) wm.removeView(v); nodes.clear(); }
}
