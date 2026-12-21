package com.nezevisual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MenuScreen extends Screen {
    private static final int W = 300, H = 210, TITLE = 26;
    private static final String[] TOGGLES = {"FPS counter", "Coordinates", "Keystrokes", "Open animation", "Rounded corners"};
    private static final String[] TARGETS = {"Accent", "Window", "Buttons"};
    private static final String[] CHANNELS = {"R", "G", "B", "Opacity"};

    private final Config cfg;
    private long openAt;
    private int tab = 0;          // 0 = Visual, 1 = Colors
    private int target = 0;       // which color is edited
    private boolean dragging;
    private int dragDX, dragDY;
    private int activeSlider = -1;

    public MenuScreen(Config cfg) {
        super(Text.literal("NezeVisual"));
        this.cfg = cfg;
    }

    @Override
    protected void init() {
        openAt = System.currentTimeMillis();
        if (cfg.x < 0 || cfg.y < 0) {
            cfg.x = (width - W) / 2;
            cfg.y = (height - H) / 2;
        }
        clampWindow();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void removed() {
        cfg.save();
    }

    private void clampWindow() {
        cfg.x = Math.max(0, Math.min(width - W, cfg.x));
        cfg.y = Math.max(0, Math.min(height - H, cfg.y));
    }

    private float progress() {
        if (!cfg.animation) return 1f;
        float t = Math.min(1f, (System.currentTimeMillis() - openAt) / 260f);
        return 1f - (float) Math.pow(1f - t, 3);
    }

    private int r(int base) {
        return cfg.rounded ? base : 0;
    }

    // ---------- color helpers ----------
    private int col() {
        return target == 0 ? cfg.accent : target == 1 ? cfg.window : cfg.button;
    }

    private void setCol(int v) {
        v &= 0xFFFFFF;
        if (target == 0) cfg.accent = v;
        else if (target == 1) cfg.window = v;
        else cfg.button = v;
    }

    private int channel(int i) {
        if (i == 3) return cfg.windowAlpha;
        return (col() >> (16 - 8 * i)) & 255;
    }

    private void setChannel(int i, int v) {
        v = Math.max(0, Math.min(255, v));
        if (i == 3) {
            cfg.windowAlpha = v;
            return;
        }
        int sh = 16 - 8 * i;
        setCol((col() & ~(255 << sh)) | (v << sh));
    }

    private int sliderCount() {
        return target == 1 ? 4 : 3;
    }

    private boolean getToggle(int i) {
        return switch (i) {
            case 0 -> cfg.showFps;
            case 1 -> cfg.showCoords;
            case 2 -> cfg.showKeys;
            case 3 -> cfg.animation;
            default -> cfg.rounded;
        };
    }

    private void flip(int i) {
        switch (i) {
            case 0 -> cfg.showFps = !cfg.showFps;
            case 1 -> cfg.showCoords = !cfg.showCoords;
            case 2 -> cfg.showKeys = !cfg.showKeys;
            case 3 -> cfg.animation = !cfg.animation;
            default -> cfg.rounded = !cfg.rounded;
        }
    }

    // ---------- layout ----------
    private int bodyY() {
        return cfg.y + TITLE + 14;
    }

    private int tabX(int i) {
        return cfg.x + W - 150 + i * 72;
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private int sliderX() { return cfg.x + 90; }
    private int sliderW() { return 180; }
    private int sliderY(int i) { return bodyY() + 40 + i * 26; }

    // ---------- render ----------
    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        float p = progress();
        ctx.fill(0, 0, width, height, Gfx.rgba(0x000000, (int) (120 * p)));

        MatrixStack m = ctx.getMatrices();
        m.push();
        float s = 0.85f + 0.15f * p;
        float cx = cfg.x + W / 2f, cy = cfg.y + H / 2f;
        m.translate(cx, cy, 0);
        m.scale(s, s, 1f);
        m.translate(-cx, -cy, 0);
        drawWindow(ctx, mx, my, p);
        m.pop();
    }

    private void drawWindow(DrawContext ctx, int mx, int my, float p) {
        int x = cfg.x, y = cfg.y;
        int white = Gfx.mulAlpha(0xFFFFFFFF, p);
        int grey = Gfx.mulAlpha(0xFF9A9AAA, p);

        // glow outline + body
        Gfx.roundRect(ctx, x - 1, y - 1, W + 2, H + 2, r(9), Gfx.mulAlpha(Gfx.rgba(cfg.accent, 150), p));
        Gfx.roundRect(ctx, x, y, W, H, r(8), Gfx.mulAlpha(Gfx.rgba(cfg.window, cfg.windowAlpha), p));

        // title
        ctx.drawText(textRenderer, "NezeVisual", x + 14, y + 9, Gfx.mulAlpha(Gfx.rgba(cfg.accent, 255), p), true);

        // tabs
        String[] names = {"Visual", "Colors"};
        for (int i = 0; i < 2; i++) {
            boolean sel = tab == i;
            boolean hov = in(mx, my, tabX(i), y + 5, 66, 16);
            int bg = sel ? Gfx.rgba(cfg.accent, 220) : Gfx.rgba(cfg.button, hov ? 255 : 200);
            Gfx.roundRect(ctx, tabX(i), y + 5, 66, 16, r(6), Gfx.mulAlpha(bg, p));
            int tw = textRenderer.getWidth(names[i]);
            ctx.drawText(textRenderer, names[i], tabX(i) + (66 - tw) / 2, y + 9, white, true);
        }

        if (tab == 0) drawVisual(ctx, mx, my, p, white, grey);
        else drawColors(ctx, mx, my, p, white, grey);

        ctx.drawText(textRenderer, "Right Shift - open/close   |   drag the title bar to move", x + 14, y + H - 14, grey, false);
    }

    private void drawVisual(DrawContext ctx, int mx, int my, float p, int white, int grey) {
        int x = cfg.x;
        for (int i = 0; i < TOGGLES.length; i++) {
            int ry = bodyY() + i * 26;
            boolean hov = in(mx, my, x + 10, ry - 2, W - 20, 22);
            if (hov) Gfx.roundRect(ctx, x + 10, ry - 2, W - 20, 22, r(6), Gfx.mulAlpha(Gfx.rgba(cfg.button, 140), p));
            ctx.drawText(textRenderer, TOGGLES[i], x + 18, ry + 4, white, true);

            boolean on = getToggle(i);
            int tx = x + W - 56, ty = ry + 1;
            Gfx.roundRect(ctx, tx, ty, 30, 14, r(7), Gfx.mulAlpha(on ? Gfx.rgba(cfg.accent, 255) : Gfx.rgba(cfg.button, 255), p));
            int kx = on ? tx + 17 : tx + 3;
            Gfx.roundRect(ctx, kx, ty + 3, 10, 8, r(4), Gfx.mulAlpha(0xFFFFFFFF, p));
        }
    }

    private void drawColors(DrawContext ctx, int mx, int my, float p, int white, int grey) {
        int x = cfg.x, y = cfg.y;
        int by = bodyY();

        for (int i = 0; i < 3; i++) {
            int px = x + 14 + i * 88;
            boolean sel = target == i;
            boolean hov = in(mx, my, px, by, 80, 18);
            int bg = sel ? Gfx.rgba(cfg.accent, 220) : Gfx.rgba(cfg.button, hov ? 255 : 200);
            Gfx.roundRect(ctx, px, by, 80, 18, r(6), Gfx.mulAlpha(bg, p));
            int tw = textRenderer.getWidth(TARGETS[i]);
            ctx.drawText(textRenderer, TARGETS[i], px + (80 - tw) / 2, by + 5, white, true);
        }

        for (int i = 0; i < sliderCount(); i++) {
            int sy = sliderY(i);
            ctx.drawText(textRenderer, CHANNELS[i], x + 18, sy, white, true);
            Gfx.roundRect(ctx, sliderX(), sy + 1, sliderW(), 8, r(4), Gfx.mulAlpha(Gfx.rgba(cfg.button, 255), p));
            int fill = Math.max(4, channel(i) * sliderW() / 255);
            Gfx.roundRect(ctx, sliderX(), sy + 1, fill, 8, r(4), Gfx.mulAlpha(Gfx.rgba(cfg.accent, 255), p));
            Gfx.roundRect(ctx, sliderX() + fill - 3, sy - 1, 6, 12, r(3), Gfx.mulAlpha(0xFFFFFFFF, p));
            String v = String.valueOf(channel(i));
            ctx.drawText(textRenderer, v, x + W - 14 - textRenderer.getWidth(v), sy, grey, false);
        }

        // preview + reset
        Gfx.roundRect(ctx, x + 14, y + H - 44, 44, 18, r(6), Gfx.mulAlpha(0xFF000000 | col(), p));
        boolean hov = in(mx, my, x + W - 84, y + H - 44, 70, 18);
        Gfx.roundRect(ctx, x + W - 84, y + H - 44, 70, 18, r(6), Gfx.mulAlpha(Gfx.rgba(cfg.button, hov ? 255 : 200), p));
        int tw = textRenderer.getWidth("Reset");
        ctx.drawText(textRenderer, "Reset", x + W - 84 + (70 - tw) / 2, y + H - 39, white, true);
    }

    // ---------- input ----------
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);
        if (progress() < 0.95f) return true;
        int x = cfg.x, y = cfg.y;

        for (int i = 0; i < 2; i++) {
            if (in(mx, my, tabX(i), y + 5, 66, 16)) {
                tab = i;
                return true;
            }
        }
        if (in(mx, my, x, y, W, TITLE)) {
            dragging = true;
            dragDX = (int) mx - x;
            dragDY = (int) my - y;
            return true;
        }

        if (tab == 0) {
            for (int i = 0; i < TOGGLES.length; i++) {
                if (in(mx, my, x + 10, bodyY() + i * 26 - 2, W - 20, 22)) {
                    flip(i);
                    return true;
                }
            }
        } else {
            for (int i = 0; i < 3; i++) {
                if (in(mx, my, x + 14 + i * 88, bodyY(), 80, 18)) {
                    target = i;
                    return true;
                }
            }
            for (int i = 0; i < sliderCount(); i++) {
                if (in(mx, my, sliderX() - 4, sliderY(i) - 4, sliderW() + 8, 18)) {
                    activeSlider = i;
                    updateSlider(mx);
                    return true;
                }
            }
            if (in(mx, my, x + W - 84, y + H - 44, 70, 18)) {
                cfg.resetColors();
                return true;
            }
        }
        return true;
    }

    private void updateSlider(double mx) {
        int v = (int) Math.round((mx - sliderX()) / sliderW() * 255.0);
        setChannel(activeSlider, v);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging) {
            cfg.x = (int) mx - dragDX;
            cfg.y = (int) my - dragDY;
            clampWindow();
            return true;
        }
        if (activeSlider >= 0) {
            updateSlider(mx);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = false;
        activeSlider = -1;
        cfg.save();
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
