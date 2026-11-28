// expect: throws java.lang.ArrayStoreException
// > 5 true
public class Q08 {
    public static void main(String[] args) {
        Integer[] numbers = {1, 2};
        Number[] wider = numbers;
        Object[] widest = wider;
        widest[0] = 5;
        System.out.println(numbers[0] + " " + (widest == numbers));
        wider[1] = 2.5;
        System.out.println(numbers[1]);
    }
}
