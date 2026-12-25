package de.elicosmetics;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Settings {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("elicosmetics.txt");
    public static final int[] COLORS = {0xFFD700, 0xFF3366, 0x33CCFF, 0x55FF55, 0xAA55FF, 0xFFFFFF, 0x111111};
    public static final String[] COLOR_NAMES = {"Gold", "Pink", "Blau", "Grün", "Lila", "Weiß", "Schwarz"};
    public static final String[] TRAILS = {"Aus", "Feuer", "Herzen", "Noten"};

    public static boolean halo, wings, aura;
    public static int color, trail;

    public static void load() {
        try {
            String[] s = Files.readString(FILE).trim().split(" ");
            halo = Boolean.parseBoolean(s[0]);
            wings = Boolean.parseBoolean(s[1]);
            aura = Boolean.parseBoolean(s[2]);
            color = Math.floorMod(Integer.parseInt(s[3]), COLORS.length);
            trail = Math.floorMod(Integer.parseInt(s[4]), TRAILS.length);
        } catch (Exception ignored) {
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, halo + " " + wings + " " + aura + " " + color + " " + trail);
        } catch (Exception ignored) {
        }
    }
}
