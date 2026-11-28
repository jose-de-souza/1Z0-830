// expect: output
// > 3...2...1...Liftoff!
public class Q10 {
    public static void main(String[] args) {
        for (int seconds = 3; seconds >= 1; seconds--) {
            System.out.print(seconds + "...");
        }
        System.out.println("Liftoff!");
    }
}
