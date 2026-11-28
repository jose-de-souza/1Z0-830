// expect: output
// > 123
public class Trap09Fixed {
    public static void main(String[] args) {
        for (int aisle = 1; aisle <= 3; aisle++) {
            System.out.print(aisle);
        }
        bins:
        for (int bin = 1; bin <= 3; bin++) {
            if (bin == 2) {
                break bins;
            }
        }
        System.out.println();
    }
}
