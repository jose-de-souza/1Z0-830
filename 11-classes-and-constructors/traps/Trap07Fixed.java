// expect: output
// > 0
public class Trap07Fixed {
    static class Session {
        String selected = "";
    }

    public static void main(String[] args) {
        Session session = new Session();
        System.out.println(session.selected.length());
    }
}
