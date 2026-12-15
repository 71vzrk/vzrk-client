package pl.vzrk.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;
import pl.vzrk.client.Config;
import pl.vzrk.client.HotbarRestorer;
import pl.vzrk.client.VzrkClient;
import pl.vzrk.client.gui.Ui.DelaySlider;
import pl.vzrk.client.gui.Ui.FlatButton;

public class AntyKostkaScreen extends Screen {
    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private final Screen parent;
    private boolean listening;
    private FlatButton bindButton;
    private int leftX, rightX;
    private final int top = 56;
    private ItemStack hovered = ItemStack.EMPTY;

    public AntyKostkaScreen(Screen parent) {
        super(Text.literal("AntyKostka"));
        this.parent = parent;
    }

    private Text toggleText() {
        boolean on = Config.data.antyKostka;
        return Text.literal("Moduł: ").append(Text.literal(on ? "WŁĄCZONY" : "WYŁĄCZONY")
                .formatted(on ? Formatting.GREEN : Formatting.RED));
    }

    private Text bindText() {
        if (listening) return Text.literal("Naciśnij klawisz... (ESC = brak)");
        return Text.literal("Klawisz przywracania: ").append(
                VzrkClient.RESTORE_KEY.getBoundKeyLocalizedText().copy().formatted(Formatting.YELLOW));
    }

    @Override
    protected void init() {
        leftX = Math.max(6, width / 2 - 225);
        rightX = leftX + 230;
        int w = 200, y = top + 24;

        addDrawableChild(new FlatButton(rightX, y, w, 20, toggleText(), b -> {
            Config.data.antyKostka = !Config.data.antyKostka;
            Config.save();
            b.setMessage(toggleText());
        }));
        addDrawableChild(new DelaySlider(rightX, y + 26, w, 20));
        addDrawableChild(new FlatButton(rightX, y + 56, w, 20, Text.literal("Zapisz układ paska"), b -> {
            if (client != null && client.player != null) Config.saveHotbar(client.player);
        }));
        addDrawableChild(new FlatButton(rightX, y + 82, w, 20, Text.literal("Przywróć układ"), b -> {
            if (client != null) {
                client.setScreen(null);
                HotbarRestorer.start(client);
            }
        }));
        bindButton = addDrawableChild(new FlatButton(rightX, y + 108, w, 20, bindText(), b -> {
            listening = true;
            b.setMessage(bindText());
        }));
        addDrawableChild(new FlatButton(rightX, height - 34, w, 20, Text.literal("Wstecz"), b -> close()));
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (listening) {
            InputUtil.Key key = keyCode == GLFW.GLFW_KEY_ESCAPE
                    ? InputUtil.UNKNOWN_KEY : InputUtil.fromKeyCode(keyCode, scanCode);
            VzrkClient.RESTORE_KEY.setBoundKey(key);
            KeyBindingRefresh.apply(client);
            listening = false;
            bindButton.setMessage(bindText());
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void slot(DrawContext ctx, int x, int y, ItemStack st, int border, int mx, int my) {
        ctx.fill(x, y, x + 18, y + 18, 0xFF0C0C0C);
        Ui.outline(ctx, x, y, 18, 18, border);
        if (!st.isEmpty()) {
            ctx.drawItem(st, x + 1, y + 1);
            ctx.drawStackOverlay(textRenderer, st, x + 1, y + 1);
            if (mx >= x && mx < x + 18 && my >= y && my < y + 18) hovered = st;
        }
    }

    /** Całe statyczne tło rysujemy tu, żeby widgety (przyciski) były nad nim. */
    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        hovered = ItemStack.EMPTY;
        ctx.fill(0, 0, width, height, 0xFF080808);

        // nagłówek
        ctx.fill(leftX, 10, leftX + 430, 44, 0xFF101010);
        Ui.outline(ctx, leftX, 10, 430, 34, Ui.BORDER);
        ctx.drawText(textRenderer, Text.literal("AntyKostka").formatted(Formatting.BOLD), leftX + 14, 23, Ui.GREEN, true);
        String sub = "Układa pomieszany ekwipunek jednym klawiszem";
        ctx.drawText(textRenderer, Text.literal(sub), leftX + 416 - textRenderer.getWidth(sub), 23, 0xFF9A9A9A, false);

        // panel ekwipunku
        Ui.panel(ctx, leftX, top, 220, 150);
        ctx.drawText(textRenderer, Text.literal("Ekwipunek"), leftX + 10, top + 7, 0xFFFFFFFF, false);

        PlayerEntity p = client != null ? client.player : null;
        int armorX = leftX + 10, gridX = leftX + 34, gridY = top + 22;
        if (p != null) {
            PlayerInventory inv = p.getInventory();
            for (int i = 0; i < 4; i++) slot(ctx, armorX, gridY + i * 18, p.getEquippedStack(ARMOR[i]), 0xFF2A2A2A, mx, my);
            slot(ctx, armorX, gridY + 4 * 18 + 4, p.getEquippedStack(EquipmentSlot.OFFHAND), 0xFF2A2A2A, mx, my);
            for (int i = 0; i < 27; i++)
                slot(ctx, gridX + (i % 9) * 18, gridY + (i / 9) * 18, inv.getStack(9 + i), 0xFF2A2A2A, mx, my);
            for (int j = 0; j < 9; j++) {
                int border = j == inv.selectedSlot ? Ui.GREEN : 0xFF1B5E20;
                slot(ctx, gridX + j * 18, gridY + 3 * 18 + 4, inv.getStack(j), border, mx, my);
            }
        }

        // zapisany układ
        int sy = top + 22 + 3 * 18 + 4 + 18 + 10;
        ctx.drawText(textRenderer, Text.literal("Zapisany układ paska"), gridX, sy, 0xFF9A9A9A, false);
        for (int j = 0; j < 9; j++) {
            Item it = Config.savedItem(j);
            ItemStack st = it == Items.AIR ? ItemStack.EMPTY : new ItemStack(it);
            boolean ok = p != null && (it == Items.AIR || p.getInventory().getStack(j).isOf(it));
            slot(ctx, gridX + j * 18, sy + 12, st, ok ? 0xFF1B5E20 : 0xFFFF9100, mx, my);
        }

        // panel ustawień
        Ui.panel(ctx, rightX - 10, top, 220, height - top - 10);
        ctx.drawText(textRenderer, Text.literal("Ustawienia"), rightX, top + 7, 0xFFFFFFFF, false);
        int matches = 0;
        if (p != null) for (int j = 0; j < 9; j++) {
            Item it = Config.savedItem(j);
            if (it != Items.AIR && p.getInventory().getStack(j).isOf(it)) matches++;
        }
        ctx.drawText(textRenderer, Text.literal("Zapisano: " + Config.savedCount() + "/9  |  zgodne: " + matches),
                rightX, top + 24 + 138, 0xFF9A9A9A, false);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        if (!hovered.isEmpty()) ctx.drawItemTooltip(textRenderer, hovered, mx, my);
    }
}
