// expect: output
// > ready units: 3
// > first empty: 2 -1
// > attempts: 3 2
// > bins: 2-3 3-4 none
/** Model solution of the practice lab. */
public class PickingRun {
    static int readyUnits(int[] units, boolean[] ready) {
        int total = 0;
        for (int i = 0; i < units.length; i++) {
            if (!ready[i]) {
                continue;
            }
            total += units[i];
        }
        return total;
    }

    static int firstEmpty(int[] units) {
        int index = 0;
        while (index < units.length && units[index] > 0) {
            index++;
        }
        return index < units.length ? index : -1;
    }

    static int attempts(boolean[] scans) {
        int attempts = 0;
        boolean accepted;
        do {
            accepted = scans[attempts];
            attempts++;
        } while (!accepted && attempts < scans.length);
        return attempts;
    }

    static String firstBin(int aisles, int bins, int target) {
        String found = "none";
        search:
        for (int aisle = 1; aisle <= aisles; aisle++) {
            for (int bin = 1; bin <= bins; bin++) {
                if (aisle * bin == target) {
                    found = aisle + "-" + bin;
                    break search;
                }
            }
        }
        return found;
    }

    public static void main(String[] args) {
        int[] units = {2, 4, 0, 1};
        boolean[] ready = {true, false, true, true};
        int total = readyUnits(units, ready);
        assert total >= 0 : "ready units cannot be negative";

        System.out.println("ready units: " + total);
        System.out.println("first empty: " + firstEmpty(units) + " " + firstEmpty(new int[] {1, 1}));
        System.out.println("attempts: " + attempts(new boolean[] {false, false, true, true})
                + " " + attempts(new boolean[] {false, false}));
        System.out.println("bins: " + firstBin(3, 4, 6) + " " + firstBin(3, 4, 12) + " " + firstBin(3, 4, 7));
    }
}
