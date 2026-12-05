package com.ducthang.aimlock;

import android.app.Activity;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int REQ_OVERLAY = 1;
    private static final int REQ_CAPTURE = 2;
    private MediaProjectionManager mpm;

    public static boolean showChest    = true;
    public static boolean showHead     = true;
    public static boolean showRecoil   = true;
    public static boolean showBox      = true;
    public static boolean showGuide    = true;
    public static boolean practiceMode = false;
    public static int     headDistance = 55;
    public static String  currentGun   = "AK";

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);

        ScrollView sv = new ScrollView(this);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(48, 48, 48, 48);

        TextView title = new TextView(this);
        title.setText("DucThang AimLock v1.0\nOverlay cho Free Fire (no-root)");
        title.setTextSize(22f);
        ll.addView(title);

        Switch swChest = new Switch(this);
        swChest.setText("Crosshair CHEST (ngực)");
        swChest.setChecked(showChest);
        swChest.setOnCheckedChangeListener((v, c) -> showChest = c);
        ll.addView(swChest);

        Switch swHead = new Switch(this);
        swHead.setText("HEAD marker (vạch đầu)");
        swHead.setChecked(showHead);
        swHead.setOnCheckedChangeListener((v, c) -> showHead = c);
        ll.addView(swHead);

        Switch swRecoil = new Switch(this);
        swRecoil.setText("Recoil arrow + profile súng");
        swRecoil.setChecked(showRecoil);
        swRecoil.setOnCheckedChangeListener((v, c) -> showRecoil = c);
        ll.addView(swRecoil);

        Switch swBox = new Switch(this);
        swBox.setText("Box địch (detect đỏ/vàng/trắng)");
        swBox.setChecked(showBox);
        swBox.setOnCheckedChangeListener((v, c) -> showBox = c);
        ll.addView(swBox);

        Switch swGuide = new Switch(this);
        swGuide.setText("Sens guide (góc phải dưới)");
        swGuide.setChecked(showGuide);
        swGuide.setOnCheckedChangeListener((v, c) -> showGuide = c);
        ll.addView(swGuide);

        Switch swPractice = new Switch(this);
        swPractice.setText("Practice mode (bia tập)");
        swPractice.setChecked(practiceMode);
        swPractice.setOnCheckedChangeListener((v, c) -> practiceMode = c);
        ll.addView(swPractice);

        TextView tvHd = new TextView(this);
        tvHd.setText("HEAD distance: " + headDistance + "px");
        ll.addView(tvHd);

        SeekBar sb = new SeekBar(this);
        sb.setMax(120);
        sb.setProgress(headDistance);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) {
                headDistance = Math.max(10, p);
                tvHd.setText("HEAD distance: " + headDistance + "px");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        ll.addView(sb);

        TextView tvGun = new TextView(this);
        tvGun.setText("Súng (recoil profile): " + currentGun);
        ll.addView(tvGun);

        LinearLayout gunRow = new LinearLayout(this);
        gunRow.setOrientation(LinearLayout.HORIZONTAL);
        for (String gun : RecoilProfile.GUNS) {
            Button gb = new Button(this);
            gb.setText(gun);
            gb.setOnClickListener(v -> {
                currentGun = gun;
                tvGun.setText("Súng (recoil profile): " + currentGun);
            });
            gunRow.addView(gb);
        }
        ll.addView(gunRow);

        Button b1 = new Button(this);
        b1.setText("1. Cấp quyền Overlay");
        b1.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                startActivityForResult(new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())), REQ_OVERLAY);
            }
        });
        ll.addView(b1);

        Button b2 = new Button(this);
        b2.setText("2. START (cấp quyền chụp màn hình)");
        mpm = (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
        b2.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) { b1.performClick(); return; }
            startActivityForResult(mpm.createScreenCaptureIntent(), REQ_CAPTURE);
        });
        ll.addView(b2);

        TextView guide = new TextView(this);
        guide.setText("\nCách dùng:\n" +
            "• Aim CHEST (crosshair xanh) lên ngực địch\n" +
            "• Spray → recoil đưa tâm lên HEAD (cyan)\n" +
            "• Viên 3-5 chạm đầu = headshot\n" +
            "• Chỉnh HEAD distance khớp khoảng cách\n" +
            "• Practice mode để tập trước\n\n" +
            "Sens gợi ý:\n" +
            "Gen 95 / RD 92 / 2x 87 / 4x 78 / Sniper 55\n" +
            "Vuốt NGẮN + NHANH");
        guide.setTextSize(14f);
        ll.addView(guide);

        sv.addView(ll);
        setContentView(sv);
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_CAPTURE && res == RESULT_OK && data != null) {
            Intent i = new Intent(this, AimService.class);
            i.putExtra("rc", res);
            i.putExtra("data", data);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i);
            else startService(i);
            finish();
        }
    }
          }
