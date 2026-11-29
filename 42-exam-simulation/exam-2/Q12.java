// objective: Controlling Program Flow
// key: B
// expect: output
// > 0 5 10
public class Q12 {
    enum Level { LOW, MID, HIGH }

    static int fee(Level level, int amount) {
        return switch (level) {
            case LOW -> 0;
            case MID -> {
                int base = amount / 10;
                yield base > 5 ? 5 : base;
            }
            case HIGH -> {
                if (amount > 100) {
                    yield 20;
                }
                yield 10;
            }
        };
    }

    public static void main(String[] args) {
        System.out.println(fee(Level.LOW, 500) + " " + fee(Level.MID, 80) + " " + fee(Level.HIGH, 100));
    }
}
