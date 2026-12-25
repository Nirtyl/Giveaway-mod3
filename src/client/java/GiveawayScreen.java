import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class GiveawayScreen extends Screen {
    private TextFieldWidget prize, timer, twitch;

    public GiveawayScreen() { super(Text.literal("Giveaway")); }

    @Override
    protected void init() {
        Giveaway g = GiveawayClient.GIVEAWAY;
        int x = width / 2 - 100;
        int y = height / 2 - 80;

        prize = new TextFieldWidget(textRenderer, x, y + 12, 200, 20, Text.literal("Prize"));
        prize.setText(g.prize);
        timer = new TextFieldWidget(textRenderer, x, y + 52, 200, 20, Text.literal("Timer"));
        timer.setText(String.valueOf(g.seconds));
        twitch = new TextFieldWidget(textRenderer, x, y + 92, 200, 20, Text.literal("Twitch"));
        twitch.setText(GiveawayClient.channel);

        addDrawableChild(prize);
        addDrawableChild(timer);
        addDrawableChild(twitch);

        addDrawableChild(ButtonWidget.builder(Text.literal("Start"), b -> start())
            .dimensions(x, y + 124, 98, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Stop"), b -> GiveawayClient.GIVEAWAY.stop())
            .dimensions(x + 102, y + 124, 98, 20).build());
    }

    private void start() {
        Giveaway g = GiveawayClient.GIVEAWAY;
        g.prize = prize.getText().trim();
        try { g.seconds = Integer.parseInt(timer.getText().trim()); }
        catch (NumberFormatException e) { g.seconds = 600; }
        String ch = twitch.getText().trim();
        if (!ch.isEmpty()) GiveawayClient.connect(ch);
        g.start();
        close();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int x = width / 2 - 100;
        int y = height / 2 - 80;
        ctx.drawTextWithShadow(textRenderer, "Prize", x, y, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "Timer (seconds)", x, y + 40, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "Twitch channel", x, y + 80, 0xFFFFFFFF);
    }
}
