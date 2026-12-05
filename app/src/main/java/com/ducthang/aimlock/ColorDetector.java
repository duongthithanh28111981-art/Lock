package com.ducthang.aimlock;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

public class ColorDetector {

    private static final int[][] RED    = {{170, 90, 90}, {255, 255, 255}};
    private static final int[][] YELLOW = {{200, 160, 80},  {255, 230, 140}};
    private static final int[][] WHITE  = {{230, 230, 230}, {255, 255, 255}};

    public static List<int[]> findTargets(ByteBuffer buf, int w, int h,
                                          int rowStride, int pixStride) {
        List<int[]> hits = new ArrayList<>();
        int step = 4;

        for (int y = 0; y < h; y += step) {
            for (int x = 0; x < w; x += step) {
                int idx = y * rowStride + x * pixStride;
                if (idx + 2 >= buf.capacity()) continue;

                int r = buf.get(idx) & 0xFF;
                int g = buf.get(idx + 1) & 0xFF;
                int b = buf.get(idx + 2) & 0xFF;

                if (match(r, g, b, RED) ||
                    match(r, g, b, YELLOW) ||
                    match(r, g, b, WHITE)) {
                    hits.add(new int[]{x, y});
                }
            }
        }
        return cluster(hits, 90);
    }

    private static boolean match(int r, int g, int b, int[][] range) {
        int[] lo = range[0], hi = range[1];
        return r >= lo[0] && r <= hi[0]
            && g >= lo[1] && g <= hi[1]
            && b >= lo[2] && b <= hi[2];
    }

    private static List<int[]> cluster(List<int[]> pts, int radius) {
        List<int[]> out = new ArrayList<>();
        for (int[] p : pts) {
            boolean merged = false;
            for (int[] c : out) {
                int dx = c[0] - p[0], dy = c[1] - p[1];
                if (dx*dx + dy*dy < radius*radius) {
                    c[0] = (c[0] + p[0]) / 2;
                    c[1] = (c[1] + p[1]) / 2;
                    merged = true;
                    break;
                }
            }
            if (!merged) out.add(new int[]{p[0], p[1]});
        }
        return out;
    }
                          }
