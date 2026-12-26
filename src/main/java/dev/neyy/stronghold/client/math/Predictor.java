package dev.neyy.stronghold.client.math;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Bayesian ranking of candidate chunks. No biome snapping. */
public final class Predictor {
    private static final int[] RING_COUNTS = {3, 6, 10, 15, 21, 28, 36, 9};
    private static final double BIOME_SHIFT = 112.0;
    private static final double SEARCH_RADIUS = 24500.0;
    private static final double STEP = 12.0;
    private static final double REACH_BIN = 8.0;
    private static final double MAX_REACH = 26000.0;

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

    /** Fraction of a ring's radial segment at this angle that is closer to the player than reach. */
    private static double closerFraction(double px, double pz, double reach, double angle, double inner) {
        double along = px * Math.cos(angle) + pz * Math.sin(angle);
        double disc = along * along - (px * px + pz * pz) + reach * reach;
        if (disc <= 0) {
            return 0.0;
        }
        double root = Math.sqrt(disc);
        double overlap = Math.min(inner + 1536.0, along + root) - Math.max(inner, along - root);
        return Math.max(0.0, overlap) / 1536.0;
    }

    /** Share of a whole ring closer than reach, tabulated because it does not depend on the candidate. */
    private static double ringShare(double[] table, double px, double pz, double reach, double inner) {
        double position = reach / REACH_BIN;
        int low = (int) position;
        for (int bin = low; bin <= low + 1; bin++) {
            if (table[bin] < 0) {
                double sum = 0.0;
                for (int i = 0; i < 90; i++) {
                    sum += closerFraction(px, pz, bin * REACH_BIN, 2.0 * Math.PI * i / 90, inner);
                }
                table[bin] = sum / 90;
            }
        }
        return table[low] + (table[low + 1] - table[low]) * (position - low);
    }

    private static double[][] emptyTables(double px, double pz) {
        int bins = (int) ((MAX_REACH + 2 * Math.hypot(px, pz)) / REACH_BIN) + 4;
        double[][] tables = new double[RING_COUNTS.length][bins];
        for (double[] table : tables) {
            Arrays.fill(table, -1.0);
        }
        return tables;
    }

    /** Log probability that no other stronghold is closer to the player than this candidate. */
    private static double logNearest(double[][] tables, double px, double pz, double x, double z) {
        double reach = Math.hypot(x - px, z - pz);
        double radius = Math.hypot(x, z);
        double angle = Math.atan2(z, x);
        double result = 0.0;
        for (int ring = 0; ring < RING_COUNTS.length; ring++) {
            double inner = 1280.0 + 3072.0 * ring;
            if (reach + Math.hypot(px, pz) <= inner) {
                break;
            }
            int count = RING_COUNTS[ring];
            boolean own = radius >= inner - BIOME_SHIFT && radius <= inner + 1536.0 + BIOME_SHIFT;
            if (own) {
                // Strongholds in one ring are evenly spaced, so the others sit at known angles.
                for (int k = 1; k < count; k++) {
                    double f = closerFraction(px, pz, reach, angle + 2.0 * Math.PI * k / count, inner);
                    result += Math.log(Math.max(1.0e-9, 1.0 - f));
                }
            } else {
                double share = ringShare(tables[ring], px, pz, reach, inner);
                result += count * Math.log(Math.max(1.0e-9, 1.0 - share));
            }
        }
        return result;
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

        // The nearest-stronghold term is costly, so only chunks that fit the angles get it.
        double cutoff = best - 30.0;
        List<double[][]> tables = throwsList.stream().map(m -> emptyTables(m.x(), m.z())).toList();
        best = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < chunks.size(); i++) {
            double score = scores.get(i);
            if (score < cutoff) {
                score = Double.NEGATIVE_INFINITY;
            } else {
                for (int t = 0; t < throwsList.size(); t++) {
                    EyeMeasurement m = throwsList.get(t);
                    score += logNearest(tables.get(t), m.x(), m.z(), chunks.get(i)[0], chunks.get(i)[1])
                            / throwsList.size();
                }
            }
            scores.set(i, score);
            best = Math.max(best, score);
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
                .anyMatch(m -> Math.abs(m.errorTo(top.x(), top.z())) > Math.max(0.1, 4.0 * m.sigmaDegrees()));
    }
}
