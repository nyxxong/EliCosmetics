package de.elicosmetics;

import net.minecraft.client.CameraType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

import java.util.Random;

public class CosmeticsScreen extends Screen {
    private static final int W = 380, H = 222;
    private static int tab;
    private int left, top;

    public CosmeticsScreen() {
        super(Component.literal("EliCosmetics"));
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        for (int i = 0; i < Settings.TABS.length; i++) {
            int t = i;
            add((i == tab ? "▶ " : "") + Settings.TABS[i], 8, 28 + i * 21, 76, () -> tab = t).active = i != tab;
        }
        String[] names = Settings.NAMES[tab];
        for (int i = 0; i < names.length; i++) {
            int value = i;
            boolean selected = Settings.get(Settings.data, tab) == i;
            add((selected ? "§a✔ " : "") + names[i], 92 + (i % 2) * 86, 28 + (i / 2) * 22, 84,
                    () -> Settings.set(tab, value));
        }
        add("Zufall", 92, H - 28, 54, () -> {
            Random r = new Random();
            for (int slot = 0; slot < Settings.NAMES.length; slot++) Settings.set(slot, r.nextInt(Settings.NAMES[slot].length));
        });
        add("Alles aus", 150, H - 28, 54, () -> Settings.data = 0);
        add("F5-Ansicht", 208, H - 28, 62, () -> {
            minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            onClose();
        });
        add("Fertig", W - 100, H - 28, 92, this::onClose);
    }

    private Button add(String text, int x, int y, int w, Runnable action) {
        return addRenderableWidget(Button.builder(Component.literal(text), b -> {
            action.run();
            if (minecraft.screen == this) rebuildWidgets();
        }).bounds(left + x, top + y, w, 19).build());
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int accent = 0xFF000000 | Settings.COLORS[Settings.get(Settings.data, Settings.COLOR)];
        g.fill(left, top, left + W, top + H, 0xF00E0E16);
        g.fill(left, top, left + W, top + 22, 0xFF1A1A28);
        g.fill(left, top + 22, left + W, top + 24, accent);
        g.fill(left + W - 112, top + 30, left + W - 8, top + H - 34, 0xFF1D1D2A);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "✦ EliCosmetics ✦", width / 2, top + 7, 0xFFFFD700);
        if (minecraft.player != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, left + W - 112, top + 30, left + W - 8, top + H - 34,
                    52, 0.0625f, mouseX, mouseY, minecraft.player);
        }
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
