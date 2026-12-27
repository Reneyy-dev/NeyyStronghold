package dev.neyy.stronghold.client;

import dev.neyy.stronghold.client.math.EyeMeasurement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EyeOfEnderEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** Reads each thrown Eye's flight direction, so the player never has to aim. */
final class EyeTracker {
    private static final double SIGMA = 0.001;
    private static final Map<Entity, Vec3d> EYES = new HashMap<>();

    // The item drops about two seconds after the bearing is read.
    private static final int DROP_WAIT_TICKS = 100;
    private static EyeMeasurement awaiting;
    private static int awaitingTicks;

    private EyeTracker() {
    }

    static void onLoad(Entity entity) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (entity instanceof ItemEntity) {
            onDrop(client, entity);
            return;
        }
        if (!Settings.auto || !(entity instanceof EyeOfEnderEntity) || client.player == null) {
            return;
        }
        // Only eyes that appear on top of the player were thrown by them.
        if (Math.hypot(entity.getX() - client.player.getX(), entity.getZ() - client.player.getZ()) < 3.0) {
            EYES.put(entity, synced(entity));
        }
    }

    static void clear() {
        EYES.clear();
        awaiting = null;
    }

    private static void notify(MinecraftClient client, String key) {
        if (client.player != null) {
            client.player.sendMessage(Text.translatable(key), true);
        }
    }

    // The last position sent by the server, free of client-side motion prediction.
    private static Vec3d synced(Entity entity) {
        return entity.getTrackedPosition().withDelta(0, 0, 0);
    }

    private static void onDrop(MinecraftClient client, Entity item) {
        if (awaiting == null || Math.hypot(item.getX() - awaiting.x(), item.getZ() - awaiting.z()) > 16.0) {
            return;
        }
        Vec3d drop = synced(item);
        CaptureSession session = NeyyStrongholdClient.SESSION;
        boolean confirmed = session.confirm(awaiting, drop.x, drop.z, MathHelper::atan2);
        ThrowLog.drop(awaiting.x(), awaiting.z(), drop.x, drop.z, confirmed, session.candidates());
        if (confirmed) {
            awaiting = null;
            notify(client, "ns.confirmed");
        }
    }

    static void tick(MinecraftClient client) {
        if (awaiting != null && --awaitingTicks <= 0) {
            awaiting = null;
        }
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
            Vec3d end = synced(eye);
            double dx = end.x - start.x;
            double dz = end.z - start.z;
            if (!World.OVERWORLD.equals(client.world.getRegistryKey())) {
                continue;
            }
            // A short flight means the stronghold is almost underfoot and gives no usable bearing.
            if (Math.hypot(dx, dz) < 4.0) {
                notify(client, "ns.read.short");
                continue;
            }
            double yaw = Math.toDegrees(Math.atan2(-dx, dz));
            CaptureSession session = NeyyStrongholdClient.SESSION;
            EyeMeasurement measurement = new EyeMeasurement(start.x, start.z, yaw, SIGMA);
            if (!session.add(measurement)) {
                notify(client, "ns.full");
                continue;
            }
            ThrowLog.write(start.x, start.z, end.x, end.z, yaw, session.candidates());
            notify(client, "ns.saved");
            awaiting = measurement;
            awaitingTicks = DROP_WAIT_TICKS;
        }
    }
}
