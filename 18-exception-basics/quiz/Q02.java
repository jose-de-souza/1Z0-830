// expect: output
// > 5 first first third
public class Q02 {
    static String check(Object value) {
        try {
            String text = (String) value;
            return "" + 10 / text.length();
        } catch (ArithmeticException | ClassCastException problem) {
            return "first";
        } catch (IllegalArgumentException problem) {
            return "second";
        } catch (RuntimeException problem) {
            return "third";
        } catch (Exception problem) {
            return "fourth";
        }
    }

    public static void main(String[] args) {
        System.out.println(check("ab") + " " + check("") + " " + check(5) + " " + check(null));
    }
}
