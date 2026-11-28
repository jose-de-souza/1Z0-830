// expect: does not compile
// message: undefined label: aisles
public class Trap09 {
    public static void main(String[] args) {
        aisles:
        for (int aisle = 1; aisle <= 3; aisle++) {
            System.out.print(aisle);
        }
        for (int bin = 1; bin <= 3; bin++) {
            if (bin == 2) {
                break aisles;
            }
        }
    }
}
