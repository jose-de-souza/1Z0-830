// expect: output
// > 5 10 20 15
public class Q05 {
    static int total = compute();
    static int base = 10;
    static int twice = base * 2;

    static int compute() {
        return base + 5;
    }

    public static void main(String[] args) {
        System.out.println(total + " " + base + " " + twice + " " + compute());
    }
}
