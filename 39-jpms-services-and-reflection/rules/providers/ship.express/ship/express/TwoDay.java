package ship.express;

import ship.api.Carrier;

public class TwoDay {
    private TwoDay() {
    }

    public static Carrier provider() {
        return new Slow(2);
    }

    private record Slow(int days) implements Carrier {
        @Override
        public String name() {
            return days + "-day";
        }
    }
}
