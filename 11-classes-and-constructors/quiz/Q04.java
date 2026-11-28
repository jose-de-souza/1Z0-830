// expect: output
// > 0 null 5 S
public class Q04 {
    static class Shelf {
        int level;
        String code;

        void Shelf() {
            level = 5;
            code = "S";
        }
    }

    public static void main(String[] args) {
        Shelf shelf = new Shelf();
        System.out.print(shelf.level + " " + shelf.code + " ");
        shelf.Shelf();
        System.out.println(shelf.level + " " + shelf.code);
    }
}
