/** Shows the four kinds of class declared inside another class or method. */
public class NestedTypes {
    private final String warehouse;
    private int labels;

    NestedTypes(String warehouse) {
        this.warehouse = warehouse;
    }

    static class Size {
        final int width;

        Size(int width) {
            this.width = width;
        }
    }

    class Label {
        final String text;

        Label(String text) {
            this.text = text;
            labels++;
        }

        String print() {
            return warehouse + "/" + text + " #" + NestedTypes.this.labels;
        }
    }

    interface Formatter {
        String format(String text);
    }

    String localAndAnonymous(String prefix) {
        class Bracket {
            String wrap(String text) {
                return "[" + prefix + text + "]";
            }
        }

        Formatter shout = new Formatter() {
            @Override
            public String format(String text) {
                return text.toUpperCase() + "!";
            }
        };

        return new Bracket().wrap("kb") + " " + shout.format("kb");
    }

    public static void main(String[] args) {
        NestedTypes.Size size = new NestedTypes.Size(40);
        System.out.println(size.width);

        NestedTypes east = new NestedTypes("EAST");
        NestedTypes.Label first = east.new Label("KB-21");
        NestedTypes.Label second = east.new Label("MS-10");
        System.out.println(first.print() + " " + second.print());

        System.out.println(east.localAndAnonymous("sku:"));
    }
}
