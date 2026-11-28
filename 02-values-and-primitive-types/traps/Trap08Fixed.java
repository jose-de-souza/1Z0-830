// expect: output
// > true
// > 30
public class Trap08Fixed {
    public static void main(String[] args) {
        long firstInCents = 10;
        long secondInCents = 20;
        System.out.println(firstInCents + secondInCents == 30);
        System.out.println(firstInCents + secondInCents);
    }
}
