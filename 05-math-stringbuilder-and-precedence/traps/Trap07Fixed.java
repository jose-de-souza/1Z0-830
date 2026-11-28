// expect: output
// > A+ 2
public class Trap07Fixed {
    public static void main(String[] args) {
        StringBuilder grade = new StringBuilder("A");
        grade.append("+");
        System.out.println(grade + " " + grade.length());
    }
}
