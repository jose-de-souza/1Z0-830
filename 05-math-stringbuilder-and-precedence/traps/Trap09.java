// expect: throws java.lang.StringIndexOutOfBoundsException
public class Trap09 {
    public static void main(String[] args) {
        StringBuilder code = new StringBuilder("KB");
        code.insert(3, "-21");
        System.out.println(code);
    }
}
