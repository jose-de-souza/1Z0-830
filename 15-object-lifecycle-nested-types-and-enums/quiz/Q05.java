// expect: output
// > param inner changed
public class Q05 {
    String name = "outer";

    class Inner {
        String name = "inner";

        String show(String name) {
            return name + " " + this.name + " " + Q05.this.name;
        }
    }

    public static void main(String[] args) {
        Q05 outer = new Q05();
        Q05.Inner inner = outer.new Inner();
        outer.name = "changed";
        System.out.println(inner.show("param"));
    }
}
