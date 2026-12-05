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
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int REQ_OVERLAY = 1;
    private static final int REQ_CAPTURE = 2;
    private MediaProjectionManager mpm;

    // Cấu hình toàn cục
    public static boolean showChest    = true;
    public static boolean showRecoil   = true;
    public static boolean showBox      = true;
    public static boolean practiceMode = false;
    public static int     circleRadius = 180; // Bán kính vòng tròn 360
    public static String  currentGun   = "AK";

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);

        ScrollView sv = new ScrollView(this);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(48, 48, 48, 48);

        TextView title = new TextView(this);
        title.setText("DucThang AimLock v2.0\nOverlay Free Fire (no-root)");
        title.setTextSize(22f);
        ll.addView(title);

        // ================= PHẦN TỐI ƯU HỆ THỐNG =================
        TextView tvOpt = new TextView(this);
        tvOpt.setText("\n--- TỐI ƯU HÓA HỆ THỐNG ---");
        tvOpt.setTextSize(18f);
        tvOpt.setTextColor(0xFF00FF00); // Màu xanh lá
        ll.addView(tvOpt);

        Button btnClearRam = new Button(this);
        btnClearRam.setText("Dọn RAM & Tắt App Ngầm");
        btnClearRam.setOnClickListener(v -> {
            Optimizer.clearRam(this);
            Toast.makeText(this, "Đã dọn RAM, giảm lag!", Toast.LENGTH_SHORT).show();
        });
        ll.addView(btnClearRam);

        Button btnClearCache = new Button(this);
        btnClearCache.setText("Xóa Cache Rác");
        btnClearCache.setOnClickListener(v -> {
            Optimizer.clearCache(this);
            Toast.makeText(this, "Đã xóa cache hệ thống!", Toast.LENGTH_SHORT).show();
        });
        ll.addView(btnClearCache);

        Button btnPerf = new Button(this);
        btnPerf.setText("Bật Chế độ Hiệu Năng Cao");
        btnPerf.setOnClickListener(v -> {
            Optimizer.enablePerformanceMode(this);
            Toast.makeText(this, "Đã bật Performance Mode!", Toast.LENGTH_SHORT).show();
        });
        ll.addView(btnPerf);
        // ==========================================================

        TextView tvSettings = new TextView(this);
        tvSettings.setText("\n--- CÀI ĐẶT OVERLAY ---");
        tvSettings.setTextSize(18f);
        tvSettings.setTextColor(0xFF00FF00);
        ll.addView(tvSettings);

        Switch swChest = new Switch(this);
        swChest.setText("Tâm ngắm CHEST (xanh lá)");
        swChest.setChecked(showChest);
        swChest.setOnCheckedChangeListener((v, c) -> showChest = c);
        ll.addView(swChest);

        Switch swRecoil = new Switch(this);
        swRecoil.setText("Mũi tên Recoil + Profile súng");
        swRecoil.setChecked(showRecoil);
        swRecoil.setOnCheckedChangeListener((v, c) -> showRecoil = c);
        ll.addView(swRecoil);

        Switch swBox = new Switch(this);
        swBox.setText("Box địch (detect đỏ/vàng/trắng)");
        swBox.setChecked(showBox);
        swBox.setOnCheckedChangeListener((v, c) -> showBox = c);
        ll.addView(swBox);

        Switch swPractice = new Switch(this);
        swPractice.setText("Practice mode (bia tập)");
        swPractice.setChecked(practiceMode);
        swPractice.setOnCheckedChangeListener((v, c) -> practiceMode = c);
        ll.addView(swPractice);

        // Thanh trượt chỉnh bán kính vòng tròn 360
        TextView tvRadius = new TextView(this);
        tvRadius.setText("Bán kính vòng tròn 360: " + circleRadius + "px");
        ll.addView(tvRadius);

        SeekBar sbRadius = new SeekBar(this);
        sbRadius.setMax(500);
        sbRadius.setProgress(circleRadius);
        sbRadius.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) {
                circleRadius = Math.max(50, p);
                tvRadius.setText("Bán kính vòng tròn 360: " + circleRadius + "px");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        ll.addView(sbRadius);

        // Chọn súng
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

        // Nút bật Overlay & Start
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
            "• Aim tâm xanh vào ngực địch.\n" +
            "• Chỉnh bán kính vòng tròn đỏ vừa với thân địch.\n" +
            "• Vạch HEAD (xanh lơ) sẽ tự nằm trên đỉnh vòng tròn.\n" +
            "• Bắn -> Đạn giật lên đúng đầu địch.");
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
