// expect: output
// > sales report report sales
import java.util.function.Supplier;

public class Q08 {
    static class Report {
        String title() {
            return "report";
        }

        Supplier<String> viaThis() {
            return this::title;
        }
    }

    static class SalesReport extends Report {
        @Override
        String title() {
            return "sales";
        }

        Supplier<String> viaSuper() {
            return super::title;
        }
    }

    public static void main(String[] args) {
        SalesReport sales = new SalesReport();
        Report plain = new Report();
        Supplier<String> unboundLike = sales::title;
        System.out.println(sales.viaThis().get() + " " + sales.viaSuper().get() + " " + plain.viaThis().get() + " "
                + unboundLike.get());
    }
}
