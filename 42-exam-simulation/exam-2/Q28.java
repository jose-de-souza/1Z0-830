// objective: Using Object-Oriented Concepts in Java
// key: C
// expect: output
// > shop/bread bakery bread
public class Q28 {
    static class Shop {
        static String name() {
            return "shop";
        }

        String kind() {
            return "general";
        }

        String describe() {
            return name() + "/" + kind();
        }
    }

    static class Bakery extends Shop {
        static String name() {
            return "bakery";
        }

        @Override
        String kind() {
            return "bread";
        }
    }

    public static void main(String[] args) {
        Shop shop = new Bakery();
        System.out.println(shop.describe() + " " + Bakery.name() + " " + ((Shop) new Bakery()).kind());
    }
}
