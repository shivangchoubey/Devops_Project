import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class QuoteProvider {
    private List<String> allQuotes = new ArrayList<>();
    private Map<String, List<String>> moodMap = new HashMap<>();
    private final Random rand = new Random();

    public QuoteProvider(String filePath) {
        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            for (String line : lines) {
                if (line == null) continue;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) continue;
                int sep = trimmed.indexOf('|');
                if (sep > 0) {
                    String mood = trimmed.substring(0, sep).trim().toLowerCase();
                    String quote = trimmed.substring(sep + 1).trim();
                    moodMap.computeIfAbsent(mood, k -> new ArrayList<>()).add(quote);
                    allQuotes.add(quote);
                } else {
                    allQuotes.add(trimmed);
                }
            }
            if (allQuotes.isEmpty()) {
                allQuotes.add("Stay positive!");
                allQuotes.add("You are enough.");
                allQuotes.add("Take one step at a time.");
            }
        } catch (IOException e) {
            System.out.println("Could not load quotes. Using default.");
            allQuotes = List.of("Stay positive!", "You are enough.", "Take one step at a time.");
        }
    }

    public String getRandomQuote() {
        return allQuotes.get(rand.nextInt(allQuotes.size()));
    }

    public String getRandomQuote(String mood) {
        if (mood == null || mood.isBlank()) return getRandomQuote();
        List<String> list = moodMap.get(mood.trim().toLowerCase());
        if (list == null || list.isEmpty()) return getRandomQuote();
        return list.get(rand.nextInt(list.size()));
    }
}
