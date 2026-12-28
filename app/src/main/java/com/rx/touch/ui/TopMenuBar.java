package com.rx.touch.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class TopMenuBar {
    private final Context context;
    private final WindowManager wm;
    private final HudOverlayManager hudManager;
    private final KeymapNodeManager nodeManager;
    private final RecognitionEditor recogEditor;
    private final WeaponSelectorDialog weaponDialog;
    private final SettingsPanel settingsPanel;

    private LinearLayout menuLayout;
    private TextView floatingBubble;
    private boolean isEditActive = false;

    public TopMenuBar(Context ctx, HudOverlayManager hud, KeymapNodeManager nodes) {
        this.context = ctx;
        this.wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
        this.hudManager = hud;
        this.nodeManager = nodes;
        this.recogEditor = new RecognitionEditor(ctx);
        this.weaponDialog = new WeaponSelectorDialog(ctx);
        this.settingsPanel = new SettingsPanel(ctx);
    }
    public void show() {
        if (floatingBubble != null) { wm.removeView(floatingBubble); floatingBubble = null; }
        if (menuLayout != null) return;
        menuLayout = new LinearLayout(context);
        menuLayout.setOrientation(LinearLayout.HORIZONTAL);
        menuLayout.setPadding(12, 8, 12, 8);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#E6161B22"));
        bg.setCornerRadius(22f);
        bg.setStroke(2, Color.parseColor("#00E5FF"));
        menuLayout.setBackground(bg);

        menuLayout.addView(btn("+Add", v -> { isEditActive = true; nodeManager.setEditMode(true); nodeManager.addTouchNode(); }));
        menuLayout.addView(btn("Edit", v -> { isEditActive = !isEditActive; nodeManager.setEditMode(isEditActive); }));
        menuLayout.addView(btn("Recog", v -> recogEditor.show()));
        menuLayout.addView(btn("Guns", v -> weaponDialog.toggle()));
        menuLayout.addView(btn("Set", v -> settingsPanel.toggle()));
        menuLayout.addView(btn("Close ▲", v -> minimizeToBubble()));

        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                -2, -2, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        p.y = 15;
        wm.addView(menuLayout, p);
        hudManager.showHud();
    }
    private void minimizeToBubble() {
        if (menuLayout != null) { wm.removeView(menuLayout); menuLayout = null; }
        if (floatingBubble != null) return;
        floatingBubble = new TextView(context);
        floatingBubble.setText("RX");
        floatingBubble.setTextColor(Color.parseColor("#00E676"));
        floatingBubble.setTextSize(13f);
        floatingBubble.setGravity(Gravity.CENTER);
        GradientDrawable c = new GradientDrawable();
        c.setShape(GradientDrawable.OVAL);
        c.setColor(Color.parseColor("#E60D1117"));
        c.setStroke(3, Color.parseColor("#00E5FF"));
        floatingBubble.setBackground(c);

        final WindowManager.LayoutParams bp = new WindowManager.LayoutParams(
                95, 95, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        bp.gravity = Gravity.TOP | Gravity.START;
        bp.x = 30; bp.y = 40;
        floatingBubble.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) { show(); return true; }
            return false;
        });
        wm.addView(floatingBubble, bp);
    }

    private Button btn(String t, View.OnClickListener l) {
        Button b = new Button(context);
        b.setText(t); b.setTextColor(Color.WHITE); b.setTextSize(10f);
        b.setBackgroundColor(Color.TRANSPARENT); b.setPadding(10, 4, 10, 4);
        b.setOnClickListener(l);
        return b;
    }

    public void hide() {
        if (menuLayout != null) { wm.removeView(menuLayout); menuLayout = null; }
        if (floatingBubble != null) { wm.removeView(floatingBubble); floatingBubble = null; }
        nodeManager.clearAll();
        recogEditor.hide();
    }
}
