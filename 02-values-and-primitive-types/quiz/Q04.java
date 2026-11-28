// expect: output
// > -126 C 68 D 7
public class Q04 {
    public static void main(String[] args) {
        byte level = 120;
        level += 10;
        char aisle = 'A';
        aisle += 2;
        short step = 3;
        step *= 2.5;
        System.out.println(level + " " + aisle + " " + (aisle + 1) + " " + (char) (aisle + 1) + " " + step);
    }
}
