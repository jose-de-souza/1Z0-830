// expect: does not compile
// message: method does not override or implement a method from a supertype
public class Q02 {
    interface Shape {
        double area();

        static String unit() {
            return "cm2";
        }
    }

    static class Base {
        static String kind() {
            return "base";
        }

        private int sides() {
            return 0;
        }

        protected Object copy() {
            return new Base();
        }
    }

    static class Square extends Base implements Shape {
        @Override
        public double area() {
            return 4.0;
        }

        @Override
        public Square copy() {
            return new Square();
        }

        @Override
        public String toString() {
            return "square";
        }

        @Override
        int sides() {
            return 4;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Square().copy() + " " + new Square().area());
    }
}
