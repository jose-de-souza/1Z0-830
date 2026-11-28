/** Shows the order in which a class and then each object are initialised. */
public class InitOrder {
    static class Shelf {
        static int shelves = log("1 static field");

        static {
            log("2 static block");
        }

        int level = log("3 instance field");

        {
            log("4 instance block");
        }

        Shelf() {
            log("5 constructor");
        }

        static int log(String step) {
            System.out.println(step);
            return 0;
        }
    }

    public static void main(String[] args) {
        System.out.println("main starts");
        new Shelf();
        System.out.println("second object");
        new Shelf();
    }
}
