// expect: output
// > false -1
import java.util.ArrayList;
import java.util.List;

public class Trap02 {
    static class Sku {
        final String code;

        Sku(String code) {
            this.code = code;
        }
    }

    public static void main(String[] args) {
        List<Sku> shelf = new ArrayList<>();
        shelf.add(new Sku("KB-21"));
        System.out.println(shelf.contains(new Sku("KB-21")) + " " + shelf.indexOf(new Sku("KB-21")));
    }
}
