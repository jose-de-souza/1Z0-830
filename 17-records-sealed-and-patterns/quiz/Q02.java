// expect: does not compile
// message: this.id = id.strip();
// message: Order(String id) {
// message: accessor method must be public
// message: 3 errors
public class Q02 {
    record Order(String id, int items) {
        static int created;

        Order {
            if (items < 0) {
                items = 0;
            }
            this.id = id.strip();
        }

        Order(String id) {
            this.id = id;
            this.items = 1;
        }

        String id() {
            return id.toUpperCase();
        }

        int doubled() {
            return items * 2;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Order(" a-1 ").doubled());
    }
}
