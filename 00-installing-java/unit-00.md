[Index](../README.md) | Next: [01 A Tour of the Java Language](../01-a-tour-of-the-java-language/unit-01.md)

# Installing Java and Running a Program

| | |
| --- | --- |
| Exam objective | Packaging and Deploying Java Code: compile Java code from the command line. This unit covers the basics; packages, modules and JAR files follow in Units 38 to 40. |
| Prerequisites | None. You need a computer on which you may install software. |
| Study time | About 2 hours: 1 hour to install and try the commands, 30 minutes for the quiz, 30 minutes for the lab. |

## Goal

After this unit you have a working Java 21 on your computer and a copy of this course next to it. You can open a terminal in a unit's folder, compile a program and run it, in the three ways this course uses. And when a command fails, you can say which of four things went wrong: the terminal did not find the tool, the compiler rejected the source, the launcher did not find the class, or the program itself failed while running.

## First Mental Model

Three different helpers are involved every time you run a Java program, and each has one job.

1. The **terminal** takes the first word you type, such as `javac`, and looks for a program of that name in a list of folders. It knows nothing about Java.
2. The **compiler**, `javac`, reads a text file with Java source code, checks it against the rules of the language, and writes a `.class` file with instructions for the Java machine.
3. The **launcher**, `java`, starts the Java machine, finds the `.class` file you named, and runs it.

When something fails, find out which of the three is complaining before you change anything. An error from the terminal is not cured by editing Java code, and an error in your code is not cured by reinstalling Java.

## Vocabulary

| Term | Meaning |
| --- | --- |
| terminal | The window in which you type commands: PowerShell on Windows, Terminal on macOS and Linux. |
| JDK | Java Development Kit. The package you install. It contains the compiler, the launcher and the other tools. |
| JVM | Java Virtual Machine. The program that runs compiled Java code. `java` starts one. |
| source file | A text file ending in `.java` that you write. |
| class file | A file ending in `.class` that the compiler writes. It holds bytecode. |
| bytecode | The instructions for the JVM. The same class file runs on Windows, macOS and Linux. |
| `PATH` | The list of folders in which the terminal looks for a command. |
| `JAVA_HOME` | A setting that holds the folder of one JDK. Some tools read it; the terminal does not use it to find commands. |
| classpath | The list of folders in which `java` and `javac` look for class files. By default, the current folder. |
| argument | A word after the program's name on the command line. The program receives the arguments in `main`. |
| working directory | The folder the terminal is currently in. `cd` changes it. |

## Install the JDK

This course uses Java 21. Install a JDK, not a JRE: only a JDK contains the compiler.

Any JDK 21 works. The steps below use Oracle's, from <https://www.oracle.com/java/technologies/downloads/#java21>; read the licence on that page before you install. Eclipse Temurin 21 from <https://adoptium.net> is a free alternative with the same commands.

Choose the download for your system and your processor:

- **Windows:** the `x64 Installer`, or the `ARM64 Installer` on an ARM device.
- **macOS:** the `ARM64 DMG Installer` for a Mac with Apple Silicon, the `x64 DMG Installer` for an Intel Mac. In Terminal, `uname -m` prints `arm64` or `x86_64`.
- **Ubuntu:** the `x64 Debian Package`, or the `ARM64 Debian Package`. `dpkg --print-architecture` prints `amd64` or `arm64`.

### Windows

1. Run the downloaded `.msi` installer and keep the suggested folder.
2. Close every PowerShell window that was open, and open a new one. A terminal that was open during the installation does not know about it.
3. Check both tools:

```powershell
java -version
javac -version
```

Both must report version 21. If `java` answers and `javac` does not, an older Java or a JRE comes first on `PATH`. Open **System Properties**, then **Advanced**, then **Environment Variables**; set `JAVA_HOME` to the JDK folder, for example `C:\Program Files\Java\jdk-21`, and put `%JAVA_HOME%\bin` at the front of `Path`. In a new PowerShell window, `Get-Command java` and `Get-Command javac` show which files Windows will run.

### macOS

1. Open the downloaded `.dmg` and run the installer in it.
2. Open a new Terminal window and check:

```sh
java -version
javac -version
/usr/libexec/java_home -V
```

The last command lists every JDK that macOS knows. If another version is chosen, add these two lines to the file `~/.zshrc` and open a new window:

```sh
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
export PATH="$JAVA_HOME/bin:$PATH"
```

### Ubuntu

