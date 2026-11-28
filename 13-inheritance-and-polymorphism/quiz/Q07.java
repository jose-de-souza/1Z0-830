// expect: output
// > null0 item3
public class Q07 {
    static class Base {
        Base() {
            System.out.print(describe() + " ");
        }

        String describe() {
            return "base";
        }
    }

    static class Item extends Base {
        String name = "item";
        int size = 3;

        Item() {
            System.out.print(describe() + " ");
        }

        @Override
        String describe() {
            return name + size;
        }
    }

    public static void main(String[] args) {
        new Item();
        System.out.println();
    }
}
