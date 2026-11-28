// expect: does not compile
// message: reference to pack is ambiguous
// message: 1 error
public class Q06 {
    static String pack(int units, double weight) { return "A"; }
    static String pack(double units, int weight) { return "B"; }
    static String pack(double units, double weight) { return "C"; }

    public static void main(String[] args) {
        System.out.print(pack(1, 2.0) + pack(1.0, 2) + pack(1.0, 2.0));
        System.out.println(pack(1, 2));
    }
}
