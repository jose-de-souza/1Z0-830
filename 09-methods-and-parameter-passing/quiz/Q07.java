// expect: output
// > String Object String long Object
public class Q07 {
    static String g(Object value) { return "Object"; }
    static String g(String value) { return "String"; }
    static String h(Object value) { return "Object"; }
    static String h(long value) { return "long"; }

    public static void main(String[] args) {
        Object text = "kb";
        Integer boxed = 5;
        System.out.println(g(null) + " " + g(text) + " " + g("kb") + " " + h(5) + " " + h(boxed));
    }
}
