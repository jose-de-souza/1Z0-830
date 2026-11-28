// expect: output
// > 1
public class Trap07Fixed {
    public static void main(String[] args) {
        int inspected = 0;
        aisles:
        for (int aisle = 1; aisle <= 3; aisle++) {
            for (int bin = 1; bin <= 3; bin++) {
                if (bin == 2) {
                    break aisles;
                }
                inspected++;
            }
        }
        System.out.println(inspected);
    }
}
