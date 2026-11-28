/** Shows break and continue, without and with a label. */
public class BreakContinue {
    public static void main(String[] args) {
        for (int i = 1; i <= 6; i++) {
            if (i == 2) {
                continue;
            }
            if (i == 5) {
                break;
            }
            System.out.print(i + " ");
        }
        System.out.println();

        int pairs = 0;
        for (int aisle = 1; aisle <= 3; aisle++) {
            for (int bin = 1; bin <= 3; bin++) {
                if (bin == aisle) {
                    continue;
                }
                if (aisle == 3 && bin == 2) {
                    break;
                }
                pairs++;
                System.out.print(aisle + "" + bin + " ");
            }
        }
        System.out.println("| pairs " + pairs);

        pairs = 0;
        aisles:
        for (int aisle = 1; aisle <= 3; aisle++) {
            for (int bin = 1; bin <= 3; bin++) {
                if (bin == aisle) {
                    continue aisles;
                }
                if (aisle == 3 && bin == 2) {
                    break aisles;
                }
                pairs++;
                System.out.print(aisle + "" + bin + " ");
            }
        }
        System.out.println("| pairs " + pairs);
    }
}
