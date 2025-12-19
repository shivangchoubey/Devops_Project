import java.io.FileWriter;
import java.io.IOException;

public class MoodTracker {
    private String filePath;

    public MoodTracker(String filePath) {
        this.filePath = filePath;
    }

    public void recordMood(String mood) {
        try (FileWriter writer = new FileWriter(filePath, true)) {
            writer.write(mood + "\n");
            System.out.println("Mood recorded: " + mood);
        } catch (IOException e) {
            System.out.println("Error recording mood.");
        }
    }


}
