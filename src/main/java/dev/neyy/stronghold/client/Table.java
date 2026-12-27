package dev.neyy.stronghold.client;

import dev.neyy.stronghold.client.math.Candidate;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.world.World;

import java.util.List;

/** Result table shared by the HUD, the panel and the position editor. */
final class Table {
    static final int WIDTH = 214;
    static final int ACCENT = 0xFF8CE7C2;
    static final int WHITE = 0xFFFFFFFF;
    static final int MUTED = 0xFFAFC0D4;
    static final int WARN = 0xFFFFC46B;
    private static final int ROW = 11;
    private static final int[] COLUMNS = {6, 82, 118, 162};

    private Table() {
    }

    static int height() {
        return ROW * 6 + 8;
    }

    static void draw(DrawContext context, MinecraftClient client, int x, int y) {
        CaptureSession session = NeyyStrongholdClient.SESSION;
        context.fill(x, y, x + WIDTH, y + height(), (Settings.hudOpacity * 255 / 100) << 24 | 0x101620);

        String[] header = {"ns.head.coords", "ns.head.chance", "ns.head.distance", "ns.head.nether"};
        for (int i = 0; i < header.length; i++) {
            cell(context, client, Text.translatable(header[i]), x + COLUMNS[i], y + 4, MUTED);
        }

        List<Candidate> candidates = session.candidates();
        for (int i = 0; i < candidates.size(); i++) {
            Candidate c = candidates.get(i);
            int rowY = y + 4 + ROW * (i + 1);
            int color = i == 0 ? ACCENT : WHITE;
            cell(context, client, Text.literal((c.x() + 4) + ", " + (c.z() + 4)), x + COLUMNS[0], rowY, color);
            cell(context, client, Text.literal(c.chance()), x + COLUMNS[1], rowY, color);
            cell(context, client, Text.literal(distance(client, c)), x + COLUMNS[2], rowY, color);
            cell(context, client, Text.literal(Math.floorDiv(c.x() + 4, 8) + ", " + Math.floorDiv(c.z() + 4, 8)),
                    x + COLUMNS[3], rowY, color);
        }

        Text status;
        if (session.inconsistent()) {
            status = Text.translatable("ns.bad");
        } else if (session.size() == 0 || candidates.isEmpty()) {
            status = Text.translatable(Settings.auto ? "ns.empty.auto" : "ns.empty.manual");
        } else if (session.confirmed()) {
            status = Text.translatable("ns.confirmed");
        } else if (session.size() == 1 && candidates.get(0).probability() < 0.95) {
            status = Text.translatable("ns.again");
        } else {
            status = Text.translatable("ns.count", session.size(),
                    Text.translatable(Settings.auto ? "ns.mode.auto" : "ns.mode.manual"));
        }
        if (!candidates.isEmpty()) {
            cell(context, client, direction(client, candidates.get(0)), x + 6, y + 4 + ROW * 4, WHITE);
        }
        cell(context, client, status, x + 6, y + 4 + ROW * 5, session.inconsistent() ? WARN : MUTED);
    }

    // Nether positions are scaled to Overworld blocks; the End has no matching position.
    private static double scale(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            return 0;
        }
        if (World.NETHER.equals(client.world.getRegistryKey())) {
            return 8;
        }
        return World.OVERWORLD.equals(client.world.getRegistryKey()) ? 1 : 0;
    }

    private static String distance(MinecraftClient client, Candidate c) {
        double scale = scale(client);
        if (scale == 0) {
            return "-";
        }
        return Long.toString(Math.round(c.distanceFrom(client.player.getX() * scale, client.player.getZ() * scale)));
    }

    private static Text direction(MinecraftClient client, Candidate c) {
        double scale = scale(client);
        if (scale == 0) {
            return Text.translatable("ns.overworld");
        }
        double x = client.player.getX() * scale;
        double z = client.player.getZ() * scale;
        if (c.distanceFrom(x, z) < 8) {
            return Text.translatable("ns.here");
        }
        long turn = Math.round(c.turnFrom(x, z, client.player.getYaw()));
        if (Math.abs(turn) <= 2) {
            return Text.translatable("ns.ahead");
        }
        return Text.translatable(turn > 0 ? "ns.right" : "ns.left", Math.abs(turn));
    }

    private static void cell(DrawContext context, MinecraftClient client, Text text, int x, int y, int color) {
        context.drawText(client.textRenderer, text, x, y, color, true);
    }
}
