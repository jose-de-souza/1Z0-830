// expect: output
// > BCA D true
public class Q03 {
    static class Box {
        final String name;
        Box next;

        Box(String name) {
            this.name = name;
        }
    }

    public static void main(String[] args) {
        Box a = new Box("A");
        Box b = new Box("B");
        Box c = new Box("C");
        a.next = b;
        b.next = c;
        c.next = a;
        b = null;
        c = null;
        System.out.print(a.next.name + a.next.next.name + a.next.next.next.name + " ");
        a = null;
        Box d = new Box("D");
        d.next = d;
        System.out.println(d.next.next.name + " " + (a == null));
        // How many Box objects can no longer be reached here?
    }
}
