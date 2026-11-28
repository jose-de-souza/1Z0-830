// expect: output
// > WH-EAST
public class Trap04Fixed {
    static class Warehouse {
        String code;

        Warehouse(String code) {
            this.code = code;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Warehouse("WH-EAST").code);
    }
}
