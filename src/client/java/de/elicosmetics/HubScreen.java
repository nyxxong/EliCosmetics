package de.elicosmetics;

public class HubScreen extends FlatScreen {
    public HubScreen() {
        super("Menü", 370, 236);
    }

    @Override
    protected void init() {
        super.init();
        tile(10, 26, 173, "✦ Cosmetics", false, () -> minecraft.setScreen(new CosmeticsScreen()));
        tile(187, 26, 173, "♫ Emotes", false, () -> minecraft.setScreen(new EmoteScreen()));
        tile(10, 49, 40, "-10", false, () -> Modules.changeFov(-10));
        String fov = Modules.fov == 0 ? "FOV: normal (Klick = Reset)" : "FOV: " + Modules.fov + " (Klick = Reset)";
        tile(54, 49, 262, fov, Modules.fov != 0, () -> {
            Modules.fov = 0;
            Modules.save();
        });
        tile(320, 49, 40, "+10", false, () -> Modules.changeFov(10));
        for (int i = 0; i < Modules.NAMES.length; i++) {
            int module = i;
            tile(10 + (i % 3) * 118, 74 + (i / 3) * 22, 114, Modules.NAMES[i] + (Modules.on(i) ? " §aAN" : " §cAUS"),
                    Modules.on(i), () -> Modules.toggle(module));
        }
    }
}
