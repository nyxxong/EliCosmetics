package de.elicosmetics;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

public class CosmeticsScreen extends Screen {
    public CosmeticsScreen() {
        super(Component.literal("EliCosmetics"));
    }

    @Override
    protected void init() {
        option(0, () -> "Heiligenschein: " + onOff(Settings.halo), () -> Settings.halo = !Settings.halo);
        option(1, () -> "Flügel: " + onOff(Settings.wings), () -> Settings.wings = !Settings.wings);
        option(2, () -> "Aura: " + onOff(Settings.aura), () -> Settings.aura = !Settings.aura);
        option(3, () -> "Farbe: " + Settings.COLOR_NAMES[Settings.color],
                () -> Settings.color = (Settings.color + 1) % Settings.COLORS.length);
        option(4, () -> "Spur: " + Settings.TRAILS[Settings.trail],
                () -> Settings.trail = (Settings.trail + 1) % Settings.TRAILS.length);
        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
                .bounds(20, 48 + 5 * 24 + 8, 150, 20).build());
    }

    // Knöpfe links, damit man die Figur in der F5-Ansicht sieht
    private void option(int row, Supplier<String> label, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label.get()), b -> {
            action.run();
            b.setMessage(Component.literal(label.get()));
        }).bounds(20, 48 + row * 24, 150, 20).build());
    }

    private static String onOff(boolean value) {
        return value ? "AN" : "AUS";
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(10, 20, 180, 48 + 6 * 24 + 14, 0xB0000000);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "EliCosmetics", 95, 30, 0xFFFFD700);
    }

    @Override
    public void removed() {
        Settings.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
