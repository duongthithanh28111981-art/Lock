package com.ducthang.aimlock;

import android.app.ActivityManager;
import android.content.Context;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class Optimizer {
    
    // 1. Dọn dẹp RAM chạy ngầm
    public static void clearRam(Context ctx) {
        ActivityManager am = (ActivityManager) ctx.getSystemService(Context.ACTIVITY_SERVICE);
        if (am != null) {
            am.killBackgroundProcesses("com.dts.freefireth");
            am.killBackgroundProcesses("com.google.android.gms");
            am.killBackgroundProcesses("com.facebook.katana");
            am.killBackgroundProcesses("com.zing.zalo");
        }
    }

    // 2. Xóa Cache rác hệ thống
    public static void clearCache(Context ctx) {
        try {
            File cacheDir = ctx.getCacheDir();
            deleteDir(cacheDir);
        } catch (Exception ignored) {}
    }

    private static boolean deleteDir(File dir) {
        if (dir != null && dir.isDirectory()) {
            String[] children = dir.list();
            if (children != null) {
                for (String child : children) {
                    boolean success = deleteDir(new File(dir, child));
                    if (!success) return false;
                }
            }
            return dir.delete();
        }
        return false;
    }

    // 3. Bật chế độ hiệu năng cao
    public static void enablePerformanceMode(Context ctx) {
        try {
            File govFile = new File("/sys/devices/system/cpu/cpu0/cpufreq/scaling_governor");
            if (govFile.exists() && govFile.canWrite()) {
                FileOutputStream fos = new FileOutputStream(govFile);
                fos.write("performance".getBytes());
                fos.close();
            }
        } catch (IOException ignored) {}
    }
          }
