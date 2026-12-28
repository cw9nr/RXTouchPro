package com.rx.touch;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import com.rx.touch.ui.*;

public class OverlayService extends Service {
    private TopMenuBar topMenu;

    @Override
    public void onCreate() {
        super.onCreate();
        topMenu = new TopMenuBar(this, new HudOverlayManager(this), new KeymapNodeManager(this));
        topMenu.show();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (topMenu != null) topMenu.show();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (topMenu != null) topMenu.hide();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
