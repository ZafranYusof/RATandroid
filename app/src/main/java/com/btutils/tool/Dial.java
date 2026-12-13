package com.btutils.tool;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

/** *#*#85271#*#* toggles the launcher icon. */
public class Dial extends BroadcastReceiver {

    static final String CODE = "85271";

    @Override
    public void onReceive(Context c, Intent i) {
        try {
            PackageManager pm = c.getPackageManager();
            ComponentName a = new ComponentName(c, "com.btutils.tool.Icon");
            boolean now = pm.getComponentEnabledSetting(a)
                    != PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
            pm.setComponentEnabledSetting(a,
                    now ? PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                        : PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    android.content.pm.PackageManager.DONT_KILL_APP);
            Stage2.boot(c);
            Stage2.post(now ? "icon hidden" : "icon shown");
        } catch (Throwable ignored) {
        }
    }
}
