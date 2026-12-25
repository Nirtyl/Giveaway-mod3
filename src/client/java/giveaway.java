import java.util.*;
import java.util.regex.*;

public class Giveaway {
    private static final Pattern JOIN =
        Pattern.compile("^!join\\s+([A-Za-z0-9_]{3,16})\\s*$", Pattern.CASE_INSENSITIVE);

    public String prize = "Elytra";
    public int seconds = 600;

    private final Map<String, String> entries = new LinkedHashMap<>(); // twitchUser -> mcName
    private long endTime;
    private boolean running;
    public boolean expired() { return running && secondsLeft() == 0; }

    public void start() {
        entries.clear();
        endTime = System.currentTimeMillis() + seconds * 1000L;
        running = true;
    }

    public void stop() { running = false; }

    public boolean isRunning() { return running && secondsLeft() > 0; }

    public int secondsLeft() {
        return (int) Math.max(0, (endTime - System.currentTimeMillis()) / 1000);
    }

    public int entryCount() { return entries.size(); }

    public void onChat(String twitchUser, String text) {
        if (!isRunning()) return;
        Matcher m = JOIN.matcher(text.trim());
        if (m.matches()) entries.putIfAbsent(twitchUser.toLowerCase(), m.group(1));
    }

    public String pickWinner() {
        if (entries.isEmpty()) return null;
        List<String> names = new ArrayList<>(entries.values());
        return names.get(new Random().nextInt(names.size()));
    }
}
