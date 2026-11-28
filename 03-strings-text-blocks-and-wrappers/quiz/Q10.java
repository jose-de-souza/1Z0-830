// expect: throws java.lang.StringIndexOutOfBoundsException
// > 112
// > true
public class Q10 {
    public static void main(String[] args) {
        String word = "storefront";
        System.out.println(word.substring(5).charAt(0) + word.substring(0, 5).length() + word.indexOf("front"));
        System.out.println(word.substring(10).isEmpty());
        System.out.println(word.charAt(10));
        System.out.println("done");
    }
}
