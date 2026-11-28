[Index](../README.md) | Previous: [00 Installing Java and Running a Program](../00-installing-java/unit-00.md) | Next: [02 Values and Primitive Types](../02-values-and-primitive-types/unit-02.md)

# A Tour of the Java Language

| | |
| --- | --- |
| Exam objective | None of its own. This unit is a first walk through the language; every idea in it is taught properly, at exam level, in a later unit. |
| Prerequisites | [Unit 00](../00-installing-java/unit-00.md): a working JDK 21, and compiling and running one file. |
| Study time | About 3 hours: 2 hours to run and change the ten programs, 30 minutes for the quiz, 30 minutes for the lab. |

## Goal

The idea of this unit is to give you a broad idea of how programming in Java feels.

You do not need to understand every symbol yet. You will run ten small programs, change them, and see familiar Java ideas several times. Later units explain each idea carefully. For now, notice the shape of the language and enjoy making the computer do silly things.

You will meet:

- source files and the `main` method;
- text, numbers, and variables;
- keyboard input and screen output;
- arithmetic and comparisons;
- decisions with `if` and `switch`;
- repetition with `for` and `while`;
- arrays that hold several values;
- methods that name reusable actions;
- classes and objects;
- a few useful classes from the Java library.

## First Mental Model

A Java program is made from classes. Running a simple class starts its `main` method. Statements perform actions and normally run from top to bottom.

Variables give names to values. Types tell Java what kind of values they can hold. Conditions choose statements, loops repeat statements, methods name reusable actions, and arrays hold groups of values.

A class describes a kind of object. `new` instantiates an object from a class. The dot operator accesses a member of a class or object, such as a field or method.

## Vocabulary

| Term | Meaning for now |
|---|---|
| program | instructions that make a computer perform a task |
| source file | a text file containing Java code, ending in `.java` |
| compile | check and translate source code into JVM instructions |
| class | a named group of code and a description of objects |
| object | a particular value created from a class |
| instantiate | create an object, commonly with `new` |
| variable | a name that holds or refers to a value |
| type | a description of the values a variable may hold |
| string | text, represented by `String` |
| statement | an instruction, usually ending in `;` |
| expression | code that produces a value |
| method | a named action that can be called |
| field | a variable belonging to an object or class |
| argument | a value supplied inside a method call's parentheses |
| condition | an expression whose result is `true` or `false` |
| loop | code that repeats |
| array | a fixed-size sequence of values |
| import | a declaration that makes a library class available by its short name |
| comment | a note for people that Java does not execute |

## The Ten Programs

| # | Program | What it does | Java idea |
|---|---|---|---|
| 1 | `HelloWorld` | Greets the world | source, class, `main`, output |
| 2 | `PersonalHello` | Asks your name | input, object, variable |
| 3 | `AgeChecker` | Tells whether you are under age | number, `if`, `else` |
| 4 | `TemperatureTable` | Converts Fahrenheit to Celsius | arithmetic, `for` loop |
| 5 | `TextCounter` | Counts characters and words | strings, methods, conditional expression |
| 6 | `GuessTheNumber` | Plays a guessing game | randomness, `while`, comparisons |
| 7 | `RocketCountdown` | Counts down to liftoff | loop, pause, exception declaration |
| 8 | `TinyCalculator` | Performs one calculation | decimal numbers, `switch` |
| 9 | `SnackVote` | Lists snack candidates | array, enhanced `for` loop |
| 10 | `RobotFriend` | Creates a robot that introduces itself | class, object, fields, methods |

The temperature table and text counter adapt two classic beginner exercises from Brian Kernighan and Dennis Ritchie's *The C Programming Language*. Here they are written as Java programs so you can compare the same basic programming ideas in a different language.

## Run This Unit

Open a terminal in this folder and compile all ten programs at once. `*.java` means every file in the folder that ends in `.java`.

```sh
javac --release 21 -Xlint:all -Werror *.java
java HelloWorld
java SnackVote
java RobotFriend
```

Expected output:

```text
Hello, world!
Java is awake.
The snack candidates are:
- popcorn
- chocolate
- apples
- pretzels
My vote goes to chocolate.
I am Bleep, your robot friend.
Beep!
Beep!
Beep!
```

