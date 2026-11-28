// expect: output
// > AB
// > C12
// > D
public class Q01 {
    public static void main(String[] args) {
        System.out.print("A");
        System.out.println("B");
        System.out.println("C" + 1 + 2);
        System.out.print("D");
        System.out.println();
    }
}
