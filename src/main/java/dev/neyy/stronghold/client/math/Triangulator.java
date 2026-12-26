package dev.neyy.stronghold.client.math;

import java.util.List;
import java.util.Optional;

/** Least-squares intersection of horizontal Eye-of-Ender bearing rays. */
public final class Triangulator {
    private static final double MIN_DETERMINANT = 1.0e-8;
    private static final double MIN_FORWARD_DOT = -1.0;

    private static final double MIN_SPREAD = Math.sin(Math.toRadians(5.0));

    private Triangulator() {
    }

    public static Optional<TriangulationResult> solve(List<EyeMeasurement> measurements) {
        if (measurements == null || measurements.size() < 2) {
            return Optional.empty();
        }

        double a00 = 0.0;
        double a01 = 0.0;
        double a11 = 0.0;
        double b0 = 0.0;
        double b1 = 0.0;

        for (EyeMeasurement measurement : measurements) {
            double dx = measurement.directionX();
            double dz = measurement.directionZ();

            // The normal vector is perpendicular to the bearing direction.
            double nx = -dz;
            double nz = dx;
            double projection = nx * measurement.x() + nz * measurement.z();

            a00 += nx * nx;
            a01 += nx * nz;
            a11 += nz * nz;
            b0 += nx * projection;
            b1 += nz * projection;
        }

        double determinant = a00 * a11 - a01 * a01;
        if (!Double.isFinite(determinant) || Math.abs(determinant) < MIN_DETERMINANT) {
            return Optional.empty();
        }

        double resultX = (b0 * a11 - b1 * a01) / determinant;
        double resultZ = (a00 * b1 - a01 * b0) / determinant;
        if (!Double.isFinite(resultX) || !Double.isFinite(resultZ)) {
            return Optional.empty();
        }

        double squaredError = 0.0;
        boolean behind = false;
        for (EyeMeasurement measurement : measurements) {
            double dx = measurement.directionX();
            double dz = measurement.directionZ();
            double nx = -dz;
            double nz = dx;

            double offsetX = resultX - measurement.x();
            double offsetZ = resultZ - measurement.z();
            double perpendicularDistance = nx * offsetX + nz * offsetZ;
            squaredError += perpendicularDistance * perpendicularDistance;

            double forwardDistance = dx * offsetX + dz * offsetZ;
            if (forwardDistance < MIN_FORWARD_DOT) {
                behind = true;
            }
        }

        double rmsError = Math.sqrt(squaredError / measurements.size());
        return Optional.of(new TriangulationResult(
                resultX,
                resultZ,
                rmsError,
                behind,
                isNarrow(measurements),
                measurements.size()
        ));
    }

    private static boolean isNarrow(List<EyeMeasurement> measurements) {
        for (EyeMeasurement a : measurements) {
            for (EyeMeasurement b : measurements) {
                double cross = a.directionX() * b.directionZ() - a.directionZ() * b.directionX();
                if (Math.abs(cross) >= MIN_SPREAD) {
                    return false;
                }
            }
        }
        return true;
    }
}
