// expect: output
// > true false
public class Trap06Fixed {
    interface Checker {
        boolean check(String text);

        default boolean checkAll(String... texts) {
            for (String text : texts) {
                if (!check(text)) {
                    return false;
                }
            }
            return true;
        }
    }

    public static void main(String[] args) {
        Checker notEmpty = text -> !text.isEmpty();
        System.out.println(notEmpty.check("kb") + " " + notEmpty.checkAll("kb", ""));
    }
}
