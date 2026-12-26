package dev.neyy.stronghold.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

/** Touch panel. In-world taps cannot hit HUD buttons because the cursor is grabbed. */
public final class StrongholdScreen extends Screen {
    private static final int BUTTON_WIDTH = 150;
    private static final int BUTTON_HEIGHT = 24;
    private static final int GAP = 6;
    private static final int PANEL_HEIGHT = 158;

    private Text message = Text.empty();
    private boolean confirmReset;
    private int top;

    public StrongholdScreen() {
        super(Text.translatable("ns.title"));
    }

    @Override
    protected void init() {
        top = Math.max(4, (height - PANEL_HEIGHT) / 2);
        int left = width / 2 - BUTTON_WIDTH - GAP / 2;
        int right = width / 2 + GAP / 2;
        int row = top + 72;
        int step = BUTTON_HEIGHT + GAP;

        add(Text.translatable("ns.save"), left, row, BUTTON_WIDTH, button -> {
            message = CaptureService.capture(client);
            refresh();
        });
        add(Text.translatable("ns.undo"), right, row, BUTTON_WIDTH, button -> {
            boolean undone = NeyyStrongholdClient.SESSION.undo();
            message = Text.translatable(undone ? "ns.undone" : "ns.none");
            refresh();
        });
        add(Text.translatable(confirmReset ? "ns.confirm" : "ns.reset"), left, row + step, BUTTON_WIDTH, button -> {
            if (!confirmReset) {
                confirmReset = true;
                clearAndInit();
                return;
            }
            NeyyStrongholdClient.SESSION.clear();
            message = Text.translatable("ns.cleared");
            refresh();
        });
        add(sideLabel(), right, row + step, BUTTON_WIDTH, button -> {
            HudOverlay.Side[] sides = HudOverlay.Side.values();
            HudOverlay.side = sides[(HudOverlay.side.ordinal() + 1) % sides.length];
            refresh();
        });
        add(Text.translatable("ns.close"), left, row + step * 2, BUTTON_WIDTH * 2 + GAP, button -> close());
    }

    private void add(Text label, int x, int y, int buttonWidth, ButtonWidget.PressAction action) {
        addDrawableChild(ButtonWidget.builder(label, action).dimensions(x, y, buttonWidth, BUTTON_HEIGHT).build());
    }

    private void refresh() {
        confirmReset = false;
        clearAndInit();
    }

    private static Text sideLabel() {
        return Text.translatable("ns.side." + HudOverlay.side.name().toLowerCase(java.util.Locale.ROOT));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        if (client.player == null || client.world == null) {
            return;
        }
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, top, StatusLines.ACCENT);
        List<StatusLines.Line> lines = StatusLines.build(client);
        for (int i = 0; i < lines.size(); i++) {
            context.drawCenteredTextWithShadow(textRenderer, lines.get(i).text(), width / 2, top + 13 + i * 11,
                    lines.get(i).color());
        }
        context.drawCenteredTextWithShadow(textRenderer, message, width / 2, top + 59, StatusLines.WARN);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