1. In the folder with the download, install the package. Use the real file name:

```sh
sudo apt install ./jdk-21_linux-x64_bin.deb
```

2. Open a new terminal and check:

```sh
java -version
javac -version
```

If several Java versions are installed, choose version 21 for both tools:

```sh
sudo update-alternatives --config java
sudo update-alternatives --config javac
```

## Get the Course and Open a Terminal in a Unit

The course is one folder with one subfolder for each unit. There are two ways to get it.

With Git, which also lets you fetch later corrections with `git pull`:

```sh
git clone https://github.com/jose-de-souza/1Z0-830.git
```

Without Git: open <https://github.com/jose-de-souza/1Z0-830> in a browser, choose **Code**, then **Download ZIP**, and unpack the file.

Every lesson starts with "open a terminal in this folder". That means: make the unit's folder the working directory. From the course folder:

```sh
cd 00-installing-java
```

`cd ..` goes back up one folder. `ls` on macOS and Linux, or `dir` on Windows, lists what is in the current folder. In this one you see the lesson, `unit-00.md`, and one program, `ToolchainCheck.java`.

Each unit is independent. Its programs need nothing but the JDK and the files in its own folder.

## Run This Unit

`ToolchainCheck.java` is the smallest useful program for a new installation: it prints which Java version is running it and how many arguments it was given.

```java
public class ToolchainCheck {
    public static void main(String[] arguments) {
        int featureVersion = Runtime.version().feature();
        System.out.println("Java feature version: " + featureVersion);
        System.out.println("Arguments received: " + arguments.length);
    }
}
```

In the folder of this unit:

```sh
javac --release 21 -Xlint:all -Werror ToolchainCheck.java
java ToolchainCheck first second
```

Expected output:

```text
Java feature version: 21
Arguments received: 2
```

If you see these two lines, your installation works and you can start Unit 01. The rest of this unit explains what the two commands did, because every later unit uses them.

## Compile, Then Run

**Rule: `javac` takes the name of a source file, with `.java`; `java` takes the name of a class, without any ending.**

`javac ToolchainCheck.java` reads the source file and writes `ToolchainCheck.class` next to it. It prints nothing when all is well.

`java ToolchainCheck` starts a JVM, looks for a class named `ToolchainCheck` in the current folder, and calls its `main` method. The word after `java` is a class name, not a file name:

| Command | Result |
| --- | --- |
| `java ToolchainCheck` | Runs the class. |
| `java ToolchainCheck.class` | `Error: Could not find or load main class ToolchainCheck.class` |
| `java toolchaincheck` | `Error: Could not find or load main class toolchaincheck`. Upper and lower case matter. |
| `javac ToolchainCheck` | An error: the compiler needs the file name with `.java`. |

The compiler writes one class file for each class in the source, named after the class, not after the source file.

## Arguments

**Rule: every word after the class name is passed to the program as one `String` in the parameter of `main`.**

`java ToolchainCheck first second` passes two arguments. They arrive in the array that `main` declares, here named `arguments`; most programs name it `args`. `arguments.length` is the number of arguments, and `arguments[0]` is the first one.

- The class name itself is not an argument.
- Arguments are separated by spaces. Quotation marks keep words together: `java ToolchainCheck "first second" third` passes two arguments.
- Without arguments the array is empty. It is never `null`.

Options for the JVM, such as `-ea` in Unit 07, go before the class name. Everything after the class name belongs to the program.

## A Separate Folder for Class Files

**Rule: `javac -d folder` writes the class files into that folder, and `java -cp folder` tells the launcher to look for classes there.**

```sh
javac --release 21 -d out ToolchainCheck.java
java -cp out ToolchainCheck first second
```

Expected output:

```text
Java feature version: 21
Arguments received: 2
```

`-d` creates the folder `out` if it does not exist. Keeping class files apart from source files makes them easy to delete.

`-cp` sets the classpath; the long form is `--class-path`. Without it, the classpath is the current folder. That is why, after compiling into `out`, a plain `java ToolchainCheck` fails with `Could not find or load main class`: the class file is not in the current folder any more.

Several classpath entries are separated by `;` on Windows and by `:` on macOS and Linux.

## Run One File Without Compiling First

*Since Java 11.*

**Rule: `java File.java`, with the file ending, compiles the one source file in memory and runs it; no class file is written.**

```sh
java ToolchainCheck.java first second third
```

Expected output:

```text
Java feature version: 21
Arguments received: 3
```

