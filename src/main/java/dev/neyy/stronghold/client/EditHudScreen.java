package dev.neyy.stronghold.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Drag the table anywhere; buttons change size and background opacity. */
final class EditHudScreen extends Screen {
    private boolean dragging;
    private double grabX;
    private double grabY;

    EditHudScreen() {
        super(Text.translatable("ns.edit"));
    }

    @Override
    protected void init() {
        String[] labels = {"ns.smaller", "ns.bigger", "ns.opacity", "ns.done"};
        ButtonWidget.PressAction[] actions = {
                b -> Settings.hudScale = Math.max(0.5f, Settings.hudScale - 0.1f),
                b -> Settings.hudScale = Math.min(2.0f, Settings.hudScale + 0.1f),
                b -> Settings.hudOpacity = Settings.hudOpacity >= 100 ? 0 : Settings.hudOpacity + 10,
                b -> close()
        };
        int buttonWidth = Math.min(90, (width - 20) / 4);
        int start = (width - buttonWidth * 4 - 12) / 2;
        for (int i = 0; i < labels.length; i++) {
            addDrawableChild(ButtonWidget.builder(Text.translatable(labels[i]), actions[i])
                    .dimensions(start + i * (buttonWidth + 4), height - 28, buttonWidth, 24).build());
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        int x = HudOverlay.left(width);
        int y = HudOverlay.top(height);
        dragging = mouseX >= x && mouseX <= x + Table.WIDTH * Settings.hudScale
                && mouseY >= y && mouseY <= y + Table.height() * Settings.hudScale;
        grabX = mouseX - x;
        grabY = mouseY - y;
        return dragging;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (!dragging) {
            return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        }
        Settings.hudX = (float) Math.max(0, Math.min(1, (mouseX - grabX) / width));
        Settings.hudY = (float) Math.max(0, Math.min(1, (mouseY - grabY) / height));
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        HudOverlay.render(context, client);
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("ns.drag"), width / 2, 6, Table.WARN);
    }

    @Override
    public void close() {
        Settings.save();
        client.setScreen(new StrongholdScreen());
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
