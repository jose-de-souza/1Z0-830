/** Shows the complete order of construction across a superclass and a subclass. */
public class ConstructionOrder {
    static class Base {
        int baseValue = log("1 Base field");

        Base() {
            log("2 Base constructor, describe() says " + describe());
        }

        String describe() {
            return "base";
        }
    }

    static class Item extends Base {
        String name = "item";
        int itemValue = log("3 Item field");

        Item() {
            log("4 Item constructor, describe() says " + describe());
        }

        @Override
        String describe() {
            return "name " + name;
        }
    }

    static int log(String step) {
        System.out.println(step);
        return 1;
    }

    public static void main(String[] args) {
        new Item();
    }
}