These three programs need no input. The others wait for you to type something, count down slowly, or pick a random number, so run them one at a time:

```sh
java PersonalHello
java AgeChecker
java TemperatureTable
java TextCounter
java GuessTheNumber
java RocketCountdown
java TinyCalculator
```

Write the class name without `.java` or `.class`. Stop a running program with `Ctrl+C` if necessary. After you change a source file, compile it again before you run it.

## Before the Tour: Reading Basic Java

This is a complete Java program:

```java
public class HelloWorld {
    public static void main(String[] arguments) {
        System.out.println("Hello, world!");
    }
}
```

Read it from the outside inward:

- A **program** is a set of instructions for a computer.
- A **source file** is a text file containing those instructions. Java source filenames end in `.java`.
- A **class** groups related Java code. This class is named `HelloWorld`, so its file is named `HelloWorld.java`.
- `main` is where this program starts running.
- A **statement** is an instruction. Most Java statements end with a semicolon, `;`.
- Braces, `{` and `}`, surround a group of code.
- Text inside double quotes is called a **string**.
- `System.out.println(...)` displays something on the screen.

You can temporarily read `public static void main(String[] arguments)` as “start the program here.” Each word has a purpose, but you do not need all of those details on your first tour.

Java is case-sensitive. `HelloWorld`, `helloworld`, and `HELLOWORLD` are different names.

### A Few Important Symbols

| Symbol or word | First meaning |
|---|---|
| `=` | put a value into a variable |
| `+` | add numbers or join text |
| `==` | ask whether two values are equal |
| `<` and `>` | compare values |
| `()` | pass information to a method or mark a method declaration |
| `{}` | group statements |
| `[]` | describe or access an array |
| `;` | end a statement |
| `new` | instantiate an object: create a new object from a class |
| `.` | access a member, such as an object's method or field |

A **class** is a description. An **object** is a particular thing created from that description. Java uses `new` to instantiate, or create, many objects:

```java
Scanner keyboard = new Scanner(System.in);
```

`Scanner` is a class. `new Scanner(System.in)` creates a `Scanner` object that can read keyboard input. `keyboard` is a variable that refers to that object.

The dot operator accesses a member:

```java
keyboard.nextLine();
sentence.length();
helper.beep();
```

Here, `nextLine`, `length`, and `beep` are methods. A **method** is a named action. The parentheses mean “call this method now.” Some methods receive information between the parentheses; others do not. Java normally calls stored data members **fields**; what other languages call an object's properties are often represented in Java by fields and methods.

You also see dots in `System.out.println`. Read it from left to right: access `out` from `System`, then call the `println` method from `out`.

## Program 1: Hello, World

Open `HelloWorld.java`.

```java
System.out.println("Hello, world!");
System.out.println("Java is awake.");
```

The program runs the first statement and then the second. `println` means “print a line,” so each message appears on its own line.

Try these changes:

1. Replace `world` with your name.
2. Add a third `println` statement.
3. Remove one semicolon and compile. Read the error, then restore it.

That first compiler error is part of programming. It tells you where Java became unable to understand the source.

## Program 2: A Personal Hello

Open `PersonalHello.java`.

```java
Scanner keyboard = new Scanner(System.in);
```

This statement creates a variable named `keyboard`. A **variable** is a named place where a program keeps a value. The variable's type is `Scanner`, which tells Java what kind of value belongs there.

`new` creates the Scanner object. `System.in` represents input arriving from the terminal.

```java
String name = keyboard.nextLine();
```

This creates another variable. It is named `name`, and its type is `String`, Java's text type. `keyboard.nextLine()` waits for you to type a line and press Enter. The `=` stores that result in `name`.

```java
System.out.println("Hello, " + name + "! Nice to meet you.");
```

With text, `+` joins pieces together. If `name` contains `Ada`, the result is `Hello, Ada! Nice to meet you.`

The first line of the file is an import:

```java
import java.util.Scanner;
```

An `import` lets this file use the short name `Scanner` for a useful class supplied by Java.

Try asking for a favorite color and printing it in a second message.

## Program 3: Are You Under Age?

Open `AgeChecker.java`.

```java
int age = keyboard.nextInt();
```

