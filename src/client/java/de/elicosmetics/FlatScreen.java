package de.elicosmetics;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Gemeinsamer Stil: dunkles Fenster mit eigenen, flachen Knöpfen. */
public abstract class FlatScreen extends Screen {
    private record Tile(int x, int y, int w, String text, boolean selected, Runnable action) {
        boolean contains(double mx, double my) {
            return mx >= x && my >= y && mx < x + w && my < y + 19;
        }
    }

    private final List<Tile> tiles = new ArrayList<>();
    private final int panelW, panelH;
    protected int left, top;

    protected FlatScreen(String title, int w, int h) {
        super(Component.literal(title));
        panelW = w;
        panelH = h;
    }

    @Override
    protected void init() {
        tiles.clear();
        left = (width - panelW) / 2;
        top = (height - panelH) / 2;
    }

    protected void tile(int x, int y, int w, String text, boolean selected, Runnable action) {
        tiles.add(new Tile(left + x, top + y, w, text, selected, action));
    }

    private static int accent() {
        return 0xFF000000 | Settings.COLORS[Settings.get(Settings.data, Settings.COLOR)];
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(left, top, left + panelW, top + panelH, 0xEE0C0C14);
        g.fill(left, top, left + panelW, top + 2, accent());
        g.drawCenteredString(font, "§lEliClient §r· " + title.getString(), width / 2, top + 9, 0xFFFFFFFF);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        for (Tile t : tiles) {
            g.fill(t.x, t.y, t.x + t.w, t.y + 19, t.contains(mouseX, mouseY) ? 0xFF34344A : 0xFF1F1F2E);
            if (t.selected) g.fill(t.x, t.y, t.x + 3, t.y + 19, accent());
            g.drawCenteredString(font, t.text, t.x + t.w / 2, t.y + 6, t.selected ? 0xFFFFFFFF : 0xFFAAAABB);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (Tile t : tiles) {
            if (t.contains(event.x(), event.y())) {
                t.action.run();
                if (minecraft.screen == this) rebuildWidgets();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
