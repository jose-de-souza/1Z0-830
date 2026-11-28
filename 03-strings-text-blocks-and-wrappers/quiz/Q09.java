// expect: throws java.lang.NullPointerException
// > 13
// > null
public class Q09 {
    static Integer threshold(String text) {
        return text.isBlank() ? null : Integer.valueOf(text.strip());
    }
    
    public static void main(String[] args) {
        Integer first = threshold(" 12 ");
        Integer second = threshold("  ");
        System.out.println(first + 1);
        System.out.println(second);
        System.out.println(second + 1);
        System.out.println("done");
    }
}
