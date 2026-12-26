package de.elicosmetics;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Modules {
    public static final String[] NAMES = {"FPS", "Koordinaten", "Tasten", "Rüstung", "Auto-Sprint", "CPS", "Ping",
            "Uhrzeit", "Richtung", "Tempo", "MC-Tag", "RAM", "Fadenpunkt", "Item-Warnung", "Kein Wackeln",
            "Kein Hurtcam", "Inventarplätze", "Pfeile", "Totems", "Spielzeit"};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("elicosmetics-hud.txt");
    private static int active = 1;
    /** 0 = Vanilla-FOV aus den Optionen. */
    public static int fov;
    public static boolean zooming;
    private static final List<Long> clicks = new ArrayList<>();
    private static boolean mouseWasDown;
    private static double speed;
    private static final long START = System.currentTimeMillis();

    public static boolean on(int module) {
        return (active & 1 << module) != 0;
    }

    public static void toggle(int module) {
        active ^= 1 << module;
        var options = Minecraft.getInstance().options;
        if (module == 14) options.bobView().set(!on(14));
        if (module == 15) options.damageTiltStrength().set(on(15) ? 0.0 : 1.0);
        save();
    }

    public static void changeFov(int step) {
        int base = fov == 0 ? Minecraft.getInstance().options.fov().get() : fov;
        fov = Math.max(30, Math.min(160, base + step));
        save();
    }

    public static void save() {
        try {
            Files.writeString(FILE, active + " " + fov);
        } catch (Exception ignored) {
        }
    }

    public static void load() {
        try {
            String[] s = Files.readString(FILE).trim().split(" ");
            active = Integer.parseInt(s[0]);
            if (s.length > 1) fov = Integer.parseInt(s[1]);
        } catch (Exception ignored) {
        }
    }

    public static void tick(Minecraft mc) {
        if (on(4) && mc.screen == null && mc.options.keyUp.isDown()) mc.player.setSprinting(true);
        double dx = mc.player.getX() - mc.player.xo, dz = mc.player.getZ() - mc.player.zo;
        speed = Math.sqrt(dx * dx + dz * dz) * 20;
    }

    private static int count(Minecraft mc, net.minecraft.world.item.Item item) {
        var inv = mc.player.getInventory();
        int n = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (inv.getItem(i).is(item)) n += inv.getItem(i).getCount();
        }
        return n;
    }

    public static void draw(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;
        long now = System.currentTimeMillis();
        boolean down = mc.screen == null
                && GLFW.glfwGetMouseButton(mc.getWindow().handle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (down && !mouseWasDown) clicks.add(now);
        mouseWasDown = down;
        clicks.removeIf(t -> now - t > 1000);

        List<String> lines = new ArrayList<>();
        if (on(0)) lines.add(mc.getFps() + " FPS");
        if (on(1)) lines.add("XYZ " + mc.player.getBlockX() + " / " + mc.player.getBlockY() + " / " + mc.player.getBlockZ());
        if (on(5)) lines.add(clicks.size() + " CPS");
        if (on(6) && mc.getConnection() != null) {
            var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) lines.add(info.getLatency() + " ms");
        }
        if (on(7)) lines.add(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) + " Uhr");
        if (on(8)) lines.add("Richtung: " + mc.player.getDirection().getName());
        if (on(9)) lines.add(String.format("%.1f Blöcke/s", speed));
        if (on(10)) lines.add("Tag " + (mc.level.getDayTime() / 24000 + 1));
        if (on(11)) {
            Runtime r = Runtime.getRuntime();
            lines.add("RAM " + (r.totalMemory() - r.freeMemory()) / 1048576 + " / " + r.maxMemory() / 1048576 + " MB");
        }
        if (on(16)) {
            int free = 0;
            for (int i = 0; i < 36; i++) if (mc.player.getInventory().getItem(i).isEmpty()) free++;
            lines.add(free + " Plätze frei");
        }
        if (on(17)) lines.add(count(mc, net.minecraft.world.item.Items.ARROW) + " Pfeile");
        if (on(18)) lines.add(count(mc, net.minecraft.world.item.Items.TOTEM_OF_UNDYING) + " Totems");
        if (on(19)) lines.add("Spielzeit " + (now - START) / 60000 + " min");

        int y = 6;
        for (String text : lines) {
            g.fill(4, y - 2, 10 + mc.font.width(text), y + 10, 0x90000000);
            g.drawString(mc.font, text, 7, y, 0xFFFFFFFF);
            y += 12;
        }
        if (on(2)) {
            key(g, "W", 28, y + 2, mc.options.keyUp.isDown());
            key(g, "A", 6, y + 24, mc.options.keyLeft.isDown());
            key(g, "S", 28, y + 24, mc.options.keyDown.isDown());
            key(g, "D", 50, y + 24, mc.options.keyRight.isDown());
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
        if (on(12)) {
            int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2;
            g.fill(cx - 1, cy - 1, cx + 1, cy + 1, 0xFFFF3355);
        }
        if (on(13)) {
            var held = mc.player.getMainHandItem();
            if (held.isDamageableItem() && held.getMaxDamage() - held.getDamageValue() < held.getMaxDamage() / 10) {
                g.drawCenteredString(mc.font, "Dein Item geht gleich kaputt!", g.guiWidth() / 2, g.guiHeight() / 2 + 16, 0xFFFF5555);
            }
        }
    }

    private static void key(GuiGraphics g, String name, int x, int y, boolean down) {
        g.fill(x, y, x + 20, y + 20, down ? 0xD0FFFFFF : 0x90000000);
        g.drawCenteredString(Minecraft.getInstance().font, name, x + 10, y + 6, down ? 0xFF000000 : 0xFFFFFFFF);
    }
}
