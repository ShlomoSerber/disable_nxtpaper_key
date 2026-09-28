package dev.solodev.disable_nxtpaper_key;

import android.Manifest;
import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Rule that keeps the NXTPAPER key of the TCL 50 Pro NXTPAPER (T803E) disabled.
 *
 * Key chain: tswt driver -> PhoneWindowManager writes TSWT_state (1=ON, 0=OFF)
 * -> SystemUI (NxtpaperComponent) applies the preset tct_nxtpaper_mode_select.
 * Preset 2 = normal theme, so the key changes nothing visible. But SystemUI keeps
 * keyState=true while TSWT_state=1, and when a phone call ends it shows the mode dialog
 * without checking the preset. This class sets TSWT_state back to 0 as soon as it becomes 1,
 * and keeps the preset at 2 and tct_nxtpaper_switch_imm at 1.
 */
public final class Policy {
    private static final String TAG = "DisableNxtpaperKey";

    static final String KEY_STATE = "TSWT_state";
    static final String MODE_SELECT = "tct_nxtpaper_mode_select";
    static final String SWITCH_IMM = "tct_nxtpaper_switch_imm";

    static final int MODE_NORMAL = 2;

    private static final String PREFS = "prefs";
    private static final String PREF_ENABLED = "enabled";
    private static final String PREF_LOG = "log";
    private static final int LOG_LINES = 40;

    private Policy() {}

    static boolean hasPermission(Context c) {
        return c.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS)
                == PackageManager.PERMISSION_GRANTED;
    }

    static boolean isEnabled(Context c) {
        return prefs(c).getBoolean(PREF_ENABLED, true);
    }

    static void setEnabled(Context c, boolean enabled) {
        prefs(c).edit().putBoolean(PREF_ENABLED, enabled).apply();
    }

    static int keyState(Context c) {
        return Settings.Secure.getInt(c.getContentResolver(), KEY_STATE, -1);
    }

    static int modeSelect(Context c) {
        return Settings.Secure.getInt(c.getContentResolver(), MODE_SELECT, -1);
    }

    static int switchImm(Context c) {
        return Settings.Secure.getInt(c.getContentResolver(), SWITCH_IMM, -1);
    }

    /**
     * Applies the rule. Returns a description of what changed, or null if nothing changed.
     */
    static String enforce(Context c, String reason) {
        ContentResolver r = c.getContentResolver();
        StringBuilder changed = new StringBuilder();
        try {
            int key = Settings.Secure.getInt(r, KEY_STATE, -1);
            if (key == 1) {
                Settings.Secure.putInt(r, KEY_STATE, 0);
                changed.append(KEY_STATE).append(" 1→0 ");
            }
            int mode = Settings.Secure.getInt(r, MODE_SELECT, -1);
            if (mode != MODE_NORMAL) {
                Settings.Secure.putInt(r, MODE_SELECT, MODE_NORMAL);
                changed.append(MODE_SELECT).append(' ').append(mode).append("→2 ");
            }
            int imm = Settings.Secure.getInt(r, SWITCH_IMM, -1);
            if (imm != 1) {
                Settings.Secure.putInt(r, SWITCH_IMM, 1);
                changed.append(SWITCH_IMM).append(' ').append(imm).append("→1 ");
            }
        } catch (SecurityException e) {
            Log.w(TAG, "missing WRITE_SECURE_SETTINGS", e);
            log(c, "ERROR: missing WRITE_SECURE_SETTINGS (" + reason + ")");
            return null;
        }
        if (changed.length() == 0) {
            return null;
        }
        String what = changed.toString().trim();
        Log.i(TAG, reason + ": " + what);
        log(c, reason + ": " + what);
        return what;
    }

    static void log(Context c, String line) {
        String ts = new SimpleDateFormat("dd/MM HH:mm:ss", Locale.getDefault()).format(new Date());
        String old = prefs(c).getString(PREF_LOG, "");
        String[] lines = old.isEmpty() ? new String[0] : old.split("\n");
        StringBuilder sb = new StringBuilder(ts).append("  ").append(line);
        int keep = Math.min(lines.length, LOG_LINES - 1);
        for (int i = 0; i < keep; i++) {
            sb.append('\n').append(lines[i]);
        }
        prefs(c).edit().putString(PREF_LOG, sb.toString()).apply();
    }

    static String readLog(Context c) {
        return prefs(c).getString(PREF_LOG, "");
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