`int` is a type for whole numbers. The variable `age` stores the number read from the keyboard.

```java
if (age < 18) {
    System.out.println("You are under age.");
} else {
    System.out.println("You are an adult.");
}
```

An `if` makes a decision. The condition `age < 18` asks whether the value in `age` is less than 18. A condition is either `true` or `false`.

When it is true, Java runs the first braced block. Otherwise, Java runs the `else` block. Only one message is printed.

Try changing 18 to 21. Then add another decision that prints `You are a teenager` when the age is at least 13 and below 20.

## Program 4: A Temperature Table

Open `TemperatureTable.java`. This program adapts the temperature table used near the beginning of *The C Programming Language*.

```java
for (int fahrenheit = 0; fahrenheit <= 300; fahrenheit += 20) {
    double celsius = (5.0 / 9.0) * (fahrenheit - 32);
    System.out.printf("%10d  %7.1f%n", fahrenheit, celsius);
}
```

A `for` loop repeats a block. This one:

1. starts `fahrenheit` at 0;
2. continues while it is at most 300;
3. adds 20 after each repetition.

`double` is a type for numbers that can have a fractional part. The formula calculates Celsius. The `*`, `/`, `+`, and `-` symbols perform arithmetic.

`printf` prints formatted output. `%d` reserves a place for a whole number, `%.1f` prints a decimal number with one fractional digit, and `%n` ends the line. Depending on your computer's regional settings, the decimal separator may appear as a point or a comma.

Try changing the step from 20 to 10. Then reverse the idea and print a Celsius-to-Fahrenheit table.

## Program 5: Count Text

Open `TextCounter.java`. Counting characters, words, and lines is another classic exercise from *The C Programming Language*. This small Java version counts characters and words in one sentence.

```java
String sentence = keyboard.nextLine().trim();
```

This line calls two methods. `nextLine()` reads text. The first dot then lets the program call `trim()` on that text; `trim` removes spaces from its ends. The final text is stored in `sentence`.

```java
int characters = sentence.length();
int words = sentence.isEmpty() ? 0 : sentence.split("\\s+").length;
```

`length()` reports how many characters the string contains. `isEmpty()` asks whether it contains no characters.

The `? :` notation chooses one of two values. If the sentence is empty, `words` becomes 0. Otherwise, `split` separates the text around whitespace and `.length` reports how many pieces are in the resulting array.

Notice that a string uses the method `length()`, while an array uses the member `length` without parentheses. For now, simply follow the examples.

Try adding a message that prints the sentence in uppercase with `sentence.toUpperCase()`.

## Program 6: Guess the Number

Open `GuessTheNumber.java`.

```java
Random random = new Random();
int secret = random.nextInt(10) + 1;
```

The program instantiates a `Random` object. Its `nextInt(10)` method produces a whole number from 0 through 9. Adding 1 changes the range to 1 through 10.

```java
while (guess != secret) {
    // read and check another guess
}
```

A `while` loop repeats as long as its condition is true. `!=` means “is not equal to.” The loop stops when `guess` equals `secret`.

Inside the loop, `if`, `else if`, and `else` choose among too low, too high, and correct.

The line beginning with `//` is a **comment**. Java ignores comments when running the program. Programmers use them to leave useful notes for human readers.

Try changing the game to choose from 1 through 100. Add a variable named `attempts`, increase it after each guess, and print it when the player wins.

## Program 7: Rocket Countdown

Open `RocketCountdown.java`.

```java
for (int seconds = 5; seconds >= 1; seconds--) {
    System.out.println(seconds + "...");
    Thread.sleep(500);
}
```

This loop counts downward. `seconds--` subtracts one after each repetition. `Thread.sleep(500)` pauses for 500 milliseconds, which is half a second.

The `main` line ends with `throws InterruptedException`. `sleep` can be interrupted, so Java requires the program to acknowledge that possibility. Exceptions receive a full introduction later; here the declaration lets the small program compile.

Try starting at 10 or changing 500 to 1000 for a one-second pause.

## Program 8: A Tiny Calculator

Open `TinyCalculator.java`.

The variables `first` and `second` are `double` values. The variable `operation` is a `String` such as `+` or `*`.