The launcher decides by the ending: with `.java` it treats the word as a source file, without an ending as a class name. In this mode:

- The whole program must be in that one file.
- The launcher runs the first class in the file. The class does not have to be named like the file.
- Arguments follow the file name as usual.

This course uses the mode for all the small files in the `traps`, `quiz` and `solution` folders of each unit: `java traps/Trap01.java` shows you a trap in one step. Some of those files are meant not to compile, and then the launcher prints the compiler's error instead of running anything.

## The Three Flags of This Course

Every compile command in the lessons has the same three options:

| Option | Effect |
| --- | --- |
| `--release 21` | The compiler accepts the language and the library of Java 21 exactly, even if you have a newer JDK. A feature added after Java 21 is rejected. |
| `-Xlint:all` | The compiler reports every warning it knows, such as a `switch` that falls through. |
| `-Werror` | A warning stops the build, like an error. |

`--release 21` does not install or select a JDK. Which `javac` runs is decided by `PATH`. A compiler older than 21 answers `error: release version 21 not supported`.

A class file compiled for Java 21 runs on a JVM of version 21 or newer. An older JVM refuses it with `UnsupportedClassVersionError`.

## Which Helper Is Complaining?

| Message | Who reports it | Likely cause | First thing to do |
| --- | --- | --- | --- |
| `javac: command not found`, or `javac is not recognized` | The terminal | No JDK, or its `bin` folder is not on `PATH`. | Open a new terminal; check `PATH`. |
| `error: release version 21 not supported` | The compiler | The `javac` that was found is older than 21. | `javac -version`. |
| `ToolchainCheck.java:4: error: ...` | The compiler | The source breaks a rule of the language. | Read the first error; the number after the file name is the line. |
| `Error: Could not find or load main class` | The launcher | Wrong class name, wrong case, a file ending, or the class is not on the classpath. | Check the name and `-cp`. |
| `UnsupportedClassVersionError` | The JVM | The JVM is older than the compiler that wrote the class file. | `java -version`. |
| `Exception in thread "main" ...` | Your program | The program started and then failed. | Read the exception and the first line below it. |

`java -version` and `javac -version` answer separately. A computer can have several JDKs, and the terminal can find `java` in one and `javac` in another. Check both.

If your computer is set to German, Japanese or Chinese, the JDK translates its own messages: `error:` becomes `Fehler:`, and so on. The exam and this course quote the English ones. To get them, add `-J-Duser.language=en` to `javac`, `jar`, `jdeps` and `jlink`, and `-Duser.language=en` to `java`. With any other language, such as Portuguese, the messages are English already.

## Exam Traps

These traps are commands, so there are no files for them. Try each one in this folder.

**Trap 1: the file ending in the wrong place.**

```sh
javac ToolchainCheck
java ToolchainCheck.class
```

Both fail. Fix: `javac ToolchainCheck.java`, then `java ToolchainCheck`.

**Trap 2: counting the class name as an argument.**

```sh
java ToolchainCheck one two
```

The program receives 2 arguments, not 3, and the first one is `one`.

**Trap 3: forgetting the classpath after `-d`.**

```sh
javac -d out ToolchainCheck.java
java ToolchainCheck
```

`Error: Could not find or load main class ToolchainCheck`. Fix: `java -cp out ToolchainCheck`.

**Trap 4: `-d` on the launcher.**

`-d` is an option of `javac`. The launcher's option for where to look is `-cp`.

**Trap 5: believing that `--release` or `JAVA_HOME` chooses the JDK.**

`--release 21` only tells the compiler which rules to apply. `JAVA_HOME` is only read by tools that ask for it. The terminal finds `java` and `javac` through `PATH`, in the first folder that has them.

**Trap 6: JVM options after the class name.**

```sh
java ToolchainCheck -ea
```

Here `-ea` is an argument of the program, not an option of the JVM: the program reports 1 argument, and assertions stay off. Fix: `java -ea ToolchainCheck`.

## Worked Trace

Follow the first two commands of this unit through the three helpers.

| Step | Who acts | What happens |
| --- | --- | --- |
| 1 | The terminal | Reads `javac`, goes through the folders on `PATH`, and starts the first `javac` it finds. |
| 2 | The compiler | Reads the options: Java 21 rules, all warnings, warnings are errors. |
| 3 | The compiler | Reads `ToolchainCheck.java`, finds no error and no warning, and writes `ToolchainCheck.class` into the current folder. |
| 4 | The terminal | Reads `java` and starts the first `java` on `PATH`. |
| 5 | The launcher | Starts a JVM. The classpath is the current folder. |
| 6 | The JVM | Loads `ToolchainCheck.class` and checks that it can run this version of class file. |
| 7 | The JVM | Calls `main` with an array of two strings, `first` and `second`. |
| 8 | The program | Asks the JVM for its version, 21, and prints it. Then prints the length of the array, 2. |

