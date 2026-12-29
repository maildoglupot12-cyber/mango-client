package pl.aura;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;

public class Hud {
    static void render(DrawContext ctx, RenderTickCounter counter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        Config c = Config.INSTANCE;

        if (c.watermark) {
            panel(ctx, 6, 6, Ui.width("Mango Visuals") + 30, 18);
            Ui.mango(ctx, 11, 10, 11);
            Ui.text(ctx, "Mango Visuals", 28, 11, Ui.YELLOW);
        }
        if (c.info) {
            String s = String.format("%d FPS  •  %.0f  %.0f  %.0f", mc.getCurrentFps(),
                    mc.player.getX(), mc.player.getY(), mc.player.getZ());
            panel(ctx, 6, 28, Ui.width(s) + 14, 18);
            Ui.text(ctx, s, 13, 33, Ui.TEXT);
        }
        if (c.keys) {
            int y = ctx.getScaledWindowHeight() - 76;
            key(ctx, mc.options.forwardKey, "W", 30, y, 22);
            key(ctx, mc.options.leftKey, "A", 6, y + 24, 22);
            key(ctx, mc.options.backKey, "S", 30, y + 24, 22);
            key(ctx, mc.options.rightKey, "D", 54, y + 24, 22);
            key(ctx, mc.options.jumpKey, "—", 6, y + 48, 70);
        }
        if (c.crosshair && mc.options.getPerspective().isFirstPerson() && mc.currentScreen == null) {
            float x = ctx.getScaledWindowWidth() / 2f, y = ctx.getScaledWindowHeight() / 2f;
            float s = c.crossSize;
            Ui.rect(ctx, x - s - 2, y - 0.75f, s, 1.5f, 0.75f, Ui.ORANGE);
            Ui.rect(ctx, x + 2, y - 0.75f, s, 1.5f, 0.75f, Ui.ORANGE);
            Ui.rect(ctx, x - 0.75f, y - s - 2, 1.5f, s, 0.75f, Ui.ORANGE);
            Ui.rect(ctx, x - 0.75f, y + 2, 1.5f, s, 0.75f, Ui.ORANGE);
            Ui.rect(ctx, x - 1, y - 1, 2, 2, 1, Ui.YELLOW);
        }
    }

    private static void key(DrawContext ctx, KeyBinding k, String label, int x, int y, int w) {
        if (k.isPressed()) Ui.gradient(ctx, x, y, w, 22, 6, Ui.YELLOW, Ui.ORANGE);
        else panel(ctx, x, y, w, 22);
        Ui.text(ctx, label, x + (w - Ui.width(label)) / 2, y + 7, k.isPressed() ? Ui.BG : Ui.TEXT);
    }

    private static void panel(DrawContext ctx, int x, int y, int w, int h) {
        Ui.rect(ctx, x, y, w, h, 7, 0xCC1C120C);
    }
}
