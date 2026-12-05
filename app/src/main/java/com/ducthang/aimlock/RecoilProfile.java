package com.ducthang.aimlock;

public class RecoilProfile {
    public static final String[] GUNS = {
        "M1887", "M4A1", "MP40", "M1014", "AWM", "SCAR"
    };

    public static int[][] get(String gun) {
        switch (gun) {
            case "M1887":    return new int[][]{{0,30},{-10,60},{-20,90},{-30,120},{-45,150}};
            case "M4A1":  return new int[][]{{0,25},{-8,50},{-16,80},{-25,105},{-35,130}};
            case "MP40":  return new int[][]{{0,20},{-5,45},{-12,70},{-18,95},{-25,120}};
            case "M1014": return new int[][]{{0,40},{-15,80},{-30,120}};
            case "AWM":   return new int[][]{{0,50},{-20,100}};
            case "SCAR":  return new int[][]{{0,28},{-9,55},{-18,85},{-28,110},{-40,140}};
            default:      return new int[][]{{0,30},{-10,60},{-20,90},{-30,120},{-45,150}};
        }
    }
}
