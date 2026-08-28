[Index](../README.md)

# A Tour of the Java Language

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

## Run This Unit Independently

Open a terminal in this directory. Compile every program:

```powershell
javac *.java
```

Compilation checks the Java source and creates `.class` files containing instructions for the Java Virtual Machine. Run any program by writing `java` followed by its class name:

```powershell
java HelloWorld
java PersonalHello
java AgeChecker
java TemperatureTable
java TextCounter
java GuessTheNumber
java RocketCountdown
java TinyCalculator
java SnackVote
java RobotFriend
```

Do not add `.java` or `.class` to these run commands. Stop a running program with `Ctrl+C` if necessary.

After changing a source file, compile it again before running it:

```powershell
javac AgeChecker.java
java AgeChecker
```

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

## Reading the Example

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

## First Mental Model

A Java program is made from classes. Running a simple class starts its `main` method. Statements perform actions and normally run from top to bottom.

Variables give names to values. Types tell Java what kind of values they can hold. Conditions choose statements, loops repeat statements, methods name reusable actions, and arrays hold groups of values.

A class describes a kind of object. `new` instantiates an object from a class. The dot operator accesses a member of a class or object, such as a field or method.

## Glossary

| Word | Meaning for now |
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

## Debugging

When a program does not work, first decide where it failed:

- **Compile error:** `javac` could not understand or approve the source. Start with its first message and line number.
- **Launch error:** `java` could not find the class. Check the spelling and omit `.java` and `.class`.
- **Runtime error:** the program started and then failed. Read the exception name and the first line mentioning your source file.
- **Wrong result:** the program ran, but your variables, formula, condition, or loop did not express what you intended.

Common first mistakes:

```java
System.out.println("Hello") // missing semicolon
String name = "Ada;        // missing closing quote
if age < 18 {              // condition needs parentheses
int age = "eighteen";      // text does not fit in an int
```

The repaired versions are:

```java
System.out.println("Hello");
String name = "Ada";
int age = 18;
if (age < 18) {
    System.out.println("Under age");
}
```

If keyboard input fails, enter the kind of value requested. `nextInt()` needs a whole number and `nextDouble()` needs a number. If a loop never stops, press `Ctrl+C`, then inspect its condition and the value that should change.

## Practice Lab

Choose any three tour programs and personalize them.

1. Change at least one printed message.
2. Add one variable and use its value.
3. Change or add one decision, loop, method, or object.
4. Predict what your change will do.
5. Compile and run after each small change.

For a larger challenge, create `SillyStory.java`. Ask for a name, a place, a food, and a whole number. Print a short story that uses those variables. Use an `if` to react to the number, a loop to repeat a funny sound, and a small `StoryCharacter` class instantiated with `new`. Call one of its methods with the dot operator.