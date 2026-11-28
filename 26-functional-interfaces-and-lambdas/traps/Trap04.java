// expect: does not compile
// message: cannot infer type for local variable doubled
// message: lambda expression needs an explicit target-type
public class Trap04 {
    public static void main(String[] args) {
        var doubled = number -> number * 2;
        System.out.println(doubled);
    }
}
