// expect: output
// > 5
public class Trap01Fixed {
    static class Vehicle {
        final String id;

        Vehicle(String id) {
            this.id = id;
        }
    }

    static class Truck extends Vehicle {
        int load;

        Truck(int load) {
            super("TRUCK");
            this.load = load;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Truck(5).load);
    }
}
