package dev.solodev.disable_nxtpaper_key;

import android.Manifest;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String GRANT_CMD =
            "adb shell pm grant dev.solodev.disable_nxtpaper_key android.permission.WRITE_SECURE_SETTINGS";

    private TextView status;
    private TextView values;
    private TextView log;
    private Switch enabled;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        status = findViewById(R.id.status);
        values = findViewById(R.id.values);
        log = findViewById(R.id.log);
        enabled = findViewById(R.id.enabled);
        TextView grant = findViewById(R.id.grant_cmd);
        grant.setText(GRANT_CMD);

        enabled.setChecked(Policy.isEnabled(this));
        enabled.setOnCheckedChangeListener((b, on) -> {
            Policy.setEnabled(this, on);
            if (on) {
                GuardService.start(this);
            } else {
                GuardService.stop(this);
            }
            values.postDelayed(this::refresh, 300);
        });

        Button closeModal = findViewById(R.id.close_modal);
        closeModal.setOnClickListener(v -> {
            String what = Policy.enforce(this, "manual button");
            Toast.makeText(this, what == null ? getString(R.string.toast_nothing_to_fix) : what,
                    Toast.LENGTH_SHORT).show();
            refresh();
        });

        Button copy = findViewById(R.id.copy_cmd);
        copy.setOnClickListener(v -> {
            ClipboardManager cm = getSystemService(ClipboardManager.class);
            cm.setPrimaryClip(ClipData.newPlainText("pm grant", GRANT_CMD));
            Toast.makeText(this, R.string.toast_command_copied, Toast.LENGTH_SHORT).show();
        });

        Button battery = findViewById(R.id.battery);
        battery.setOnClickListener(v -> {
            Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            i.setData(Uri.parse("package:" + getPackageName()));
            startActivity(i);
        });

        Button refreshBtn = findViewById(R.id.refresh);
        refreshBtn.setOnClickListener(v -> refresh());

        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    private final Runnable periodicRefresh = new Runnable() {
        @Override
        public void run() {
            refresh();
            values.postDelayed(this, 2000);
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        GuardService.start(this);
        values.removeCallbacks(periodicRefresh);
        values.post(periodicRefresh);
    }

    @Override
    protected void onPause() {
        values.removeCallbacks(periodicRefresh);
        super.onPause();
    }

    private void refresh() {
        boolean perm = Policy.hasPermission(this);
        boolean on = Policy.isEnabled(this);
        PowerManager pm = getSystemService(PowerManager.class);
        boolean battOk = pm.isIgnoringBatteryOptimizations(getPackageName());

        String s = getString(R.string.status_permission, getString(
                        perm ? R.string.status_permission_ok : R.string.status_permission_missing)) + '\n'
                + getString(R.string.status_protection, getString(
                        on ? R.string.status_enabled : R.string.status_disabled)) + '\n'
                + getString(R.string.status_service, getString(
                        GuardService.running ? R.string.status_running : R.string.status_stopped)) + '\n'
                + getString(R.string.status_battery, getString(
                        battOk ? R.string.status_battery_yes : R.string.status_battery_no));
        status.setText(s);

        int key = Policy.keyState(this);
        int mode = Policy.modeSelect(this);
        int imm = Policy.switchImm(this);
        values.setText(getString(R.string.values_format, key, mode, imm));
        log.setText(Policy.readLog(this));
    }
}
