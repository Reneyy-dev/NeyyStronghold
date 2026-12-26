package dev.neyy.stronghold.client;

import dev.neyy.stronghold.client.math.EyeMeasurement;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import org.lwjgl.glfw.GLFW;

public final class NeyyStrongholdClient implements ClientModInitializer {
    public static final CaptureSession SESSION = new CaptureSession();
    private static final double MANUAL_SIGMA = 0.5;
    private boolean openRequested;

    @Override
    public void onInitializeClient() {
        Settings.load();
        KeyBinding captureKey = register("key.neyystronghold.capture", GLFW.GLFW_KEY_H);
        KeyBinding panelKey = register("key.neyystronghold.panel", GLFW.GLFW_KEY_G);

        HudOverlay.register();
        ClientEntityEvents.ENTITY_LOAD.register((entity, world) -> EyeTracker.onLoad(entity));
        // Disconnect fires on the network thread, so the reset is handed to the client thread.
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
            SESSION.clear();
            EyeTracker.clear();
        }));

        // Opening a screen inside the command would be undone when chat closes, so defer to the next tick.
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(
                ClientCommandManager.literal("ns").executes(context -> {
                    openRequested = true;
                    return 1;
                })));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            EyeTracker.tick(client);
            while (captureKey.wasPressed()) {
                captureManual(client);
            }
            boolean pressed = false;
            while (panelKey.wasPressed()) {
                pressed = true;
            }
            if ((pressed || openRequested) && client.player != null && client.currentScreen == null) {
                openRequested = false;
                client.setScreen(new StrongholdScreen());
            }
        });
    }

    private static void captureManual(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            return;
        }
        String key;
        if (Settings.auto) {
            key = "ns.auto.active";
        } else if (!World.OVERWORLD.equals(client.world.getRegistryKey())) {
            key = "ns.overworld";
        } else if (client.player.getVelocity().horizontalLengthSquared() > 0.0025) {
            key = "ns.moving";
        } else {
            boolean added = SESSION.add(new EyeMeasurement(client.player.getX(), client.player.getZ(),
                    client.player.getYaw(), MANUAL_SIGMA));
            key = added ? "ns.saved" : "ns.full";
        }
        client.player.sendMessage(Text.translatable(key), true);
    }

    private static KeyBinding register(String key, int code) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyBinding(key, InputUtil.Type.KEYSYM, code, "category.neyystronghold"));
    }
}
