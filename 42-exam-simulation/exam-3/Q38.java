// objective: Using Object-Oriented Concepts in Java
// key: C, E
// expect: does not compile
// message: reference to pack is ambiguous
// message: 3 errors
public class Q38 {
    static String pack(int... numbers) {
        return "int";
    }

    static String pack(Integer... numbers) {
        return "Integer";
    }

    public static void main(String[] args) {
        String a = pack();
        String b = pack(1);
        String c = pack(new int[] {1});
        String d = pack(Integer.valueOf(1), 2);
        String e = pack(new Integer[] {1});
        System.out.println(c + e);
    }
}