```java
double answer = switch (operation) {
    case "+" -> first + second;
    case "-" -> first - second;
    case "*" -> first * second;
    case "/" -> first / second;
    default -> Double.NaN;
};
```

A `switch` compares one value with several choices. The matching `case` produces the answer. `default` handles text that is not one of the four supported operations. `Double.NaN` means “not a number.”

Try adding `%`, the remainder operator. For example, `10 % 3` is 1 because 3 fits into 10 three times with 1 left over.

## Program 9: Vote for a Snack

Open `SnackVote.java`.

```java
String[] snacks = {"popcorn", "chocolate", "apples", "pretzels"};
```

An **array** holds several values of the same type. This variable is named `snacks`, and `String[]` means “an array of strings.”

```java
for (String snack : snacks) {
    System.out.println("- " + snack);
}
```

This enhanced `for` loop visits every value. On each repetition, the variable `snack` contains the next string from the array.

```java
snacks[1]
```

Square brackets access one position. Array positions begin at 0, so position 1 is the second snack: `chocolate`.

Try adding your favorite snack. Change the vote to another array position and predict the result before running it.

## Program 10: Meet an Object

Open `RobotFriend.java`.

The file contains two classes. `RobotFriend` starts the program. `Robot` describes robot objects.

```java
Robot helper = new Robot("Bleep", 3);
```

This statement declares a variable named `helper`. `new Robot("Bleep", 3)` instantiates a Robot object with a name and a number of beeps.

```java
helper.introduce();
helper.beep();
```

The dot operator accesses methods belonging to that object. Each method contains statements that the robot can perform.

The Robot class has two fields:

```java
String name;
int beeps;
```

A **field** is a variable that belongs to an object. Each Robot object gets its own name and beep count.

```java
Robot(String name, int beeps) {
    this.name = name;
    this.beeps = beeps;
}
```

This special block is a **constructor**. It runs when `new Robot(...)` creates an object. `this.name` means the field belonging to this object. The plain `name` means the value received by the constructor.

Try creating a second Robot with a different name. Add a `dance()` method that prints three dance moves, then call it with `helper.dance()`.

## How to Read a Program

Use this simple routine whenever you open one of the programs:

1. Find the filename and matching `public class` name.
2. Find `main`; execution begins there.
3. Read statements from top to bottom.
4. Write down each variable's type, name, and current value.
5. When you see `new`, identify the object being instantiated.
6. When you see `.`, identify the member being accessed.
7. When you see an `if` or `switch`, determine which path is selected.
8. When you see a loop, determine what changes each time.
9. When you see a method call, jump to that method if it is in the file.
10. Predict the output, then compile and run the program.

Do not worry when a library method such as `nextLine` has code you cannot see here. Its name, input, and result are enough for this tour.

## What You Have Seen

You have already touched much of Java's basic shape:

```text
input -> variables -> calculations and decisions -> output
```

You also saw this object-oriented shape:

```text
class -> new object -> dot operator -> field or method
```

You are not expected to reproduce all ten programs from memory. You should now be able to open a small Java file, find where it starts, recognize a few values and variables, and make a modest change without every symbol feeling unfamiliar.

## First Mistakes

