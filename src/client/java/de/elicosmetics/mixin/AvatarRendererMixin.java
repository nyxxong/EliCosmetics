package de.elicosmetics.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.elicosmetics.EliCosmetics;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hydraulik: Auto und Fahrer kippen um die Hinterachse, die Front hüpft. */
@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
    @Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V",
            at = @At("TAIL"))
    private void elicosmetics$hop(AvatarRenderState state, PoseStack pose, float bodyRot, float scale, CallbackInfo ci) {
        if (EliCosmetics.emoteFor(state.id) != 1) return;
        float angle = Math.max(0, (float) Math.sin(state.ageInTicks * 0.35f)) * 0.32f;
        pose.translate(0, 0.2f, 0.7f);
        pose.mulPose(Axis.XP.rotation(angle));
        pose.translate(0, -0.2f, -0.7f);
    }
}
