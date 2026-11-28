// expect: output
// > KB-21
public class Trap09Fixed {
    public static void main(String[] args) {
        StringBuilder code = new StringBuilder("KB");
        code.insert(code.length(), "-21");
        System.out.println(code);
    }
}
