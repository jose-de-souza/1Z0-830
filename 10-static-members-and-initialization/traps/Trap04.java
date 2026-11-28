// expect: output
// > 3 3
public class Trap04 {
    static class Cart {
        static int items;

        void add() {
            items++;
        }
    }

    public static void main(String[] args) {
        Cart mine = new Cart();
        Cart yours = new Cart();
        mine.add();
        mine.add();
        yours.add();
        System.out.println(mine.items + " " + yours.items);
    }
}
