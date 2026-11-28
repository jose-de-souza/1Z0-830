// expect: output
// > method
public class Trap06 {
    static class Method {
        String label = "method";
    }

    static class Delivery extends Method {
        String label = "delivery";
    }

    public static void main(String[] args) {
        Method method = new Delivery();
        System.out.println(method.label);
    }
}
