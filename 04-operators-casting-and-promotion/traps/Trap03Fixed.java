// expect: output
// > true
public class Trap03Fixed {
    public static void main(String[] args) {
        int quantity = 5;
        boolean inRange = 1 <= quantity && quantity <= 10;
        System.out.println(inRange);
    }
}
