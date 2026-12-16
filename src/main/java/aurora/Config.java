package aurora;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    public enum Feature {
        WATERMARK("Ватермарка"), KEYS("Клавиши и CPS"), ARMOR("Броня"), TARGET_HUD("Инфо о цели"),
        CROSSHAIR("Свой прицел"), HIT("Частицы удара"), RING("Кольцо на цели"), TRAIL("След за игроком");

        final String title;
        boolean on = true;
        Feature(String title) { this.title = title; }
    }

    private static final int[] COLORS = {0x8B5CF6, 0x22D3EE, 0xF43F5E, 0x34D399, 0xFBBF24};
    private static int color;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("aurora_visuals.properties");

    static int rgb() { return COLORS[color]; }
    static int argb() { return 0xFF000000 | rgb(); }
    static void nextColor() { color = (color + 1) % COLORS.length; }

    static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
            for (Feature f : Feature.values()) f.on = Boolean.parseBoolean(p.getProperty(f.name(), "true"));
            color = Math.floorMod(Integer.parseInt(p.getProperty("color", "0")), COLORS.length);
        } catch (IOException | NumberFormatException ignored) {
            // первый запуск: остаются настройки по умолчанию
        }
    }

    static void save() {
        Properties p = new Properties();
        for (Feature f : Feature.values()) p.setProperty(f.name(), String.valueOf(f.on));
        p.setProperty("color", String.valueOf(color));
        try (Writer w = Files.newBufferedWriter(FILE)) {
            p.store(w, "Aurora Visuals");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
