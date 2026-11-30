// objective: Controlling Program Flow
// key: C, D
// expect: does not compile
// message: 3 errors
public class Q19 {
    public static void main(String[] args) {
        long a = switch (3) { case 1 -> 10; case 2 -> 20L; default -> null; };
        Long b = switch (3) { case 1 -> 10; case 2 -> 20L; default -> null; };
        Number c = switch (3) { case 1 -> 10; case 2 -> 20L; default -> null; };
        Object d = switch (3) { case 1 -> 10; case 2 -> 20L; default -> null; };
        Integer e = switch (3) { case 1 -> 10; case 2 -> 20L; default -> null; };
        System.out.println(c + " " + d);
    }
}
