[Index](../README.md) | Previous: [33 Paths, Files, Attributes, and Traversal](../33-paths-and-files/unit-33.md) | Next: [35 Object Serialization](../35-serialization/unit-35.md)

# Byte and Character I/O

| | |
| --- | --- |
| Exam objective | Using Java I/O API: read and write console and file data using I/O streams. |
| Prerequisites | [Unit 33](../33-paths-and-files/unit-33.md) (paths, `Files`, `IOException`) and [Unit 19](../19-try-with-resources/unit-19.md) (try-with-resources). |
| Study time | About 4.5 hours: 1.5 hours of reading, 1.5 hours for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can tell from the name of an I/O class whether it handles bytes or characters, whether it reads or writes, and whether it works on a file or wraps another stream. You can say which wrappings compile. You can follow a read loop and give the values it sees, including the value that marks the end. You can say when written data reaches the file. And you can read lines and numbers from the console with `Scanner` and with `BufferedReader`.

## First Mental Model

The streams of this unit have only the name in common with the streams of Unit 28. An I/O stream is a pipe to or from something outside the program: a file, the keyboard, the screen, a network connection. Data flows through it in one direction, from first to last, once.

Two questions sort all the classes of `java.io`.

**Bytes or characters?** A file holds bytes. Text consists of characters. Turning one into the other needs a rule, a character encoding such as UTF-8, and in most encodings some characters take more than one byte. So there are two families: byte streams, whose class names end in `InputStream` or `OutputStream`, and character streams, whose names end in `Reader` or `Writer`. A character stream is a byte stream with an encoding built in.

**Does it touch the outside, or does it wrap another stream?** A `FileInputStream` reads a file. A `BufferedInputStream` reads nothing itself; it is put around another stream and adds a service, here a buffer in memory that saves many small trips to the disk. Wrappers can be stacked: a file stream, an encoding around it, a buffer around that. You talk to the outermost one, and closing it closes the whole stack.

A wrapper can only go around a stream of its own family. The one exception is the pair of bridge classes, `InputStreamReader` and `OutputStreamWriter`, which exist to turn a byte stream into a character stream.

## Vocabulary

| Term | Meaning |
| --- | --- |
| byte stream | An `InputStream` or `OutputStream`: a pipe of bytes. |
| character stream | A `Reader` or `Writer`: a pipe of characters. |
| charset, encoding | The rule that turns characters into bytes and back: `UTF-8`, `ISO-8859-1`, `UTF-16`. |
| low-level stream | A stream connected to a source or target itself: `FileInputStream`, `FileReader`. |
| high-level stream | A stream that wraps another stream: `BufferedReader`, `PrintWriter`, `ObjectInputStream`. |
| buffer | Memory in which data waits, so that it can be read or written in larger pieces. |
| to flush | To push everything waiting in a buffer on to its destination. |
| standard streams | `System.in`, `System.out` and `System.err`: the keyboard and two paths to the screen. |
| `Scanner` | A class that splits text into tokens and converts them to numbers. |

## Run This Unit

Open a terminal in this folder. The main example imports orders that arrive as bytes: `OrderImportIoService` copies, decodes, inspects and prints them, each time with a different kind of stream, `OrderImportResult` holds what was decoded, and `OrderImportIoApplication` prints the results. It works in memory and creates no file.

```sh
javac --release 21 -Xlint:all -Werror OrderImportResult.java OrderImportIoService.java OrderImportIoApplication.java
java OrderImportIoApplication
```

Expected output:

```text
UTF-8 bytes/chars: 22/21
Copied equal: true
Rows: [O-500,caf<U+00E9>, O-501,tea]
Acknowledgement: IMPORTED=2
Inspection: mark=true count=3 header=HDR skipped=4 next=O
Scanner: size=2 remainderEmpty=true label=NIGHT BATCH
Print health: false/false text=OK/READY
```

