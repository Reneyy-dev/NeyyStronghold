package dev.neyy.stronghold.client;

import dev.neyy.stronghold.client.math.Candidate;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Locale;

/** Raw auto-mode readings, so the real angle error can be measured against a found staircase. */
final class ThrowLog {
    private ThrowLog() {
    }

    static void write(double startX, double startZ, double endX, double endZ, double yaw, List<Candidate> ranked) {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("neyystronghold-throws.csv");
        Candidate top = ranked.isEmpty() ? null : ranked.get(0);
        String row = String.format(Locale.ROOT, "%.6f,%.6f,%.6f,%.6f,%.6f,%s,%s,%s%n",
                startX, startZ, endX, endZ, yaw,
                top == null ? "" : top.x() + 4, top == null ? "" : top.z() + 4,
                top == null ? "" : String.format(Locale.ROOT, "%.4f", top.probability()));
        try {
            if (!Files.exists(file)) {
                Files.writeString(file, "start_x,start_z,end_x,end_z,yaw,top_x,top_z,probability\n");
            }
            Files.writeString(file, row, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("[NeyyStronghold] Could not write throw log: " + e.getMessage());
        }
    }
}
