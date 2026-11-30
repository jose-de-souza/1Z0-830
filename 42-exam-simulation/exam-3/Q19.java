// objective: Using Object-Oriented Concepts in Java
// key: A, D, E
// expect: output
// > true false false true true
public class Q19 {
    interface Payable {}
    static class Staff {}
    static class Manager extends Staff implements Payable {}
    static class Intern extends Staff {}

    public static void main(String[] args) {
        Staff staff = new Manager();
        Object other = new Intern();
        Payable payable = (Payable) staff;
        Staff none = null;
        boolean a = staff instanceof Payable;
        boolean b = other instanceof Payable;
        boolean c = staff.getClass() == Staff.class;
        boolean d = payable == staff;
        boolean e = !(none instanceof Staff);
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
