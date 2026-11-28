// expect: output
// > 2599800000
public class Trap02Fixed {
    public static void main(String[] args) {
        long stockValue = 12_999L * 200_000;
        System.out.println(stockValue);
    }
}
