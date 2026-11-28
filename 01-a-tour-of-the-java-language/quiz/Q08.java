// expect: output
// > Bleep: Beep! Beep!
// > Zap: Beep!
// > Bleep: Beep! Beep!
public class Q08 {
    public static void main(String[] args) {
        Robot first = new Robot("Bleep", 2);
        Robot second = new Robot("Zap", 1);
        first.beep();
        second.beep();
        first.beep();
    }
}

class Robot {
    String name;
    int beeps;

    Robot(String name, int beeps) {
        this.name = name;
        this.beeps = beeps;
    }

    void beep() {
        System.out.print(name + ":");
        for (int count = 0; count < beeps; count++) {
            System.out.print(" Beep!");
        }
        System.out.println();
    }
}
