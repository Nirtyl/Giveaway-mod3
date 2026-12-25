import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;
import java.util.function.BiConsumer;

public class TwitchChat implements WebSocket.Listener {
    private final String channel;
    private final BiConsumer<String, String> onMessage; // twitchUser, text
    private WebSocket socket;
    private final StringBuilder buffer = new StringBuilder();

    public TwitchChat(String channel, BiConsumer<String, String> onMessage) {
        this.channel = channel.toLowerCase().replace("#", "");
        this.onMessage = onMessage;
    }

    public void connect() {
        HttpClient.newHttpClient().newWebSocketBuilder()
            .buildAsync(URI.create("wss://irc-ws.chat.twitch.tv:443"), this)
            .thenAccept(ws -> {
                socket = ws;
                ws.sendText("PASS SCHMOOPIIE", true);
                ws.sendText("NICK justinfan" + (10000 + (int) (Math.random() * 89999)), true);
                ws.sendText("JOIN #" + channel, true);
            });
    }

    public void disconnect() {
        if (socket != null) socket.sendClose(WebSocket.NORMAL_CLOSURE, "bye");
    }

    @Override
    public void onOpen(WebSocket ws) { ws.request(1); }

    @Override
    public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
        buffer.append(data);
        if (last) {
            for (String line : buffer.toString().split("\r\n")) handle(ws, line);
            buffer.setLength(0);
        }
        ws.request(1);
        return null;
    }

    private void handle(WebSocket ws, String line) {
        if (line.startsWith("PING")) {
            ws.sendText("PONG :tmi.twitch.tv", true);
            return;
        }
        int p = line.indexOf(" PRIVMSG #");
        if (p < 0 || !line.startsWith(":")) return;
        String user = line.substring(1, line.indexOf('!'));
        int colon = line.indexOf(" :", p);
        if (colon < 0) return;
        onMessage.accept(user, line.substring(colon + 2));
    }
}
