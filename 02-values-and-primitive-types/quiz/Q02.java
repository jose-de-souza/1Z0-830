// expect: output
// > 3.0 3.5 3.0 1 -1
public class Q02 {
    public static void main(String[] args) {
        int items = 7;
        int boxes = 2;
        double a = items / boxes;
        double b = items / (double) boxes;
        double c = (double) (items / boxes);
        int d = items % boxes;
        int e = -items % boxes;
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
