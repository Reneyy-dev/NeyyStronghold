package dev.neyy.stronghold.client.math;

import java.util.Locale;

/** x and z are the chunk's north-west corner, which is where the Eye flies. */
public record Candidate(int x, int z, double probability) {
    public double distanceFrom(double playerX, double playerZ) {
        return Math.hypot(x + 4 - playerX, z + 4 - playerZ);
    }

    /** Degrees to turn from the player's yaw to face the staircase; positive means right. */
    public double turnFrom(double playerX, double playerZ, double yaw) {
        double bearing = Math.toDegrees(Math.atan2(-(x + 4 - playerX), z + 4 - playerZ));
        return Math.IEEEremainder(bearing - yaw, 360.0);
    }

    /** Rounded down, and never shown as certain because the model cannot prove it. */
    public String chance() {
        if (probability >= 0.999) {
            return ">99.9%";
        }
        if (probability < 0.001) {
            return "<0.1%";
        }
        return String.format(Locale.ROOT, "%.1f%%", Math.floor(probability * 1000) / 10);
    }
}
