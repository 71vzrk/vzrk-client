package pl.vzrk.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    public static class Data {
        public boolean antyKostka = true;
        public int delayMs = 50;
        /** id itemów zapisanego paska (sloty 0-8); null = pusty slot */
        public String[] hotbar = new String[9];
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("vzrk-client.json");

    public static Data data = new Data();

    private Config() {}

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                try (Reader r = Files.newBufferedReader(FILE)) {
                    Data d = GSON.fromJson(r, Data.class);
                    if (d != null) data = d;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (data.hotbar == null || data.hotbar.length != 9) data.hotbar = new String[9];
        data.delayMs = Math.max(0, Math.min(500, data.delayMs));
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) {
            GSON.toJson(data, w);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Item savedItem(int slot) {
        String id = data.hotbar[slot];
        if (id == null) return Items.AIR;
        Identifier ident = Identifier.tryParse(id);
        return ident == null ? Items.AIR : Registries.ITEM.get(ident);
    }

    public static int savedCount() {
        int n = 0;
        for (int i = 0; i < 9; i++) if (savedItem(i) != Items.AIR) n++;
        return n;
    }

    public static boolean hasSaved() {
        return savedCount() > 0;
    }

    public static void saveHotbar(PlayerEntity player) {
        for (int i = 0; i < 9; i++) {
            var stack = player.getInventory().getStack(i);
            data.hotbar[i] = stack.isEmpty() ? null : Registries.ITEM.getId(stack.getItem()).toString();
        }
        save();
    }
}
