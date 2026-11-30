// objective: Handling Date, Time, Text, Numeric and Boolean Values
// key: B
// expect: output
// > true:false:true
public class Q45 {
    public static void main(String[] args) {
        String a = "shop";
        String b = "sh" + "op";
        String c = "sh";
        c += "op";
        String d = c.intern();
        System.out.println((a == b) + ":" + (a == c) + ":" + (a == d));
    }
}
