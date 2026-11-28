// expect: output
// > helper
public class Trap07Fixed {
    public static void main(String[] args) {
        System.out.println(new Helper().name());
    }
}

class Helper {
    String name() {
        return "helper";
    }
}
