// expect: does not compile
// message: incompatible types: Checker is not a functional interface
// message: multiple non-overriding abstract methods found in interface Checker
public class Trap06 {
    interface Checker {
        boolean check(String text);

        boolean checkAll(String... texts);
    }

    public static void main(String[] args) {
        Checker notEmpty = text -> !text.isEmpty();
        System.out.println(notEmpty.check("kb"));
    }
}
