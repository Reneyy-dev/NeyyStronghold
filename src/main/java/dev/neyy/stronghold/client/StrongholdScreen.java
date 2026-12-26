package dev.neyy.stronghold.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Touch panel, since in-world taps cannot hit HUD elements while the cursor is grabbed. */
public final class StrongholdScreen extends Screen {
    private static final int BUTTON_WIDTH = 106;
    private static final int PANEL_HEIGHT = 150;

    private boolean confirmReset;
    private int top;

    public StrongholdScreen() {
        super(Text.translatable("ns.title"));
    }

    @Override
    protected void init() {
        top = Math.max(2, (height - PANEL_HEIGHT) / 2);
        int left = width / 2 - BUTTON_WIDTH - 2;
        int right = width / 2 + 2;
        int row = top + Table.height() + 6;

        add(Settings.auto ? "ns.button.auto" : "ns.button.manual", left, row, b -> {
            Settings.auto = !Settings.auto;
            Settings.save();
            refresh();
        });
        add("ns.edit", right, row, b -> client.setScreen(new EditHudScreen()));
        add("ns.undo", left, row + 24, b -> {
            NeyyStrongholdClient.SESSION.undo();
            refresh();
        });
        add(confirmReset ? "ns.confirm" : "ns.reset", right, row + 24, b -> {
            if (confirmReset) {
                NeyyStrongholdClient.SESSION.clear();
                refresh();
            } else {
                confirmReset = true;
                clearAndInit();
            }
        });
        add(Settings.hudVisible ? "ns.hud.on" : "ns.hud.off", left, row + 48, b -> {
            Settings.hudVisible = !Settings.hudVisible;
            Settings.save();
            refresh();
        });
        add("ns.close", right, row + 48, b -> close());
    }

    private void add(String key, int x, int y, ButtonWidget.PressAction action) {
        addDrawableChild(ButtonWidget.builder(Text.translatable(key), action)
                .dimensions(x, y, BUTTON_WIDTH, 22).build());
    }

    private void refresh() {
        confirmReset = false;
        clearAndInit();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        Table.draw(context, client, (width - Table.WIDTH) / 2, top);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