Four different facts are in play here, and they are easy to mix up: which compiler the terminal found, which rules that compiler was told to apply, which launcher the terminal found, and which version of class file the JVM accepts. When all four say 21, nothing goes wrong.

## Quiz

The questions of this unit are about commands, so they have no files. Try the commands in this folder to check your answers.

1. Which commands compile `ToolchainCheck.java` and then run it? (Objective: Packaging and Deploying Java Code)

- [ ] A. `javac ToolchainCheck` and `java ToolchainCheck`
- [ ] B. `javac ToolchainCheck.java` and `java ToolchainCheck.class`
- [ ] C. `javac ToolchainCheck.java` and `java ToolchainCheck`
- [ ] D. `java ToolchainCheck.java` and `javac ToolchainCheck`

<details><summary>Show answer</summary>

C. The compiler takes a file name with `.java`, and the launcher takes a class name without an ending. A is wrong because `javac` needs the file ending. B is wrong because the launcher would look for a class named `ToolchainCheck.class`. D has the tools the wrong way round; its first half would work on its own, as a launch from source, but `javac ToolchainCheck` fails.

[Read more](#compile-then-run)
</details>

<br>

2. What does `java ToolchainCheck "red green" blue -ea` print in its second line? (Objective: Packaging and Deploying Java Code)

- [ ] A. `Arguments received: 2`
- [ ] B. `Arguments received: 3`
- [ ] C. `Arguments received: 4`
- [ ] D. `Arguments received: 5`

<details><summary>Show answer</summary>

B. The quotation marks make `red green` one argument, `blue` is the second, and `-ea` is the third: it stands after the class name, so it is passed to the program and is not an option for the JVM. A forgets `-ea`. C counts the quoted words separately. D also counts the class name, which is never an argument.

[Read more](#arguments)
</details>

<br>

3. A folder contains only `ToolchainCheck.java`. Which files does it contain after `java ToolchainCheck.java`? (Objective: Packaging and Deploying Java Code)

- [ ] A. `ToolchainCheck.java` only
- [ ] B. `ToolchainCheck.java` and `ToolchainCheck.class`
- [ ] C. `ToolchainCheck.java` and a folder `out`
- [ ] D. `ToolchainCheck.class` only

<details><summary>Show answer</summary>

A. With the ending `.java`, the launcher compiles the file in memory and runs it. Nothing is written. B describes `javac ToolchainCheck.java`. C describes `javac -d out ToolchainCheck.java`. D is wrong because no command here removes the source file.

[Read more](#run-one-file-without-compiling-first)
</details>

<br>

4. After `javac -d out ToolchainCheck.java` in an otherwise empty folder, which command runs the program? (Objective: Packaging and Deploying Java Code)

- [ ] A. `java ToolchainCheck`
- [ ] B. `java out/ToolchainCheck`
- [ ] C. `java -d out ToolchainCheck`
- [ ] D. `java -cp out ToolchainCheck`

<details><summary>Show answer</summary>

D. The class file is in `out`, so the classpath must name that folder. A is wrong because the default classpath is the current folder, which has no class file. B is wrong because the word after `java` is a class name, not a path. C is wrong because `-d` is an option of the compiler.

[Read more](#a-separate-folder-for-class-files)
</details>

<br>

5. What does `javac --release 21 ToolchainCheck.java` guarantee? (Objective: Packaging and Deploying Java Code)

- [ ] A. That JDK 21 is installed.
- [ ] B. That the source is checked against the language and library of Java 21.
- [ ] C. That `JAVA_HOME` points to a JDK 21.
- [ ] D. That the class file runs on Java 17.

<details><summary>Show answer</summary>

B. The option selects the rules the compiler applies. A is wrong because a newer JDK accepts the option as well. C is wrong because the compiler neither reads nor sets `JAVA_HOME` for this. D is wrong because a class file for Java 21 needs a JVM of version 21 or newer.

[Read more](#the-three-flags-of-this-course)
</details>

<br>

6. A terminal reports version 17 for `java -version` and version 21 for `javac -version`. What is the best explanation? (Objective: Packaging and Deploying Java Code)

- [ ] A. Java always runs one version behind the compiler.
- [ ] B. The terminal finds the two tools in different JDK folders.
- [ ] C. The classpath contains Java 17.
- [ ] D. `--release 21` changed the compiler's version.

<details><summary>Show answer</summary>

B. The terminal looks up each command separately on `PATH`, and two installations can each supply one of them. A is invented. C is wrong because the classpath is about your classes, not about which JVM runs. D is wrong because the option does not change which program runs.

[Read more](#which-helper-is-complaining)
</details>

<br>

7. With the setup of question 6, what happens after `javac ToolchainCheck.java` and `java ToolchainCheck`? (Objective: Packaging and Deploying Java Code)

- [ ] A. The program prints `Java feature version: 17`.
- [ ] B. The program prints `Java feature version: 21`.
- [ ] C. The compiler reports an error.
- [ ] D. The JVM reports `UnsupportedClassVersionError`.

<details><summary>Show answer</summary>

D. The compiler of version 21 writes a class file for Java 21, and the JVM of version 17 refuses to load it. A and B are wrong because the program never starts. C is wrong because the compiler has nothing to complain about.

[Read more](#the-three-flags-of-this-course)
</details>

<br>

8. Choose two. Which messages come from the launcher or the JVM, and not from the compiler? (Objective: Packaging and Deploying Java Code)

- [ ] A. `error: release version 21 not supported`
- [ ] B. `Error: Could not find or load main class ToolchainCheck`
- [ ] C. `ToolchainCheck.java:4: error: ';' expected`
- [ ] D. `Exception in thread "main" java.lang.ArithmeticException`

<details><summary>Show answer</summary>

B and D. B is the launcher failing to find a class. D is the program failing while it runs. A and C are from `javac`: one about its options, one about the source, with the file name and line number in front.

[Read more](#which-helper-is-complaining)
</details>

<br>

9. `JAVA_HOME` is set to a JDK 21 folder, but `java -version` reports 17. Why? (Objective: Packaging and Deploying Java Code)

- [ ] A. `JAVA_HOME` must be written in lower case.
- [ ] B. A folder with a Java 17 comes earlier on `PATH`.
- [ ] C. The classpath forces version 17.
- [ ] D. `JAVA_HOME` only takes effect after `javac` has run once.

<details><summary>Show answer</summary>

B. The terminal finds commands through `PATH` and takes the first match. `JAVA_HOME` is only a note for tools that read it. A, C and D are invented.

[Read more](#which-helper-is-complaining)
</details>

<br>

10. A file `Tools.java` contains two classes, `First` and then `Second`, each with a `main` method. What is true? Choose two. (Objective: Packaging and Deploying Java Code)

- [ ] A. `javac Tools.java` writes `Tools.class`.
- [ ] B. `javac Tools.java` writes `First.class` and `Second.class`.
- [ ] C. `java Tools.java` runs `First`.
- [ ] D. `java Tools.java` runs `Second`.
- [ ] E. `java Tools.java` fails, because no class is named `Tools`.

<details><summary>Show answer</summary>

B and C. The compiler writes one class file for each class, named after the class. Launched from source, the first class in the file is run. A is wrong because class files are not named after the source file. D is wrong about the order. E is wrong because the source launcher does not require the names to match.

[Read more](#run-one-file-without-compiling-first)
</details>

## Practice Lab

Work in this folder. Before each command, write down what you expect, including the exact number of arguments or the kind of failure.

1. Run `java -version` and `javac -version` and note both versions.
2. Compile `ToolchainCheck.java` into a folder `out` with the three flags of this course.
3. Run it from `out` with no arguments, and then with the three arguments `red`, `green` and `blue`.
4. Run it again with `"red green"` in quotation marks and `blue`.
5. Run `java ToolchainCheck` without `-cp`. Name the helper that complains.
6. Run `java -cp out toolchaincheck`. Name the helper that complains.
7. Run the program from source with one argument, without compiling. Check that no new file appeared.
8. Open `ToolchainCheck.java` in an editor, remove one semicolon, and compile. Read the line number in the message, repair the file, and compile again.
9. Delete the folder `out`.

Then compare your notes with [`solution/toolchain-check.md`](solution/toolchain-check.md).

## What Next

[Unit 01](../01-a-tour-of-the-java-language/unit-01.md) runs ten small programs with the commands of this unit and shows what Java source code looks like.
