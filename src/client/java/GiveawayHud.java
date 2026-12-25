import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.font.TextRenderer;

public class GiveawayHud {
    public static void render(DrawContext ctx, RenderTickCounter tick) {
        Giveaway g = GiveawayClient.GIVEAWAY;
        if (g.expired()) {
            GiveawayClient.announceWinner();
            return;
        }
        if (!g.isRunning()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        TextRenderer font = mc.textRenderer;
        int w = 170, h = 52;
        int x = (ctx.getScaledWindowWidth() - w) / 2;
        int y = 20;

        ctx.fill(x, y, x + w, y + h, 0xCC10141C);        // dark panel
        ctx.fill(x, y, x + w, y + 2, 0xFFA970FF);        // purple top line

        int s = g.secondsLeft();
        String time = (s / 60) + ":" + String.format("%02d", s % 60);

        ctx.drawTextWithShadow(font, g.prize, x + 6, y + 7, 0xFFFFD34D);
        ctx.drawTextWithShadow(font, time, x + w - 6 - font.getWidth(time), y + 7, 0xFFFFFFFF);

        ctx.drawTextWithShadow(font, g.entryCount() + " joined  !join [name]", x + 6, y + 22, 0xFFDDDDDD);

        if (System.currentTimeMillis() - GiveawayClient.lastJoinedAt < 5000) {
            ctx.drawTextWithShadow(font, GiveawayClient.lastJoined + " just joined!", x + 6, y + 36, 0xFF55FF55);
        }
    }
}
