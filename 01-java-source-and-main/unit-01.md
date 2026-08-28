# Java Source Files and `main`

## Goal

Learn what a Java source file contains, how the compiler turns it into bytecode, and how the JVM chooses an entry point. Read source-file structure accurately before reasoning about other language features.

## First Mental Model

A Java program moves through three stages: source is compiled, a class is located and launched, and statements execute from `main`. At each stage, names must match: source file to public class, package to output path, and launcher argument to qualified class name.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| source file | A UTF-8 text file containing Java declarations and statements, conventionally ending in `.java`. |
| compile | Convert Java source into bytecode while checking Java language rules. |
| bytecode | Instructions stored in a `.class` file for a JVM to execute. |
| JVM | Java Virtual Machine, the runtime that loads and executes compatible bytecode. |
| class | A named Java type; this unit's class is `JavaProgramExample`. |
| entry point | The `main` method signature that the Java launcher invokes to begin execution. |
| classpath | The directories and JAR files where Java tools search for compiled classes. |
| qualified name | A package name followed by a type name, such as `training.launch.Hello`. |

## Run This Unit Independently

Open this directory and run only the source in it:

```sh
javac JavaProgramExample.java
java JavaProgramExample
```

`javac` compiles source into a `.class` file containing JVM bytecode. `java` starts a JVM, locates the named class on the classpath, initializes it if necessary, and invokes its entry point. The class name supplied to `java` has no `.java` or `.class` suffix. A later compilation overwrites the generated class file.

## Reading the Example

Read `JavaProgramExample.java` from the outside inward, then trace `main` from top to bottom:

1. `public class JavaProgramExample` declares a public top-level class, so the source filename must be `JavaProgramExample.java`.
2. `public static void main(String[] arguments)` declares the entry point recognized by the launcher.
3. The first `println` writes the fixed text `Java source compiled and executed`.
4. The launcher creates the `arguments` array from text after the class name. With `java JavaProgramExample first second`, its elements are `"first"` and `"second"`.
5. `arguments.length` evaluates to `2`. String concatenation builds `Arguments received: 2`, and the second `println` writes it.

No object of `JavaProgramExample` is created because `main` is `static`. With no command-line values, the same statements run, but `arguments.length` is `0`.

The example uses documentation comments for API purpose and the parameter contract. Java also supports `//` line comments and `/* ... */` block comments. Comments are treated as whitespace during compilation: they do not execute or appear as ordinary bytecode.

## Source-File Structure

A typical source file can contain, in this order, an optional `package` declaration, zero or more `import` declarations, and one or more type declarations. The unnamed package lets you compile this example with one command. Use named packages for production code; Units 32 and 41 explain how packages and modules affect visibility.

The file declares `public class JavaProgramExample`. A public top-level class must have the same name as its source file, including capitalization: `JavaProgramExample.java`. Java is case-sensitive, so `javaprogramexample` is a different name. A source file may also contain non-public top-level types. Nested helper types can keep closely related code together.

Start with the simplest legal file:

```java
public class Hello {
   public static void main(String[] arguments) {
      System.out.println("Hello");
   }
}
```

Save it as `Hello.java`. Compiling it creates `Hello.class`; launching `Hello` invokes `main`. The source filename matters because `Hello` is public. If the top-level class were package-private, a different filename could compile, but matching the filename to the primary class remains the clearest convention.

## Packages and Imports

A package gives a type a qualified name. In this example, the qualified class name is `training.launch.Hello`:

```java
package training.launch;

import java.util.List;

public class Hello {
   List<String> messages = List.of("Hello");
}
```

The package declaration must be the first non-comment declaration. Imports follow it and precede type declarations. `java.lang` types such as `String` are imported automatically. Types in the same package need no import. An import makes a short type name available; it does not copy code into the source file.

An on-demand import such as `import java.util.*;` imports accessible types in exactly that package, not in subpackages. Two accessible types with the same simple name can make a use ambiguous. Resolve ambiguity by writing a qualified name such as `java.util.Date`. Unit 32 develops static imports and package access rules further.

Package names must match the class-file path used by the launcher. From a directory containing `Hello.java`, compile and launch the packaged class with:

```sh
javac -d out Hello.java
java -cp out training.launch.Hello
```

The `-d out` option makes `javac` create `out/training/launch/Hello.class`. The launcher receives the qualified class name, not a filesystem path.

## The Entry Point

