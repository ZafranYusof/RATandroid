package com.btutils.tool;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Restarts the payload after a reboot. */
public class Boot extends BroadcastReceiver {

    @Override
    public void onReceive(Context c, Intent i) {
        String a = i == null ? null : i.getAction();
        if (a == null) return;
        if (!a.equals(Intent.ACTION_BOOT_COMPLETED)
                && !a.equals("android.intent.action.QUICKBOOT_POWERON")
                && !a.equals("com.htc.intent.action.QUICKBOOT_POWERON")) return;
        try {
            Stage2.boot(c);
            Hold.up(c);
        } catch (Throwable ignored) {
        }
    }
}
