package pl.vzrk.client.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import pl.vzrk.client.Config;

public final class Ui {
    public static final int GREEN = 0xFF35E58B;
    public static final int GREEN_DIM = 0x6635E58B;
    public static final int BORDER = 0x302FFFFFF;
    public static final int PANEL = 0xB90A0C0D;

    private Ui() {}

    public static void outline(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }

    /** Delikatna imitacja zaokrąglonego panelu, bez dodatkowych bibliotek. */
    public static void roundedPanel(DrawContext ctx, int x, int y, int w, int h, int fill, int border) {
        if (w < 4 || h < 4) return;
        ctx.fill(x + 2, y, x + w - 2, y + h, fill);
        ctx.fill(x, y + 2, x + w, y + h - 2, fill);
        ctx.fill(x + 2, y, x + w - 2, y + 1, border);
        ctx.fill(x + 2, y + h - 1, x + w - 2, y + h, border);
        ctx.fill(x, y + 2, x + 1, y + h - 2, border);
        ctx.fill(x + w - 1, y + 2, x + w, y + h - 2, border);
    }

    public static int withAlpha(int color, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(((color >>> 24) & 255) * alpha)));
        return (color & 0x00FFFFFF) | (a << 24);
    }

    public static float easeOutCubic(float value) {
        float t = Math.max(0.0F, Math.min(1.0F, value));
        return 1.0F - (float) Math.pow(1.0F - t, 3.0);
    }

    public static void panel(DrawContext ctx, int x, int y, int w, int h) {
        roundedPanel(ctx, x, y, w, h, PANEL, BORDER);
    }

    public static class FlatButton extends ButtonWidget {
        public FlatButton(int x, int y, int w, int h, Text text, PressAction action) {
            super(x, y, w, h, text, action, DEFAULT_NARRATION_SUPPLIER);
        }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            roundedPanel(ctx, getX(), getY(), getWidth(), getHeight(),
                    isHovered() ? 0xE51A2420 : 0xD9141718, isHovered() ? GREEN : BORDER);
            ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, getMessage(),
                    getX() + getWidth() / 2, getY() + (getHeight() - 8) / 2, 0xFFFFFFFF);
        }
    }

    /** Suwak opóźnienia 0-500 ms (krok 5 ms). */
    public static class DelaySlider extends SliderWidget {
        public DelaySlider(int x, int y, int w, int h) {
            super(x, y, w, h, Text.empty(), Config.data.delayMs / 500.0);
            updateMessage();
        }

        private int ms() {
            return (int) Math.round(value * 100) * 5;
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal("Opóźnienie: " + ms() + " ms"));
        }

        @Override
        protected void applyValue() {
            Config.data.delayMs = ms();
        }

        @Override
        public void onRelease(double mouseX, double mouseY) {
            super.onRelease(mouseX, mouseY);
            Config.save();
        }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            roundedPanel(ctx, x, y, w, h, 0xD9141718, isHovered() || isFocused() ? GREEN : BORDER);
            int progress = (int) ((w - 4) * value);
            if (progress > 0) ctx.fill(x + 2, y + 2, x + 2 + progress, y + h - 2, 0x6635E58B);
            ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, getMessage(),
                    x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
        }
    }
}
