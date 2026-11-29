// objective: Handling Date, Time, Text, Numeric and Boolean Values
// key: A, C
// expect: output
// > true false true false false
public class Q36 {
    public static void main(String[] args) {
        String padded = " x ";
        boolean a = "abc".substring(1, 1).isEmpty();
        boolean b = "a,b,,".split(",").length == 4;
        boolean c = "Java".compareTo("JavaScript") < 0;
        boolean d = padded.trim() == "x";
        boolean e = String.join("-", "a", "b").length() == 2;
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