Everybody makes these in the first week. Each one is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`; the corrected version is next to it, as `Trap01Fixed.java`. Run the wrong one first and read the message: the number after the file name is the line.

**Mistake 1: a missing semicolon.**

```java
System.out.println("Hello")
```

```text
error: ';' expected
```

Fix: end the statement with `;`.

**Mistake 2: text where a number belongs.**

```java
int age = "eighteen";
```

```text
error: incompatible types: String cannot be converted to int
```

Fix: `int age = 18;`. A variable only takes values of its own type.

**Mistake 3: a condition without parentheses.**

```java
if age < 18 {
```

```text
error: '(' expected
```

Fix: `if (age < 18) {`.

**Mistake 4: a position that does not exist.**

```java
String[] snacks = {"popcorn", "chocolate", "apples"};
System.out.println(snacks[3]);
```

This one compiles. It fails when it runs, with `ArrayIndexOutOfBoundsException`: three values have the positions 0, 1 and 2. Fix: `snacks[2]` is the last one.

**Mistake 5: upper and lower case.**

```java
String Name = "Ada";
System.out.println("Hello, " + name);
```

```text
error: cannot find symbol
  symbol:   variable name
```

Fix: write the name the same way in both places. `Name` and `name` are two different names.

When a program does not work, first decide which kind of failure you have:

- **Compile error:** `javac` did not accept the source. Start with its first message and line number. Mistakes 1, 2, 3 and 5 are of this kind.
- **Launch error:** `java` could not find the class. Check the spelling, and leave out `.java` and `.class`.
- **Runtime error:** the program started and then failed. Read the name of the exception and the first line that mentions your file. Mistake 4 is of this kind.
- **Wrong result:** the program ran, but a formula, a condition or a loop does not say what you meant.

If keyboard input fails, type the kind of value the program asked for: `nextInt()` needs a whole number. If a loop never stops, press `Ctrl+C` and look at its condition and at the value that should change.

## Worked Trace

Follow the loop of `TemperatureTable.java` by hand for its first three repetitions.

```java
for (int fahrenheit = 0; fahrenheit <= 300; fahrenheit += 20) {
    double celsius = (5.0 / 9.0) * (fahrenheit - 32);
    System.out.printf("%10d  %7.1f%n", fahrenheit, celsius);
}
```

| Repetition | `fahrenheit` | `fahrenheit <= 300` | `fahrenheit - 32` | `celsius` | Printed |
| ---: | ---: | --- | ---: | ---: | --- |
| 1 | 0 | true | -32 | -17.777... | `0` and `-17.8` |
| 2 | 20 | true | -12 | -6.666... | `20` and `-6.7` |
| 3 | 40 | true | 8 | 4.444... | `40` and `4.4` |
| ... | | | | | |
| 16 | 300 | true | 268 | 148.888... | `300` and `148.9` |
| | 320 | false | | | the loop ends |

Three things happen in every repetition, always in this order: the condition is tested, the block runs, and 20 is added. `celsius` is a new variable each time. `%7.1f` rounds what is printed to one digit after the point; the variable keeps all its digits. On a computer set to a language that writes decimals with a comma, the output shows `-17,8`.

This is how every program in this course can be checked: write the variables as columns, one row per step, and fill in the values.

## Quiz

These ten questions use only what the tour has shown. Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print, line by line? (Tour question; no exam objective)

```java
public class Q01 {
    public static void main(String[] args) {
        System.out.print("A");
        System.out.println("B");
        System.out.println("C" + 1 + 2);
        System.out.print("D");
        System.out.println();
    }
}
```

- [ ] A. `A`, then `B`, then `C12`, then `D`
- [ ] B. `AB`, then `C12`, then `D`
- [ ] C. `AB`, then `C3`, then `D`
- [ ] D. `ABC12D` on one line

<details><summary>Show answer</summary>

B. `print` writes without ending the line, so `A` and `B` share a line; `println` ends it. With text on the left, `+` joins: `C`, then `1`, then `2`. The last `println()` ends the line after `D`. A is wrong because `print` does not end the line. C is wrong because nothing is added as numbers after the text. D is wrong because `println` ends a line each time.

[Read more](#program-1-hello-world)
</details>

<br>

2. What does this code print? (Tour question; no exam objective)

```java
public class Q02 {
    public static void main(String[] args) {
        int age = 18;
        if (age < 18) {
            System.out.println("under age");
        } else {
            System.out.println("adult");
        }
        if (age >= 13 && age < 20) {
            System.out.println("teenager");
        }
    }
}
```

- [ ] A. `under age`
- [ ] B. `adult`
- [ ] C. `adult`, then `teenager`
- [ ] D. `under age`, then `teenager`
- [ ] E. Nothing

<details><summary>Show answer</summary>

C. 18 is not less than 18, so the `else` block prints `adult`. The second `if` is a separate decision: 18 is at least 13 and below 20, so it prints as well. A and D are wrong about `18 < 18`. B forgets the second `if`. E is wrong because an `if` with `else` always runs one of its two blocks.

[Read more](#program-3-are-you-under-age)
</details>

<br>

3. What does this code print? (Tour question; no exam objective)

```java
public class Q03 {
    public static void main(String[] args) {
        for (int i = 1; i <= 3; i++) {
            System.out.print(i * i + " ");
        }
        System.out.println("done");
    }
}
```

- [ ] A. `1 2 3 done`
- [ ] B. `1 4 9 done`
- [ ] C. `0 1 4 done`
- [ ] D. `1 4 9 16 done`

<details><summary>Show answer</summary>

B. `i` takes the values 1, 2 and 3, and each time the program prints `i * i`. When `i` becomes 4 the condition `i <= 3` is false and the loop ends. A prints `i` instead of its square. C starts at 0, but the loop starts at 1. D runs once too often.

[Read more](#program-4-a-temperature-table)
</details>

<br>

4. What does this code print? (Tour question; no exam objective)

```java
public class Q04 {
    public static void main(String[] args) {
        int number = 10;
        int steps = 0;
        while (number > 1) {
            number = number / 2;
            steps++;
        }
        System.out.println(steps + " " + number);
    }
}
```

- [ ] A. `3 1`
- [ ] B. `4 0`
- [ ] C. `5 0`
- [ ] D. `3 2`
- [ ] E. `2 2`

<details><summary>Show answer</summary>

A. With whole numbers, `/` drops the fraction: 10 becomes 5, then 2, then 1. That is three repetitions, and 1 is not greater than 1, so the loop ends. B and C go on dividing after the condition has failed. D and E stop too early: 2 is still greater than 1.

[Read more](#program-6-guess-the-number)
</details>

<br>

5. What does this code print? (Tour question; no exam objective)

```java
public class Q05 {
    public static void main(String[] args) {
        String sentence = "  Ada Lovelace ".trim();
        int characters = sentence.length();
        int words = sentence.isEmpty() ? 0 : sentence.split("\\s+").length;
        System.out.println(characters + " " + sentence.toUpperCase() + " " + words);
    }
}
```

- [ ] A. `15 ADA LOVELACE 2`
- [ ] B. `12 ADA LOVELACE 2`
- [ ] C. `12 Ada Lovelace 2`
- [ ] D. `12 ADA LOVELACE 3`
- [ ] E. `12 ADA LOVELACE 1`

<details><summary>Show answer</summary>

B. `trim()` removes the spaces at both ends, leaving the 12 characters of `Ada Lovelace`, the space in the middle included. `toUpperCase()` gives a version in capital letters. `split` cuts the text at the space into two pieces. A counts the spaces that `trim` removed. C forgets `toUpperCase()`. D and E miscount the pieces.

[Read more](#program-5-count-text)
</details>

<br>

6. What does this code print? (Tour question; no exam objective)

```java
public class Q06 {
    public static void main(String[] args) {
        String[] snacks = {"popcorn", "chocolate", "apples"};
        int count = 0;
        for (String snack : snacks) {
            count++;
        }
        System.out.println(snacks[1] + " " + snacks.length + " " + count + " " + snacks[snacks.length - 1]);
    }
}
```

- [ ] A. `chocolate 3 3 apples`
- [ ] B. `popcorn 3 3 apples`
- [ ] C. `chocolate 3 3 chocolate`
- [ ] D. `chocolate 2 3 apples`
- [ ] E. The program stops with an error, because position 2 does not exist.

<details><summary>Show answer</summary>

A. Positions start at 0, so position 1 is `chocolate`. The array has 3 values, the loop runs once for each, and the last position is `length - 1`, which is 2: `apples`. B counts positions from 1. C and D are wrong about `length`. E is wrong because an array of 3 values has the positions 0, 1 and 2.

[Read more](#program-9-vote-for-a-snack)
</details>

<br>

7. What does this code print? (Tour question; no exam objective)

```java
public class Q07 {
    static double calculate(double first, String operation, double second) {
        return switch (operation) {
            case "+" -> first + second;
            case "-" -> first - second;
            case "*" -> first * second;
            case "/" -> first / second;
            default -> Double.NaN;
        };
    }

    public static void main(String[] args) {
        System.out.println(calculate(6, "*", 7) + " " + calculate(7, "/", 2) + " " + calculate(1, "?", 1));
    }
}
```

- [ ] A. `42 3 NaN`
- [ ] B. `42.0 3.5 NaN`
- [ ] C. `42.0 3.0 NaN`
- [ ] D. `42.0 3.5 0.0`
- [ ] E. `13.0 3.5 NaN`

<details><summary>Show answer</summary>

B. The values are `double`, so the results print with a decimal point, and 7 divided by 2 keeps its fraction. `?` matches no `case`, so `default` gives `Double.NaN`. A forgets that the values are `double`. C drops the fraction, which only whole-number division does. D is wrong about `default`. E adds instead of multiplying.

[Read more](#program-8-a-tiny-calculator)
</details>

<br>

8. What does this code print, line by line? (Tour question; no exam objective)

```java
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
```

- [ ] A. `Bleep: Beep! Beep!`, then `Zap: Beep!`, then `Bleep: Beep! Beep!`
- [ ] B. `Bleep: Beep! Beep!`, then `Zap: Beep! Beep!`, then `Bleep: Beep! Beep!`
- [ ] C. `Zap: Beep!` three times
- [ ] D. `Bleep: Beep! Beep!`, then `Zap: Beep!`, then `Bleep:`

<details><summary>Show answer</summary>

A. Each object has its own fields. `first` keeps the name `Bleep` and 2 beeps, `second` keeps `Zap` and 1 beep, and each call of `beep()` uses the fields of the object in front of the dot. B gives the second robot the first one's number. C is wrong because creating the second robot does not change the first. D is wrong because calling `beep()` does not use the beeps up.

[Read more](#program-10-meet-an-object)
</details>

<br>

9. What is the result? (Tour question; no exam objective)

```java
public class Q09 {
    public static void main(String[] args) {
        int price = 5;
        String label = "Price: ";
        double half = price / 2;
        int total = label + price;
        System.out.println(total + " " + half);
    }
}
```

- [ ] A. `Price: 5 2.5`
- [ ] B. `Price: 5 2.0`
- [ ] C. It does not compile, because of `double half = price / 2;`.
- [ ] D. It does not compile, because of `int total = label + price;`.

<details><summary>Show answer</summary>

D. Text joined with a number is text, and text does not fit into an `int` variable. The compiler says so before the program can run. C is wrong because a whole number may be stored in a `double` variable; `half` would be 2.0. A and B are wrong because nothing is printed.

[Read more](#first-mistakes)
</details>

<br>

10. What does this code print? (Tour question; no exam objective)

```java
public class Q10 {
    public static void main(String[] args) {
        for (int seconds = 3; seconds >= 1; seconds--) {
            System.out.print(seconds + "...");
        }
        System.out.println("Liftoff!");
    }
}
```

- [ ] A. `3...2...1...Liftoff!`
- [ ] B. `3...2...1...0...Liftoff!`
- [ ] C. `1...2...3...Liftoff!`
- [ ] D. `3...2...Liftoff!`

<details><summary>Show answer</summary>

A. The loop starts at 3, subtracts 1 after each repetition, and stops when `seconds` is 0, because 0 is not at least 1. `print` keeps everything on one line. B runs once too often. C counts upwards. D stops one repetition early.

[Read more](#program-7-rocket-countdown)
</details>

## Practice Lab

First, choose any three tour programs and make them your own: change a printed message, add a variable and use it, and change or add one decision or loop. Predict what your change will do, then compile and run after each small change.

Then write `SillyStory.java` in a folder of your own.

1. In `main`, declare four variables: a name, a place and a food as `String`, and a whole number.
2. Write a second class in the same file, `StoryCharacter`, with two fields, a name and a favourite food, a constructor that receives both, and a method `eat(int portions)` that prints one sentence using the fields and the number.
3. In `main`, create a `StoryCharacter` with `new` and print a first sentence that uses the name and the place.
4. Call `eat` with the number.
5. Use an `if` with `else` to print one sentence when the number is greater than 2 and another one otherwise.
6. Use a `for` loop to print a funny sound as many times as the number says, on one line.
7. Write down the output you expect, then run it with `java SillyStory.java`.
8. As an extra, read the four values from the keyboard, as `PersonalHello` and `AgeChecker` do.

Try it before you open the model solution in [`solution/SillyStory.java`](solution/SillyStory.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 02](../02-values-and-primitive-types/unit-02.md) starts the careful part of the course with the simplest things a program handles: numbers, characters and true/false values.
