package aurora;

import aurora.Config.Feature;
import java.util.ArrayDeque;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;

final class Hud {
    private static final int WHITE = 0xFFFFFFFF;
    private static final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private static boolean wasAttacking;
    private static float shownHealth;

    static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        var p = mc.player;
        if (p == null) return;

        if (Feature.WATERMARK.on) {
            String s = "Aurora | " + mc.getFps() + " fps | " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ();
            panel(g, 6, 6, mc.font.width(s) + 12, 18);
            g.text(mc.font, s, 12, 11, WHITE);
        }

        if (Feature.KEYS.on) {
            var o = mc.options;
            long now = System.currentTimeMillis();
            boolean attacking = o.keyAttack.isDown();
            if (attacking && !wasAttacking) clicks.add(now);
            wasAttacking = attacking;
            while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();

            key(g, "W", 28, 30, 20, o.keyUp.isDown());
            key(g, "A", 6, 52, 20, o.keyLeft.isDown());
            key(g, "S", 28, 52, 20, o.keyDown.isDown());
            key(g, "D", 50, 52, 20, o.keyRight.isDown());
            key(g, clicks.size() + " CPS", 6, 74, 31, attacking);
            key(g, "ПКМ", 39, 74, 31, o.keyUse.isDown());
            key(g, "―――", 6, 96, 64, o.keyJump.isDown());
        }

        if (Feature.ARMOR.on) {
            int x = g.guiWidth() / 2 + 96;
            for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                var stack = p.getItemBySlot(slot);
                if (stack.isEmpty()) continue;
                g.item(stack, x, g.guiHeight() - 19);
                g.itemDecorations(mc.font, stack, x, g.guiHeight() - 19);
                x += 18;
            }
        }

        var t = AuroraClient.target;
        if (Feature.TARGET_HUD.on && t != null) {
            int x = g.guiWidth() / 2 + 20;
            int y = g.guiHeight() / 2 + 12;
            float ratio = Math.clamp(t.getHealth() / t.getMaxHealth(), 0f, 1f);
            // плавная полоска, скорость не зависит от FPS
            shownHealth += (ratio - shownHealth) * Math.min(1f, delta.getRealtimeDeltaTicks() * 0.3f);
            panel(g, x, y, 130, 34);
            g.text(mc.font, t.getName(), x + 8, y + 6, WHITE);
            g.text(mc.font, String.format("%.1f HP", t.getHealth()), x + 8, y + 17, 0xFFBBBBBB);
            g.fill(x + 8, y + 28, x + 122, y + 31, 0x66FFFFFF);
            g.fill(x + 8, y + 28, x + 8 + Math.round(114 * shownHealth), y + 31, Config.argb());
        }
    }

    static void crosshair(GuiGraphicsExtractor g) {
        int x = g.guiWidth() / 2, y = g.guiHeight() / 2, c = Config.argb();
        g.fill(x - 6, y, x - 2, y + 1, c);
        g.fill(x + 3, y, x + 7, y + 1, c);
        g.fill(x, y - 6, x + 1, y - 2, c);
        g.fill(x, y + 3, x + 1, y + 7, c);
        g.fill(x, y, x + 1, y + 1, WHITE);
    }

    private static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0x90101018);
        g.fill(x, y, x + 2, y + h, Config.argb());
    }

    private static void key(GuiGraphicsExtractor g, String label, int x, int y, int w, boolean down) {
        g.fill(x, y, x + w, y + 20, down ? 0xC0000000 | Config.rgb() : 0x90101018);
        g.centeredText(Minecraft.getInstance().font, label, x + w / 2, y + 6, WHITE);
    }
}
