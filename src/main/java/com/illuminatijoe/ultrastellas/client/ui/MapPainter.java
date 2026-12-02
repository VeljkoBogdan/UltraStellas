package com.illuminatijoe.ultrastellas.client.ui;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;

final class MapPainter {
    private final GuiGraphics graphics;
    private final VertexConsumer buffer;
    private final Matrix4f matrix;

    MapPainter(GuiGraphics graphics) {
        this.graphics = graphics;
        this.buffer = graphics.bufferSource().getBuffer(RenderType.gui());
        this.matrix = graphics.pose().last().pose();
    }

    void flush() {
        graphics.flush();
    }

    void rect(int x0, int y0, int x1, int y1, int argb) {
        int a = argb >>> 24 & 0xFF;
        int r = argb >>> 16 & 0xFF;
        int g = argb >>> 8 & 0xFF;
        int b = argb & 0xFF;
        buffer.vertex(matrix, x0, y0, 0F).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, x0, y1, 0F).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, x1, y1, 0F).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, x1, y0, 0F).color(r, g, b, a).endVertex();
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