package dev.neyy.stronghold.client.math;

/** x and z are the chunk's north-west corner, which is where the Eye flies. */
public record Candidate(int x, int z, double probability) {
    public double distanceFrom(double playerX, double playerZ) {
        return Math.hypot(x + 4 - playerX, z + 4 - playerZ);
    }
}
