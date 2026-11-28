/** Shows when an object can no longer be reached by the program. */
public class Reachability {
    static class Crate {
        final String name;
        Crate inside;

        Crate(String name) {
            this.name = name;
        }
    }

    public static void main(String[] args) {
        Crate first = new Crate("first");
        Crate second = new Crate("second");
        Crate alias = first;

        first = null;
        System.out.println(alias.name);

        second.inside = new Crate("inner");
        Crate keep = second.inside;
        second = null;
        System.out.println(keep.name);

        Crate left = new Crate("left");
        Crate right = new Crate("right");
        left.inside = right;
        right.inside = left;
        left = null;
        right = null;
        System.out.println((left == null) + " " + (right == null));
    }
}
