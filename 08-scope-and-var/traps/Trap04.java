// expect: output
// > null
public class Trap04 {
    static class Warehouse {
        String code;

        Warehouse(String code) {
            code = code;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Warehouse("WH-EAST").code);
    }
}
