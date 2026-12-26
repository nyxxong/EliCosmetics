package de.elicosmetics;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;

import java.nio.file.Files;
import java.nio.file.Path;

public class Modules {
    public static final String[] NAMES = {"FPS", "Koordinaten", "Tastenanzeige", "Rüstung", "Auto-Sprint"};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("elicosmetics-hud.txt");
    private static int active = 1;

    public static boolean on(int module) {
        return (active & 1 << module) != 0;
    }

    public static void toggle(int module) {
        active ^= 1 << module;
        try {
            Files.writeString(FILE, Integer.toString(active));
        } catch (Exception ignored) {
        }
    }

    public static void load() {
        try {
            active = Integer.parseInt(Files.readString(FILE).trim());
        } catch (Exception ignored) {
        }
    }

    public static void tick(Minecraft mc) {
        if (on(4) && mc.screen == null && mc.options.keyUp.isDown()) mc.player.setSprinting(true);
    }

    public static void draw(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        int y = 6;
        if (on(0)) y = line(g, mc.getFps() + " FPS", y);
        if (on(1)) y = line(g, "XYZ " + mc.player.getBlockX() + " / " + mc.player.getBlockY() + " / " + mc.player.getBlockZ(), y);
        if (on(2)) {
            key(g, "W", 28, y, mc.options.keyUp.isDown());
            key(g, "A", 6, y + 22, mc.options.keyLeft.isDown());
            key(g, "S", 28, y + 22, mc.options.keyDown.isDown());
            key(g, "D", 50, y + 22, mc.options.keyRight.isDown());
        }
        if (on(3)) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (int i = 0; i < slots.length; i++) {
                var stack = mc.player.getItemBySlot(slots[i]);
                if (stack.isEmpty()) continue;
                int iy = g.guiHeight() / 2 - 36 + i * 18;
                g.renderItem(stack, g.guiWidth() - 22, iy);
                if (stack.isDamageableItem()) {
                    String left = Integer.toString(stack.getMaxDamage() - stack.getDamageValue());
                    g.drawString(mc.font, left, g.guiWidth() - 26 - mc.font.width(left), iy + 4, 0xFFFFFFFF);
                }
            }
        }
    }

    private static int line(GuiGraphics g, String text, int y) {
        var font = Minecraft.getInstance().font;
        g.fill(4, y - 2, 10 + font.width(text), y + 10, 0x90000000);
        g.drawString(font, text, 7, y, 0xFFFFFFFF);
        return y + 14;
    }

    private static void key(GuiGraphics g, String name, int x, int y, boolean down) {
        g.fill(x, y, x + 20, y + 20, down ? 0xD0FFFFFF : 0x90000000);
        g.drawCenteredString(Minecraft.getInstance().font, name, x + 10, y + 6, down ? 0xFF000000 : 0xFFFFFFFF);
    }
}
