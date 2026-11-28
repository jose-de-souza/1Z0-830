// expect: output
// > null 1
public class Trap07Fixed {
    static class Box<T> {
        static int created;
        T content;

        Box() {
            created++;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Box<String>().content + " " + Box.created);
    }
}
