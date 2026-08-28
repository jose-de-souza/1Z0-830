public class RobotFriend {
    public static void main(String[] arguments) {
        Robot helper = new Robot("Bleep", 3);

        helper.introduce();
        helper.beep();
    }

    static class Robot {
        String name;
        int beeps;

        Robot(String name, int beeps) {
            this.name = name;
            this.beeps = beeps;
        }

        void introduce() {
            System.out.println("I am " + name + ", your robot friend.");
        }

        void beep() {
            for (int count = 0; count < beeps; count++) {
                System.out.println("Beep!");
            }
        }
    }
}