The conventional launcher entry point is `public static void main(String[] arguments)`. `public` lets the launcher invoke it. `static` means the JVM does not first need an object instance. `void` means the method does not return a value. The parameter receives command-line arguments as an array of strings; the parameter name is arbitrary, so `arguments` works exactly as `args` would.

`System.out` is the standard output stream. Calling `println` writes text and then a platform line separator. The second line reads `arguments.length`, which is the number of arguments, not the number of characters in an argument. Try `java JavaProgramExample one two` after compiling and predict the changed output.

The launcher recognizes `String[]` and the equivalent varargs form `String...`. The parameter name can be any legal identifier. Additional modifiers such as `final` are allowed, and the order of modifiers can vary. These signatures can serve as launcher entry points:

```java
public static void main(String[] values) { }
static public final void main(String... values) { }
```

The method must still be `public`, `static`, named `main`, return `void`, and receive exactly one `String[]` parameter. An overloaded `main()` with no parameters is an ordinary method; the launcher does not select it as the entry point. A class can declare both forms, but the standard entry point must call the overload explicitly if it should run.

Command-line arguments never make the array itself null. With no arguments, its length is zero. Accessing `arguments[0]` without first checking the length compiles but can throw `ArrayIndexOutOfBoundsException` at runtime.

## Compare Source and Launch Modes

| Workflow | Command | Persistent class file | Best fit |
| --- | --- | --- | --- |
| Compile, then launch | `javac JavaProgramExample.java` followed by `java JavaProgramExample` | Yes | Repeated runs, multiple source files, and explicit build checks. |
| Source-file mode | `java JavaProgramExample.java` | No class file beside the source | A quick run of a simple source file. |
| Packaged output | `javac -d out Hello.java` followed by `java -cp out training.launch.Hello` | Yes, under the package path | Named packages and controlled build output. |

## Compiled Mode and Source-File Mode

The two-step workflow compiles and then launches a class:

```sh
javac JavaProgramExample.java
java JavaProgramExample
```

Java can also launch a source file directly:

```sh
java JavaProgramExample.java
```

In source-file mode, the launcher compiles the source in memory and runs its first top-level class. Do not include `.java` when launching a previously compiled class, and do not include `.class` in either launch form. Use the ordinary two-step workflow when you need reusable class files, multiple compilation units, explicit output directories, or a separate compilation check.

## Boundary and Failure Cases

Compilation checks syntax, names, type rules, access rules, and many control-flow constraints. A syntax error prevents a class file from being generated. Runtime failures occur after successful compilation: for example, a missing class can cause a launcher error, and dereferencing a null reference can cause `NullPointerException`. Keep these categories separate when reading an exam question. A program can compile even when it will fail at runtime.

Add launch failures as a third category. If `javac` succeeds but `java` cannot find the named class, inspect the qualified class name and classpath before changing Java statements. If the launcher finds the class but no valid `main` method, repair the entry-point declaration. Only after `main` begins should you trace runtime state and exceptions.

| Phase | Typical evidence | First check |
| --- | --- | --- |
| Compilation | `javac` reports a source line and language error. | Syntax, types, access, and declarations. |
| Launch | The JVM cannot find the class or a valid `main`. | Classpath, package-qualified name, and signature. |
| Execution | Program output begins, then an exception occurs. | Values, branches, calls, and exception stack trace. |

### Character Encoding

Use UTF-8 when source contains non-ASCII characters so the editor and compiler decode the same bytes. This preserves comments, Javadoc, and string literals across platforms.

Unreadable multi-character punctuation sequences or a replacement-character symbol indicate that text was decoded with the wrong encoding, often UTF-8 bytes interpreted as Windows-1252. They are not Java syntax. Use an editor's encoding indicator to reopen the file as UTF-8, then save it as UTF-8. `javac` ignores comment content as executable behavior, but corrupted comments become difficult to read and corrupted string literals can change program output.

### Comments and Documentation

Read `main` from top to bottom unless a call, branch, loop, exception, or concurrent task changes the path. Braces show which statements belong to the class and method. For data flow, start with a literal, parameter, field, collection, or API result; follow assignments, transformations, and method arguments until the value is printed, returned, stored, or discarded.

Java has three comment forms. A line comment starts with `//` and ends at the line break. A traditional block comment begins with `/*` and ends with `*/`; it can span lines but cannot nest. A documentation comment begins with `/**` and ends with `*/`. The `javadoc` tool reads documentation comments attached to declarations and can generate API documentation. Tags such as `@param`, `@return`, `@throws`, and inline tags such as `{@code value}` describe an API contract. A Javadoc comment is still source text rather than executable code.

