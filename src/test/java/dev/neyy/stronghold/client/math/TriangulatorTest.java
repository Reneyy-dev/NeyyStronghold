package dev.neyy.stronghold.client.math;

import org.junit.jupiter.api.Test;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class TriangulatorTest {
    @Test
    void intersectsTwoBearings() {
        var result = Triangulator.solve(List.of(
                new EyeMeasurement(0, 0, -45),
                new EyeMeasurement(100, 0, 0)
        )).orElseThrow();

        assertEquals(100.0, result.x(), 1.0e-7);
        assertEquals(100.0, result.z(), 1.0e-7);
        assertEquals(0.0, result.rmsLineError(), 1.0e-7);
        assertFalse(result.behindOneOrMoreThrows());
    }

    @Test
    void rejectsParallelBearings() {
        assertTrue(Triangulator.solve(List.of(
                new EyeMeasurement(0, 0, 0),
                new EyeMeasurement(100, 0, 0)
        )).isEmpty());
    }

    @Test
    void flagsNarrowAngle() {
        var result = Triangulator.solve(List.of(
                new EyeMeasurement(0, 0, 0),
                new EyeMeasurement(100, 0, 2)
        )).orElseThrow();

        assertTrue(result.narrowAngle());
    }

    @Test
    void fitsThreeBearings() {
        var result = Triangulator.solve(List.of(
                new EyeMeasurement(0, 0, -45),
                new EyeMeasurement(100, 0, 0),
                new EyeMeasurement(0, 100, -90)
        )).orElseThrow();

        assertEquals(100.0, result.x(), 1.0e-7);
        assertEquals(100.0, result.z(), 1.0e-7);
    }
}
