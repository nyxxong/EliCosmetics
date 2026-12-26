package de.elicosmetics;

public class EmoteScreen extends FlatScreen {
    private static final String[] NAMES = {"Luxus-Limo", "Money Spread", "Dab", "Winken"};

    public EmoteScreen() {
        super("Emotes", 260, 110);
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < NAMES.length; i++) {
            int emote = i + 1;
            tile(10 + (i % 2) * 122, 28 + (i / 2) * 23, 118, NAMES[i], EliCosmetics.ownEmote() == emote, () -> {
                EliCosmetics.playEmote(emote);
                onClose();
            });
        }
        tile(10, 80, 240, "Stopp", false, () -> {
            EliCosmetics.playEmote(0);
            onClose();
        });
    }
}
