package de.elicosmetics;

import net.minecraft.client.CameraType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

import java.util.Random;

public class CosmeticsScreen extends FlatScreen {
    private static final int W = 380, H = 222;
    private static int tab;

    public CosmeticsScreen() {
        super("Cosmetics", W, H);
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < Settings.TABS.length; i++) {
            int t = i;
            tile(8, 28 + i * 21, 76, Settings.TABS[i], i == tab, () -> tab = t);
        }
        String[] names = Settings.NAMES[tab];
        for (int i = 0; i < names.length; i++) {
            int value = i;
            boolean selected = Settings.get(Settings.data, tab) == i;
            tile(92 + (i % 2) * 86, 28 + (i / 2) * 22, 84, names[i], selected,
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

    private void add(String text, int x, int y, int w, Runnable action) {
        tile(x, y, w, text, false, action);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        g.fill(left + W - 112, top + 30, left + W - 8, top + H - 34, 0xFF1D1D2A);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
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
