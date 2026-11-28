// expect: output
// > true false 5
public class Q10 {
    record Basket(String owner, int[] quantities) {
    }

    public static void main(String[] args) {
        int[] quantities = {1, 2};
        Basket first = new Basket("Ada", quantities);
        Basket second = new Basket("Ada", quantities);
        Basket third = new Basket("Ada", new int[] {1, 2});
        quantities[0] = 5;
        System.out.println(first.equals(second) + " " + first.equals(third) + " " + first.quantities()[0]);
    }
}
