package pl.vzrk.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

/** Otwiera ekwipunek i podmienia itemy tak, by pasek wyglądał jak zapisany. */
public final class HotbarRestorer {
    private static boolean running;
    private static boolean openedByUs;
    private static long nextAt;
    private static int steps;

    private HotbarRestorer() {}

    public static boolean isRunning() {
        return running;
    }

    public static void start(MinecraftClient mc) {
        if (running || mc.player == null || mc.interactionManager == null) return;
        if (!Config.data.antyKostka) {
            msg(mc, "AntyKostka jest wyłączona.");
            return;
        }
        if (!Config.hasSaved()) {
            msg(mc, "AntyKostka: najpierw zapisz układ paska.");
            return;
        }
        if (isRestored(mc.player.getInventory())) {
            msg(mc, "AntyKostka: pasek już jest w dobrej kolejności.");
            return;
        }
        running = true;
        steps = 0;
        openedByUs = mc.currentScreen == null;
        if (openedByUs) mc.setScreen(new InventoryScreen(mc.player));
        nextAt = System.currentTimeMillis() + Config.data.delayMs;
    }

    public static void tick(MinecraftClient mc) {
        if (!running) return;
        if (mc.player == null || mc.interactionManager == null || !(mc.currentScreen instanceof InventoryScreen)) {
            running = false; // gracz zamknął ekwipunek / wyszedł ze świata
            return;
        }
        long now = System.currentTimeMillis();
        if (nextAt < now - 200) nextAt = now; // nie nadrabiaj dużych zaległości
        int guard = 0;
        while (running && System.currentTimeMillis() >= nextAt && guard++ < 30) {
            if (steps++ > 40 || !doStep(mc)) {
                finish(mc);
                return;
            }
            nextAt += Math.max(1, Config.data.delayMs);
        }
    }

    private static boolean doStep(MinecraftClient mc) {
        PlayerInventory inv = mc.player.getInventory();
        for (int h = 0; h < 9; h++) {
            Item want = Config.savedItem(h);
            if (want == Items.AIR || inv.getStack(h).isOf(want)) continue;
            int src = findSource(inv, want, h);
            if (src < 0) continue;
            // indeks w ekwipunku: 0-8 pasek, 9-35 główny; id slotu w ekranie: pasek 36-44, główny 9-35
            int slotId = src < 9 ? 36 + src : src;
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slotId, h, SlotActionType.SWAP, mc.player);
            return true;
        }
        return false;
    }

    private static int findSource(PlayerInventory inv, Item want, int targetSlot) {
        for (int i = 9; i < 36; i++) if (inv.getStack(i).isOf(want)) return i;
        for (int j = 0; j < 9; j++) {
            if (j == targetSlot) continue;
            if (inv.getStack(j).isOf(want) && Config.savedItem(j) != want) return j; // item leży w złym slocie paska
        }
        return -1;
    }

    private static boolean isRestored(PlayerInventory inv) {
        for (int i = 0; i < 9; i++) {
            Item want = Config.savedItem(i);
            if (want != Items.AIR && !inv.getStack(i).isOf(want)) return false;
        }
        return true;
    }

    private static void finish(MinecraftClient mc) {
        running = false;
        if (openedByUs && mc.currentScreen instanceof InventoryScreen) mc.setScreen(null);
    }

    private static void msg(MinecraftClient mc, String text) {
        if (mc.player != null) mc.player.sendMessage(Text.literal(text), true);
    }
}
