// expect: throws java.lang.NullPointerException
public class Trap07 {
    static class Session {
        String selected;
    }

    public static void main(String[] args) {
        Session session = new Session();
        System.out.println(session.selected.length());
    }
}
