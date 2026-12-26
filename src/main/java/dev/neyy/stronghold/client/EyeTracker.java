package dev.neyy.stronghold.client;

import dev.neyy.stronghold.client.math.EyeMeasurement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EyeOfEnderEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** Reads each thrown Eye's flight direction, so the player never has to aim. */
final class EyeTracker {
    private static final double SIGMA = 0.1;
    private static final Map<Entity, Vec3d> EYES = new HashMap<>();

    private EyeTracker() {
    }

    static void onLoad(Entity entity) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!Settings.auto || !(entity instanceof EyeOfEnderEntity) || client.player == null) {
            return;
        }
        // Only eyes that appear on top of the player were thrown by them.
        if (Math.hypot(entity.getX() - client.player.getX(), entity.getZ() - client.player.getZ()) < 3.0) {
            EYES.put(entity, entity.getPos());
        }
    }

    static void tick(MinecraftClient client) {
        if (client.world == null) {
            EYES.clear();
            return;
        }
        Iterator<Map.Entry<Entity, Vec3d>> iterator = EYES.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Entity, Vec3d> entry = iterator.next();
            Entity eye = entry.getKey();
            if (!eye.isRemoved() && eye.age < 40) {
                continue;
            }
            iterator.remove();
            Vec3d start = entry.getValue();
            double dx = eye.getX() - start.x;
            double dz = eye.getZ() - start.z;
            if (Math.hypot(dx, dz) < 4.0 || !World.OVERWORLD.equals(client.world.getRegistryKey())) {
                continue;
            }
            double yaw = Math.toDegrees(Math.atan2(-dx, dz));
            NeyyStrongholdClient.SESSION.add(new EyeMeasurement(start.x, start.z, yaw, SIGMA));
        }
    }
}
