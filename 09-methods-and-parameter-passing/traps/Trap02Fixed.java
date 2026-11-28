// expect: output
// > []
public class Trap02Fixed {
    static void clear(StringBuilder note) {
        note.setLength(0);
    }

    public static void main(String[] args) {
        StringBuilder note = new StringBuilder("fragile");
        clear(note);
        System.out.println("[" + note + "]");
    }
}
