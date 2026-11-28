// expect: output
// > ABDE ACDE
public class Q01 {
    static void parse(String text) {
        try {
            System.out.print("A");
            Integer.parseInt(text);
            System.out.print("B");
        } catch (NumberFormatException problem) {
            System.out.print("C");
        } finally {
            System.out.print("D");
        }
        System.out.print("E");
    }

    public static void main(String[] args) {
        parse("7");
        System.out.print(" ");
        parse("seven");
        System.out.println();
    }
}