The [Worked Trace](#worked-trace) follows the seven lines.

## Byte Streams

**Rule: `read()` on an `InputStream` returns the next byte as an `int` from 0 to 255, or -1 at the end; `read(byte[])` fills the array as far as it can and returns the number of bytes read, or -1.**

`ByteStreams.java` writes to a temporary file and reads it back:

```java
try (OutputStream output = new FileOutputStream(file.toFile())) {
    output.write(65);
    output.write(new byte[] {66, 67, 68, 69});
    output.write(new byte[] {70, 71, 72}, 1, 2);
    output.write(321);
}
```

| Call | Writes |
| --- | --- |
| `write(int)` | one byte: the lowest eight bits of the `int`. `write(321)` writes 65, since 321 is 256 + 65. |
| `write(byte[])` | the whole array |
| `write(byte[], offset, length)` | `length` bytes starting at `offset` |

The file has eight bytes. Reading them back:

```java
int first = input.read();
byte[] block = new byte[4];
int count = input.read(block);
int nextCount = input.read(block);
int atEnd = input.read(block);
```

`first` is 65. The first block read returns 4. The second finds only three bytes left: it returns 3, and the fourth element of the array still holds the byte from the read before. The third returns -1. A block read may return fewer bytes than the array has room for, at any time, and code must use the returned count.

`read()` returns an `int` so that -1 can mean "end" without being confused with a byte. A byte with the bit pattern 11111111 is read as 255, never as -1:

```java
InputStream unsigned = new ByteArrayInputStream(new byte[] {-1, 0, 127, -128});
```

These four bytes are read as 255, 0, 127, 128, and then comes -1.

The classes for files:

| Class | Opens |
| --- | --- |
| `new FileInputStream(file)` | a file for reading; `FileNotFoundException` if it is missing |
| `new FileOutputStream(file)` | a file for writing; creates it, or empties it if it exists |
| `new FileOutputStream(file, true)` | the same, appending at the end |
| `Files.newInputStream(path)`, `Files.newOutputStream(path, options...)` | the same through `Path`, with the options of Unit 33 |

`input.transferTo(output)` copies everything that is left, and `readAllBytes()` returns it as an array. `ByteArrayInputStream` and `ByteArrayOutputStream` are streams over an array in memory.

```sh
javac --release 21 -Xlint:all -Werror ByteStreams.java
java ByteStreams
```

Expected output:

```text
8 [65, 66, 67, 68, 69, 71, 72, 65]
65 A 4 3 -1 [71, 72, 65, 69] -1
9 9 90
255 0 127 128 -1 0
```

## Character Streams

**Rule: a `Reader` and a `Writer` handle `char` values and use a charset to turn them into bytes; the number of characters and the number of bytes agree only for plain ASCII text.**

`CharacterStreams.java` takes a text of seven characters, `café 3€`, and counts its bytes in three encodings:

| Charset | Bytes | Why |
| --- | --- | --- |
| UTF-8 | 10 | `é` takes two bytes, `€` three, the others one each. |
| ISO-8859-1 | 7 | One byte per character. `€` does not exist in this charset and is replaced by `?`. |
| UTF-16 | 16 | Two bytes per character, and two more at the start that mark the byte order. |

The classes mirror the byte streams:

| Class | Opens |
| --- | --- |
| `new FileReader(file, charset)` | a file for reading text |
| `new FileWriter(file, charset)` | a file for writing text; creates or empties it |
| `new FileWriter(file, charset, true)` | the same, appending |
| `new InputStreamReader(inputStream, charset)` | a reader on top of any byte stream |
| `new OutputStreamWriter(outputStream, charset)` | a writer on top of any byte stream |

Without a charset argument the default is used, which is UTF-8 since Java 18.

`read()` on a `Reader` returns one character as an `int`, or -1; `read(char[])` returns the number of characters read. A `Writer` has `write(int)`, `write(char[])` and also `write(String)`.

Reading bytes with another charset than they were written with gives wrong text and no exception. The file writes 13 bytes of UTF-8 and reads them as ISO-8859-1: 13 characters come out where 10 went in, because every byte is taken for a character.

```sh
javac --release 21 -Xlint:all -Werror CharacterStreams.java
java CharacterStreams
```

Expected output:

```text
7 10 7 16
13
c 99 5 233 true
13 characters when the bytes are read with the wrong charset
6
```

## Buffering and Wrapping

**Rule: a `BufferedReader` wraps a `Reader` and adds `readLine()`, which returns a line without its line end, or `null` at the end of the stream; a `BufferedWriter` wraps a `Writer` and adds `newLine()`.**

`BufferedText.java`:

```java
try (BufferedReader reader = new BufferedReader(new FileReader(file.toFile(), StandardCharsets.UTF_8))) {
    String row;
    while ((row = reader.readLine()) != null) {
        rows.add(row);
    }
```

This loop is the standard way to read a text file line by line. The end is `null`, not an empty string: an empty line in the file is returned as `""`, and the loop goes on. `reader.lines()` gives the remaining lines as a `Stream<String>`.

`newLine()` writes the line end of the system: one byte, `\n`, on Linux and macOS, two bytes, `\r\n`, on Windows. The file sizes in this unit are those with one byte. The verifier starts every program with the system property `line.separator` set to `\n`, so it sees the same sizes on every system; run by hand on Windows, a file is one byte larger for each line.

Which class may wrap which is decided by the constructors:

| Wrapper | Accepts | Adds |
| --- | --- | --- |
| `BufferedInputStream`, `BufferedOutputStream` | an `InputStream`, an `OutputStream` | a buffer |
| `BufferedReader`, `BufferedWriter` | a `Reader`, a `Writer` | a buffer, `readLine()`, `newLine()` |
| `InputStreamReader`, `OutputStreamWriter` | an `InputStream`, an `OutputStream` | decoding and encoding: the bridge between the families |
| `PrintStream` | an `OutputStream` | `print`, `println`, `printf` |
| `PrintWriter` | a `Writer` or an `OutputStream` | `print`, `println`, `printf` |
| `ObjectInputStream`, `ObjectOutputStream` | an `InputStream`, an `OutputStream` | whole objects; Unit 35 |

`new BufferedReader(new FileInputStream(...))` does not compile: a `BufferedReader` wants a `Reader`, and a `FileInputStream` is none. With the bridge in between it does: `new BufferedReader(new InputStreamReader(new FileInputStream(...)))`.

`Files.newBufferedReader(path)` and `Files.newBufferedWriter(path, options...)` build the usual stack in one call, with UTF-8.

One try-with-resources variable for the outermost stream is enough. Closing a wrapper closes the stream inside it.

```sh
javac --release 21 -Xlint:all -Werror BufferedText.java
java BufferedText
```

Expected output:

```text
[O-500,READY, O-501,HOLD, , O-502,READY] 4 true null
2
O-500,READY | O-501,HOLD | 3
```

## Flushing and Closing

**Rule: what is written to a buffered stream reaches the file when the buffer is full, when `flush()` is called, or when the stream is closed; `close()` flushes first and then closes the wrapped stream too.**

`FlushAndClose.java` asks for the size of the file after each step:

```java
BufferedWriter writer = new BufferedWriter(new Trace(file));
writer.write("O-500,READY");
System.out.println("after write: " + Files.size(file));
writer.flush();
System.out.println("after flush: " + Files.size(file));
```

After the `write` the file is empty: the eleven characters are in the buffer. After `flush` they are in the file. A program that ends without closing or flushing a buffered writer leaves a file that is too short, or empty, and no exception says so.

`Trace` is a `FileWriter` that prints when it is closed. The output shows that closing the `BufferedWriter` closes it.

After `close()`, every further `write` throws `IOException`. A second `close()` is allowed and does nothing.

This is why streams belong in try-with-resources: the statement closes them, which flushes them, on every path.

```sh
javac --release 21 -Xlint:all -Werror FlushAndClose.java
java FlushAndClose
```

Expected output:

```text
after write: 0
after flush: 11
after a second write: 11
the inner writer is closed
after close: 18
write after close: Stream closed
```

## Mark, Reset and Skip

**Rule: `mark(limit)` remembers the current position and `reset()` returns to it, on streams whose `markSupported()` is `true`; `skip(n)` moves forward and returns how far it really got.**

`MarkAndSkip.java` on the bytes of `HDR|O-500`:

| Call | Position afterwards | Returns |
| --- | --- | --- |
| `read()` | after `H` | `H` |
| `mark(100)` | unchanged; remembered | |
| `read()`, `read()` | after `R` | `D`, `R` |
| `reset()` | after `H` again | |
| `read()` | after `D` | `D` |
| `skip(2)` | after the bar | 2 |
| `read()` | after `O` | `O` |
| `skip(100)` | at the end | 4: only four bytes were left |
| `read()` | at the end | -1 |

The argument of `mark` is the number of bytes that may be read before the mark is allowed to be forgotten.

`ByteArrayInputStream`, `BufferedInputStream` and `BufferedReader` support marking. A plain `FileInputStream` does not: its `markSupported()` returns `false`, `mark` does nothing, and `reset()` throws `IOException`.

```sh
javac --release 21 -Xlint:all -Werror MarkAndSkip.java
java MarkAndSkip
```

Expected output:

```text
true H
DR
D 2 O 4 -1
first first 3 ond true
false
reset without support: mark/reset not supported
```

## PrintStream and PrintWriter

**Rule: `PrintStream` and `PrintWriter` add `print`, `println`, `printf` and `format` for every type, and their methods never throw `IOException`; a failure is recorded and can be asked for with `checkError()`.**

`System.out` and `System.err` are `PrintStream` objects, so everything said here is true of `System.out.println`.

`Printing.java` prints into memory so that the result can be shown:

```java
stream.print("Order ");
stream.print(500);
stream.print(' ');
stream.println(true);
stream.printf(Locale.US, "%s costs %.2f%n", "KB-21", 12.5);
stream.format(Locale.US, "%5d|%-5s|%05d", 42, "ab", 42);
```

`print` writes the text form of its argument, `null` included, and `println` adds a line end. `printf` and `format` are the same method under two names.

The format codes you need:

| Code | For | Example |
| --- | --- | --- |
| `%s` | any value as text | `KB-21` |
| `%d` | a whole number | `42` |
| `%f`, `%.2f` | a number with decimals; `.2` means two of them | `12.50` |
| `%n` | a line end | |
| `%5d` | at least five characters wide, right-aligned | `   42` |
| `%-5s` | at least five wide, left-aligned | `ab   ` |
| `%05d` | padded with zeros | `00042` |

`%d` with a `double`, or `%f` with an `int`, throws an exception when the program runs. Too few arguments throw as well.

`PrintStream` writes bytes, `PrintWriter` characters. A `PrintWriter` can be put around a `Writer`, an `OutputStream` or a file name.

```sh
javac --release 21 -Xlint:all -Werror Printing.java
java Printing
```

Expected output:

```text
[Order 500 true, KB-21 costs 12.50,    42|ab   |00042] false
[READY, 3.0null!] false
PrintStream PrintStream true
true
```

## Console Input

**Rule: `System.in` is an `InputStream` of bytes; to read text from it, wrap it in a `Scanner` or in an `InputStreamReader` and a `BufferedReader`.**

`ConsoleInput.java` replaces `System.in` by prepared bytes with `System.setIn`, so that it prints the same on every run. With the real keyboard the code is the same.

```java
Scanner scanner = new Scanner(System.in);
int count = scanner.nextInt();
String word = scanner.next();
String restOfLine = scanner.nextLine();
String label = scanner.nextLine();
```

A `Scanner` cuts the input into tokens at spaces and line ends:

| Method | Returns |
| --- | --- |
| `next()` | the next token as a `String` |
| `nextInt()`, `nextLong()`, `nextBoolean()` | the next token converted; `InputMismatchException` if it does not fit |
| `nextDouble()` | the same for decimals, in the notation of the default locale |
| `nextLine()` | everything up to the next line end, which it consumes |
| `hasNext()`, `hasNextInt()`, `hasNextLine()` | whether such a thing comes next, without consuming it |

The token methods stop behind the token and leave the line end where it is. `nextLine()` after `nextInt()` therefore returns what is left of the number's line, usually an empty string:

```java
int number = second.nextInt();
String empty = second.nextLine();
String line = second.nextLine();
```

For the input `2`, line end, `NIGHT BATCH`, the first `nextLine()` returns `""` and the second the label.

The other way reads whole lines and converts them itself:

```java
BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
String first = reader.readLine();
int parsed = Integer.parseInt(reader.readLine());
```

`readLine()` declares `IOException` and returns `null` when the input has ended. The methods of `Scanner` declare no checked exception.

There is a third way: `System.console()` returns a `Console` object with `readLine()`, `readPassword()`, which returns a `char[]` and does not show what is typed, and `printf`. When the program is not connected to a terminal, for example when its input comes from a file, `System.console()` returns `null`, and calling a method on it throws `NullPointerException`.

`System.out` and `System.err` are both paths to the screen. `System.err` is for error messages and can be redirected separately. Do not close `System.in` or `System.out`: a `Scanner` on `System.in` that is closed closes the keyboard for the rest of the program.

```sh
javac --release 21 -Xlint:all -Werror ConsoleInput.java
java ConsoleInput
```

Expected output:

```text
2 boxes [] [NIGHT BATCH] false true yes true
2 [] [NIGHT BATCH]
first line 43 null
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: the result of `read()` stored in a `byte`.**

```java
byte value;
while ((value = (byte) input.read()) != -1) {
    count++;
}
```

Prints `2` for five bytes: the third byte is 255, which the cast turns into -1, and the loop takes it for the end. Fix: an `int` variable.

**Trap 2: asking for the file before the buffered writer is closed.**

```java
BufferedWriter writer = new BufferedWriter(new FileWriter(file.toFile()));
writer.write("O-500,READY");
System.out.println(Files.size(file));
```

Prints `0`. Fix: close the writer first, with try-with-resources.

**Trap 3: opening a `FileWriter` a second time.**

```java
try (FileWriter writer = new FileWriter(file.toFile())) {
    writer.write("first;");
}
try (FileWriter writer = new FileWriter(file.toFile())) {
    writer.write("second;");
}
```

The file contains `second;` only: opening for writing empties the file. Fix: `new FileWriter(file.toFile(), true)` to append.

**Trap 4: `nextLine()` after `nextInt()`.**

```java
Scanner scanner = new Scanner("3\nKB-21 keyboard\n");
int quantity = scanner.nextInt();
String product = scanner.nextLine();
```

Prints `3 []`: the first `nextLine()` returns the empty rest of the first line. Fix: one extra `nextLine()` after the number.

**Trap 5: testing `readLine()` for an empty string.**

```java
while (!reader.readLine().isEmpty()) {
    count++;
}
```

At the end `readLine()` returns `null`, and `isEmpty()` on it throws `NullPointerException`. Fix: `while (reader.readLine() != null)`.

**Trap 6: a `BufferedReader` around a byte stream.**

```java
BufferedReader reader = new BufferedReader(new ByteArrayInputStream("O-500".getBytes()));
```

```text
error: no suitable constructor found for BufferedReader(ByteArrayInputStream)
```

Fix: an `InputStreamReader` in between.

**Trap 7: decoding with another charset than the one used for encoding.**

```java
String name = "café";
byte[] bytes = name.getBytes(StandardCharsets.UTF_8);
String decoded = new String(bytes, StandardCharsets.ISO_8859_1);
```

Prints `4 5 5 false`: four characters became five bytes, and each byte was taken for a character. No exception. Fix: the same charset on both sides.

**Trap 8: using the whole array after `read(byte[])`.**

```java
byte[] buffer = new byte[4];
while (input.read(buffer) != -1) {
    text.append(new String(buffer));
}
```

Prints `ABCDEFCD` for the input `ABCDEF`: the second read fills two bytes, and the other two are left over from the first. Fix: keep the count, and use `new String(buffer, 0, count)`.

**Trap 9: reading after the try-with-resources statement.**

```java
BufferedReader reader = new BufferedReader(new StringReader("O-500\nO-501\n"));
try (reader) {
    System.out.println(reader.readLine());
}
System.out.println(reader.readLine());
```

Prints `O-500`, then throws `IOException`: the variable is still in scope, and the stream is closed. Fix: do all reading inside the statement.

## Worked Trace

The payload is the text `O-500,café`, a line end, `O-501,tea`, a line end.

| Line of output | Streams used | Why |
| --- | --- | --- |
| `UTF-8 bytes/chars: 22/21` | none; `getBytes(UTF_8)` | 21 characters; `é` takes two bytes. |
| `Copied equal: true` | `ByteArrayInputStream` to `ByteArrayOutputStream` with `transferTo` | A byte copy does not care what the bytes mean. |
| `Rows: [O-500,caf<U+00E9>, O-501,tea]` | `BufferedReader` around `InputStreamReader` with UTF-8 around `ByteArrayInputStream` | The bridge decodes the two bytes back into one `é`; `readLine()` cuts at the line ends and removes them. The application prints the character as a code so that the console cannot spoil it. |
| `Acknowledgement: IMPORTED=2` | `BufferedWriter` around `OutputStreamWriter` around `ByteArrayOutputStream` | The text is in the byte array only after the try-with-resources statement has closed, and so flushed, the writer. The method reads the array after the statement. |
| `Inspection: mark=true count=3 header=HDR skipped=4 next=O` | `ByteArrayInputStream` | `mark`, a block read of three bytes, `reset` to the start, `skip(4)` over `HDR` and the bar, and the next byte is `O`. |
| `Scanner: size=2 remainderEmpty=true label=NIGHT BATCH` | `Scanner` on a string | `nextInt()` reads 2; the first `nextLine()` returns the empty rest of that line; the second returns the label. |
| `Print health: false/false text=OK/READY` | `PrintStream` and `PrintWriter` | Neither has recorded an error. The `PrintStream` was created with automatic flushing; the `PrintWriter` is flushed by hand before the bytes are read. |

In `importOrders`, three objects are stacked for reading and one variable holds them. The try-with-resources statement closes the `BufferedReader`, which closes the `InputStreamReader`, which closes the `ByteArrayInputStream`.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class Q01 {
    public static void main(String[] args) throws IOException {
        InputStream input = new ByteArrayInputStream(new byte[] {65, -1, 0, 66});
        StringBuilder values = new StringBuilder();
        int value;
        while ((value = input.read()) != -1) {
            values.append(value).append(" ");
        }
        System.out.println(values + "| " + input.read() + " " + input.available());
    }
}
```

- [ ] A. `65 255 0 66 | -1 0`
- [ ] B. `65 | -1 2`
- [ ] C. `65 -1 0 66 | -1 0`
- [ ] D. `65 255 | -1 1`
- [ ] E. `65 255 0 66 | 66 0`

<details><summary>Show answer</summary>

A. `read()` returns each byte as a number from 0 to 255: the byte -1 is read as 255, and the byte 0 as 0. Neither ends the loop. Only the real end returns -1, again and again, and then nothing is available. B stops at the byte -1. C returns it as -1 and goes on. D stops at the byte 0. E repeats the last byte at the end.

[Read more](#byte-streams)
</details>

<br>

2. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class Q02 {
    public static void main(String[] args) throws IOException {
        InputStream input = new ByteArrayInputStream("ABCDEFGHIJ".getBytes());
        byte[] buffer = new byte[4];
        int first = input.read(buffer);
        int second = input.read(buffer);
        int third = input.read(buffer);
        int fourth = input.read(buffer);
        System.out.println(first + " " + second + " " + third + " " + fourth + " " + new String(buffer));
    }
}
```

- [ ] A. `4 4 2 -1 IJGH`
- [ ] B. `4 4 2 0 IJ`
- [ ] C. `4 4 4 -1 IJGH`
- [ ] D. `4 4 2 -1 IJ`
- [ ] E. `4 4 2 -1 EFGH`

<details><summary>Show answer</summary>

A. Ten bytes in blocks of four: 4, 4, then the 2 that are left, then -1. The third read overwrites the first two elements of the array with `I` and `J`; the other two still hold `G` and `H` from the second read. The fourth read changes nothing. B returns 0 at the end. C reports a full block for a partial one. D empties the rest of the array. E leaves the array untouched by the partial read.

[Read more](#byte-streams)
</details>

<br>

3. Choose three. Which lines do not compile? (Objective: Using Java I/O API)

```java
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;

public class Q03 {
    public static void main(String[] args) throws IOException {
        String name = "orders.csv";
        var a = new BufferedReader(new FileReader(name));
        var b = new BufferedReader(new FileInputStream(name));
        var c = new InputStreamReader(new FileInputStream(name));
        var d = new BufferedInputStream(new FileReader(name));
        var e = new PrintWriter(new FileOutputStream(name));
        var f = new BufferedWriter(new FileOutputStream(name));
        System.out.println("" + a + b + c + d + e + f);
    }
}
```

- [ ] A. `var a = new BufferedReader(new FileReader(name));`
- [ ] B. `var b = new BufferedReader(new FileInputStream(name));`
- [ ] C. `var c = new InputStreamReader(new FileInputStream(name));`
- [ ] D. `var d = new BufferedInputStream(new FileReader(name));`
- [ ] E. `var e = new PrintWriter(new FileOutputStream(name));`
- [ ] F. `var f = new BufferedWriter(new FileOutputStream(name));`

<details><summary>Show answer</summary>

B, D and F. A wrapper takes a stream of its own family: `BufferedReader` and `BufferedWriter` want a `Reader` and a `Writer`, and `BufferedInputStream` wants an `InputStream`. A is a reader around a reader. C is the bridge, a reader around a byte stream. E compiles because `PrintWriter` has a constructor for an `OutputStream` as well as one for a `Writer`.

[Read more](#buffering-and-wrapping)
</details>

<br>

4. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

public class Q04 {
    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new StringReader("a\n\nbc\n"));
        int lines = 0;
        int characters = 0;
        String line;
        while ((line = reader.readLine()) != null) {
            lines++;
            characters += line.length();
        }
        System.out.println(lines + " " + characters + " " + reader.readLine() + " " + reader.read());
    }
}
```

- [ ] A. `3 3 null -1`
- [ ] B. `2 3 null -1`
- [ ] C. `3 6 null -1`
- [ ] D. `4 3 null -1`
- [ ] E. `1 1 null -1`

<details><summary>Show answer</summary>

A. The text has three lines: `a`, an empty one, and `bc`. `readLine()` returns the empty line as `""`, which is not `null`, so the loop continues. Line ends are not part of the returned strings: 1 + 0 + 2 characters. After the end, `readLine()` returns `null` and `read()` returns -1. B skips the empty line. C counts the line ends. D sees a fourth line after the last line end. E stops at the empty line.

[Read more](#buffering-and-wrapping)
</details>

<br>

5. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;

public class Q05 {
    public static void main(String[] args) throws IOException {
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(target));
        writer.write("abc");
        int first = target.size();
        writer.flush();
        int second = target.size();
        writer.write("de");
        int third = target.size();
        writer.close();
        System.out.println(first + " " + second + " " + third + " " + target.size() + " " + target);
    }
}
```

- [ ] A. `0 3 3 5 abcde`
- [ ] B. `3 3 5 5 abcde`
- [ ] C. `0 3 5 5 abcde`
- [ ] D. `0 0 0 5 abcde`
- [ ] E. `0 3 3 3 abc`

<details><summary>Show answer</summary>

A. The three characters wait in the buffer: the target is empty. `flush()` pushes them through. The next two wait again, so the size stays 3, until `close()` flushes them. B writes straight through. C flushes at every write after the first flush. D makes `flush()` do nothing. E loses what was in the buffer at `close()`.

[Read more](#flushing-and-closing)
</details>

<br>

6. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class Q06 {
    public static void main(String[] args) throws IOException {
        InputStream input = new ByteArrayInputStream("0123456789".getBytes());
        input.skip(2);
        input.mark(10);
        char a = (char) input.read();
        input.skip(3);
        char b = (char) input.read();
        input.reset();
        char c = (char) input.read();
        long skipped = input.skip(50);
        System.out.println(a + "" + b + c + " " + skipped + " " + input.read());
    }
}
```

- [ ] A. `262 7 -1`
- [ ] B. `260 9 -1`
- [ ] C. `267 3 -1`
- [ ] D. `252 7 -1`
- [ ] E. `262 50 -1`

<details><summary>Show answer</summary>

A. `skip(2)` moves to the digit 2, where the mark is set. `read()` gives `2`. `skip(3)` passes 3, 4 and 5, and `read()` gives `6`. `reset()` returns to the mark, and `read()` gives `2` again. Seven bytes are left, 3 to 9, so `skip(50)` returns 7. B resets to the start of the stream. C does not reset. D skips one byte fewer. E returns the number asked for.

[Read more](#mark-reset-and-skip)
</details>

<br>

7. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.IOException;
import java.util.Scanner;

public class Q07 {
    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner("12 pens\n7\nlast line here\n");
        int first = scanner.nextInt();
        String word = scanner.next();
        int second = scanner.nextInt();
        String rest = scanner.nextLine();
        String line = scanner.nextLine();
        System.out.println((first + second) + " " + word + " [" + rest + "] [" + line + "] " + scanner.hasNext());
    }
}
```

- [ ] A. `19 pens [] [last line here] false`
- [ ] B. `19 pens [last line here] [] false`
- [ ] C. `127 pens [] [last line here] false`
- [ ] D. `19 pens [] [last] true`
- [ ] E. An `InputMismatchException`

<details><summary>Show answer</summary>

A. `nextInt()` reads 12, `next()` reads `pens`, and the second `nextInt()` skips the line end and reads 7. The cursor stands behind the 7, before its line end, so the first `nextLine()` returns an empty string. The second returns the whole last line. Nothing is left. B forgets the empty rest of the line. C concatenates the numbers. D reads one token for `nextLine()`. E expects `nextInt()` to fail at a line end.

[Read more](#console-input)
</details>

<br>

8. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Locale;

public class Q08 {
    public static void main(String[] args) throws IOException {
        StringWriter target = new StringWriter();
        PrintWriter writer = new PrintWriter(target);
        writer.print("a");
        writer.println(1 + 2);
        writer.printf(Locale.US, "%s-%d-%.1f", "b", 7, 2.25);
        writer.println();
        writer.print(true);
        writer.close();
        writer.println("after close");
        System.out.println(target.toString().lines().toList() + " " + writer.checkError());
    }
}
```

- [ ] A. `[a3, b-7-2.3, true] true`
- [ ] B. `[a12, b-7-2.3, true] true`
- [ ] C. `[a3, b-7-2.3, true, after close] false`
- [ ] D. `[a3, b-7-2.25, true] true`
- [ ] E. An `IOException` at the last `println`

<details><summary>Show answer</summary>

A. `1 + 2` is computed before it is printed. `%.1f` rounds 2.25 to one decimal. Writing after `close()` throws nothing: the text is lost, and the writer records the failure, which `checkError()` reports. B concatenates 1 and 2. C writes after closing. D ignores the precision. E expects an exception, which the print classes never throw.

[Read more](#printstream-and-printwriter)
</details>

<br>

9. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class Q09 {
    public static void main(String[] args) throws IOException {
        String text = "naïve";
        byte[] utf8 = text.getBytes(StandardCharsets.UTF_8);
        byte[] latin = text.getBytes(StandardCharsets.ISO_8859_1);
        String wrong = new String(utf8, StandardCharsets.ISO_8859_1);
        String right = new String(latin, StandardCharsets.ISO_8859_1);
        System.out.println(text.length() + " " + utf8.length + " " + latin.length + " " + wrong.length() + " "
                + right.equals(text) + " " + wrong.equals(text));
    }
}
```

- [ ] A. `5 6 5 6 true false`
- [ ] B. `5 5 5 5 true true`
- [ ] C. `5 6 5 5 true true`
- [ ] D. `5 6 6 6 false false`
- [ ] E. `5 10 5 10 true false`

<details><summary>Show answer</summary>

A. The text has five characters. In UTF-8 the `ï` takes two bytes, six in all; in ISO-8859-1 every character takes one. Six UTF-8 bytes read as ISO-8859-1 give six characters, which is not the original text. The ISO bytes read as ISO give it back. B thinks a character is always a byte. C lets the wrong charset repair itself. D gives ISO-8859-1 two bytes for the accent. E counts two bytes per character.

[Read more](#character-streams)
</details>

<br>

10. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class Q10 {
    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("unit34-", ".txt");
        try (FileWriter writer = new FileWriter(file.toFile())) {
            writer.write("A");
        }
        try (FileWriter writer = new FileWriter(file.toFile(), true)) {
            writer.write("B");
        }
        try (FileOutputStream output = new FileOutputStream(file.toFile())) {
            output.write(67);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardOpenOption.APPEND)) {
            writer.write("D");
        }
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            writer.write("E");
            writer.write("F");
        }
        try (FileOutputStream output = new FileOutputStream(file.toFile(), true)) {
            output.write(71);
        }
        System.out.println(Files.readString(file));
        Files.delete(file);
    }
}
```

- [ ] A. `EFG`
- [ ] B. `ABCDEFG`
- [ ] C. `CDEFG`
- [ ] D. `ABEFG`
- [ ] E. `G`

<details><summary>Show answer</summary>

A. The second writer appends: `AB`. The `FileOutputStream` without the append flag empties the file and writes the byte 67: `C`. The buffered writer with `APPEND` adds `D`: `CD`. `Files.newBufferedWriter` without options truncates: `EF`. The last stream appends 71: `EFG`. B appends everywhere. C misses the truncation by the writer without options. D misses the truncation by the first `FileOutputStream`. E lets the last stream truncate.

[Read more](#byte-streams)
</details>

## Practice Lab

Write `ImportReader.java` in a folder of your own: one class with a `main` method, a nested record and three static methods. It works on a temporary file from `Files.createTempFile("import-", ".txt")` and deletes it at the end.

1. The record `Row` has an order id, a quantity and a note.
2. `writeRows(Path file, List<String> lines)` writes each line with a `BufferedWriter` around a `FileWriter` for UTF-8, and a `newLine()` after each.
3. `readRows(Path file)` reads the file with a `BufferedReader` and the standard loop. It skips blank lines. From each other line it takes, with a `Scanner` on that line, the first token as order id, the next as quantity, and the rest of the line, stripped, as note. A line may end after the quantity.
4. `copyBytes(Path file)` copies the file into a `ByteArrayOutputStream` through a buffer of 8 bytes, with a loop over `read(byte[])`, and returns the bytes.
5. In `main`, write four lines: `O-500 2 café table`, with the `é` written as `é` in your source; an empty line; `O-501 10`; and `O-502 1 fragile, this side up`.
6. Read the rows. Print how many there are, the sum of the quantities, the notes of the second and third row in brackets, and the length of the first note.
7. Copy the bytes and decode them as UTF-8. Print the number of bytes, the number of characters, the size of the file, and the number of lines of the text.
8. Print a report through a `PrintWriter` around a `StringWriter`: for each row the order id left-aligned in six columns and the quantity right-aligned in three, and a last line `TOTAL` with the sum in the same format. Print the report's lines as a list.
9. Write down the three lines you expect before you run it with `java ImportReader.java`. Why do bytes and characters differ by one?
10. In `copyBytes`, write the whole buffer on each pass instead of `count` bytes. How does the byte count change, and why is it now a multiple of 8?

Try it before you open the model solution in [`solution/ImportReader.java`](solution/ImportReader.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 35](../35-serialization/unit-35.md) uses byte streams for a special purpose: writing whole objects to a stream and reading them back.
