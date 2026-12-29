package pl.aura;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class MenuScreen extends Screen {
    private static final int W = 320, H = 248;
    private static final String[] TABS = {"Efekty", "HUD", "Wygląd"};
    private static int tab = 0;

    private interface Row { String label(); }
    private record Toggle(String label, Supplier<Boolean> get, Consumer<Boolean> set) implements Row { }
    private record Slider(String label, float min, float max, Supplier<Float> get, Consumer<Float> set) implements Row { }
    private record Choice(String label) implements Row { }

    private final long opened = System.currentTimeMillis();
    private Slider dragging;
    private final java.util.Map<String, Float> anim = new java.util.HashMap<>();
    private float tabY = -1, fade = 1, step;
    private long lastFrame = System.currentTimeMillis();

    private float ease(String key, float target) {
        float v = anim.getOrDefault(key, 0f);
        v += (target - v) * step;
        anim.put(key, v);
        return v;
    }

    public MenuScreen() {
        super(Text.literal("Mango Visuals"));
    }

    private List<Row> rows() {
        Config c = Config.INSTANCE;
        List<Row> r = new ArrayList<>();
        if (tab == 0) {
            r.add(new Toggle("Kapelusz (F5)", () -> c.hat, v -> c.hat = v));
            r.add(new Toggle("Aureola (F5)", () -> c.halo, v -> c.halo = v));
            r.add(new Toggle("Skrzydła (F5)", () -> c.wings, v -> c.wings = v));
            r.add(new Toggle("Orbitujące cząsteczki", () -> c.orbit, v -> c.orbit = v));
            r.add(new Toggle("Kręgi przy skoku", () -> c.jumpCircles, v -> c.jumpCircles = v));
            r.add(new Toggle("Świetlista smuga", () -> c.trail, v -> c.trail = v));
            r.add(new Toggle("Efekt zabicia", () -> c.killEffect, v -> c.killEffect = v));
            r.add(new Toggle("Efekt trafienia", () -> c.hitEffect, v -> c.hitEffect = v));
        } else if (tab == 1) {
            r.add(new Toggle("Logo", () -> c.watermark, v -> c.watermark = v));
            r.add(new Toggle("FPS i koordynaty", () -> c.info, v -> c.info = v));
            r.add(new Toggle("Klawisze WSAD", () -> c.keys, v -> c.keys = v));
            r.add(new Toggle("Mangowy celownik", () -> c.crosshair, v -> c.crosshair = v));
            r.add(new Slider("Rozmiar celownika", 2, 12, () -> c.crossSize, v -> c.crossSize = v));
        } else {
            r.add(new Choice("Kolor efektów"));
            r.add(new Slider("Szybkość animacji", 0.2f, 3f, () -> c.speed, v -> c.speed = v));
            r.add(new Slider("Rozmiar efektów", 0.5f, 2f, () -> c.size, v -> c.size = v));
            r.add(new Slider("Krycie", 0.1f, 1f, () -> c.opacity, v -> c.opacity = v));
            r.add(new Slider("Ilość iskier", 0.3f, 2f, () -> c.density, v -> c.density = v));
        }
        return r;
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        Config c = Config.INSTANCE;
        long now = System.currentTimeMillis();
        step = 1 - (float) Math.exp(-(now - lastFrame) / 70.0);
        lastFrame = now;
        int x = left(), y = top();

        for (int i = 0; i < 24; i++) {
            float size = 14 + (i * 7) % 22;
            float speed = 18 + (i * 13) % 30;
            float mx = (i * 97 % 101) / 101f * width + (float) Math.sin(now / 900.0 + i) * 8;
            float my = (float) ((now / 1000.0 * speed + i * 53) % (height + 60)) - 40;
            Ui.mango(ctx, mx, my, size, (float) Math.sin(now / 700.0 + i * 2) * 25, 0.55f);
        }

        // sprężyste otwieranie
        float t = Math.min(1f, (now - opened) / 350f) - 1;
        float scale = 0.85f + 0.15f * (1 + 2.7f * t * t * t + 1.7f * t * t);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(width / 2f, height / 2f, 0);
        ctx.getMatrices().scale(scale, scale, 1);
        ctx.getMatrices().translate(-width / 2f, -height / 2f, 0);

        for (int i = 8; i > 0; i -= 2) Ui.rect(ctx, x - i, y - i, W + i * 2, H + i * 2, 14 + i, 0x10FF8A1F);
        Ui.gradient(ctx, x - 1, y - 1, W + 2, H + 2, 15, Ui.YELLOW, Ui.RED);
        Ui.rect(ctx, x, y, W, H, 14, 0xFF1C120C);

        float bob = (float) Math.sin(now / 400.0) * 2;
        Ui.mango(ctx, x + 9, y + 12 + bob, 28, bob * 4, 1f);
        Ui.text(ctx, "Mango", x + 40, y + 16, Ui.YELLOW);
        Ui.text(ctx, "Visuals", x + 40, y + 27, Ui.MUTED);

        float targetY = y + 52 + tab * 28;
        tabY = tabY < 0 ? targetY : tabY + (targetY - tabY) * step;
        Ui.gradient(ctx, x + 10, tabY, 78, 23, 8, Ui.YELLOW, Ui.ORANGE);
        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 52 + i * 28;
            float hover = ease("tab" + i, inside(mouseX, mouseY, x + 10, ty, 78, 23) ? 1 : 0);
            Ui.text(ctx, TABS[i], x + 20 + Math.round(hover * 3), ty + 8, i == tab ? 0xFF2B1400 : Ui.TEXT);
        }

        Ui.mango(ctx, x + 18, y + 156 + bob * 2, 62, bob * 5, 1f);
        fade += (1 - fade) * step;
        int ry = y + 14;
        int index = 0;
        for (Row row : rows()) {
            int off = Math.round((1 - fade) * (30 + index++ * 8));
            float hover = ease("h" + row.label(), inside(mouseX, mouseY, x + 98, ry, 212, 25) ? 1 : 0);
            int cx = x + off;
            Ui.rect(ctx, cx + 98, ry, 212, 25, 8, Ui.mix(Ui.CARD, 0xFF46291A, hover));
            Ui.text(ctx, row.label(), cx + 107, ry + 9, Ui.TEXT);
            if (row instanceof Toggle tg) {
                float on = ease(row.label(), tg.get().get() ? 1 : 0);
                Ui.gradient(ctx, cx + 276, ry + 6, 26, 13, 6.5f,
                        Ui.mix(0xFF4A382C, Ui.YELLOW, on), Ui.mix(0xFF4A382C, Ui.ORANGE, on));
                Ui.mango(ctx, cx + 273 + on * 15, ry + 3, 18, on * 360, 0.55f + on * 0.45f);
            } else if (row instanceof Slider s) {
                float f = MathHelper.clamp((s.get().get() - s.min()) / (s.max() - s.min()), 0f, 1f);
                Ui.rect(ctx, cx + 226, ry + 11, 76, 3, 1.5f, 0xFF4A382C);
                Ui.gradient(ctx, cx + 226, ry + 11, f * 76, 3, 1.5f, Ui.YELLOW, Ui.ORANGE);
                Ui.mango(ctx, cx + 218 + f * 76, ry + 4, 17, f * 360, 1f);
            } else {
                String name = "‹  " + Config.THEMES[c.theme] + "  ›";
                Ui.text(ctx, name, cx + 302 - Ui.width(name), ry + 9, c.color(0, 1f));
            }
            ry += 28;
        }
        ctx.getMatrices().pop();
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = left(), y = top();
        for (int i = 0; i < TABS.length; i++) {
            if (inside(mx, my, x + 10, y + 52 + i * 28, 78, 23)) {
                if (tab != i) fade = 0;
                tab = i;
                return true;
            }
        }
        int ry = y + 14;
        for (Row row : rows()) {
            if (inside(mx, my, x + 98, ry, 212, 25)) {
                if (row instanceof Toggle tg) {
                    tg.set().accept(!tg.get().get());
                } else if (row instanceof Slider s) {
                    dragging = s;
                    slide(mx);
                } else {
                    Config c = Config.INSTANCE;
                    c.theme = Math.floorMod(c.theme + (button == 1 ? -1 : 1), Config.THEMES.length);
                }
                return true;
            }
            ry += 28;
        }
        return super.mouseClicked(mx, my, button);
    }

    private void slide(double mx) {
        float f = MathHelper.clamp((float) (mx - left() - 226) / 76f, 0f, 1f);
        dragging.set().accept(MathHelper.lerp(f, dragging.min(), dragging.max()));
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging == null) return false;
        slide(mx);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_O) {
            close();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
