// expect: throws java.lang.ArithmeticException
// > -3 -4 -1 1 4 10
// > true
public class Q04 {
    public static void main(String[] args) {
        System.out.println(-7 / 2 + " " + Math.floorDiv(-7, 2) + " " + -7 % 2 + " " + Math.floorMod(-7, 2)
                + " " + Math.ceilDiv(7, 2) + " " + Math.clamp(15, 0, 10));
        System.out.println(Math.abs(Integer.MIN_VALUE) < 0);
        System.out.println(Math.addExact(Integer.MAX_VALUE, 1));
        System.out.println("done");
    }
}
