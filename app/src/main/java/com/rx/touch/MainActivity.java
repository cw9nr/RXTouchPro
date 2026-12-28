package com.rx.touch;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    private TextView status;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setBackgroundColor(Color.parseColor("#0D1117"));
        r.setPadding(45, 70, 45, 50);

        TextView t = new TextView(this);
        t.setText("RX TOUCH PRO\nMOHAMED WASMI | @cw9nr");
        t.setTextColor(Color.CYAN); t.setTextSize(18f); t.setGravity(Gravity.CENTER);
        r.addView(t);
        status = new TextView(this); status.setTextSize(16f); status.setPadding(0, 30, 0, 20);
        r.addView(status);

        Button b1 = btn("1. Grant Floating Overlay", "#1F2937");
        b1.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this))
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
        });
        r.addView(b1);

        Button b2 = btn("2. LAUNCH PUBG + HUD", "#00E676"); b2.setTextColor(Color.BLACK);
        b2.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) return;
            startService(new Intent(this, OverlayService.class));
            Intent i = getPackageManager().getLaunchIntentForPackage("com.tencent.ig");
            if (i != null) startActivity(i);
        });
        r.addView(b2);

        TextView info = new TextView(this);
        DisplayMetrics dm = getResources().getDisplayMetrics();
        info.setText("Model: " + Build.MODEL + " | Android " + Build.VERSION.RELEASE + " | " + dm.widthPixels + "x" + dm.heightPixels);
        info.setTextColor(Color.GRAY); info.setPadding(0, 40, 0, 0);
        r.addView(info);
        setContentView(r);
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean ok = Settings.canDrawOverlays(this);
        status.setText(ok ? "● Connected (Direct Touch)" : "● Disconnected");
        status.setTextColor(ok ? Color.GREEN : Color.RED);
    }

    private Button btn(String t, String c) {
        Button b = new Button(this); b.setText(t); b.setTextColor(Color.WHITE);
        GradientDrawable g = new GradientDrawable(); g.setColor(Color.parseColor(c)); g.setCornerRadius(20f);
        b.setBackground(g); LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 120);
        lp.setMargins(0, 15, 0, 15); b.setLayoutParams(lp); return b;
    }
}
