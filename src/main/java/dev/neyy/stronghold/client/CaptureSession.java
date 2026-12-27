package dev.neyy.stronghold.client;

import dev.neyy.stronghold.client.math.Candidate;
import dev.neyy.stronghold.client.math.EyeFlight;
import dev.neyy.stronghold.client.math.EyeMeasurement;
import dev.neyy.stronghold.client.math.Predictor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleBinaryOperator;

public final class CaptureSession {
    private static final int MAX_MEASUREMENTS = 12;
    private final List<EyeMeasurement> measurements = new ArrayList<>();
    private List<Candidate> candidates = List.of();
    private boolean inconsistent;
    private EyeMeasurement dropSource;
    private double dropX;
    private double dropZ;
    private boolean confirmed;
    private DoubleBinaryOperator atan2;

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

    /** Uses the dropped item position of one throw. Returns false when no candidate explains it. */
    public boolean confirm(EyeMeasurement source, double x, double z, DoubleBinaryOperator atan2) {
        if (!measurements.contains(source)) {
            return false;
        }
        EyeMeasurement previousSource = dropSource;
        double previousX = dropX;
        double previousZ = dropZ;
        this.atan2 = atan2;
        dropSource = source;
        dropX = x;
        dropZ = z;
        recalculate();
        if (confirmed) {
            return true;
        }
        dropSource = previousSource;
        dropX = previousX;
        dropZ = previousZ;
        recalculate();
        return false;
    }

    private void recalculate() {
        List<Candidate> ranked = Predictor.rank(measurements, 200);
        confirmed = false;
        if (dropSource != null && measurements.contains(dropSource)) {
            List<Candidate> matches = ranked.stream()
                    .filter(c -> EyeFlight.landsAt(dropSource.x(), dropSource.z(), c, dropX, dropZ, atan2))
                    .toList();
            if (matches.size() == 1) {
                confirmed = true;
                ranked = List.of(new Candidate(matches.get(0).x(), matches.get(0).z(), 1.0));
            }
        }
        candidates = ranked.stream().limit(3).toList();
        inconsistent = !confirmed && !candidates.isEmpty()
                && Predictor.inconsistent(measurements, candidates.get(0));
    }

    public int size() {
        return measurements.size();
    }

    public List<Candidate> candidates() {
        return candidates;
    }

    public boolean confirmed() {
        return confirmed;
    }

    public boolean inconsistent() {
        return inconsistent;
    }
}
