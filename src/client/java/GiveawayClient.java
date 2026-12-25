import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public class GiveawayClient implements ClientModInitializer {
    public static final Giveaway GIVEAWAY = new Giveaway();
    public static TwitchChat chat;
    public static String channel = "";
    public static String lastJoined = "";
    public static long lastJoinedAt = 0;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) ->
            dispatcher.register(ClientCommandManager.literal("gw").executes(ctx -> {
                MinecraftClient mc = MinecraftClient.getInstance();
                mc.send(() -> mc.setScreen(new GiveawayScreen()));
                return 1;
            })));

        HudRenderCallback.EVENT.register(GiveawayHud::render);
    }

    public static void connect(String newChannel) {
        if (newChannel.equalsIgnoreCase(channel) && chat != null) return;
        if (chat != null) chat.disconnect();
        channel = newChannel;
        chat = new TwitchChat(newChannel, (user, text) -> {
            int before = GIVEAWAY.entryCount();
            GIVEAWAY.onChat(user, text);
            if (GIVEAWAY.entryCount() > before) {
                lastJoined = user;
                lastJoinedAt = System.currentTimeMillis();
            }
        });
        chat.connect();
    }

    public static void announceWinner() {
        MinecraftClient mc = MinecraftClient.getInstance();
        String w = GIVEAWAY.pickWinner();
        String msg = (w == null)
            ? "Giveaway ended, nobody joined."
            : "Giveaway winner: " + w + " (" + GIVEAWAY.prize + ")";
        if (mc.player != null) mc.player.sendMessage(Text.literal(msg), false);
        GIVEAWAY.stop();
    }
}
