package com.illuminatijoe.ultrastellas.client.ui;

import net.minecraft.client.gui.GuiGraphics;

final class MapPainter {
    private final GuiGraphics graphics;

    MapPainter(GuiGraphics graphics) {
        this.graphics = graphics;
    }

    void rect(int x0, int y0, int x1, int y1, int argb) {
        graphics.fill(x0, y0, x1, y1, argb);
    }

    void dot(float x, float y, int argb) {
        int ix = Math.round(x);
        int iy = Math.round(y);
        rect(ix, iy, ix + 1, iy + 1, argb);
    }

    void disc(float cx, float cy, float radius, int argb) {
        int r = Math.max(1, Math.round(radius));
        int icx = Math.round(cx);
        int icy = Math.round(cy);
        for (int dy = -r; dy <= r; dy++) {
            int dx = (int) Math.round(Math.sqrt((double) r * r - (double) dy * dy));
            rect(icx - dx, icy + dy, icx + dx + 1, icy + dy + 1, argb);
        }
    }

    void ring(float cx, float cy, float radius, int argb) {
        int dots = Math.max(16, (int) (Math.PI * radius));
        for (int i = 0; i < dots; i++) {
            double a = (Math.PI * 2.0 * i) / dots;
            dot(cx + (float) (Math.cos(a) * radius), cy + (float) (Math.sin(a) * radius), argb);
        }
    }
}