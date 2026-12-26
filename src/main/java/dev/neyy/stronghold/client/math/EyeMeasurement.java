package dev.neyy.stronghold.client.math;

/** One Eye of Ender bearing. Sigma is the expected angle error in degrees. */
public record EyeMeasurement(double x, double z, double yawDegrees, double sigmaDegrees) {
    public EyeMeasurement {
        if (!Double.isFinite(x) || !Double.isFinite(z) || !Double.isFinite(yawDegrees) || !(sigmaDegrees > 0)) {
            throw new IllegalArgumentException("Invalid measurement");
        }
    }

    public double errorTo(double targetX, double targetZ) {
        double expected = Math.toDegrees(Math.atan2(-(targetX - x), targetZ - z));
        return Math.IEEEremainder(yawDegrees - expected, 360.0);
    }
}
