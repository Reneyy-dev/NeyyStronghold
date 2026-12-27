package dev.neyy.stronghold.client.math;

import java.util.function.DoubleBinaryOperator;

/**
 * Horizontal server movement of a 1.21.1 Eye of Ender. The dropped item spawns where the flight ends,
 * so replaying the flight tells which candidate chunk the Eye was steering to.
 */
public final class EyeFlight {
    private static final int FIRST_DROP_TICK = 80;
    private static final int LAST_DROP_TICK = 82;
    private static final double TOLERANCE = 1.0e-8;

    private EyeFlight() {
    }

    /** Position as {x, z} after each tick; index 0 is the start. */
    static double[][] path(double startX, double startZ, int chunkX, int chunkZ, DoubleBinaryOperator atan2) {
        double distance = Math.hypot(chunkX - startX, chunkZ - startZ);
        double goalX = startX + (chunkX - startX) / distance * 12.0;
        double goalZ = startZ + (chunkZ - startZ) / distance * 12.0;
        double[][] path = new double[LAST_DROP_TICK + 1][];
        double x = startX;
        double z = startZ;
        double vx = 0.0;
        double vz = 0.0;
        path[0] = new double[]{x, z};
        for (int tick = 1; tick <= LAST_DROP_TICK; tick++) {
            double nextX = x + vx;
            double nextZ = z + vz;
            double dx = goalX - nextX;
            double dz = goalZ - nextZ;
            float left = (float) Math.sqrt(dx * dx + dz * dz);
            float heading = (float) atan2.applyAsDouble(dz, dx);
            double speed = Math.sqrt(vx * vx + vz * vz);
            speed += 0.0025 * (left - speed);
            if (left < 1.0f) {
                speed *= 0.8;
            }
            vx = Math.cos(heading) * speed;
            vz = Math.sin(heading) * speed;
            x = nextX;
            z = nextZ;
            path[tick] = new double[]{x, z};
        }
        return path;
    }

    public static boolean landsAt(double startX, double startZ, Candidate candidate, double dropX, double dropZ,
                                  DoubleBinaryOperator atan2) {
        double[][] path = path(startX, startZ, candidate.x(), candidate.z(), atan2);
        for (int tick = FIRST_DROP_TICK; tick <= LAST_DROP_TICK; tick++) {
            if (Math.abs(path[tick][0] - dropX) < TOLERANCE && Math.abs(path[tick][1] - dropZ) < TOLERANCE) {
                return true;
            }
        }
        return false;
    }
}
