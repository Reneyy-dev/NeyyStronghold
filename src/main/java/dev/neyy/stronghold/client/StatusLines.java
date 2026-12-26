package dev.neyy.stronghold.client;

import dev.neyy.stronghold.client.math.TriangulationResult;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Status text shared by the HUD and the panel. */
final class StatusLines {
    static final int WHITE = 0xFFFFFFFF;
    static final int MUTED = 0xFFC5D0DD;
    static final int ACCENT = 0xFF8CE7C2;
    static final int WARN = 0xFFFFC46B;

    record Line(Text text, int color) {
    }

    private StatusLines() {
    }

    static List<Line> build(MinecraftClient client) {
        List<Line> lines = new ArrayList<>();
        int count = NeyyStrongholdClient.SESSION.size();
        lines.add(new Line(Text.translatable("ns.count", count), MUTED));

        if (!World.OVERWORLD.equals(client.world.getRegistryKey())) {
            lines.add(new Line(Text.translatable("ns.overworld"), WARN));
            return lines;
        }

        Optional<TriangulationResult> result = NeyyStrongholdClient.SESSION.result();
        if (result.isEmpty()) {
            String key = count == 0 ? "ns.empty" : count == 1 ? "ns.second" : "ns.parallel";
            lines.add(new Line(Text.translatable(key), WHITE));
            return lines;
        }

        TriangulationResult found = result.get();
        double distance = found.distanceFrom(client.player.getX(), client.player.getZ());
        lines.add(new Line(Text.translatable("ns.coords", Math.round(found.x()), Math.round(found.z())), ACCENT));
        lines.add(new Line(Text.translatable("ns.distance", Math.round(distance),
                String.format(Locale.ROOT, "%.1f", found.rmsLineError())), WHITE));
        if (found.behindOneOrMoreThrows()) {
            lines.add(new Line(Text.translatable("ns.behind"), WARN));
        } else if (found.narrowAngle()) {
            lines.add(new Line(Text.translatable("ns.narrow"), WARN));
        }
        return lines;
    }
}
