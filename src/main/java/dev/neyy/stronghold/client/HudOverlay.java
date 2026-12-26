package dev.neyy.stronghold.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class HudOverlay {
    private HudOverlay() {
    }

    public static void register() {
        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.currentScreen != null || client.options.hudHidden
                    || client.getDebugHud().shouldShowDebugHud()
                    || !Settings.hudVisible || NeyyStrongholdClient.SESSION.size() == 0) {
                return;
            }
            render(context, client);
        });
    }

    static int left(int screenWidth) {
        int free = Math.max(0, screenWidth - Math.round(Table.WIDTH * Settings.hudScale));
        return Math.min(free, Math.round(Settings.hudX * screenWidth));
    }

    static int top(int screenHeight) {
        int free = Math.max(0, screenHeight - Math.round(Table.height() * Settings.hudScale));
        return Math.min(free, Math.round(Settings.hudY * screenHeight));
    }

    static void render(DrawContext context, MinecraftClient client) {
        context.getMatrices().push();
        context.getMatrices().translate((float) left(context.getScaledWindowWidth()),
                (float) top(context.getScaledWindowHeight()), 0.0f);
        context.getMatrices().scale(Settings.hudScale, Settings.hudScale, 1.0f);
        Table.draw(context, client, 0, 0);
        context.getMatrices().pop();
    }
}
