package aurora;

import aurora.Config.Feature;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class Menu extends Screen {
    Menu() { super(Component.literal("Aurora Visuals")); }

    @Override
    protected void init() {
        int left = width / 2 - 152, top = height / 2 - 50;
        for (Feature f : Feature.values()) {
            addRenderableWidget(Button.builder(label(f), b -> {
                f.on = !f.on;
                b.setMessage(label(f));
                Config.save();
            }).bounds(left + f.ordinal() % 2 * 154, top + f.ordinal() / 2 * 24, 150, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Сменить цвет"), b -> {
            Config.nextColor();
            Config.save();
        }).bounds(width / 2 - 75, top + 104, 150, 20).build());
    }

    private static Component label(Feature f) {
        return Component.literal(f.title + (f.on ? ": вкл" : ": выкл"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        g.centeredText(font, title, width / 2, height / 2 - 72, Config.argb());
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
