/** Shows what is chosen by the type of the variable: fields, static methods and overloads. */
public class HidingVersusOverriding {
    static class Parent {
        String name = "parent";

        static String kind() {
            return "Parent.kind";
        }

        String who() {
            return "Parent.who sees " + name;
        }
    }

    static class Child extends Parent {
        String name = "child";

        static String kind() {
            return "Child.kind";
        }

        @Override
        String who() {
            return "Child.who sees " + name + " and " + super.name;
        }
    }

    @SuppressWarnings("static")
    public static void main(String[] args) {
        Child child = new Child();
        Parent sameObject = child;

        System.out.println(child.name + " / " + sameObject.name);
        System.out.println(child.kind() + " / " + sameObject.kind());
        System.out.println(child.who() + " / " + sameObject.who());
    }
}
