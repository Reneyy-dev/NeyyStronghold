package dev.neyy.stronghold.client.math;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EyeFlightTest {
    @Test
    void matchesRecordedInGameThrow() {
        var path = EyeFlight.path(9.343816, 30.498638, -1328, -768, Math::atan2);
        double best = Double.MAX_VALUE;
        for (double[] point : path) {
            best = Math.min(best, Math.max(Math.abs(point[0] + 1.088867), Math.abs(point[1] - 24.269531)));
        }

        assertTrue(best < 1.0 / 4096);
    }

    @Test
    void onlyTheRealTargetLandsOnTheDrop() {
        var end = EyeFlight.path(9.5, 30.5, -1328, -768, Math::atan2)[81];

        assertTrue(EyeFlight.landsAt(9.5, 30.5, new Candidate(-1328, -768, 1), end[0], end[1], Math::atan2));
        assertTrue(!EyeFlight.landsAt(9.5, 30.5, new Candidate(-1328, -752, 1), end[0], end[1], Math::atan2));
    }
}
