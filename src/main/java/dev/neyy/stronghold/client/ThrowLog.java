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

    static void drop(double startX, double startZ, double dropX, double dropZ, boolean confirmed,
                     List<Candidate> ranked) {
        Candidate top = ranked.isEmpty() ? null : ranked.get(0);
        String row = String.format(Locale.ROOT, "%.6f,%.6f,%.12f,%.12f,%s,%s,%s%n",
                startX, startZ, dropX, dropZ, confirmed,
                top == null ? "" : top.x() + 4, top == null ? "" : top.z() + 4);
        append("neyystronghold-drops.csv", "start_x,start_z,drop_x,drop_z,confirmed,top_x,top_z\n", row);
    }

    static void write(double startX, double startZ, double endX, double endZ, double yaw, List<Candidate> ranked) {
        Candidate top = ranked.isEmpty() ? null : ranked.get(0);
        String row = String.format(Locale.ROOT, "%.6f,%.6f,%.6f,%.6f,%.6f,%s,%s,%s%n",
                startX, startZ, endX, endZ, yaw,
                top == null ? "" : top.x() + 4, top == null ? "" : top.z() + 4,
                top == null ? "" : String.format(Locale.ROOT, "%.4f", top.probability()));
        append("neyystronghold-throws.csv", "start_x,start_z,end_x,end_z,yaw,top_x,top_z,probability\n", row);
    }

    private static void append(String name, String header, String row) {
        Path file = FabricLoader.getInstance().getConfigDir().resolve(name);
        try {
            if (!Files.exists(file)) {
                Files.writeString(file, header);
            }
            Files.writeString(file, row, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("[NeyyStronghold] Could not write " + name + ": " + e.getMessage());
        }
    }
}
