package de.elicosmetics;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

public class CosmeticsScreen extends Screen {
    private static final int W = 300, H = 210;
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
            Button b = Button.builder(Component.literal(Settings.TABS[i]), x -> {
                tab = t;
                rebuildWidgets();
            }).bounds(left + 5 + i * 58, top + 22, 56, 18).build();
            b.active = i != tab;
            addRenderableWidget(b);
        }
        String[] names = Settings.NAMES[tab];
        for (int i = 0; i < names.length; i++) {
            int value = i;
            boolean selected = Settings.get(Settings.data, tab) == i;
            addRenderableWidget(Button.builder(Component.literal((selected ? "✔ " : "") + names[i]), x -> {
                Settings.set(tab, value);
                rebuildWidgets();
            }).bounds(left + 10, top + 46 + i * 19, 140, 18).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Fertig"), x -> onClose())
                .bounds(left + 175, top + H - 26, 110, 20).build());
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(left - 2, top - 2, left + W + 2, top + H + 2, 0xFF000000 | Settings.COLORS[Settings.get(Settings.data, Settings.COLOR)]);
        g.fill(left, top, left + W, top + H, 0xF0101018);
        g.fill(left + 165, top + 46, left + W - 8, top + H - 32, 0xFF1D1D2A);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "✦ EliCosmetics ✦", width / 2, top + 8, 0xFFFFD700);
        if (minecraft.player != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, left + 165, top + 46, left + W - 8, top + H - 32,
                    48, 0.0625f, mouseX, mouseY, minecraft.player);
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
