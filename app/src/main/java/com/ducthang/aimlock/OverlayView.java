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
        
        // Tự động giới hạn bán kính: Không cho vẽ tràn ra ngoài mép màn hình
        int maxRadius = Math.min(cx, cy) - 20; // Trừ hao 20px cho mép
        int radius = Math.min(MainActivity.circleRadius, maxRadius);
        
        if (radius < 50) radius = 50; // Đảm bảo vòng tròn luôn hiện

        if (MainActivity.practiceMode) drawPractice(c);

        // 1. VẼ VÒNG TRÒN 360 ĐỘ
        Paint circlePaint = new Paint();
        circlePaint.setColor(0xCCFF0000); // Đỏ đậm
        circlePaint.setStyle(Paint.Style.STROKE);
        circlePaint.setStrokeWidth(5f);
        circlePaint.setAntiAlias(true);
        c.drawCircle(cx, cy, radius, circlePaint);

        // 2. VẠCH CHỮ HEAD
        int headY = cy - radius; 
        Paint headPaint = new Paint();
        headPaint.setColor(Color.CYAN); 
        headPaint.setStyle(Paint.Style.STROKE);
        headPaint.setStrokeWidth(4f);
        headPaint.setAntiAlias(true);
        
        c.drawLine(cx - 25, headY - 25, cx, headY, headPaint);
        c.drawLine(cx + 25, headY - 25, cx, headY, headPaint);

        Paint txtHead = new Paint();
        txtHead.setColor(Color.CYAN);
        txtHead.setTextSize(35f);
        txtHead.setFakeBoldText(true);
        txtHead.setAntiAlias(true);
        txtHead.setTextAlign(Paint.Align.CENTER);
        // Nếu vạch Head sát mép trên quá thì đẩy chữ xuống một chút
        int textY = (headY - 35 < 50) ? headY + 50 : headY - 35; 
        c.drawText("Head", cx, textY, txtHead);

        // 3. TÂM NGẮM Ở GIỮA (CHEST)
        if (MainActivity.showChest) {
            Paint chest = new Paint();
            chest.setColor(Color.GREEN);
            chest.setStyle(Paint.Style.STROKE);
            chest.setStrokeWidth(4f);
            chest.setAntiAlias(true);

            c.drawLine(cx - 30, cy, cx + 30, cy, chest);
            c.drawLine(cx, cy - 30, cx, cy + 30, chest);
            c.drawCircle(cx, cy, 15, chest);
        }

        // 4. MŨI TÊN RECOIL
        if (MainActivity.showRecoil) {
            Paint arrow = new Paint();
            arrow.setColor(0x80FFAA00); 
            arrow.setStyle(Paint.Style.STROKE);
            arrow.setStrokeWidth(5f);
            arrow.setAntiAlias(true);

            c.drawLine(cx, cy - 20, cx, headY + 10, arrow);
            c.drawLine(cx, headY + 10, cx - 12, headY + 35, arrow);
            c.drawLine(cx, headY + 10, cx + 12, headY + 35, arrow);

            Paint pathPaint = new Paint();
            pathPaint.setColor(0x60FFAA00);
            pathPaint.setStyle(Paint.Style.STROKE);
            pathPaint.setStrokeWidth(4f);
            pathPaint.setAntiAlias(true);

            int[][] pattern = RecoilProfile.get(MainActivity.currentGun);
            Path p = new Path();
            p.moveTo(cx, cy);
            for (int[] d : pattern) {
                p.lineTo(cx + d[0], cy + d[1]);
            }
            c.drawPath(p, pathPaint);
        }

        // 5. BOX ĐỊCH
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
        for (int i = 0; i < 3; i++) {
            int cx = getWidth() / 2;
            int cy = ys[i];
            int r = rs[i];
            c.drawCircle(cx, cy, r, p);
            c.drawCircle(cx, cy - r/2, r/4, p);
        }
    }
        }
