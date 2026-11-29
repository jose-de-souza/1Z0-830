// expect: output
// > true
public class Trap01Fixed {
    static class Item {
        final String code;

        Item(String code) {
            this.code = code;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Item item && code.equals(item.code);
        }

        @Override
        public int hashCode() {
            return code.hashCode();
        }
    }

    public static void main(String[] args) {
        System.out.println(new Item("KB").equals(new Item("KB")));
    }
}
