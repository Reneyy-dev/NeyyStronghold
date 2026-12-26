package dev.neyy.stronghold.client.math;

import org.junit.jupiter.api.Test;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PredictorTest {
    private static EyeMeasurement aim(double x, double z, double sigma) {
        double yaw = Math.toDegrees(Math.atan2(-(1600 - x), 1600 - z));
        return new EyeMeasurement(x, z, yaw, sigma);
    }

    @Test
    void findsTargetFromTwoThrows() {
        var top = Predictor.rank(List.of(aim(0, 0, 0.1), aim(1200, 0, 0.1)), 3).get(0);

        assertEquals(1600, top.x());
        assertEquals(1600, top.z());
        assertTrue(top.probability() > 0.5);
    }

    @Test
    void flagsBadThrow() {
        var bad = new EyeMeasurement(800, 0, 40, 0.1);
        var list = List.of(aim(0, 0, 0.1), aim(1200, 0, 0.1), bad);
        var top = Predictor.rank(list, 1).get(0);

        assertTrue(Predictor.inconsistent(list, top));
    }

    @Test
    void noPriorInsideFirstRing() {
        assertEquals(0.0, Predictor.prior(100, 100));
    }
}
