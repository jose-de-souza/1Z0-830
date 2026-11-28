// expect: does not compile
// message: local variable empty
// message: local variable pair
// message: possible lossy conversion from long to int
// message: 3 errors
public class Q01 {
    public static void main(String[] args) {
        var count = 10;
        var names = new String[] {"Ada"};
        var empty = null;
        var ratio = 4 / 2.0;
        var pair = {1, 2};
        count = 10L;
        ratio = count;
        System.out.println(count + names.length + ratio);
    }
}
