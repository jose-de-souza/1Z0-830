// expect: does not compile
// message: Truck(int load) {
// message: static class Van extends Vehicle {
// message: 2 errors
public class Q04 {
    static class Vehicle {
        Vehicle(String id) {
        }
    }

    static class Truck extends Vehicle {
        int load;

        Truck(int load) {
            this.load = load;
        }
    }

    static class Van extends Vehicle {
    }

    static class Bike extends Vehicle {
        Bike() {
            super("bike");
        }
    }

    static class Car extends Vehicle {
        Car(String id) {
            super(id);
        }

        Car() {
            this("car");
        }
    }

    public static void main(String[] args) {
        System.out.println(new Bike() != null);
    }
}
