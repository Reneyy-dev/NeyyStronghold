package dev.neyy.stronghold.client.math;

public record TriangulationResult(
        double x,
        double z,
        double rmsLineError,
        boolean behindOneOrMoreThrows,
        boolean narrowAngle,
        int measurementCount
) {
    public double distanceFrom(double playerX, double playerZ) {
        return Math.hypot(x - playerX, z - playerZ);
    }
}
