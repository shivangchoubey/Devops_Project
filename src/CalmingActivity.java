public class CalmingActivity {
    public void startBreathingExercise() {
        System.out.println("Starting breathing exercise...");
        System.out.println("Inhale... (4 seconds)");
        pause(4000);
        System.out.println("Hold... (4 seconds)");
        pause(4000);
        System.out.println("Exhale... (4 seconds)");
        pause(4000);
        System.out.println("Well done! Feeling calmer?");
    }

    private void pause(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
