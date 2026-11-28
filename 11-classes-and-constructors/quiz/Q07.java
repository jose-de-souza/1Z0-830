// expect: throws java.lang.NullPointerException
// > 0 null
public class Q07 {
    static class Session {
        String selected;
        int viewed;

        String shout() {
            return selected.toUpperCase();
        }
    }

    public static void main(String[] args) {
        Session session = new Session();
        System.out.println(session.viewed + " " + session.selected);
        System.out.println(session.shout());
        System.out.println("done");
    }
}
