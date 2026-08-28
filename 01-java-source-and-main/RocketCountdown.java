public class RocketCountdown {
    public static void main(String[] arguments) throws InterruptedException {
        for (int seconds = 5; seconds >= 1; seconds--) {
            System.out.println(seconds + "...");
            Thread.sleep(500);
        }

        System.out.println("Liftoff!");
    }
}