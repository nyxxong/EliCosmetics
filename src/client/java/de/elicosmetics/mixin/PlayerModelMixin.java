package de.elicosmetics.mixin;

import de.elicosmetics.EliCosmetics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Körperhaltungen für die Emotes. */
@Mixin(PlayerModel.class)
public class PlayerModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void elicosmetics$pose(AvatarRenderState state, CallbackInfo ci) {
        HumanoidModel<?> m = (HumanoidModel<?>) (Object) this;
        float age = state.ageInTicks;
        switch (EliCosmetics.emoteFor(state.id)) {
            case 1 -> { // sitzen, eine Hand am Lenkrad, eine lässig draußen
                m.rightLeg.xRot = -1.5f;
                m.leftLeg.xRot = -1.5f;
                m.rightLeg.yRot = 0.1f;
                m.leftLeg.yRot = -0.1f;
                m.rightArm.xRot = -1.2f;
                m.leftArm.xRot = -0.3f;
                m.leftArm.zRot = -0.9f;
            }
            case 2 -> { // eine Hand hält den Stapel, die andere wirft
                m.leftArm.xRot = -1.3f;
                m.leftArm.yRot = 0.4f;
                m.rightArm.xRot = -1.45f + (float) Math.sin(age * 0.7f) * 0.25f;
                m.rightArm.yRot = -0.1f + (float) Math.cos(age * 0.7f) * 0.35f;
            }
            case 3 -> {
                m.head.xRot = 0.5f;
                m.head.yRot = -0.5f;
                m.rightArm.xRot = -1.7f;
                m.rightArm.yRot = -0.9f;
                m.leftArm.xRot = -0.2f;
                m.leftArm.zRot = -2.0f;
            }
            case 4 -> {
                m.rightArm.xRot = 0;
                m.rightArm.zRot = 2.5f + (float) Math.sin(age * 0.6f) * 0.35f;
            }
            default -> {
            }
        }
    }
}
