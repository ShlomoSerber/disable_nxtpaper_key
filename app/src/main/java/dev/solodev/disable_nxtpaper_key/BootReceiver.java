package dev.solodev.disable_nxtpaper_key;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Starts the service when the phone boots and when the app is updated. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            Policy.log(context, "startup: " + action);
            GuardService.start(context);
        }
    }
}
