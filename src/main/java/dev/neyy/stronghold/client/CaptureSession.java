package dev.neyy.stronghold.client;

import dev.neyy.stronghold.client.math.Candidate;
import dev.neyy.stronghold.client.math.EyeMeasurement;
import dev.neyy.stronghold.client.math.Predictor;

import java.util.ArrayList;
import java.util.List;

public final class CaptureSession {
    private static final int MAX_MEASUREMENTS = 12;
    private final List<EyeMeasurement> measurements = new ArrayList<>();
    private List<Candidate> candidates = List.of();
    private boolean inconsistent;

    public boolean add(EyeMeasurement measurement) {
        if (measurements.size() >= MAX_MEASUREMENTS) {
            return false;
        }
        measurements.add(measurement);
        recalculate();
        return true;
    }

    public boolean undo() {
        if (measurements.isEmpty()) {
            return false;
        }
        measurements.remove(measurements.size() - 1);
        recalculate();
        return true;
    }

    public void clear() {
        measurements.clear();
        recalculate();
    }

    private void recalculate() {
        candidates = Predictor.rank(measurements, 3);
        inconsistent = !candidates.isEmpty() && Predictor.inconsistent(measurements, candidates.get(0));
    }

    public int size() {
        return measurements.size();
    }

    public List<Candidate> candidates() {
        return candidates;
    }

    public boolean inconsistent() {
        return inconsistent;
    }
}
