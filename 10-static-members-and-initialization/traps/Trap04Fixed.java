// expect: output
// > 2 1
public class Trap04Fixed {
    static class Cart {
        int items;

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
