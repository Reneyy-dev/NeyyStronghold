package dev.neyy.stronghold.client.math;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Bayesian ranking of candidate chunks. No biome snapping or nearest-stronghold correction. */
public final class Predictor {
    private static final int[] RING_COUNTS = {3, 6, 10, 15, 21, 28, 36, 9};
    private static final double BIOME_SHIFT = 112.0;
    private static final double SEARCH_RADIUS = 24500.0;
    private static final double STEP = 12.0;

    private Predictor() {
    }

    static double prior(double x, double z) {
        double radius = Math.hypot(x, z);
        for (int ring = 0; ring < RING_COUNTS.length; ring++) {
            double inner = 1280.0 + 3072.0 * ring;
            double outer = inner + 1536.0;
            if (radius >= inner - BIOME_SHIFT && radius <= outer + BIOME_SHIFT) {
                return RING_COUNTS[ring] / (outer * outer - inner * inner);
            }
        }
        return 0.0;
    }

    public static List<Candidate> rank(List<EyeMeasurement> throwsList, int limit) {
        if (throwsList.isEmpty()) {
            return List.of();
        }
        EyeMeasurement base = throwsList.get(0);
        for (EyeMeasurement m : throwsList) {
            if (m.sigmaDegrees() < base.sigmaDegrees()) {
                base = m;
            }
        }

        double yaw = Math.toRadians(base.yawDegrees());
        double dirX = -Math.sin(yaw);
        double dirZ = Math.cos(yaw);
        double spread = Math.tan(Math.toRadians(Math.min(5.0, base.sigmaDegrees() * 5.0)));
        double reach = SEARCH_RADIUS + Math.hypot(base.x(), base.z());

        Set<Long> seen = new HashSet<>();
        List<int[]> chunks = new ArrayList<>();
        List<Double> scores = new ArrayList<>();
        double best = Double.NEGATIVE_INFINITY;

        for (double along = 0; along <= reach; along += STEP) {
            double half = along * spread + 16.0;
            for (double side = -half; side <= half; side += STEP) {
                int x = (int) Math.round((base.x() + dirX * along - dirZ * side) / 16.0) * 16;
                int z = (int) Math.round((base.z() + dirZ * along + dirX * side) / 16.0) * 16;
                if (!seen.add(((long) x << 32) ^ (z & 0xFFFFFFFFL))) {
                    continue;
                }
                double prior = prior(x, z);
                if (prior == 0.0) {
                    continue;
                }
                double score = Math.log(prior);
                for (EyeMeasurement m : throwsList) {
                    double error = m.errorTo(x, z) / m.sigmaDegrees();
                    score -= 0.5 * error * error;
                }
                chunks.add(new int[]{x, z});
                scores.add(score);
                best = Math.max(best, score);
            }
        }

        double total = 0.0;
        List<Candidate> result = new ArrayList<>(chunks.size());
        for (int i = 0; i < chunks.size(); i++) {
            double weight = Math.exp(scores.get(i) - best);
            total += weight;
            result.add(new Candidate(chunks.get(i)[0], chunks.get(i)[1], weight));
        }
        double sum = total;
        result.sort(Comparator.comparingDouble(Candidate::probability).reversed());
        return result.stream().limit(limit)
                .map(c -> new Candidate(c.x(), c.z(), c.probability() / sum))
                .toList();
    }

    /** True when some throw disagrees with the top candidate by more than four sigma. */
    public static boolean inconsistent(List<EyeMeasurement> throwsList, Candidate top) {
        return throwsList.stream()
                .anyMatch(m -> Math.abs(m.errorTo(top.x(), top.z())) > 4.0 * m.sigmaDegrees());
    }
}
