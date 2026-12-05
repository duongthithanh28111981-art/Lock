package com.ducthang.aimlock;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.IBinder;
import android.util.DisplayMetrics;
import android.view.WindowManager;

import java.nio.ByteBuffer;
import java.util.List;

public class AimService extends Service {
    private MediaProjection proj;
    private VirtualDisplay vd;
    private ImageReader reader;
    private OverlayView overlay;
    private int W, H;

    @Override public int onStartCommand(Intent i, int f, int id) {
        int rc = i.getIntExtra("rc", 0);
        Intent data = i.getParcelableExtra("data");

        String CH = "ducthang";
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            nm.createNotificationChannel(new NotificationChannel(CH, "DucThang AimLock",
                NotificationManager.IMPORTANCE_LOW));
            Notification n = new Notification.Builder(this, CH)
                .setContentTitle("DucThang AimLock running")
                .setSmallIcon(android.R.drawable.ic_menu_view).build();
            startForeground(1, n);
        }

        DisplayMetrics dm = getResources().getDisplayMetrics();
        W = dm.widthPixels; H = dm.heightPixels;

        MediaProjectionManager mpm =
            (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
        proj = mpm.getMediaProjection(rc, data);

        reader = ImageReader.newInstance(W, H, PixelFormat.RGBA_8888, 2);
        vd = proj.createVirtualDisplay("cap", W, H, dm.densityDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                reader.getSurface(), null, null);

        overlay = new OverlayView(this);
        WindowManager wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        int type = Build.VERSION.SDK_INT >= 26
            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
            W, H, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
              | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
              | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        wm.addView(overlay, lp);

        reader.setOnImageAvailableListener(r -> {
            Image img = r.acquireLatestImage();
            if (img == null) return;
            ByteBuffer buf = img.getPlanes()[0].getBuffer();
            int rs = img.getPlanes()[0].getRowStride();
            int ps = img.getPlanes()[0].getPixelStride();
            List<int[]> boxes = MainActivity.showBox
                ? ColorDetector.findTargets(buf, W, H, rs, ps)
                : java.util.Collections.emptyList();
            overlay.update(boxes);
            img.close();
        }, null);

        return START_STICKY;
    }

    @Override public void onDestroy() {
        if (vd != null) vd.release();
        if (proj != null) proj.stop();
        if (reader != null) reader.close();
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent i) { return null; }
                                           }
