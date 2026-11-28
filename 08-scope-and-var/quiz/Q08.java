// expect: output
// > A 5 8
public class Q08 {
    static class Shelf {
        String code = "A";
        int units;

        Shelf(String code, int units) {
            code = code;
            this.units = units;
            units = 0;
        }

        void add(int units) {
            units += units;
        }

        void addToShelf(int units) {
            this.units += units;
        }
    }

    public static void main(String[] args) {
        Shelf shelf = new Shelf("B", 5);
        shelf.add(3);
        System.out.print(shelf.code + " " + shelf.units);
        shelf.addToShelf(3);
        System.out.println(" " + shelf.units);
    }
}
