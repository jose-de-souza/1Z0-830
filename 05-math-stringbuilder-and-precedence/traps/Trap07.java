// expect: output
// > + 1
public class Trap07 {
    public static void main(String[] args) {
        StringBuilder grade = new StringBuilder('A');
        grade.append("+");
        System.out.println(grade + " " + grade.length());
    }
}
