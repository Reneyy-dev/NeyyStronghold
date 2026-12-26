package dev.neyy.stronghold.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.List;

public final class HudOverlay {
    enum Side { LEFT, RIGHT, OFF }

    static Side side = Side.LEFT;

    private HudOverlay() {
    }

    public static void register() {
        HudRenderCallback.EVENT.register((context, tickCounter) -> render(context));
    }

    private static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null
                || client.options.hudHidden || client.getDebugHud().shouldShowDebugHud()
                || side == Side.OFF || NeyyStrongholdClient.SESSION.size() == 0) {
            return;
        }

        List<StatusLines.Line> lines = StatusLines.build(client);
        int width = 0;
        for (StatusLines.Line line : lines) {
            width = Math.max(width, client.textRenderer.getWidth(line.text()));
        }
        width += 12;

        int x = side == Side.LEFT ? 4 : context.getScaledWindowWidth() - width - 4;
        // Sits below the status effect icons and most launcher buttons along the top edge.
        int y = 56;
        context.fill(x, y, x + width, y + lines.size() * 11 + 7, 0xB0101620);
        for (int i = 0; i < lines.size(); i++) {
            context.drawText(client.textRenderer, lines.get(i).text(), x + 6, y + 5 + i * 11, lines.get(i).color(), true);
        }
    }
}
