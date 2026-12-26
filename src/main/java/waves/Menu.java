package waves;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class Menu extends Screen {
    private static final int W = 300, H = 190;
    private final long opened = System.currentTimeMillis();

    public Menu() { super(Text.literal("Waves Visuals")); }

    @Override
    public void renderBackground(DrawContext g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x90000000);
    }

    @Override
    public void render(DrawContext g, int mx, int my, float delta) {
        int x = (width - W) / 2;
        int slide = (int) (Math.max(0, 1 - (System.currentTimeMillis() - opened) / 180f) * 14);
        int y = (height - H) / 2 + slide;
        Hud.panel(g, x, y, W, H, 0xF0121214);
        g.drawText(textRenderer, "≈ WAVES VISUALS", x + 12, y + 12, Hud.WHITE, false);
        g.fill(x + 12, y + 26, x + W - 12, y + 27, 0xFF2E2E34);

        int i = 0;
        for (var e : Config.ON.entrySet()) {
            int bx = x + 12 + (i % 2) * 142, by = y + 36 + (i / 2) * 28;
            Hud.panel(g, bx, by, 134, 23, inside(mx, my, bx, by, 134) ? 0xFF2A2A30 : 0xFF1D1D21);
            g.drawText(textRenderer, e.getKey(), bx + 8, by + 8, e.getValue() ? Hud.WHITE : Hud.GREY, false);
            Hud.panel(g, bx + 106, by + 6, 22, 11, e.getValue() ? 0xFFDADAE0 : 0xFF3A3A40);
            Hud.panel(g, bx + (e.getValue() ? 118 : 108), by + 8, 8, 7, 0xFF121214);
            i++;
        }
        int by = y + 154;
        Hud.panel(g, x + 12, by, 276, 24, inside(mx, my, x + 12, by, 276) ? 0xFF2A2A30 : 0xFF1D1D21);
        g.drawCenteredTextWithShadow(textRenderer, "Свап: " + Swap.NAMES[Math.floorMod(Config.swapMode, 3)], x + W / 2, by + 8, Hud.WHITE);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int x = (width - W) / 2, y = (height - H) / 2, i = 0;
        for (var e : Config.ON.entrySet()) {
            if (inside(click.x(), click.y(), x + 12 + (i % 2) * 142, y + 36 + (i / 2) * 28, 134)) e.setValue(!e.getValue());
            i++;
        }
        if (inside(click.x(), click.y(), x + 12, y + 154, 276)) Config.swapMode = Math.floorMod(Config.swapMode + 1, 3);
        return true;
    }

    private static boolean inside(double mx, double my, int x, int y, int w) {
        return mx >= x && mx < x + w && my >= y && my < y + 23;
    }

    @Override public void close() { Config.save(); super.close(); }
    @Override public boolean shouldPause() { return false; }
}
