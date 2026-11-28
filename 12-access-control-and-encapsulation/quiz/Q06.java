// expect: output
// > 5 false 0
public class Q06 {
    static class Stock {
        private int units;

        void setUnits(int units) {
            if (units >= 0) {
                this.units = units;
            }
        }

        int getUnits() {
            return units;
        }

        boolean isEmpty() {
            return units == 0;
        }
    }

    public static void main(String[] args) {
        Stock stock = new Stock();
        stock.setUnits(5);
        stock.setUnits(-3);
        int copy = stock.getUnits();
        copy = 0;
        System.out.println(stock.getUnits() + " " + stock.isEmpty() + " " + copy);
    }
}
