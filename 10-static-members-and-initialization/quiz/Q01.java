// expect: output
// > S1 S2 M F1 I1 I2 C F1 I1 I2 C
public class Q01 {
    static {
        System.out.print("S1 ");
    }

    int a = log("F1 ");

    {
        System.out.print("I1 ");
    }

    Q01() {
        System.out.print("C ");
    }

    static int s = log("S2 ");

    {
        System.out.print("I2 ");
    }

    static int log(String text) {
        System.out.print(text);
        return 1;
    }

    public static void main(String[] args) {
        System.out.print("M ");
        new Q01();
        new Q01();
        System.out.println();
    }
}
