// expect: does not compile
// message: method does not override or implement a method from a supertype
public class Trap01 {
    static class Item {
        final String code;

        Item(String code) {
            this.code = code;
        }

        @Override
        public boolean equals(Item other) {
            return other != null && code.equals(other.code);
        }
    }

    public static void main(String[] args) {
        System.out.println(new Item("KB").equals(new Item("KB")));
    }
}
