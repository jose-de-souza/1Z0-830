// objective: Handling Date, Time, Text, Numeric and Boolean Values
// key: C, E
// expect: does not compile
// message: 3 errors
public class Q31 {
    public static void main(String[] args) {
        int total = 10L;
        float rate = 1.5;
        char letter = 65;
        byte small = 127 + 1;
        double weight = 1_000.5e-1;
        System.out.println(letter + " " + weight);
    }
}
