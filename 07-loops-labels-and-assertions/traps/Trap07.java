// expect: output
// > 3
public class Trap07 {
    public static void main(String[] args) {
        int inspected = 0;
        for (int aisle = 1; aisle <= 3; aisle++) {
            for (int bin = 1; bin <= 3; bin++) {
                if (bin == 2) {
                    break;
                }
                inspected++;
            }
        }
        System.out.println(inspected);
    }
}
