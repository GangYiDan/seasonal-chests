package jikui.seasonalchests;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Variant picker: nine looks plus the two reset buttons. */
public class ChestScreen extends Screen {

    private static final int COLS = 3;
    private static final int BW = 168;
    private static final int BH = 20;
    private static final int GAP = 6;

    public ChestScreen() {
        super(Component.translatable("seasonalchests.screen.title"));
    }

    @Override
    protected void init() {
        List<String> variants = VariantManager.VARIANTS;
        int rows = (variants.size() + COLS - 1) / COLS;
        int totalW = COLS * BW + (COLS - 1) * GAP;
        int x0 = (this.width - totalW) / 2;
        int blockH = rows * (BH + GAP) + 2 * (BH + GAP);
        int y0 = Math.max(40, (this.height - blockH) / 2 + 8);

        for (int i = 0; i < variants.size(); i++) {
            final String variant = variants.get(i);
            int x = x0 + (i % COLS) * (BW + GAP);
            int y = y0 + (i / COLS) * (BH + GAP);
            this.addRenderableWidget(Button.builder(
                    Component.translatable("seasonalchests.variant." + variant),
                    b -> {
                        VariantManager.apply(variant, true);
                        closeToGame();
                    }).bounds(x, y, BW, BH).build());
        }

        int y = y0 + rows * (BH + GAP) + 10;
        int halfW = (totalW - GAP) / 2;
        this.addRenderableWidget(Button.builder(
                Component.translatable("seasonalchests.button.vanilla_reset"),
                b -> {
                    VariantManager.resetToVanilla();
                    closeToGame();
                }).bounds(x0, y, halfW, BH).build());
        this.addRenderableWidget(Button.builder(
                Component.translatable("seasonalchests.button.current_reset"),
                b -> {
                    VariantManager.resetToCurrentFestival();
                    closeToGame();
                }).bounds(x0 + halfW + GAP, y, halfW, BH).build());

        int y2 = y + BH + GAP;
        this.addRenderableWidget(Button.builder(
                Component.translatable("seasonalchests.button.done"),
                b -> closeToGame()).bounds(x0 + (totalW - 120) / 2, y2, 120, BH).build());
    }

    private void closeToGame() {
        this.onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, this.title, this.width / 2, 20, 0xFFFFFFFF);
        Component cur = Component.translatable("seasonalchests.screen.current",
                Component.translatable("seasonalchests.variant." + VariantManager.current()));
        graphics.centeredText(this.font, cur, this.width / 2, 34, 0xFFA0A0A0);
    }
}