The compiler treats comments as whitespace while tokenizing source: comments do not execute, allocate objects, affect control flow, or appear in ordinary bytecode. They can still affect meaning indirectly when they separate tokens; for example, `int/* explanation */count` is read as `int count`. Do not put `*/` inside a block or Javadoc comment, because it closes the comment. Use comments to explain intent, ordering, ownership, invariants, or a non-obvious rule; restating `count = count + 1` as "increments count" adds little value.

In `JavaProgramExample`, execution starts in `main`, prints the fixed status text, reads `arguments.length`, and prints that derived count. The Javadoc describes the public API boundary. Add comments when they explain intent, ownership, invariants, or a non-obvious rule; avoid narrating statements whose meaning is already clear.

## Exam-Level Combinations

Exam questions often combine rules from different phases. Analyze them in this order:

1. Check declaration order, imports, public type names, syntax, and types. Stop if compilation fails.
2. If compilation succeeds, determine the generated package path and the qualified class name required by the launcher.
3. Check for a valid `public static void main(String[] or String...)` entry point.
4. Only then trace argument values, output, and possible runtime exceptions.

Suppose `Hello.java` declares `package training; public class Hello` with a valid `main`. The command `javac -d out Hello.java` can succeed, while `java -cp out Hello` fails to launch because the class is named `training.Hello`. Changing Java statements cannot repair that launch command. Similarly, `public void main(String[] values)` compiles as an instance method but is not a launcher entry point.

Imports add another compile-time layer. If both `java.util.Date` and `java.sql.Date` are imported by single-type imports, referring to `Date` is ambiguous and compilation fails before classpath or `main` rules matter.

## Practical Design Tradeoffs

Use the unnamed package for tiny, isolated exercises because it keeps the first command short. Use named packages in maintained applications because they prevent naming collisions and express ownership. Keep one public top-level type per source file even when extra package-private types would be legal; predictable filenames make navigation and tooling easier.

Compiled mode separates build failures from launch failures and produces reusable class files, so it is the normal choice for projects and automated builds. Source-file mode reduces ceremony for experiments but hides the compilation step and is a poor fit for multi-file applications. Prefer explicit output directories such as `out` over scattering generated `.class` files among source files.

Keep `main` thin in larger programs: parse startup inputs, construct collaborators, invoke application behavior, and report failures. Business logic placed directly in `main` is harder to reuse and test.

## Exam Traps

- `java Program.java` is source-file mode; these lessons demonstrate the ordinary `javac` then `java` flow.
- The public class/file-name rule applies to public top-level classes, not nested classes.
- `main` can receive zero arguments; `arguments` is then a non-null empty array.
- The classpath identifies where the launcher searches for compiled classes.
- `String... arguments` and `String[] arguments` declare the same parameter type for `main`.
- An overloaded zero-argument `main()` is not a launcher entry point.
- `import some.package.*` does not import types from subpackages.
- `default` package code cannot be imported by code in a named package.
- A launcher "class not found" message is not a Java compilation error.

## Quiz

1. Which command runs a compiled `Hello.class` whose class is named `Hello`? 

   - [ ] A. `java Hello.class` 
   - [ ] B. `java Hello.java` 
   - [ ] C. `java Hello` 
   - [ ] D. `javac Hello`

<details>
<summary>Show answer</summary>

C. The launcher receives the class name without a file suffix.

