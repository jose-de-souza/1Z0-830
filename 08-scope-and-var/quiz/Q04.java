// expect: output
// > 0 false null 0.0 0
// > 5 10
public class Q04 {
    static int total;
    static boolean open;
    static String name;
    static double rate;
    static char mark;

    public static void main(String[] args) {
        System.out.println(total + " " + open + " " + name + " " + rate + " " + (int) mark);
        int total = 5;
        total += Q04.total;
        Q04.total = total * 2;
        System.out.println(total + " " + Q04.total);
    }
}
