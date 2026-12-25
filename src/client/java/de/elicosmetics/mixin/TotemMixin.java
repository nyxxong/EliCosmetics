package de.elicosmetics.mixin;

import de.elicosmetics.EliCosmetics;
import de.elicosmetics.Settings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.TotemParticle;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Färbt Totem-Partikel in der Farbe des Spielers, an dem sie entstehen. */
@Mixin(TotemParticle.class)
public class TotemMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void elicosmetics$tint(CallbackInfo ci) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        SingleQuadParticle particle = (SingleQuadParticle) (Object) this;
        var pos = particle.getBoundingBox().getCenter();
        Player nearest = null;
        double best = 9;
        for (Player p : level.players()) {
            double d = p.getBoundingBox().getCenter().distanceToSqr(pos);
            if (d < best) {
                best = d;
                nearest = p;
            }
        }
        if (nearest == null) return;
        int choice = Settings.get(EliCosmetics.dataFor(nearest), Settings.TOTEM);
        if (choice == 0) return;
        int rgb = choice == 9 ? java.awt.Color.HSBtoRGB((float) Math.random(), 0.85f, 1) : Settings.COLORS[choice - 1];
        float light = 0.8f + (float) Math.random() * 0.2f;
        particle.setColor(((rgb >> 16) & 255) / 255f * light, ((rgb >> 8) & 255) / 255f * light, (rgb & 255) / 255f * light);
    }
}
