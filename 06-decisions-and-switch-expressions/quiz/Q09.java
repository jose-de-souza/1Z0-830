// expect: output
// > bronze silver new basic invalid bronze
public class Q09 {
    static String tier(long cents, boolean member) {
        if (cents > 10_000) {
            return member ? "gold" : "silver";
        } else if (cents > 5_000 || member) {
            if (cents == 0) {
                return "new";
            }
            return "bronze";
        } else if (cents >= 0) {
            return "basic";
        }
        return "invalid";
    }

    public static void main(String[] args) {
        System.out.println(tier(10_000, true) + " " + tier(10_001, false) + " " + tier(0, true)
                + " " + tier(5_000, false) + " " + tier(-1, false) + " " + tier(-1, true));
    }
}
