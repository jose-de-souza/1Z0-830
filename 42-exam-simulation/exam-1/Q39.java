// objective: Handling Date, Time, Text, Numeric and Boolean Values
// key: C
// expect: output
// > 25
public class Q39 {
    public static void main(String[] args) {
        var x = 1;
        x += (x = 4) * (x++ + 2);
        System.out.println(x);
    }
}
