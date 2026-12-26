package de.elicosmetics;

public class HubScreen extends FlatScreen {
    public HubScreen() {
        super("Menü", 260, 150);
    }

    @Override
    protected void init() {
        super.init();
        tile(10, 28, 118, "✦ Cosmetics", false, () -> minecraft.setScreen(new CosmeticsScreen()));
        tile(132, 28, 118, "♫ Emotes", false, () -> minecraft.setScreen(new EmoteScreen()));
        for (int i = 0; i < Modules.NAMES.length; i++) {
            int module = i;
            tile(10 + (i % 2) * 122, 56 + (i / 2) * 23, 118, Modules.NAMES[i] + (Modules.on(i) ? " §aAN" : " §cAUS"),
                    Modules.on(i), () -> Modules.toggle(module));
        }
    }
}
