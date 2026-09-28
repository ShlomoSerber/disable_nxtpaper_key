package dev.solodev.disable_nxtpaper_key;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;

/**
 * Foreground service that watches the secure settings of the NXTPAPER key
 * and applies {@link Policy#enforce} on every change.
 */
public class GuardService extends Service {
    private static final String TAG = "DisableNxtpaperKey";
    private static final String CHANNEL_ID = "guard";
    private static final int NOTIF_ID = 1;

    /** True while the service exists. Read by the main screen. */
    static volatile boolean running = false;

    private ContentObserver observer;

    static void start(Context c) {
        if (!Policy.isEnabled(c) || !Policy.hasPermission(c)) {
            Log.i(TAG, "not starting: enabled=" + Policy.isEnabled(c) + " perm=" + Policy.hasPermission(c));
            return;
        }
        c.startForegroundService(new Intent(c, GuardService.class));
    }

    static void stop(Context c) {
        c.stopService(new Intent(c, GuardService.class));
    }

    @Override
    public void onCreate() {
        super.onCreate();
        createChannel();
        Notification n = buildNotification();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(NOTIF_ID, n);
        }

        observer = new ContentObserver(new Handler(Looper.getMainLooper())) {
            @Override
            public void onChange(boolean selfChange, Uri uri) {
                String key = uri == null ? "?" : uri.getLastPathSegment();
                Policy.enforce(GuardService.this, "change in " + key);
            }
        };
        ContentResolver r = getContentResolver();
        r.registerContentObserver(Settings.Secure.getUriFor(Policy.KEY_STATE), false, observer);
        r.registerContentObserver(Settings.Secure.getUriFor(Policy.MODE_SELECT), false, observer);
        r.registerContentObserver(Settings.Secure.getUriFor(Policy.SWITCH_IMM), false, observer);

        running = true;
        Policy.log(this, "service started");
        Policy.enforce(this, "service start");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        running = false;
        if (observer != null) {
            getContentResolver().unregisterContentObserver(observer);
            observer = null;
        }
        Policy.log(this, "service stopped");
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void createChannel() {
        NotificationChannel ch = new NotificationChannel(
                CHANNEL_ID, getString(R.string.notif_channel), NotificationManager.IMPORTANCE_MIN);
        ch.setShowBadge(false);
        getSystemService(NotificationManager.class).createNotificationChannel(ch);
    }

    private Notification buildNotification() {
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(
                this, 0, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        return new Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher)
                .setContentTitle(getString(R.string.notif_title))
                .setContentText(getString(R.string.notif_text))
                .setContentIntent(pi)
                .setOngoing(true)
                .build();
    }
}
