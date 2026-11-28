// expect: output
// > parent child child/parent P C
public class Q08 {
    static class Parent {
        String name = "parent";

        static String kind() {
            return "P";
        }

        String who() {
            return name;
        }
    }

    static class Child extends Parent {
        String name = "child";

        static String kind() {
            return "C";
        }

        @Override
        String who() {
            return name + "/" + super.name;
        }
    }

    public static void main(String[] args) {
        Child c = new Child();
        Parent p = c;
        System.out.println(p.name + " " + c.name + " " + p.who() + " " + p.kind() + " " + c.kind());
    }
}
