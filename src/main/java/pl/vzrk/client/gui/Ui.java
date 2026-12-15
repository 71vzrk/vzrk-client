package pl.vzrk.client.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import pl.vzrk.client.Config;

public final class Ui {
    public static final int GREEN = 0xFF00E676;
    public static final int BORDER = 0xFF262626;

    private Ui() {}

    public static void outline(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }

    public static void panel(DrawContext ctx, int x, int y, int w, int h) {
        ctx.fill(x, y, x + w, y + h, 0xFF101010);
        outline(ctx, x, y, w, h, BORDER);
    }

    /** Płaski przycisk w stylu menu. */
    public static class FlatButton extends ButtonWidget {
        public FlatButton(int x, int y, int w, int h, Text text, PressAction action) {
            super(x, y, w, h, text, action, DEFAULT_NARRATION_SUPPLIER);
        }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            ctx.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), isHovered() ? 0xFF1F1F1F : 0xFF141414);
            outline(ctx, getX(), getY(), getWidth(), getHeight(), isHovered() ? GREEN : BORDER);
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
            ctx.fill(x, y, x + w, y + h, 0xFF141414);
            ctx.fill(x + 1, y + 1, x + 1 + (int) ((w - 2) * value), y + h - 1, 0x8000E676);
            outline(ctx, x, y, w, h, isHovered() || isFocused() ? GREEN : BORDER);
            ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, getMessage(),
                    x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
        }
    }
}
