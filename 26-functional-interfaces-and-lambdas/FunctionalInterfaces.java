/** Declares functional interfaces and implements them in three ways. */
public class FunctionalInterfaces {
    @FunctionalInterface
    interface PriceRule {
        int apply(int cents);

        default PriceRule twice() {
            return cents -> apply(apply(cents));
        }

        static PriceRule none() {
            return cents -> cents;
        }

        @Override
        String toString();
    }

    static class HalfPrice implements PriceRule {
        @Override
        public int apply(int cents) {
            return cents / 2;
        }
    }

    static int priceAfter(PriceRule rule, int cents) {
        return rule.apply(cents);
    }

    public static void main(String[] args) {
        PriceRule asClass = new HalfPrice();
        PriceRule asAnonymousClass = new PriceRule() {
            @Override
            public int apply(int cents) {
                return cents / 2;
            }
        };
        PriceRule asLambda = cents -> cents / 2;
        System.out.println(asClass.apply(1000) + " " + asAnonymousClass.apply(1000) + " " + asLambda.apply(1000));

        System.out.println(priceAfter(cents -> cents - 100, 1000) + " " + priceAfter(PriceRule.none(), 1000) + " "
                + asLambda.twice().apply(1000));

        System.out.println("before");
        PriceRule loud = cents -> {
            System.out.println("the rule runs now");
            return cents;
        };
        System.out.println("after the lambda was written");
        loud.apply(1);
    }
}
