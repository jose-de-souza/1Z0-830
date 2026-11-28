// expect: does not compile
// message: incompatible types: possible lossy conversion from int to char
public class Trap07 {
    public static void main(String[] args) {
        char aisle = 'A';
        aisle = aisle + 1;
        System.out.println(aisle);
    }
}
