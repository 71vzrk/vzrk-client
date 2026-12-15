package pl.vzrk.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import pl.vzrk.client.Config;
import pl.vzrk.client.VzrkClient;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class ModulesScreen extends Screen {
    private static final int SIDEBAR = 120;
    private static final int CARD_H = 34;
    private static final int GAP = 8;
    private static final String[] CATEGORIES = {"Wszystkie moduły", "Walka", "Ruch", "Gracz", "Wizualne", "Bloki", "Klient"};

    private record Module(String name, String desc, BooleanSupplier enabled, Runnable toggle, Supplier<Screen> settings) {}

    private final List<Module> modules = new ArrayList<>();

    public ModulesScreen() {
        super(Text.literal("vzrk client"));
        modules.add(new Module(
                "AntyKostka",
                "Układa pomieszany ekwipunek jednym klawiszem",
                () -> Config.data.antyKostka,
                () -> {
                    Config.data.antyKostka = !Config.data.antyKostka;
                    Config.save();
                },
                () -> new AntyKostkaScreen(this)));
        // kolejne moduły dodawaj tutaj: modules.add(new Module(...));
    }

    private int cardW() {
        return (width - SIDEBAR - 28 - GAP) / 2;
    }

    private int cardX(int i) {
        return SIDEBAR + 14 + (i % 2) * (cardW() + GAP);
    }

    private int cardY(int i) {
        return 56 + (i / 2) * (CARD_H + GAP);
    }

    private static String plural(int n) {
        if (n == 1) return n + " moduł";
        int last = n % 10, last2 = n % 100;
        if (last >= 2 && last <= 4 && !(last2 >= 12 && last2 <= 14)) return n + " moduły";
        return n + " modułów";
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xFF080808);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);

        // --- pasek boczny ---
        ctx.fill(0, 0, SIDEBAR, height, 0xFF0B0B0B);
        ctx.fill(SIDEBAR - 1, 0, SIDEBAR, height, 0xFF1E1E1E);
        ctx.drawText(textRenderer, Text.literal("vzrk client").formatted(Formatting.BOLD), 14, 18, Ui.GREEN, true);
        ctx.drawText(textRenderer, Text.literal("FUNKCJE"), 14, 40, 0xFF666666, false);
        for (int i = 0; i < CATEGORIES.length; i++) {
            int y = 54 + i * 22;
            boolean active = i == 0;
            if (active) ctx.fill(8, y - 4, SIDEBAR - 8, y + 14, 0xFF161616);
            ctx.drawText(textRenderer, Text.literal(CATEGORIES[i]), 16, y + 1, active ? 0xFFFFFFFF : 0xFF777777, false);
        }
        ctx.fill(8, height - 40, SIDEBAR - 8, height - 8, 0xFF121212);
        Ui.outline(ctx, 8, height - 40, SIDEBAR - 16, 32, Ui.BORDER);
        String name = client != null ? client.getSession().getUsername() : "";
        ctx.drawText(textRenderer, Text.literal(name), 16, height - 35, 0xFFFFFFFF, false);
        ctx.drawText(textRenderer, Text.literal("Profil"), 16, height - 23, 0xFF777777, false);

        // --- nagłówek ---
        int hx = SIDEBAR + 14, hw = width - SIDEBAR - 28;
        ctx.fill(hx, 10, hx + hw, 44, 0xFF101010);
        Ui.outline(ctx, hx, 10, hw, 34, Ui.BORDER);
        ctx.drawText(textRenderer, Text.literal("Wszystkie moduły"), hx + 14, 23, 0xFFFFFFFF, true);
        String count = plural(modules.size());
        ctx.drawText(textRenderer, Text.literal(count), hx + hw - 14 - textRenderer.getWidth(count), 23, 0xFF9A9A9A, false);

        // --- karty modułów ---
        int cw = cardW();
        for (int i = 0; i < modules.size(); i++) {
            Module m = modules.get(i);
            int x = cardX(i), y = cardY(i);
            boolean hover = mouseX >= x && mouseX < x + cw && mouseY >= y && mouseY < y + CARD_H;
            ctx.fill(x, y, x + cw, y + CARD_H, hover ? 0xFF1B1B1B : 0xFF141414);
            Ui.outline(ctx, x, y, cw, CARD_H, hover ? 0xFF3A3A3A : Ui.BORDER);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(m.name()), x + cw / 2, y + 7,
                    m.enabled().getAsBoolean() ? Ui.GREEN : 0xFFFFFFFF);
            String desc = textRenderer.trimToWidth(m.desc(), cw - 12);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(desc), x + cw / 2, y + 20, 0xFF9A9A9A);
        }

        ctx.drawText(textRenderer, Text.literal("LPM – włącz/wyłącz   |   PPM – ustawienia modułu   |   ESC – zamknij"),
                SIDEBAR + 14, height - 16, 0xFF555555, false);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int cw = cardW();
        for (int i = 0; i < modules.size(); i++) {
            int x = cardX(i), y = cardY(i);
            if (mx >= x && mx < x + cw && my >= y && my < y + CARD_H) {
                Module m = modules.get(i);
                if (button == 0) m.toggle().run();
                else if (button == 1 && client != null) client.setScreen(m.settings().get());
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (VzrkClient.OPEN_KEY.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
