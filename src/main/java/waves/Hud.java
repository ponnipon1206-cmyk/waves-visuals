package waves;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class Hud {
    static final int BG = 0xD0141416, WHITE = 0xFFF2F2F2, GREY = 0xFF8E8E96;

    static void panel(DrawContext g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + h, color);
        g.fill(x, y + 2, x + 2, y + h - 2, color);
        g.fill(x + w - 2, y + 2, x + w, y + h - 2, color);
    }

    private static void label(DrawContext g, int x, int y, String s) {
        var font = MinecraftClient.getInstance().textRenderer;
        panel(g, x, y, font.getWidth(s) + 12, 16, BG);
        g.drawText(font, s, x + 6, y + 4, WHITE, false);
    }

    public static void render(DrawContext g, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        int w = g.getScaledWindowWidth(), h = g.getScaledWindowHeight();

        if (Config.on("Watermark")) label(g, 6, 6, "≈ Waves Visuals");
        if (Config.on("Инфо"))
            label(g, 6, 25, String.format("%d FPS | %d %d %d", mc.getCurrentFps(),
                    mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ()));

        if (Config.on("Броня")) {
            int y = h / 2 - 40;
            for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack st = mc.player.getEquippedStack(s);
                panel(g, w - 24, y, 20, 20, BG);
                g.drawItem(st, w - 22, y + 2);
                g.drawStackOverlay(mc.textRenderer, st, w - 22, y + 2);
                y += 22;
            }
        }

        if (Config.on("Кейстроки")) {
            var o = mc.options;
            int x = 6, y = h - 66;
            cap(g, x + 22, y, 20, "W", o.forwardKey.isPressed());
            cap(g, x, y + 22, 20, "A", o.leftKey.isPressed());
            cap(g, x + 22, y + 22, 20, "S", o.backKey.isPressed());
            cap(g, x + 44, y + 22, 20, "D", o.rightKey.isPressed());
            cap(g, x, y + 44, 64, "SPACE", o.jumpKey.isPressed());
        }

        var t = Waves.target;
        if (Config.on("Target HUD") && t != null && t.isAlive() && System.currentTimeMillis() - Waves.targetTime < 4000) {
            int x = w / 2 + 14, y = h / 2 + 14;
            panel(g, x, y, 120, 34, BG);
            g.drawText(mc.textRenderer, t.getName().getString(), x + 7, y + 6, WHITE, false);
            g.drawText(mc.textRenderer, String.format("%.1f HP", t.getHealth()), x + 7, y + 17, GREY, false);
            float part = Math.max(0, Math.min(1, t.getHealth() / t.getMaxHealth()));
            g.fill(x + 7, y + 28, x + 113, y + 30, 0xFF333338);
            g.fill(x + 7, y + 28, x + 7 + (int) (106 * part), y + 30, WHITE);
        }

        if (Config.on("Прицел")) {
            int cx = w / 2, cy = h / 2;
            g.fill(cx - 7, cy, cx - 2, cy + 1, WHITE);
            g.fill(cx + 3, cy, cx + 8, cy + 1, WHITE);
            g.fill(cx, cy - 7, cx + 1, cy - 2, WHITE);
            g.fill(cx, cy + 3, cx + 1, cy + 8, WHITE);
        }
    }

    private static void cap(DrawContext g, int x, int y, int w, String s, boolean down) {
        panel(g, x, y, w, 20, down ? 0xE0E8E8EC : BG);
        g.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, s, x + w / 2, y + 6, down ? 0xFF777780 : WHITE);
    }
}
