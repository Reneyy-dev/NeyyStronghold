package dev.neyy.stronghold.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public final class CaptureService {
    private CaptureService() {
    }

    public static Text capture(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            return Text.empty();
        }
        if (!World.OVERWORLD.equals(client.world.getRegistryKey())) {
            return Text.translatable("ns.overworld");
        }
        if (client.player.getVelocity().horizontalLengthSquared() > 0.0025) {
            return Text.translatable("ns.moving");
        }

        CaptureSession session = NeyyStrongholdClient.SESSION;
        if (!session.add(client.player.getX(), client.player.getZ(), client.player.getYaw())) {
            return Text.translatable("ns.full");
        }
        return Text.translatable("ns.saved", session.size());
    }
}
