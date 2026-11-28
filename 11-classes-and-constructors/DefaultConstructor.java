/** Shows when the compiler writes a constructor, and what is not a constructor. */
public class DefaultConstructor {
    static class Session {
        String selected;
        int viewed;
    }

    static class Basket {
        int items;

        void Basket() {
            items = 5;
        }
    }

    public static void main(String[] args) {
        Session session = new Session();
        System.out.println(session.selected + " " + session.viewed);

        Basket basket = new Basket();
        System.out.println(basket.items);
        basket.Basket();
        System.out.println(basket.items);
    }
}
