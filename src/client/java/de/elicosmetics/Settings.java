package de.elicosmetics;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Settings {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("elicosmetics.txt");
    public static final int WINGS = 0, HALO = 1, AURA = 2, TRAIL = 3, COLOR = 4, HAT = 5, CAPE = 6, TOTEM = 7;
    public static final String[] TABS = {"Flügel", "Halo", "Aura", "Spur", "Farbe", "Hüte", "Umhang", "Totem-Pop"};
    public static final String[][] NAMES = {
            {"Aus", "Engel", "Dämon", "Schmetterling", "Drache", "Kristall", "Fee", "Phönix"},
            {"Aus", "Ring", "Doppelring", "Krone", "Sterne", "Atom"},
            {"Aus", "Kristalle", "Funkenwirbel", "Magieringe", "Herzen", "Blitze"},
            {"Aus", "Feuer", "Seelenfeuer", "Herzen", "Noten", "Funken"},
            {"Gold", "Pink", "Blau", "Grün", "Lila", "Weiß", "Rot", "Schwarz"},
            {"Aus", "Zylinder", "Partyhut", "Katzenohren", "Hörner", "Zauberhut"},
            {"Aus", "Einfarbig", "Streifen", "Verlauf", "Regenbogen"},
            {"Normal", "Gold", "Pink", "Blau", "Grün", "Lila", "Weiß", "Rot", "Schwarz", "Regenbogen"}};
    public static final int[] COLORS = {0xFFD700, 0xFF4F91, 0x33BBFF, 0x55EE66, 0xAA55FF, 0xF5F5F5, 0xE0252F, 0x222228};

    public static int data;

    public static int get(int data, int slot) {
        int value = (data >> slot * 4) & 15;
        return value < NAMES[slot].length ? value : 0;
    }

    public static void set(int slot, int value) {
        data = data & ~(15 << slot * 4) | value << slot * 4;
    }

    public static void load() {
        try {
            data = Integer.parseInt(Files.readString(FILE).trim());
        } catch (Exception ignored) {
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, Integer.toString(data));
        } catch (Exception ignored) {
        }
    }
}
