package dev.neyy.stronghold.client;

import dev.neyy.stronghold.client.math.EyeMeasurement;
import dev.neyy.stronghold.client.math.TriangulationResult;
import dev.neyy.stronghold.client.math.Triangulator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class CaptureSession {
    private static final int MAX_MEASUREMENTS = 12;
    private final List<EyeMeasurement> measurements = new ArrayList<>();

    public boolean add(double x, double z, double yawDegrees) {
        if (measurements.size() >= MAX_MEASUREMENTS) {
            return false;
        }
        measurements.add(new EyeMeasurement(x, z, yawDegrees));
        return true;
    }

    public boolean undo() {
        if (measurements.isEmpty()) {
            return false;
        }
        measurements.remove(measurements.size() - 1);
        return true;
    }

    public void clear() {
        measurements.clear();
    }

    public int size() {
        return measurements.size();
    }

    public List<EyeMeasurement> measurements() {
        return Collections.unmodifiableList(measurements);
    }

    public Optional<TriangulationResult> result() {
        return Triangulator.solve(measurements);
    }
}
