// expect: output
// > 3 -2 -3
// > -3.0 -2.0 -2
// > 2.5 0 9.0 4
public class Q03 {
    public static void main(String[] args) {
        System.out.println(Math.round(2.5) + " " + Math.round(-2.5) + " " + Math.round(-2.6));
        System.out.println(Math.floor(-2.5) + " " + Math.ceil(-2.5) + " " + (int) -2.5);
        System.out.println(Math.max(2, 2.5) + " " + Math.min(-0, 3) + " " + Math.pow(3, 2) + " " + Math.abs(-4));
    }
}
