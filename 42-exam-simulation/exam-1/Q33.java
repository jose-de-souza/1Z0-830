// objective: Handling Date, Time, Text, Numeric and Boolean Values
// key: B, D
// expect: does not compile
// message: cannot infer type for local variable first
// message: cannot infer type for local variable third
// message: cannot infer type for local variable fifth
// message: 3 errors
public class Q33 {
    public static void main(String[] args) {
        var first = null;
        var second = new int[] {1, 2};
        var third = {1, 2};
        var fourth = (String) null;
        var fifth;
        fifth = 5;
        System.out.println(second.length + " " + fourth);
    }
}
