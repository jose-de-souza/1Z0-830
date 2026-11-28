// expect: does not compile
// message: constructor Vehicle in class Vehicle cannot be applied to given types
public class Trap01 {
    static class Vehicle {
        final String id;

        Vehicle(String id) {
            this.id = id;
        }
    }

    static class Truck extends Vehicle {
        int load;

        Truck(int load) {
            this.load = load;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Truck(5).load);
    }
}
