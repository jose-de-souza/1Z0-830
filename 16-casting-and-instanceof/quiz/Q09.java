// expect: throws java.lang.NullPointerException
// > null false false
public class Q09 {
    public static void main(String[] args) {
        Object nothing = null;
        String text = (String) nothing;
        System.out.println(text + " " + (nothing instanceof String) + " " + (text instanceof Object));
        Integer boxed = (Integer) nothing;
        int number = boxed;
        System.out.println(number);
    }
}
