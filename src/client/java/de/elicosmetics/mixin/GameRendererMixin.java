package de.elicosmetics.mixin;

import de.elicosmetics.Modules;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ändert nur das Sichtfeld der Welt. Für Hand und Items ist useSetting false, die bleiben gleich. */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov(Lnet/minecraft/client/Camera;FZ)F", at = @At("RETURN"), cancellable = true)
    private void elicosmetics$fov(Camera camera, float partialTick, boolean useSetting,
                                  CallbackInfoReturnable<Float> cir) {
        if (!useSetting) return;
        float value = cir.getReturnValueF();
        // Verhältnis statt fester Wert, damit Sprint-Effekte erhalten bleiben
        if (Modules.fov > 0) value *= Modules.fov / (float) Minecraft.getInstance().options.fov().get();
        if (Modules.zooming) value /= 4;
        cir.setReturnValue(Math.min(170, value));
    }
}
