import java.util.Scanner;

public class Assistant {
    private MoodTracker moodTracker;
    private QuoteProvider quoteProvider;
    private CalmingActivity calmingActivity;
    private User user;

    public Assistant(User user, MoodTracker moodTracker, QuoteProvider quoteProvider, CalmingActivity calmingActivity) {
        this.user = user;
        this.moodTracker = moodTracker;
        this.quoteProvider = quoteProvider;
        this.calmingActivity = calmingActivity;
    }

    public void start() {
        Scanner sc = new Scanner(System.in);
        boolean running = true;

        System.out.println("Hello " + user.getName() + "! Welcome to your Mental Health Assistant.");

        while (running) {
            System.out.println("\nMenu:");
            System.out.println("1. Record Mood");
            System.out.println("2. Show Random Quote");
            System.out.println("3. Do Calming Activity");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    System.out.print("Enter your mood: ");
                    String mood = sc.nextLine();
                    moodTracker.recordMood(mood);
                    break;
                case 2:
                    System.out.println("Quote: " + quoteProvider.getRandomQuote());
                    break;
                case 3:
                    calmingActivity.startBreathingExercise();
                    break;
                case 4:
                    System.out.println("Goodbye! Take care of yourself.");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice!");
            }
        }
        sc.close();
    }
}
