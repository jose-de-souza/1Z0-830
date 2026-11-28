// expect: output
// > [fragile]
public class Trap02 {
    static void clear(StringBuilder note) {
        note = new StringBuilder();
    }

    public static void main(String[] args) {
        StringBuilder note = new StringBuilder("fragile");
        clear(note);
        System.out.println("[" + note + "]");
    }
}
