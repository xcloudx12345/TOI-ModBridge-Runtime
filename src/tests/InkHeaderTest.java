package com.guigugame.modbridge;

public final class InkHeaderTest {
    public static void main(String[] args) {
        int cases = 0;
        for (float density : new float[]{1, 1.5f, 2, 2.625f, 3, 4}) {
            int size = Math.round(48 * density);
            for (int dp : new int[]{240, 320, 355, 390, 412, 446, 600, 840, 1280}) {
                int width = Math.round(dp * density);
                for (int heightDp : new int[]{90, 101, 116, 154}) {
                    int height = Math.round(heightDp * density);
                    InkPanel.SkyLayout scene = new InkPanel.SkyLayout(width, height);
                    int x = scene.buttonLeft(size), y = scene.buttonTop(size);
                    assert x >= 0 && x + size <= width;
                    assert y >= 0 && y + size <= height;
                    // Test both edges of the painted disc, including the top clamp on small screens.
                    assert x <= width - scene.w * (1600 - 1171) / 1600f;
                    assert x + size >= width - scene.w * (1600 - 1289) / 1600f;
                    assert y <= height - scene.h * (416 - 37) / 416f;
                    assert y + size >= height - scene.h * (416 - 155) / 416f;
                    cases++;
                }
            }
        }
        System.out.println("PASS Ink sun/moon touch bounds: " + cases + " layouts");
    }
}
