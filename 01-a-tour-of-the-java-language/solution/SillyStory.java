// expect: output
// > One day Ada walked into the library.
// > Ada ate 3 portions of pancakes.
// > That was a lot of pancakes!
// > Burp! Burp! Burp!
// > The end.
/** Model solution of the practice lab. */
public class SillyStory {
    public static void main(String[] args) {
        String name = "Ada";
        String place = "the library";
        String food = "pancakes";
        int number = 3;

        StoryCharacter hero = new StoryCharacter(name, food);
        System.out.println("One day " + name + " walked into " + place + ".");
        hero.eat(number);

        if (number > 2) {
            System.out.println("That was a lot of " + food + "!");
        } else {
            System.out.println("That was a small snack.");
        }

        for (int count = 1; count <= number; count++) {
            System.out.print("Burp! ");
        }
        System.out.println();
        System.out.println("The end.");
    }
}

class StoryCharacter {
    String name;
    String favoriteFood;

    StoryCharacter(String name, String favoriteFood) {
        this.name = name;
        this.favoriteFood = favoriteFood;
    }

    void eat(int portions) {
        System.out.println(name + " ate " + portions + " portions of " + favoriteFood + ".");
    }
}