[Read more](#compiled-mode-and-source-file-mode)

</details>

<br>

2. Choose two. A standard Java launcher entry point is 

   - [ ] A. `public static void main(String[] values)`, 
   - [ ] B. `private static void main(String[] values)`, 
   - [ ] C. allowed to receive zero arguments at runtime, 
   - [ ] D. required to return `int`

<details>
<summary>Show answer</summary>


A and C.

[Read more](#the-entry-point)

</details>

<br>

3. A file named `Example.java` declares `public class Program {}`. What happens when compiling it? 

   - [ ] A. it compiles 
   - [ ] B. a file-name/class-name compilation error 
   - [ ] C. a runtime error 
   - [ ] D. it creates `Example.class`

<details>
<summary>Show answer</summary>

B.

[Read more](#source-file-structure)

</details>

<br>

4. What does `java JavaProgramExample one two three` pass to `main`?

   - [ ] A. One string containing spaces
   - [ ] B. A three-element `String[]`
   - [ ] C. A null array
   - [ ] D. Three integer values

<details>
<summary>Show answer</summary>

B. Each command-line value becomes one string element, so `arguments.length` is `3`.

[Read more](#the-entry-point)

</details>

<br>

5. Which declaration is also a valid launcher entry point?

   - [ ] A. `static public final void main(String... input)`
   - [ ] B. `public void main(String[] input)`
   - [ ] C. `public static int main(String[] input)`
   - [ ] D. `public static void main()`

<details>
<summary>Show answer</summary>

A. Modifier order may vary, `final` is allowed, and `String...` has the required `String[]` parameter type.

[Read more](#the-entry-point)

</details>

<br>

6. `javac -d out Hello.java` creates `out/training/launch/Hello.class`. Which command launches it?

   - [ ] A. `java -cp out Hello`
   - [ ] B. `java -cp out training/launch/Hello.class`
   - [ ] C. `java -cp out training.launch.Hello`
   - [ ] D. `java out.training.launch.Hello`

<details>
<summary>Show answer</summary>

C. The launcher needs the classpath root and the package-qualified class name.

[Read more](#packages-and-imports)

</details>

<br>

7. Which statement about `import java.util.*;` is correct?

   - [ ] A. It imports all `java.util` subpackages.
   - [ ] B. It imports accessible types directly in `java.util`.
   - [ ] C. It copies library bytecode into the source file.
   - [ ] D. It automatically imports `java.sql.Date`.

<details>
<summary>Show answer</summary>

B. An on-demand import covers accessible types in that package, not its subpackages.

[Read more](#packages-and-imports)

</details>

<br>

8. Compilation succeeds, but Java reports that it cannot find or load the main class. Which phase failed first?

   - [ ] A. Source tokenization
   - [ ] B. Compilation
   - [ ] C. Launch
   - [ ] D. Execution inside `main`

<details>
<summary>Show answer</summary>

C. Check the classpath and qualified class name before tracing program statements.

[Read more](#boundary-and-failure-cases)

</details>

<br>

9. What happens when a valid `main` evaluates `arguments[0]` after the program is launched with no arguments?

   - [ ] A. Compilation fails.
   - [ ] B. The launcher passes null.
   - [ ] C. It evaluates to an empty string.
   - [ ] D. Execution can throw `ArrayIndexOutOfBoundsException`.

<details>
<summary>Show answer</summary>

D. The array is non-null but has length zero, so index `0` is outside its bounds.

[Read more](#the-entry-point)

</details>

<br>

10. A source file imports both `java.util.Date` and `java.sql.Date`, then declares `Date value;`. What is the result?

   - [ ] A. `java.util.Date` wins because it appears first.
   - [ ] B. `java.sql.Date` wins because it is more specific.
   - [ ] C. Compilation fails because the simple name is ambiguous.
   - [ ] D. Launch fails because `Date` is absent from the classpath.

<details>
<summary>Show answer</summary>

C. Use one import and a qualified name for the other type, or qualify the ambiguous use directly.

[Read more](#packages-and-imports)

</details>

## Debugging

Each snippet is intentionally wrong. Put it in a scratch file, compile it, read the first compiler message, and then make the smallest repair.

### Missing Semicolon

```java
int count = 1
System.out.println(count);
```

Add `;` after `1`. Java uses semicolons to end most statements.

### Incompatible Types

```java
int count = "one";
```

Use `String count = "one";` or assign an integer such as `1`.

### Out-of-Scope Local

```java
if (true) {
	String message = "inside";
}
System.out.println(message);
```

Declare `message` outside the block when later code needs it.

### Bad Import

```java
import java.util.ArrayListt;
```

Use the exact type name `java.util.ArrayList`.

If `javac` is not found, return to Unit 00. If Java says it cannot find `JavaProgramExample`, compile first, run the class name without `.java` or `.class`, and make sure the terminal is in this unit directory. If behavior seems unchanged after editing, run `javac JavaProgramExample.java` again; it overwrites the previous class file.

## Practice Lab

**Challenge:** First run the example with zero and three arguments, then print the first argument only when it exists. Next, place a copy in package `training.launch`, compile it with `-d out`, and launch it by qualified name. Finally, compare compiled mode with source-file mode. **Verify:** zero arguments does not throw, the packaged class appears under the matching output path, and you can classify a bad import, bad classpath, bad `main` signature, and out-of-range argument access by phase.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
