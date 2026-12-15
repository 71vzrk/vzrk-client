package pl.vzrk.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import pl.vzrk.client.Config;
import pl.vzrk.client.VzrkClient;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class ModulesScreen extends Screen {
    private static final String[] CATEGORIES = {
            "Wszystkie moduły", "Walka", "Ruch", "Gracz", "Wizualne", "Bloki", "Klient"
    };
    private static final String[] CATEGORY_ICONS = {"▦", "⚔", "⌁", "♙", "◉", "⬡", "☷"};
    private static final int CARD_H = 70;
    private static final int CARD_GAP = 10;
    private static final int HEADER_H = 58;

    private record Module(String name, String desc, String category,
                          BooleanSupplier enabled, Runnable toggle, Supplier<Screen> settings) {}

    private final List<Module> modules = new ArrayList<>();
    private final List<Float> hover = new ArrayList<>();
    private int selectedCategory = 0;
    private int scroll = 0;
    private String search = "";
    private boolean searchFocused = false;
    private float openProgress = 0.0F;
    private long lastFrameNanos = 0L;

    public ModulesScreen() {
        super(Text.literal("vzrk client"));
        modules.add(new Module(
                "AntyKostka",
                "Zapisuje i przywraca pasek skrótów, główny ekwipunek i drugą rękę.",
                "Klient",
                () -> Config.data.antyKostka,
                () -> {
                    Config.data.antyKostka = !Config.data.antyKostka;
                    Config.save();
                },
                () -> new AntyKostkaScreen(this)));
        hover.add(0.0F);
    }

    private int sidebarWidth() {
        return Math.max(190, Math.min(250, (int) (width * 0.20F)));
    }

    private int contentX() {
        return sidebarWidth() + 14;
    }

    private int contentWidth() {
        return Math.max(100, width - contentX() - 28);
    }

    private int cardWidth() {
        return (contentWidth() - CARD_GAP) / 2;
    }

    private int cardX(int index) {
        return contentX() + (index % 2) * (cardWidth() + CARD_GAP);
    }

    private int cardY(int index) {
        return HEADER_H + 20 + (index / 2) * (CARD_H + CARD_GAP) - scroll;
    }

    private List<Module> visibleModules() {
        String query = search.toLowerCase(java.util.Locale.ROOT).trim();
        return modules.stream()
                .filter(m -> selectedCategory == 0 || m.category().equals(CATEGORIES[selectedCategory]))
                .filter(m -> query.isEmpty() || m.name().toLowerCase(java.util.Locale.ROOT).contains(query)
                        || m.desc().toLowerCase(java.util.Locale.ROOT).contains(query))
                .toList();
    }

    private static String plural(int n) {
        if (n == 1) return n + " moduł";
        int last = n % 10, last2 = n % 100;
        if (last >= 2 && last <= 4 && !(last2 >= 12 && last2 <= 14)) return n + " moduły";
        return n + " modułów";
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xF5060809);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        float frame = lastFrameNanos == 0L ? 0.016F : Math.min(0.05F, (now - lastFrameNanos) / 1_000_000_000.0F);
        lastFrameNanos = now;
        openProgress = Math.min(1.0F, openProgress + frame * 3.8F);
        float entrance = Ui.easeOutCubic(openProgress);

        super.render(ctx, mouseX, mouseY, delta);

        int side = sidebarWidth();
        int alpha = Math.round(entrance * 255.0F);
        int panelAlpha = Math.round(entrance * 232.0F);
        int white = Ui.withAlpha(0xFFFFFFFF, entrance);
        int muted = Ui.withAlpha(0xFF858B88, entrance);

        // Ciemna, lekko warstwowa powierzchnia i subtelne zielone światło.
        ctx.fill(0, 0, width, height, 0x30000000);
        ctx.fill(0, 0, side, height, Ui.withAlpha(0xF507090A, entrance));
        ctx.fill(side - 1, 0, side, height, Ui.withAlpha(0x5535E58B, entrance));
        for (int i = 0; i < 5; i++) {
            int x = side + 30 + i * Math.max(1, (width - side) / 5);
            int drift = (int) (Math.sin((now / 1_000_000_000.0) * 0.35 + i) * 18);
            ctx.fill(x + drift, 0, x + drift + 1, height, Ui.withAlpha(0x0800E676, entrance));
        }

        // Logo i panel boczny.
        ctx.drawText(textRenderer, Text.literal("◢").styled(s -> s.withBold(true)), 18, 19, Ui.withAlpha(Ui.GREEN, entrance), false);
        ctx.drawText(textRenderer, Text.literal("vzrk client").styled(s -> s.withBold(true)), 48, 21, white, true);
        ctx.drawText(textRenderer, Text.literal("F U N K C J E"), 18, 66, muted, false);

        for (int i = 0; i < CATEGORIES.length; i++) {
            int y = 88 + i * 40;
            boolean active = selectedCategory == i;
            int rowX = 12;
            int rowW = side - 24;
            if (active) {
                Ui.roundedPanel(ctx, rowX, y - 7, rowW, 32, Ui.withAlpha(0xD51A2821, entrance),
                        Ui.withAlpha(0x5535E58B, entrance));
                ctx.fill(rowX, y - 1, rowX + 2, y + 19, Ui.withAlpha(Ui.GREEN, entrance));
            }
            ctx.drawText(textRenderer, Text.literal(CATEGORY_ICONS[i]), 23, y + 1,
                    active ? Ui.withAlpha(Ui.GREEN, entrance) : muted, false);
            ctx.drawText(textRenderer, Text.literal(CATEGORIES[i]), 47, y + 1,
                    active ? white : muted, active);
        }

        // Profil w dolnej części sidebaru.
        int profileY = height - 58;
        Ui.roundedPanel(ctx, 12, profileY, side - 24, 44,
                Ui.withAlpha(0xAA151819, entrance), Ui.withAlpha(Ui.BORDER, entrance));
        ctx.fill(22, profileY + 9, 48, profileY + 35, Ui.withAlpha(0xFF303A35, entrance));
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("V"), 35, profileY + 17, Ui.withAlpha(Ui.GREEN, entrance));
        String username = client != null ? client.getSession().getUsername() : "Profil";
        ctx.drawText(textRenderer, Text.literal(username), 57, profileY + 10, white, true);
        ctx.drawText(textRenderer, Text.literal("Profil"), 57, profileY + 25, muted, false);

        // Górny pasek.
        int hx = contentX();
        int hw = contentWidth();
        Ui.roundedPanel(ctx, hx, 12, hw, HEADER_H, Ui.withAlpha(0xC90B0D0E, entrance),
                Ui.withAlpha(Ui.BORDER, entrance));
        ctx.drawText(textRenderer, Text.literal("▦"), hx + 18, 31, Ui.withAlpha(Ui.GREEN, entrance), false);
        ctx.drawText(textRenderer, Text.literal(CATEGORIES[selectedCategory]), hx + 48, 31, white, true);

        String count = plural(visibleModules().size());
        int countX = hx + hw - textRenderer.getWidth(count) - 194;
        ctx.drawText(textRenderer, Text.literal(count), countX, 32, muted, false);

        // Pole wyszukiwania.
        int searchW = 150;
        int searchX = hx + hw - searchW - 16;
        Ui.roundedPanel(ctx, searchX, 23, searchW, 34,
                searchFocused ? 0xDD17201B : 0xAA141718,
                searchFocused ? Ui.withAlpha(Ui.GREEN, entrance) : Ui.withAlpha(Ui.BORDER, entrance));
        ctx.drawText(textRenderer, Text.literal("⌕"), searchX + 10, 32, muted, false);
        String shownSearch = search.isEmpty() ? "Szukaj modułu..." : search;
        ctx.drawText(textRenderer, Text.literal(shownSearch), searchX + 29, 34,
                search.isEmpty() ? muted : white, false);

        // Karty modułów, w dwóch kolumnach.
        List<Module> visible = visibleModules();
        while (hover.size() < visible.size()) hover.add(0.0F);
        int listTop = HEADER_H + 20;
        int listBottom = height - 18;
        for (int i = 0; i < visible.size(); i++) {
            Module module = visible.get(i);
            int x = cardX(i);
            int baseY = cardY(i);
            float target = mouseX >= x && mouseX < x + cardWidth()
                    && mouseY >= baseY && mouseY < baseY + CARD_H ? 1.0F : 0.0F;
            float current = hover.get(i);
            current += (target - current) * Math.min(1.0F, frame * 13.0F);
            hover.set(i, current);

            int y = baseY + Math.round((1.0F - entrance) * 13.0F);
            if (y + CARD_H < listTop || y > listBottom) continue;
            int fill = Ui.withAlpha(0xD80A0C0D, entrance);
            int border = Ui.withAlpha(0x302FFFFFF, entrance);
            if (current > 0.01F) {
                fill = Ui.withAlpha(0xE21A211E, entrance);
                border = Ui.withAlpha(0x6635E58B, current * entrance);
                ctx.fill(x - 1, y - 1, x + cardWidth() + 1, y + CARD_H + 1,
                        Ui.withAlpha(0x1835E58B, current * entrance));
            }
            Ui.roundedPanel(ctx, x, y, cardWidth(), CARD_H, fill, border);

            int titleColor = module.enabled().getAsBoolean()
                    ? Ui.withAlpha(Ui.GREEN, entrance) : white;
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(module.name()), x + cardWidth() / 2,
                    y + 14, titleColor);
            String desc = textRenderer.trimToWidth(module.desc(), cardWidth() - 24);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(desc), x + cardWidth() / 2,
                    y + 39, Ui.withAlpha(0xFFB4B9B6, entrance));
        }

        if (visible.isEmpty()) {
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Nie znaleziono modułów"),
                    hx + hw / 2, listTop + 35, muted);
        }
        ctx.drawText(textRenderer, Text.literal("LPM – włącz / wyłącz     PPM – ustawienia modułu"),
                hx + 2, height - 13, Ui.withAlpha(0xFF666D69, entrance), false);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int side = sidebarWidth();
        if (mx < side && my >= 81 && my < 88 + CATEGORIES.length * 40) {
            int index = (int) ((my - 81) / 40);
            if (index >= 0 && index < CATEGORIES.length) {
                selectedCategory = index;
                scroll = 0;
                searchFocused = false;
                return true;
            }
        }

        int searchX = contentX() + contentWidth() - 166;
        if (mx >= searchX && mx <= searchX + 150 && my >= 23 && my <= 57) {
            searchFocused = true;
            return true;
        }
        searchFocused = false;

        List<Module> visible = visibleModules();
        for (int i = 0; i < visible.size(); i++) {
            int x = cardX(i), y = cardY(i);
            if (mx >= x && mx < x + cardWidth() && my >= y && my < y + CARD_H) {
                Module module = visible.get(i);
                if (button == 0) module.toggle().run();
                else if (button == 1 && client != null) client.setScreen(module.settings().get());
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int rows = (visibleModules().size() + 1) / 2;
        int maxScroll = Math.max(0, rows * (CARD_H + CARD_GAP) - (height - HEADER_H - 45));
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int) (verticalAmount * 28)));
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (searchFocused && !Character.isISOControl(chr)) {
            search += chr;
            scroll = 0;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
                search = search.substring(0, search.length() - 1);
                scroll = 0;
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                searchFocused = false;
                return true;
            }
        }
        if (VzrkClient.OPEN_KEY.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
