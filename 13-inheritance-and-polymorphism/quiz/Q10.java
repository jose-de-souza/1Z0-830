// expect: output
// > 719
public class Q10 {
    static class Fee {
        long cents() {
            return 100;
        }

        long withTax() {
            return cents() * 120 / 100;
        }
    }

    static class Express extends Fee {
        @Override
        long cents() {
            return super.cents() + 400;
        }
    }

    static class Free extends Fee {
        @Override
        long cents() {
            return 0;
        }

        @Override
        long withTax() {
            return -1;
        }
    }

    public static void main(String[] args) {
        Fee[] fees = {new Fee(), new Express(), new Free()};
        long total = 0;
        for (Fee fee : fees) {
            total += fee.withTax();
        }
        System.out.println(total);
    }
}
