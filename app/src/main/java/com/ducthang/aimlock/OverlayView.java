package com.ducthang.aimlock;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

public class OverlayView extends View {
    private List<int[]> targets = new ArrayList<>();

    public OverlayView(Context c) { super(c); }

    public void update(List<int[]> t) {
        targets = t;
        postInvalidate();
    }

    @Override protected void onDraw(Canvas c) {
        int cx = getWidth() / 2;
        int cy = getHeight() / 2;

        if (MainActivity.practiceMode) drawPractice(c);

        if (MainActivity.showChest) {
            Paint chest = new Paint();
            chest.setColor(Color.GREEN);
            chest.setStyle(Paint.Style.STROKE);
            chest.setStrokeWidth(3f);
            chest.setAntiAlias(true);

            c.drawLine(cx - 45, cy, cx + 45, cy, chest);
            c.drawLine(cx, cy - 45, cx, cy + 45, chest);
            c.drawCircle(cx, cy, 40, chest);
        }

        int headY = cy - MainActivity.headDistance;
        if (MainActivity.showHead) {
            Paint head = new Paint();
            head.setColor(0xCC00FFFF);
            head.setStyle(Paint.Style.STROKE);
            head.setStrokeWidth(2.5f);
            head.setAntiAlias(true);

            c.drawLine(cx - 30, headY + 12, cx - 30, headY, head);
            c.drawLine(cx - 30, headY, cx + 30, headY, head);
            c.drawLine(cx + 30, headY, cx + 30, headY + 12, head);

            Paint txt = new Paint();
            txt.setColor(0xCC00FFFF);
            txt.setTextSize(18f);
            txt.setAntiAlias(true);
            c.drawText("HEAD", cx + 40, headY + 5, txt);
        }

        if (MainActivity.showRecoil) {
            Paint arrow = new Paint();
            arrow.setColor(0x80FFAA00);
            arrow.setStyle(Paint.Style.STROKE);
            arrow.setStrokeWidth(3f);
            arrow.setAntiAlias(true);

            c.drawLine(cx, cy - 10, cx, headY + 10, arrow);
            c.drawLine(cx, headY + 10, cx - 7, headY + 20, arrow);
            c.drawLine(cx, headY + 10, cx + 7, headY + 20, arrow);

            Paint pathPaint = new Paint();
            pathPaint.setColor(0x60FFAA00);
            pathPaint.setStyle(Paint.Style.STROKE);
            pathPaint.setStrokeWidth(3f);
            pathPaint.setAntiAlias(true);

            int[][] pattern = RecoilProfile.get(MainActivity.currentGun);
            Path p = new Path();
            p.moveTo(cx, cy);
            for (int[] d : pattern) {
                p.lineTo(cx + d[0], cy + d[1]);
            }
            c.drawPath(p, pathPaint);

            Paint gunTxt = new Paint();
            gunTxt.setColor(0xAAFFAA00);
            gunTxt.setTextSize(20f);
            c.drawText("Recoil: " + MainActivity.currentGun, 30, cy + 180, gunTxt);
        }

        if (MainActivity.showGuide) {
            Paint g = new Paint();
            g.setColor(0xCCFFFFFF);
            g.setTextSize(22f);
            g.setAntiAlias(true);

            String[] lines = {
                "Sens: Gen 95 / RD 92 / 2x 87",
                "4x 78 / Sniper 55",
                "Vuốt NGẮN + NHANH",
                "Gần 1.5cm | Trung 2.5 | Xa 4cm",
            };
            int gy = getHeight() - 140;
            for (String s : lines) {
                c.drawText(s, 30, gy, g);
                gy += 30;
            }
        }

        if (MainActivity.showBox && !targets.isEmpty()) {
            Paint box = new Paint();
            box.setColor(Color.RED);
            box.setStyle(Paint.Style.STROKE);
            box.setStrokeWidth(3f);
            for (int[] pt : targets) {
                c.drawRect(pt[0] - 55, pt[1] - 110, pt[0] + 55, pt[1] + 110, box);
                c.drawCircle(pt[0], pt[1], 6, box);
            }
        }
    }

    private void drawPractice(Canvas c) {
        Paint p = new Paint();
        p.setColor(0x40FFFFFF);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2f);

        int[] ys = { getHeight() * 2/3, getHeight() / 2, getHeight() / 3 };
        int[] rs = { 80, 55, 35 };
        String[] labels = {"XA", "TRUNG", "GẦN"};

        for (int i = 0; i < 3; i++) {
            int cx = getWidth() / 2;
            int cy = ys[i];
            int r = rs[i];

            c.drawCircle(cx, cy, r, p);
            c.drawCircle(cx, cy - r/2, r/4, p);

            Paint t = new Paint(p);
            t.setColor(0x60FFFFFF);
            t.setTextSize(20f);
            c.drawText(labels[i], cx - 30, cy + r + 30, t);
        }
    }
    }
