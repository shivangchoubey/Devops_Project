import java.util.Scanner;

public class Executer {
    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equalsIgnoreCase("server")) {
            WebServer server = new WebServer(8080);
            server.start();
            return;
        }

        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter your name -> ");
        String userName = scanner.nextLine();
        User user = new User(userName);
        MoodTracker moodTracker = new MoodTracker("data/moods.txt");
        QuoteProvider quoteProvider = new QuoteProvider("data/quotes.txt");
        CalmingActivity calmingActivity = new CalmingActivity();

        Assistant assistant = new Assistant(user, moodTracker, quoteProvider, calmingActivity);
        assistant.start();
        scanner.close();
    }
}
