package com.rx.touch.vision;

import android.content.*;
import java.util.*;

public class WeaponDatabase {
    private final SharedPreferences prefs;
    public static final Map<String, List<String>> ALL = new LinkedHashMap<>();
    static {
        ALL.put("DMR (سنجل)", Arrays.asList("Mini14", "SKS", "SLR", "QBU", "MK12", "MK14"));
        ALL.put("AR (بنادق)", Arrays.asList("M16A4", "MK47", "M416", "AKM", "M762", "SCAR-L", "AUG"));
        ALL.put("SMG & LMG", Arrays.asList("UMP45", "Vector", "UZI", "DP-28", "M249"));
    }
    public WeaponDatabase(Context c) {
        prefs = c.getSharedPreferences("rx_guns", Context.MODE_PRIVATE);
        if (!prefs.contains("init")) {
            SharedPreferences.Editor e = prefs.edit().putBoolean("init", true);
            for (String g : Arrays.asList("Mini14", "SKS", "SLR", "QBU", "MK12", "M16A4", "MK47")) e.putBoolean(g, true);
            e.apply();
        }
    }
    public boolean isAllowed(String w) { return prefs.getBoolean(w, false); }
    public void setAllowed(String w, boolean v) { prefs.edit().putBoolean(w, v).apply(); }
}
