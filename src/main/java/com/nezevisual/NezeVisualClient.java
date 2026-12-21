package com.nezevisual;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class NezeVisualClient implements ClientModInitializer {
    public static Config CONFIG;
    private static KeyBinding openKey;

    @Override
    public void onInitializeClient() {
        CONFIG = Config.load();

        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nezevisual.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "key.categories.nezevisual"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new MenuScreen(CONFIG));
            }
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> renderHud(ctx));
    }

    private static void renderHud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Config cfg = CONFIG;
        if (mc.player == null || mc.options.hudHidden) return;
        int r = cfg.rounded ? 5 : 0;

        List<String> lines = new ArrayList<>();
        if (cfg.showFps) lines.add(mc.getCurrentFps() + " FPS");
        if (cfg.showCoords) {
            lines.add(String.format("XYZ %.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        }
        if (!lines.isEmpty()) {
            int w = 0;
            for (String s : lines) w = Math.max(w, mc.textRenderer.getWidth(s));
            int h = lines.size() * 11 + 6;
            Gfx.roundRect(ctx, 6, 6, w + 14, h, r, Gfx.rgba(cfg.window, 170));
            ctx.fill(8, 10, 10, 6 + h - 4, Gfx.rgba(cfg.accent, 255));
            for (int i = 0; i < lines.size(); i++) {
                ctx.drawText(mc.textRenderer, lines.get(i), 15, 9 + i * 11, 0xFFFFFFFF, true);
            }
        }

        if (cfg.showKeys) {
            int sh = mc.getWindow().getScaledHeight();
            int bx = 8, by = sh / 2;
            key(ctx, mc, "W", bx + 22, by, mc.options.forwardKey.isPressed(), cfg, r);
            key(ctx, mc, "A", bx, by + 22, mc.options.leftKey.isPressed(), cfg, r);
            key(ctx, mc, "S", bx + 22, by + 22, mc.options.backKey.isPressed(), cfg, r);
            key(ctx, mc, "D", bx + 44, by + 22, mc.options.rightKey.isPressed(), cfg, r);
        }
    }

    private static void key(DrawContext ctx, MinecraftClient mc, String label, int x, int y,
                            boolean down, Config cfg, int r) {
        int bg = down ? Gfx.rgba(cfg.accent, 230) : Gfx.rgba(cfg.window, 170);
        Gfx.roundRect(ctx, x, y, 20, 20, r, bg);
        int tw = mc.textRenderer.getWidth(label);
        ctx.drawText(mc.textRenderer, label, x + (20 - tw) / 2, y + 6, 0xFFFFFFFF, true);
    }
}
