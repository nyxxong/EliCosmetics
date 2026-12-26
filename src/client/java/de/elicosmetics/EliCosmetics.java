package de.elicosmetics;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EliCosmetics implements ClientModInitializer {
    private static final Map<UUID, Integer> OTHERS = new HashMap<>();
    private static final Map<UUID, Integer> EMOTES = new HashMap<>();
    private static int ownEmote;
    private static CameraType cameraBefore;
    private int age, lastSent = -1;

    public static int emoteFor(int entityId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(entityId) instanceof Player p)) return 0;
        return p == mc.player ? ownEmote : EMOTES.getOrDefault(p.getUUID(), 0);
    }

    public static int ownEmote() {
        return ownEmote;
    }

    /** 0 beendet das Emote. */
    public static void playEmote(int emote) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        ownEmote = emote;
        if (emote != 0 && mc.options.getCameraType().isFirstPerson()) {
            cameraBefore = mc.options.getCameraType();
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        } else if (emote == 0 && cameraBefore != null) {
            mc.options.setCameraType(cameraBefore);
            cameraBefore = null;
        }
        if (ClientPlayNetworking.canSend(EmotePayload.TYPE)) {
            ClientPlayNetworking.send(new EmotePayload(mc.player.getUUID(), emote));
        }
    }


    public static int dataFor(int entityId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(entityId) instanceof Player p)) return 0;
        return dataFor(p);
    }

    public static int dataFor(Player p) {
        return p == Minecraft.getInstance().player ? Settings.data : OTHERS.getOrDefault(p.getUUID(), 0);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void onInitializeClient() {
        Settings.load();
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof AvatarRenderer<?>) {
                helper.register(new CosmeticLayer((RenderLayerParent<AvatarRenderState, PlayerModel>) (Object) renderer));
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(SyncPayload.TYPE,
                (payload, context) -> OTHERS.put(payload.player(), payload.data()));
        ClientPlayNetworking.registerGlobalReceiver(EmotePayload.TYPE,
                (payload, context) -> EMOTES.put(payload.player(), payload.emote()));
        Modules.load();
        KeyMapping.Category client = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("elicosmetics", "client"));
        KeyMapping hub = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.elicosmetics.hub", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, client));
        KeyMapping emotes = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.elicosmetics.emotes", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, client));
        KeyMapping zoom = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.elicosmetics.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, client));
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("elicosmetics", "hud"), (g, tick) -> Modules.draw(g));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (hub.consumeClick()) if (mc.screen == null) mc.setScreen(new HubScreen());
            while (emotes.consumeClick()) if (mc.screen == null) mc.setScreen(new EmoteScreen());
            if (mc.player == null) return;
            Modules.tick(mc);
            Modules.zooming = zoom.isDown();
            // Loslaufen oder Springen beendet das Emote
            if (ownEmote != 0 && (mc.options.keyUp.isDown() || mc.options.keyDown.isDown() || mc.options.keyLeft.isDown()
                    || mc.options.keyRight.isDown() || mc.options.keyJump.isDown())) playEmote(0);
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> {
            OTHERS.clear();
            EMOTES.clear();
            ownEmote = 0;
            lastSent = -1;
        });

        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("elicosmetics", "main"));
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.elicosmetics.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_U, category));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new CosmeticsScreen());
            }
            if (mc.player == null || mc.level == null) return;
            if (lastSent != Settings.data && ClientPlayNetworking.canSend(SyncPayload.TYPE)) {
                lastSent = Settings.data;
                ClientPlayNetworking.send(new SyncPayload(mc.player.getUUID(), lastSent));
            }
            if (mc.isPaused()) return;
            age++;
            for (var p : mc.level.players()) {
                if (!p.isInvisible() && p.distanceToSqr(mc.player) < 48 * 48) particles(mc, p);
            }
        });
    }

    private void particles(Minecraft mc, Player p) {
        int data = dataFor(p);
        int trail = Settings.get(data, Settings.TRAIL);
        // Position vergleichen, weil andere Spieler keine verlässliche Geschwindigkeit haben
        double dx = p.getX() - p.xo, dz = p.getZ() - p.zo;
        if (trail > 0 && dx * dx + dz * dz > 0.001 && age % 3 == 0) {
            ParticleOptions type = switch (trail) {
                case 1 -> ParticleTypes.FLAME;
                case 2 -> ParticleTypes.SOUL_FIRE_FLAME;
                case 3 -> ParticleTypes.HEART;
                case 4 -> ParticleTypes.NOTE;
                default -> ParticleTypes.END_ROD;
            };
            add(mc, type, p.getX() - dx * 2, p.getY() + 0.15, p.getZ() - dz * 2);
        }
    }

    private void add(Minecraft mc, ParticleOptions type, double x, double y, double z) {
        mc.level.addParticle(type, x, y, z, 0, 0, 0);
    }
}
