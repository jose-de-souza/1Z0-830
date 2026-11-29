// objective: Using Object-Oriented Concepts in Java
// key: D
// expect: output
// > 9 sale true
public class Q24 {
    private int stock = 5;

    class Shelf {
        int stock = 3;

        int total(int stock) {
            return stock + this.stock + Q24.this.stock;
        }
    }

    static class Label {
        String text() {
            return "label";
        }
    }

    public static void main(String[] args) {
        Q24 store = new Q24();
        Q24.Shelf shelf = store.new Shelf();
        Label label = new Label() {
            @Override
            String text() {
                return "sale";
            }
        };
        System.out.println(shelf.total(1) + " " + label.text() + " " + label.getClass().getSimpleName().isEmpty());
    }
}
