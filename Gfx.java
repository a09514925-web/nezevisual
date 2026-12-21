package com.nezevisual;

import net.minecraft.client.gui.DrawContext;

public final class Gfx {
    private Gfx() {}

    public static int rgba(int rgb, int a) {
        return ((a & 255) << 24) | (rgb & 0xFFFFFF);
    }

    /** Multiplies alpha; keeps it >= 8 because the text renderer treats tiny alpha as opaque. */
    public static int mulAlpha(int argb, float f) {
        int a = (int) (((argb >>> 24) & 255) * f);
        if (a < 8) a = 8;
        return (a << 24) | (argb & 0xFFFFFF);
    }

    /** Rounded rectangle drawn with 1px scanlines. */
    public static void roundRect(DrawContext c, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        if (r <= 0) {
            c.fill(x, y, x + w, y + h, color);
            return;
        }
        for (int i = 0; i < h; i++) {
            double dy;
            if (i < r) dy = r - i - 0.5;
            else if (i >= h - r) dy = i - (h - r) + 0.5;
            else dy = 0;
            int inset = dy == 0 ? 0 : (int) Math.round(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
            c.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
        }
    }
}
