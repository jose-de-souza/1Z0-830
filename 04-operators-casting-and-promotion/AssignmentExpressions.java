/** Shows that an assignment is an expression with a value. */
public class AssignmentExpressions {
    public static void main(String[] args) {
        int a;
        int b;
        int c;
        a = b = c = 7;
        System.out.println(a + b + c);

        int total = 10;
        int result = (total = 4) + total;
        System.out.println(result + " " + total);

        boolean ready = false;
        if (ready = true) {
            System.out.println("the condition assigned true and then tested it");
        }

        int x = 3;
        x += x++ * 2;
        System.out.println(x);

        int i = 2;
        int z = i++ + i * --i;
        System.out.println(z + " " + i);
    }
}
