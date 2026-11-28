// expect: output
// > false
// > 0.30000000000000004
public class Trap08 {
    public static void main(String[] args) {
        double first = 0.1;
        double second = 0.2;
        System.out.println(first + second == 0.3);
        System.out.println(first + second);
    }
}
