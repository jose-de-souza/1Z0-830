# Java Source Files and `main`

## Goal

Learn what a Java source file contains, how the compiler turns it into bytecode, and how the JVM chooses an entry point. Read source-file structure accurately before reasoning about other language features.

## Run This Unit Independently

Open this directory and run only the source in it:

```sh
javac JavaProgramExample.java
java JavaProgramExample
```

`javac` compiles source into a `.class` file containing JVM bytecode. `java` starts a JVM, locates the named class on the classpath, initializes it if necessary, and invokes its entry point. The class name supplied to `java` has no `.java` or `.class` suffix. A later compilation overwrites the generated class file.

## Source-File Structure

A typical source file can contain, in this order, an optional `package` declaration, zero or more `import` declarations, and one or more type declarations. The unnamed package lets you compile this example with one command. Use named packages for production code; Units 32 and 41 explain how packages and modules affect visibility.

The file declares `public class JavaProgramExample`. A public top-level class must have the same name as its source file, including capitalization: `JavaProgramExample.java`. Java is case-sensitive, so `javaprogramexample` is a different name. A source file may also contain non-public top-level types. Nested helper types can keep closely related code together.

## The Entry Point

The conventional launcher entry point is `public static void main(String[] arguments)`. `public` lets the launcher invoke it. `static` means the JVM does not first need an object instance. `void` means the method does not return a value. The parameter receives command-line arguments as an array of strings; the parameter name is arbitrary, so `arguments` works exactly as `args` would.

`System.out` is the standard output stream. Calling `println` writes text and then a platform line separator. The second line reads `arguments.length`, which is the number of arguments, not the number of characters in an argument. Try `java JavaProgramExample one two` after compiling and predict the changed output.

## Compilation Failures and Runtime Failures

Compilation checks syntax, names, type rules, access rules, and many control-flow constraints. A syntax error prevents a class file from being generated. Runtime failures occur after successful compilation: for example, a missing class can cause a launcher error, and dereferencing a null reference can cause `NullPointerException`. Keep these categories separate when reading an exam question. A program can compile even when it will fail at runtime.

## Character Encoding

Use UTF-8 when source contains non-ASCII characters so the editor and compiler decode the same bytes. This preserves comments, Javadoc, and string literals across platforms.

Unreadable multi-character punctuation sequences or a replacement-character symbol indicate that text was decoded with the wrong encoding, often UTF-8 bytes interpreted as Windows-1252. They are not Java syntax. Use an editor's encoding indicator to reopen the file as UTF-8, then save it as UTF-8. `javac` ignores comment content as executable behavior, but corrupted comments become difficult to read and corrupted string literals can change program output.

## Reading the Example

Read `main` from top to bottom unless a call, branch, loop, exception, or concurrent task changes the path. The comments mark what runs next and where values move. For data flow, start with a literal, parameter, field, collection, or API result; follow assignments, transformations, and method arguments until the value is printed, returned, stored, or discarded.

Java has three comment forms. A line comment starts with `//` and ends at the line break. A traditional block comment begins with `/*` and ends with `*/`; it can span lines but cannot nest. A documentation comment begins with `/**` and ends with `*/`. The `javadoc` tool reads documentation comments attached to declarations and can generate API documentation. Tags such as `@param`, `@return`, `@throws`, and inline tags such as `{@code value}` describe an API contract. A Javadoc comment is still source text rather than executable code.

The compiler treats comments as whitespace while tokenizing source: comments do not execute, allocate objects, affect control flow, or appear in ordinary bytecode. They can still affect meaning indirectly when they separate tokens; for example, `int/* explanation */count` is read as `int count`. Do not put `*/` inside a block or Javadoc comment, because it closes the comment. Use comments to explain intent, ordering, ownership, invariants, or a non-obvious rule; restating `count = count + 1` as "increments count" adds little value.

In `JavaProgramExample`, execution starts in `main`, prints the fixed status text, reads `arguments.length`, and prints that derived count. The Javadoc describes the public API boundary, while the line comments mark the entry point and the parameter-to-output data flow. Use comments at important transformations and lifecycle boundaries when the code alone does not show the data flow.

## First Mental Model

A Java program is a file of instructions. The JVM starts at main, then follows statements in order. Treat every name as a label attached to a value or to a reusable action.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| compile | Convert Java source into bytecode while checking Java language rules. |
| bytecode | The instructions stored in a `.class` file for the JVM. |
| JVM | Java Virtual Machine, the program that executes bytecode. |
| class | A named Java type; this unit's class is `JavaProgramExample`. |
| classpath | The places where the Java launcher searches for compiled classes and JAR files. |
| runtime | The period after compilation when the JVM executes a program. |

## Exam Traps

- `java Program.java` is source-file mode; these lessons demonstrate the ordinary `javac` then `java` flow.
- The public class/file-name rule applies to public top-level classes, not nested classes.
- `main` can receive zero arguments; `arguments` is then a non-null empty array.
- The classpath identifies where the launcher searches for compiled classes.

## Quiz

1. Which command runs a compiled `Hello.class` whose class is named `Hello`? 

   - [ ] A. `java Hello.class` 
   - [ ] B. `java Hello.java` 
   - [ ] C. `java Hello` 
   - [ ] D. `javac Hello`

<details>
<summary>Show answer</summary>

C. The launcher receives the class name without a file suffix.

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

Use the exact type name `java.util.ArrayList`. Later units add static-versus-instance and checked-exception error practice at the point those ideas are introduced.

If `javac` is not found, return to Unit 00. If Java says it cannot find `JavaProgramExample`, compile first, run the class name without `.java` or `.class`, and make sure the terminal is in this unit directory. If behavior seems unchanged after editing, run `javac JavaProgramExample.java` again; it overwrites the previous class file.

## Practice Lab

**Challenge:** Run the example with three arguments. Add output for the first argument only when one exists. **Verify:** zero arguments does not throw.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
