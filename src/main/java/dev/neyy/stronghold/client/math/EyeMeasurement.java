package dev.neyy.stronghold.client.math;

/** A player position and horizontal camera yaw captured while aiming at an Eye of Ender. */
public record EyeMeasurement(double x, double z, double yawDegrees) {
    public EyeMeasurement {
        if (!Double.isFinite(x) || !Double.isFinite(z) || !Double.isFinite(yawDegrees)) {
            throw new IllegalArgumentException("Measurement values must be finite");
        }
    }

    public double directionX() {
        return -Math.sin(Math.toRadians(yawDegrees));
    }

    public double directionZ() {
        return Math.cos(Math.toRadians(yawDegrees));
    }
}
