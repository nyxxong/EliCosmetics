package de.elicosmetics;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class EliCosmetics implements ClientModInitializer {
    private int age;

    @Override
    public void onInitializeClient() {
        Settings.load();
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("elicosmetics", "main"));
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.elicosmetics.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_U, category));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new CosmeticsScreen());
            }
            if (mc.player != null && mc.level != null && !mc.isPaused() && !mc.player.isInvisible()) spawn(mc);
        });
    }

    private void spawn(Minecraft mc) {
        age++;
        var p = mc.player;
        boolean thirdPerson = !mc.options.getCameraType().isFirstPerson();
        double yaw = Math.toRadians(p.yBodyRot);
        // Richtungen relativ zum Körper: rechts und hinten
        double rx = Math.cos(yaw), rz = Math.sin(yaw), bx = Math.sin(yaw), bz = -Math.cos(yaw);
        DustParticleOptions dust = new DustParticleOptions(Settings.COLORS[Settings.color], 0.6f);

        if (thirdPerson && Settings.halo && age % 2 == 0) {
            for (int i = 0; i < 12; i++) {
                double a = i * Math.PI / 6;
                add(mc, dust, p.getX() + Math.cos(a) * 0.35, p.getY() + p.getBbHeight() + 0.35, p.getZ() + Math.sin(a) * 0.35);
            }
        }
        if (thirdPerson && Settings.wings && age % 3 == 0) {
            double flap = 0.25 + Math.sin(age * 0.2) * 0.15;
            for (int side = -1; side <= 1; side += 2) {
                for (int i = 1; i <= 8; i++) {
                    double out = i * 0.12, top = 1.3 + Math.sin(i * 0.35) * 0.45;
                    for (double h = top - 0.6 + i * 0.05; h <= top; h += 0.15) {
                        double back = 0.25 + out * flap;
                        add(mc, dust, p.getX() + rx * side * out + bx * back, p.getY() + h,
                                p.getZ() + rz * side * out + bz * back);
                    }
                }
            }
        }
        if (thirdPerson && Settings.aura) {
            double a = age * 0.3;
            add(mc, ParticleTypes.END_ROD, p.getX() + Math.cos(a) * 0.8, p.getY() + 1 + Math.sin(a * 0.5), p.getZ() + Math.sin(a) * 0.8);
        }
        boolean moving = p.getDeltaMovement().horizontalDistanceSqr() > 0.001;
        if (moving && Settings.trail > 0) {
            ParticleOptions type = switch (Settings.trail) {
                case 1 -> ParticleTypes.FLAME;
                case 2 -> ParticleTypes.HEART;
                default -> ParticleTypes.NOTE;
            };
            if (age % 3 == 0) add(mc, type, p.getX() + bx * 0.4, p.getY() + 0.15, p.getZ() + bz * 0.4);
        }
    }

    private void add(Minecraft mc, ParticleOptions type, double x, double y, double z) {
        mc.level.addParticle(type, x, y, z, 0, 0, 0);
    }
}
