[Index](../README.md) | Previous: [32 Formatting, Locales, and Resource Bundles](../32-formatting-locales-and-resources/unit-32.md) | Next: [34 Byte and Character I/O](../34-byte-and-character-io/unit-34.md)

# Paths, Files, Attributes, and Traversal

| | |
| --- | --- |
| Exam objective | Using Java I/O API: construct, traverse, create, read, and write `Path` objects and their properties using the `java.nio.file` API. |
| Prerequisites | [Unit 18](../18-exception-basics/unit-18.md) (checked exceptions), [Unit 19](../19-try-with-resources/unit-19.md) (try-with-resources) and [Unit 28](../28-stream-pipelines/unit-28.md) (streams). |
| Study time | About 4.5 hours: 1.5 hours of reading, 1.5 hours for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can take a `Path` apart and combine paths with `resolve`, `relativize` and `normalize`, and give the result as text. You can say which operations look at the file system and which only handle names. You can create, copy, move and delete files and folders and name the exception for each way in which that fails. You can read and write a whole file in one call. And you can list a folder, walk a tree of folders and search it.

## First Mental Model

Two things have to be kept apart: the name of a file, and the file.

A `Path` is a name. It is a sequence of folder names that ends, usually, with a file name: `exports/2026/orders.csv`. Creating a `Path` object creates nothing on the disk and checks nothing. A path to a file that does not exist is a perfectly good path, just as an address is a good address before the house is built. Most methods of `Path` are operations on names: cut off the last part, glue two paths together, remove the `..` parts. They would give the same result on a computer with an empty disk.

The class `Files` goes to the disk. Its static methods take paths and do something with what the paths refer to: ask whether it exists, create it, copy it, read it, delete it. These operations can fail for reasons outside the program, a missing folder, a full disk, a file that someone else deleted, and so nearly all of them declare the checked `IOException`.

A path is either **absolute** or **relative**. An absolute path starts at the root of the file system and names one place. A relative path starts from wherever you are: from the folder in which the program was started, unless it is combined with another path.

The examples print relative paths with `/`, as on Linux and macOS. On Windows the same paths print with `\`.

## Vocabulary

| Term | Meaning |
| --- | --- |
| `Path` | An interface for the name of a file or folder. Objects come from `Path.of(...)`. |
| `Files` | A class of static methods that work on the files and folders behind paths. |
| root | The start of an absolute path: `/` on Linux and macOS, `C:\` on Windows. |
| name element | One part of a path between separators. `exports/2026/orders.csv` has three. |
| to resolve | To append one path to another. |
| to relativize | To compute the path that leads from one path to another. |
| to normalize | To remove `.` and `..` elements from a path where that is possible by looking at the names alone. |
| symbolic link | A file that refers to another file or folder. |
| attribute | A property of a file: its size, its time of last change, whether it is a folder. |
| to walk | To visit a folder and everything below it. |

## Run This Unit

Open a terminal in this folder. The main example manages export files in a temporary folder that it creates and removes again: `ExportWorkspace` holds the four paths, `OrderExportFileService` has one method per operation, and `OrderExportFileApplication` runs them.

```sh
javac --release 21 -Xlint:all -Werror ExportWorkspace.java OrderExportFileService.java OrderExportFileApplication.java
java OrderExportFileApplication
```

Expected output:

```text
Normalized: archive
Root entries: [archive, ignored, pending]
CSV files: [archive/O-400-copy.csv, archive/O-401.csv, ignored/secret.csv, pending/O-400.csv]
Copied attributes: size=12 regular=true
Moved: archive/O-401.csv sourceExists=false
Visited directories: [., archive, ignored, pending]
Visited files: [archive/O-400-copy.csv, archive/O-401.csv, pending/O-400.csv]
Workspace removed: true
```

The [Worked Trace](#worked-trace) follows the eight lines.

## Creating Paths

**Rule: `Path.of` builds a path from one string or from several parts; the path has a root or not, and a numbered sequence of name elements that does not include the root.**

`PathParts.java`:

```java
Path relative = Path.of("exports/2026/orders.csv");
Path fromParts = Path.of("exports", "2026", "orders.csv");
Path oldStyle = Paths.get("exports/2026/orders.csv");
Path absolute = Path.of("/data/exports/orders.csv");
```

The first three are equal. `Paths.get` is the older spelling of `Path.of`. `Path` is an interface; there is no `new Path(...)`.

| Method | `exports/2026/orders.csv` | `/data/exports/orders.csv` |
| --- | --- | --- |
| `isAbsolute()` | `false` | `true` |
| `getRoot()` | `null` | `/` |

On Windows the second column is different. An absolute path there also names the drive, as in `C:\data\exports\orders.csv`. `/data/exports/orders.csv` has a root, `\`, but no drive, so `isAbsolute()` is `false` for it. The program therefore asks `relative.toAbsolutePath()`, which is absolute on every system.
| `getFileName()` | `orders.csv` | `orders.csv` |
| `getParent()` | `exports/2026` | `/data/exports` |
| `getNameCount()` | 3 | 3: the root is not counted |
| `getName(0)` | `exports` | `data` |
| `subpath(1, 3)` | `2026/orders.csv` | `exports/orders.csv`: never absolute |

`getFileName()` is the last element, whether it names a file or a folder. `getParent()` is everything before it, and `null` for a path of one element. The indexes of `getName` and `subpath` start at 0, and the end index of `subpath` is excluded. An index out of range throws `IllegalArgumentException`.

`startsWith` and `endsWith` on a `Path` compare whole name elements:

```java
System.out.println(relative.startsWith("exports") + " " + relative.startsWith("exp") + " "
        + relative.endsWith("orders.csv") + " " + relative.endsWith("2026/orders.csv") + " "
        + relative.endsWith(".csv") + " " + relative.toString().endsWith(".csv"));
```

`relative.endsWith(".csv")` is `false`: no element is named `.csv`. To test the extension, convert to a `String` first.

```sh
javac --release 21 -Xlint:all -Werror PathParts.java
java PathParts
```

Expected output:

```text
exports/2026/orders.csv true true false true
orders.csv exports/2026 null 3 exports orders.csv exports/2026 2026/orders.csv
orders.csv /data/exports / 3 data exports/orders.csv
null 1 0 null 1
true false true true false true
[exports][2026][orders.csv]
```

## Resolve, Relativize, Normalize, and Real Paths

**Rule: `a.resolve(b)` appends `b` to `a`; if `b` is absolute, the result is `b` alone.**

`PathOperations.java`, with `base` as `exports/2026`:

| Call | Result |
| --- | --- |
| `base.resolve("orders.csv")` | `exports/2026/orders.csv` |
| `base.resolve("/tmp/orders.csv")` | `/tmp/orders.csv`: an absolute argument replaces the base |
| `base.resolve("")` | `exports/2026` |
| `base.resolveSibling("2027")` | `exports/2027`: resolved against the parent |
| `base.resolve("..").resolve("2027")` | `exports/2026/../2027`: nothing is simplified |

**Rule: `a.relativize(b)` gives the relative path that leads from `a` to `b`; both must be relative or both absolute.**

Count how many levels you must go up from `a` to reach the common part, write that many `..`, then the rest of `b`:

| From `a` | To `b` | `a.relativize(b)` |
| --- | --- | --- |
| `exports/2026` | `exports/archive/old.csv` | `../archive/old.csv` |
| `exports/archive/old.csv` | `exports/2026` | `../../2026` |
| `/a/b` | `/a/c` | `../c` |
| `exports/2026` | `/data/orders.csv` | `IllegalArgumentException` |

`relativize` treats `a` as a folder, also when its last element looks like a file name. It is the inverse of `resolve`: `a.resolve(a.relativize(b))`, normalized, is `b`.

**Rule: `normalize()` removes `.` elements and cancels each `..` against the element before it. It works on the names alone and never looks at the disk.**

| Path | Normalized |
| --- | --- |
| `exports/./2026/../archive/old.csv` | `exports/archive/old.csv` |
| `../exports/../../orders.csv` | `../../orders.csv`: a leading `..` has nothing to cancel and stays |
| `a/b/../..` | the empty path |
| `/a/../../b` | `/b`: there is nothing above the root |

Two paths to the same file are equal only if their elements are equal. `Path.of("a/./b")` does not equal `Path.of("a/b")` until it is normalized.

`resolve`, `relativize` and `normalize` do not shorten or check anything unless asked; `resolve` followed by `normalize` is the usual pair.

**Rule: `toAbsolutePath()` puts the current folder in front of a relative path, without checking anything; `toRealPath()` asks the file system for the true path, and throws if the file does not exist.**

| Method | Looks at the disk? | Removes `.` and `..`? | Follows symbolic links? | Missing file |
| --- | --- | --- | --- | --- |
| `normalize()` | no | yes | no | no problem |
| `toAbsolutePath()` | no | no | no | no problem |
| `toRealPath()` | yes | yes | yes | `NoSuchFileException` |

`toRealPath()` declares `IOException`. It is the only method of `Path` in this unit that does.

```sh
javac --release 21 -Xlint:all -Werror PathOperations.java
java PathOperations
```

Expected output:

```text
exports/2026/orders.csv exports/2026/q1/orders.csv /tmp/orders.csv exports/2026 exports/2027 exports/2026/../2027
../archive/old.csv ../../2026 true ../c exports/archive/old.csv
relativize needs two paths of the same kind
exports/archive/old.csv ../../orders.csv true /b false true
true no-such-file.txt true
toRealPath needs an existing file
orders.csv true
```

## Creating, Copying, Moving, Deleting

**Rule: the operations of `Files` that change the disk do exactly one thing and throw a specific subclass of `IOException` when the starting situation is wrong; they do not create missing folders and do not overwrite.**

`FileOperations.java` works in a temporary folder:

| Call | Does | Throws when |
| --- | --- | --- |
| `Files.createFile(path)` | creates an empty file | the file exists: `FileAlreadyExistsException`; the parent folder is missing: `NoSuchFileException` |
| `Files.createDirectory(path)` | creates one folder | it exists: `FileAlreadyExistsException`; the parent is missing: `NoSuchFileException` |
| `Files.createDirectories(path)` | creates the folder and all missing parents | never for a folder that exists already |
| `Files.copy(source, target)` | copies a file | the target exists: `FileAlreadyExistsException` |
| `Files.move(source, target)` | moves or renames | the target exists: `FileAlreadyExistsException` |
| `Files.delete(path)` | deletes a file or an empty folder | it is missing: `NoSuchFileException`; the folder is not empty: `DirectoryNotEmptyException` |
| `Files.deleteIfExists(path)` | the same, returning whether something was deleted | the folder is not empty: `DirectoryNotEmptyException` |

All of these are checked exceptions, subclasses of `IOException`.

`copy` and `move` take options. `StandardCopyOption.REPLACE_EXISTING` allows them to overwrite the target:

```java
Files.copy(order, copy, StandardCopyOption.REPLACE_EXISTING);
```

Three details of `copy` and `move`:

- The target is the path of the new file itself, not the folder to put it in. `Files.copy(file, folder)` tries to create a file with the folder's name and fails because that name is taken.
- Copying a folder copies the folder alone, as an empty folder. Its content is not copied. The file prints `true false` for the copied folder and a subfolder of the original.
- Moving a folder moves it with its content, since on one disk a move is only a change of name.

```sh
javac --release 21 -Xlint:all -Werror FileOperations.java
java FileOperations
```

Expected output:

```text
pending archive/2026/q1 pending/O-1.csv true
createFile: the file exists
createDirectory: the parent is missing
archive/2026/q1/O-1-copy.csv O-1,READY true
copy: the target exists
O-1,SHIPPED
archive/2026/q1/O-1.csv false true
true false
delete: the folder is not empty
delete: no such file
false true false
```

## Reading and Writing Small Files

**Rule: `Files.writeString` and `Files.write` create the file or replace its content, unless options say otherwise; `Files.readString`, `readAllLines` and `readAllBytes` read the whole file into memory.**

`ReadWrite.java`:

```java
Files.writeString(file, "O-1,READY\nO-2,HOLD\n");
String text = Files.readString(file);
List<String> lines = Files.readAllLines(file);
```

| Method | Returns or takes |
| --- | --- |
| `Files.readString(path)` | the content as one `String` |
| `Files.readAllLines(path)` | a `List<String>`, one per line, without the line ends |
| `Files.readAllBytes(path)` | a `byte[]` |
| `Files.lines(path)` | a `Stream<String>` that reads lazily; it holds the file open and belongs in a try-with-resources |
| `Files.writeString(path, text, options...)` | writes a text |
| `Files.write(path, lines, options...)` | writes each element of a collection as a line |
| `Files.write(path, bytes, options...)` | writes a `byte[]` |

Without options, writing means: create the file if it is missing, and if it exists, throw its content away first. That is `CREATE` and `TRUNCATE_EXISTING` together. When you give options yourself, only those apply:

| `StandardOpenOption` | Meaning |
| --- | --- |
| `CREATE` | Create the file if it does not exist. |
| `CREATE_NEW` | Create the file, and throw `FileAlreadyExistsException` if it exists. |
| `APPEND` | Write at the end. Alone, it does not create a missing file: `NoSuchFileException`. |
| `TRUNCATE_EXISTING` | Empty the file first. |

`readAllLines` and `Files.lines` differ in when the reading happens. `readAllLines` reads everything at once and returns a list. `lines` returns a stream that reads as it goes, which suits large files and requires closing.

Reading a file that does not exist throws `NoSuchFileException`.

```sh
javac --release 21 -Xlint:all -Werror ReadWrite.java
java ReadWrite
```

Expected output:

```text
19 [O-1,READY, O-2,HOLD] 2 19
[O-3,NEW]
[O-3,NEW, O-4,NEW, O-5,NEW, O-6,HOLD]
3
CREATE_NEW: the file exists
APPEND alone does not create a file
reading a missing file throws
33 -1
```

The sizes are those of Linux and macOS, where a line end is one byte, `\n`. On Windows `Files.write(path, lines)` ends each line with two bytes, `\r\n`, and the last line starts with `35` when you run the program by hand. The verifier starts every program with the system property `line.separator` set to `\n`, so it sees `33` on every system.

## Testing and Attributes

**Rule: the test methods of `Files`, `exists`, `isDirectory`, `isRegularFile` and their relatives, return `false` for a path that leads nowhere and throw nothing; the methods that read a property, such as `size`, throw `IOException`.**

`Attributes.java` asks about a file, a folder and a path to nothing:

| Method | File | Folder | Missing |
| --- | --- | --- | --- |
| `Files.exists(path)` | `true` | `true` | `false` |
| `Files.notExists(path)` | `false` | `false` | `true` |
| `Files.isRegularFile(path)` | `true` | `false` | `false` |
| `Files.isDirectory(path)` | `false` | `true` | `false` |
| `Files.size(path)` | the size in bytes | not specified | `NoSuchFileException` |

The test methods return a `boolean` and declare no exception. `isReadable`, `isWritable`, `isExecutable`, `isHidden` and `isSymbolicLink` belong to the same group; of these, `isHidden` is the one that declares `IOException`.

To read several properties at once:

```java
BasicFileAttributes attributes = Files.readAttributes(file, BasicFileAttributes.class);
```

The object has `size()`, `isRegularFile()`, `isDirectory()`, `isSymbolicLink()`, `creationTime()`, `lastModifiedTime()`. It is a snapshot taken at the call.

**Rule: `path.equals(other)` compares names; `Files.isSameFile(path, other)` asks whether both lead to the same file.**

```java
Path sameFile = folder.resolve("../pending/./O-1.csv");
System.out.println(file.equals(sameFile) + " " + Files.isSameFile(file, sameFile) + " "
        + Files.isSameFile(missing, missing));
```

The two paths are different names for one file: `equals` is `false`, `isSameFile` is `true`. `isSameFile` first compares the paths with `equals` and returns `true` at once if they are equal, without touching the disk; that is why it answers for a missing file compared with itself. If the paths differ, it goes to the disk, follows symbolic links, and throws `NoSuchFileException` if a file is missing.

```sh
javac --release 21 -Xlint:all -Werror Attributes.java
java Attributes
```

Expected output:

```text
file:    true false true false true false
folder:  true false true
missing: false true false false
9 9 true false true true
false true true
isSameFile looks at the files, and one is missing
size of a missing file throws
```

## Listing and Searching

**Rule: `Files.list` gives the entries of one folder; `Files.walk` gives the folder itself and everything below it, depth first; `Files.find` walks and keeps what a test accepts. All three return a stream that must be closed.**

`Listing.java` builds this tree:

```text
.
├── archive
│   ├── 2026
│   │   └── O-2.csv
│   └── O-0.csv
├── pending
│   └── O-1.csv
└── readme.txt
```

| Call | Result |
| --- | --- |
| `Files.list(root)` | `archive`, `pending`, `readme.txt`: one level, the folder itself not included |
| `Files.walk(root)` | all eight: the root, three folders, four files |
| `Files.walk(root, 1)` | the root and its three entries |
| `Files.walk(root, 0)` | the root alone |
| `Files.find(root, 2, test)` | what the test accepts among the paths at most two levels down |

The number is the maximum depth: 0 is the starting folder alone, 1 adds its entries. `walk` without a depth goes all the way down. `find` requires the depth; `Integer.MAX_VALUE` means no limit.

The test of `find` is a `BiPredicate` that receives each path together with its `BasicFileAttributes`, so it can ask for the kind and size without another trip to the disk:

```java
try (Stream<Path> found = Files.find(root, 2,
        (path, attributes) -> attributes.isRegularFile() && path.toString().endsWith(".csv"))) {
```

`O-2.csv` is three levels down and is not found with the depth 2.

The streams hold a folder open, so each is used in a try-with-resources statement. The order in which entries of one folder arrive is not specified; the file sorts the names before printing. `walk` does not follow symbolic links unless given `FileVisitOption.FOLLOW_LINKS`.

There is an older way to walk, `Files.walkFileTree` with a visitor object whose methods are called for each folder and file. The main example uses it, and the trace explains it.

```sh
javac --release 21 -Xlint:all -Werror Listing.java
java Listing
```

Expected output:

```text
list:   [archive, pending, readme.txt]
walk:   [., archive, archive/2026, archive/2026/O-2.csv, archive/O-0.csv, pending, pending/O-1.csv, readme.txt]
walk 1: [., archive, pending, readme.txt]
walk 0: [.]
find 2: [archive/O-0.csv, pending/O-1.csv]
find:   [archive/2026/O-2.csv]
4
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: resolving an absolute path.**

```java
Path exports = Path.of("exports/2026");
System.out.println(exports.resolve("/orders.csv"));
```

Prints `/orders.csv`: the leading slash makes the argument absolute, and the base is dropped. Fix: `resolve("orders.csv")`.

**Trap 2: `relativize` between a relative and an absolute path.**

```java
Path relative = Path.of("exports/2026");
Path absolute = Path.of("/data/exports/2026/orders.csv");
System.out.println(relative.relativize(absolute));
```

Throws `IllegalArgumentException`. Fix: two paths of the same kind.

**Trap 3: comparing paths that are not normalized.**

```java
Path first = Path.of("exports/./2026/../2026/orders.csv");
Path second = Path.of("exports/2026/orders.csv");
System.out.println(first.equals(second));
```

Prints `false`. Fix: `first.normalize().equals(second)`.

**Trap 4: `createDirectory` for a folder whose parent is missing.**

```java
Files.createDirectory(root.resolve("archive/2026"));
```

Throws `NoSuchFileException`. Fix: `createDirectories`.

**Trap 5: copying onto an existing file.**

```java
Files.copy(order, backup);
```

Throws `FileAlreadyExistsException`. Fix: `StandardCopyOption.REPLACE_EXISTING`.

**Trap 6: deleting a folder that has content.**

```java
Path archive = Files.createDirectory(root.resolve("archive"));
Files.writeString(archive.resolve("order.csv"), "x");
Files.delete(archive);
```

Throws `DirectoryNotEmptyException`. Fix: delete the content first.

**Trap 7: ignoring the result of `resolve`.**

```java
Path folder = Path.of("exports");
folder.resolve("2026");
folder.normalize();
System.out.println(folder);
```

Prints `exports`. A `Path` is immutable. Fix: `folder = folder.resolve("2026");`.

**Trap 8: `toRealPath` on a path to nothing.**

```java
Path order = Path.of("no-such-folder-33/order.csv");
System.out.println(order.toAbsolutePath().isAbsolute());
System.out.println(order.toRealPath().isAbsolute());
```

Prints `true`, then throws `NoSuchFileException`. Fix: test with `Files.exists` first, or use `toAbsolutePath().normalize()` when the file need not exist.

**Trap 9: a `Files` method without handling `IOException`.**

```java
public static void main(String[] args) {
    System.out.println(Files.exists(Path.of("Trap09.java")));
    System.out.println(Files.size(Path.of("Trap09.java")) > 0);
}
```

```text
error: unreported exception IOException; must be caught or declared to be thrown
```

The error is at `size`. `exists` declares nothing. Fix: `throws IOException`.

## Worked Trace

`createWorkspace` makes a temporary folder with three subfolders, `pending`, `archive` and `ignored`. Then:

| Line of output | Operation | Why |
| --- | --- | --- |
| `Normalized: archive` | `root.resolve("pending").resolve("..").resolve("archive").normalize()`, shown relative to the root | `pending/..` cancels out. |
| `Root entries: [archive, ignored, pending]` | `Files.list(root)`, sorted | One level. |
| `CSV files: [archive/O-400-copy.csv, archive/O-401.csv, ignored/secret.csv, pending/O-400.csv]` | `Files.find(root, 2, ...)` | By then `O-400.csv` has been copied into the archive under a new name, and `O-401.csv` has been moved there. The file in `ignored` is found too: `find` knows nothing of the name. |
| `Copied attributes: size=12 regular=true` | `Files.readAttributes(copy, BasicFileAttributes.class, ...)` | `O-400,READY` and a line end are 12 bytes. |
| `Moved: archive/O-401.csv sourceExists=false` | `Files.move` | A move leaves nothing behind. |
| `Visited directories: [., archive, ignored, pending]` | `Files.walkFileTree` | See below. |
| `Visited files: [archive/O-400-copy.csv, archive/O-401.csv, pending/O-400.csv]` | the same walk | `secret.csv` is missing. |
| `Workspace removed: true` | a second `walkFileTree`, in `finally` | Files first, then each folder after its content. |

`Files.walkFileTree(start, visitor)` calls methods of the visitor as it goes: `preVisitDirectory` before it enters a folder, `visitFile` for each file, `postVisitDirectory` when it leaves a folder. Each method returns a `FileVisitResult` that steers the walk. The first walk returns `SKIP_SUBTREE` from `preVisitDirectory` for the folder `ignored`: the folder itself has been seen, which is why it is in the list of directories, and its content is not visited. The second walk deletes each file in `visitFile` and each folder in `postVisitDirectory`, when it is already empty; that order is what `Files.delete` requires.

The service writes with `StandardOpenOption.CREATE` and `TRUNCATE_EXISTING`, which is the default spelled out, and copies with `REPLACE_EXISTING` and `COPY_ATTRIBUTES`, the latter keeping the time of last change.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`. The files that touch the disk work in a temporary folder and remove it.

1. What does this code print? (Objective: Using Java I/O API)

```java
import java.nio.file.Path;

public class Q01 {
    public static void main(String[] args) {
        Path path = Path.of("/shop/exports/2026/orders.csv");
        System.out.println(path.getNameCount() + " " + path.getName(0) + " " + path.getFileName() + " "
                + path.getParent().getFileName() + " " + path.subpath(1, 3) + " " + path.getRoot() + " "
                + path.getParent().getParent().getNameCount());
    }
}
```

- [ ] A. `4 shop orders.csv 2026 exports/2026 / 2`
- [ ] B. `5 / orders.csv 2026 exports/2026 / 3`
- [ ] C. `4 shop orders.csv 2026 exports/2026/orders.csv / 2`
- [ ] D. `4 shop orders.csv exports /exports/2026 / 2`
- [ ] E. `4 shop orders.csv 2026 shop/exports / 2`

<details><summary>Show answer</summary>

A. The root is not a name element, so there are four, and element 0 is `shop`. The parent's file name is the last folder, `2026`. `subpath(1, 3)` takes the elements 1 and 2 and is relative. Two levels up is `/shop/exports`, with two elements. B counts the root. C includes the end index. D mixes up the parent's name and makes the subpath absolute. E starts the subpath at 0.

[Read more](#creating-paths)
</details>

<br>

2. What does this code print? (Objective: Using Java I/O API)

```java
import java.nio.file.Path;

public class Q02 {
    public static void main(String[] args) {
        Path base = Path.of("shop/exports");
        System.out.println(base.resolve("2026/a.csv") + " " + base.resolve("/tmp/a.csv") + " "
                + base.resolveSibling("imports") + " " + base.resolve("../a.csv") + " "
                + base.resolve("../a.csv").normalize() + " " + Path.of("/tmp").resolve(base));
    }
}
```

- [ ] A. `shop/exports/2026/a.csv /tmp/a.csv shop/imports shop/exports/../a.csv shop/a.csv /tmp/shop/exports`
- [ ] B. `shop/exports/2026/a.csv shop/exports/tmp/a.csv shop/imports shop/a.csv shop/a.csv /tmp/shop/exports`
- [ ] C. `shop/exports/2026/a.csv /tmp/a.csv shop/exports/imports shop/exports/../a.csv shop/a.csv /tmp/shop/exports`
- [ ] D. `shop/exports/2026/a.csv /tmp/a.csv shop/imports shop/exports/../a.csv shop/a.csv shop/exports`
- [ ] E. `shop/exports/2026/a.csv /tmp/a.csv shop/imports shop/exports/../a.csv shop/exports/a.csv /tmp/shop/exports`

<details><summary>Show answer</summary>

A. A relative argument is appended. An absolute argument replaces the base. `resolveSibling` replaces the last element. `resolve` keeps the `..` as written; `normalize` then cancels it against `exports`. An absolute base with a relative argument gives an absolute result. B appends the absolute path and normalizes without being asked. C appends the sibling. D lets a relative argument replace the base. E drops the `..` without cancelling anything.

[Read more](#resolve-relativize-normalize-and-real-paths)
</details>

<br>

3. What does this code print? (Objective: Using Java I/O API)

```java
import java.nio.file.Path;

public class Q03 {
    public static void main(String[] args) {
        Path a = Path.of("shop/exports/2026");
        Path b = Path.of("shop/imports/a.csv");
        Path c = Path.of("shop");
        System.out.println(a.relativize(b) + " " + b.relativize(a) + " " + c.relativize(a) + " " + a.relativize(c)
                + " " + a.resolve(a.relativize(b)).normalize().equals(b));
    }
}
```

- [ ] A. `../../imports/a.csv ../../exports/2026 exports/2026 ../.. true`
- [ ] B. `../imports/a.csv ../exports/2026 exports/2026 ../.. true`
- [ ] C. `imports/a.csv exports/2026 exports/2026 shop true`
- [ ] D. `../../imports/a.csv ../exports/2026 exports/2026 ../.. true`
- [ ] E. An `IllegalArgumentException`

<details><summary>Show answer</summary>

A. From `shop/exports/2026` two steps up lead to `shop`, then down to `imports/a.csv`. From `shop/imports/a.csv`, which is treated as a folder, it is also two steps up to `shop`. From `shop` to `a` no step up is needed. From `a` to `shop` it is two steps up and nothing down. Resolving the first result against `a` and normalizing gives `b` again. B and D count one step too few. C leaves the steps out. E is wrong: all paths are relative.

[Read more](#resolve-relativize-normalize-and-real-paths)
</details>

<br>

4. What does this code print? (Objective: Using Java I/O API)

```java
import java.nio.file.Path;

public class Q04 {
    public static void main(String[] args) {
        System.out.println(Path.of("orders/../archive/./x.txt").normalize().getNameCount() + " "
                + Path.of("a/b/../../c").normalize() + " " + Path.of("../a/../b").normalize() + " "
                + Path.of("/a/b/../../../c").normalize() + " " + Path.of("a/./b/.").normalize() + " "
                + Path.of("a/..").normalize().getNameCount());
    }
}
```

- [ ] A. `2 c ../b /c a/b 1`
- [ ] B. `5 c ../b /c a/b 0`
- [ ] C. `2 c b /c a/b 1`
- [ ] D. `2 c ../b /../c a/b 1`
- [ ] E. `2 a/c ../b /c a/b/. 1`

<details><summary>Show answer</summary>

A. `orders/..` cancels and the `.` goes: `archive/x.txt`, two elements. `a/b/../..` cancels completely, leaving `c`. A leading `..` cannot be cancelled and stays; `a/..` after it cancels. Above the root there is nothing, so the surplus `..` disappears. All `.` elements go. `a/..` normalizes to the empty path, which counts as one empty element. B does not normalize and counts zero. C drops the leading `..`. D keeps a `..` above the root. E cancels too little.

[Read more](#resolve-relativize-normalize-and-real-paths)
</details>

<br>

5. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import java.nio.file.FileSystemException;

public class Q05 {
    public static void main(String[] args) throws IOException {
        Path root = Files.createTempDirectory("unit33-");
        try {
            Path file = root.resolve("a.txt");
            Path folder = root.resolve("x/y");
            for (int attempt = 1; attempt <= 7; attempt++) {
                try {
                    Object result = switch (attempt) {
                        case 1 -> Files.createFile(file).getFileName();
                        case 2 -> Files.createFile(file).getFileName();
                        case 3 -> Files.createDirectory(folder).getFileName();
                        case 4 -> Files.createDirectories(folder).getFileName();
                        case 5 -> Files.deleteIfExists(root.resolve("b.txt"));
                        case 6 -> Files.copy(file, folder).getFileName();
                        default -> Files.move(file, folder.resolve("a.txt")).getFileName();
                    };
                    System.out.print(attempt + ":" + result + " ");
                } catch (FileSystemException problem) {
                    System.out.print(attempt + ":" + problem.getClass().getSimpleName() + " ");
                }
            }
            System.out.println(Files.exists(file));
        } finally {
            try (Stream<Path> paths = Files.walk(root)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }
}
```

- [ ] A. `1:a.txt 2:FileAlreadyExistsException 3:NoSuchFileException 4:y 5:false 6:FileAlreadyExistsException 7:a.txt false`
- [ ] B. `1:a.txt 2:a.txt 3:y 4:y 5:false 6:y 7:a.txt false`
- [ ] C. `1:a.txt 2:FileAlreadyExistsException 3:NoSuchFileException 4:y 5:NoSuchFileException 6:FileAlreadyExistsException 7:a.txt false`
- [ ] D. `1:a.txt 2:FileAlreadyExistsException 3:NoSuchFileException 4:y 5:false 6:y 7:a.txt true`
- [ ] E. `1:a.txt 2:FileAlreadyExistsException 3:NoSuchFileException 4:y 5:false 6:FileAlreadyExistsException 7:a.txt true`

<details><summary>Show answer</summary>

A. The second `createFile` finds the file there. `createDirectory` for `x/y` fails because `x` is missing; `createDirectories` creates both. `deleteIfExists` returns `false` for a missing file. `Files.copy(file, folder)` tries to create something named like the existing folder. The move succeeds, and afterwards the file is gone from its old place. B lets everything pass. C lets `deleteIfExists` throw. D copies into the folder and leaves the source after a move. E leaves the source after a move.

[Read more](#creating-copying-moving-deleting)
</details>

<br>

6. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class Q06 {
    public static void main(String[] args) throws IOException {
        Path root = Files.createTempDirectory("unit33-");
        try {
            Path file = root.resolve("log.txt");
            Files.writeString(file, "a\nb\n");
            Files.writeString(file, "c\n");
            Files.writeString(file, "d\n", StandardOpenOption.APPEND);
            Files.write(file, List.of("e", "f"), StandardOpenOption.APPEND);
            long withF;
            try (Stream<String> lines = Files.lines(file)) {
                withF = lines.filter(line -> line.compareTo("d") > 0).count();
            }
            System.out.println(Files.readAllLines(file) + " " + Files.readString(file).length() + " " + withF);
        } finally {
            try (Stream<Path> paths = Files.walk(root)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }
}
```

- [ ] A. `[c, d, e, f] 8 2`
- [ ] B. `[a, b, c, d, e, f] 12 2`
- [ ] C. `[c, d, e, f] 4 2`
- [ ] D. `[c, d, ef] 6 2`
- [ ] E. `[c, d, e, f] 8 3`

<details><summary>Show answer</summary>

A. The second `writeString` has no options and replaces the content. The next two calls append; `Files.write` with a list puts each element on a line of its own. Four lines of one letter and a line end each make eight characters. Two lines are greater than `d`: `e` and `f`. B appends where the default truncates. C does not count the line ends. D joins the list elements. E counts `d` as greater than itself.

[Read more](#reading-and-writing-small-files)
</details>

<br>

7. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

public class Q07 {
    public static void main(String[] args) throws IOException {
        Path root = Files.createTempDirectory("unit33-");
        try {
            Path folder = Files.createDirectory(root.resolve("data"));
            Path file = Files.writeString(folder.resolve("a.txt"), "12345");
            Path other = folder.resolve("../data/a.txt");
            Path missing = folder.resolve("b.txt");
            System.out.println(Files.isRegularFile(file) + " " + Files.isDirectory(folder) + " "
                    + Files.isRegularFile(missing) + " " + Files.notExists(missing) + " " + Files.size(file) + " "
                    + file.equals(other) + " " + Files.isSameFile(file, other) + " "
                    + file.equals(other.normalize()));
        } finally {
            try (Stream<Path> paths = Files.walk(root)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }
}
```

- [ ] A. `true true false true 5 false true true`
- [ ] B. `true true false true 5 true true true`
- [ ] C. `true true false false 5 false true true`
- [ ] D. `true true false true 5 false false true`
- [ ] E. `true true false true 5 false true false`

<details><summary>Show answer</summary>

A. A file is a regular file, a folder a directory; a path to nothing is neither, and `notExists` is `true` for it. Five characters are five bytes. `file` and `other` name the same file with different elements: `equals` is `false`, `isSameFile` is `true`, and after `normalize` the names agree. B lets `equals` look at the disk. C gets `notExists` wrong. D lets `isSameFile` compare names. E thinks normalizing does not help.

[Read more](#testing-and-attributes)
</details>

<br>

8. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

public class Q08 {
    public static void main(String[] args) throws IOException {
        Path root = Files.createTempDirectory("unit33-");
        try {
            Files.createDirectories(root.resolve("a/b"));
            Files.writeString(root.resolve("one.txt"), "x");
            Files.writeString(root.resolve("a/two.txt"), "x");
            Files.writeString(root.resolve("a/b/three.txt"), "x");
            long listed;
            long walked;
            long walkedOne;
            long found;
            try (Stream<Path> stream = Files.list(root)) {
                listed = stream.count();
            }
            try (Stream<Path> stream = Files.walk(root)) {
                walked = stream.count();
            }
            try (Stream<Path> stream = Files.walk(root, 1)) {
                walkedOne = stream.count();
            }
            try (Stream<Path> stream = Files.find(root, 2, (path, attributes) -> attributes.isRegularFile())) {
                found = stream.count();
            }
            System.out.println(listed + " " + walked + " " + walkedOne + " " + found);
        } finally {
            try (Stream<Path> paths = Files.walk(root)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }
}
```

- [ ] A. `2 6 3 2`
- [ ] B. `3 6 3 2`
- [ ] C. `2 5 2 2`
- [ ] D. `2 6 3 3`
- [ ] E. `2 3 3 2`

<details><summary>Show answer</summary>

A. The root has two entries, `a` and `one.txt`; `list` does not include the root. `walk` gives the root, `a`, `a/b` and the three files: six. With depth 1 it gives the root and its two entries. `find` with depth 2 sees `one.txt` at level 1 and `a/two.txt` at level 2; `three.txt` is at level 3. B counts the root in `list`. C leaves the root out of `walk`. D finds the file at level 3. E counts only files in `walk`.

[Read more](#listing-and-searching)
</details>

<br>

9. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

public class Q09 {
    public static void main(String[] args) throws IOException {
        Path root = Files.createTempDirectory("unit33-");
        try {
            Path source = Files.createDirectory(root.resolve("source"));
            Files.writeString(source.resolve("a.txt"), "x");
            Path target = Files.copy(source, root.resolve("target"));
            Path moved = Files.move(source, root.resolve("moved"));
            System.out.println(Files.isDirectory(target) + " " + Files.exists(target.resolve("a.txt")) + " "
                    + Files.exists(source) + " " + Files.exists(moved.resolve("a.txt")) + " "
                    + root.relativize(moved));
        } finally {
            try (Stream<Path> paths = Files.walk(root)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }
}
```

- [ ] A. `true false false true moved`
- [ ] B. `true true false true moved`
- [ ] C. `true false true true moved`
- [ ] D. `true false false false moved`
- [ ] E. A `DirectoryNotEmptyException`

<details><summary>Show answer</summary>

A. Copying a folder creates an empty folder: the target is a directory, and the file is not in it. Moving the folder takes its content along, and the old name is gone. B copies the content. C leaves the source after a move. D moves an empty folder. E expects that a folder with content cannot be moved; within one file system it can.

[Read more](#creating-copying-moving-deleting)
</details>

<br>

10. What does this code print? (Objective: Using Java I/O API)

```java
import java.nio.file.Path;

public class Q10 {
    public static void main(String[] args) {
        Path path = Path.of("shop/exports/orders.csv");
        System.out.println(path.startsWith("shop") + " " + path.startsWith("sh") + " " + path.endsWith("orders.csv")
                + " " + path.endsWith("csv") + " " + path.endsWith("exports/orders.csv") + " "
                + path.toString().endsWith("csv") + " " + path.equals(Path.of("shop", "exports", "orders.csv")) + " "
                + path.startsWith(Path.of("/shop")));
    }
}
```

- [ ] A. `true false true false true true true false`
- [ ] B. `true true true true true true true false`
- [ ] C. `true false true false true true false false`
- [ ] D. `true false true false true true true true`
- [ ] E. `true false true true true true true false`

<details><summary>Show answer</summary>

A. `startsWith` and `endsWith` on a `Path` compare whole elements: `shop` is one, `sh` and `csv` are not. Two trailing elements match. On the `String`, `endsWith("csv")` compares characters and is `true`. A path from parts equals the same path from one string. A relative path does not start with an absolute one. B compares characters throughout. C makes the two creation forms differ. D ignores the root. E matches part of a file name.

[Read more](#creating-paths)
</details>

## Practice Lab

Write `ExportFolder.java` in a folder of your own: one class with a `main` method and two static methods. Everything happens in a temporary folder from `Files.createTempDirectory("export-")`, which the program removes at the end, also when something fails.

1. `csvFiles(Path root)` returns the paths of all regular files below the root whose names end in `.csv`, relative to the root, as sorted strings. Use `Files.find`.
2. `deleteTree(Path root)` deletes the root with everything in it. Use `Files.walk` and delete in an order in which every folder is empty when its turn comes.
3. In `main`, create the folder `pending` and, in one call, the folders `archive/2026`. Write `O-400,READY` with a line end into `pending/O-400.csv`, and `O-401,HOLD` into `pending/O-401.csv`.
4. Print the first file's path relative to the root, its file name, the name count of that relative path, and the path that leads from `pending` to `archive/2026`.
5. Append the line `O-400,SHIPPED` to the first file. Print its lines and its size.
6. Copy the first file into `archive/2026` under the same name, and move the second file there.
7. Print the result of `csvFiles`, whether the second file still exists at its old place, whether the copy is the same file as `pending/../archive/2026/O-400.csv`, and the parent of the moved file's relative path.
8. Print the sorted names of the root's entries, and whether `archive/2026` is a directory and whether it is a regular file.
9. Delete the first file and then the folder `pending`. Print whether `pending` exists, the result of `deleteIfExists` on it, and `csvFiles` again.
10. After the cleanup, print whether the root is gone. Write down the six lines you expect before you run it with `java ExportFolder.java`. Then swap the two deletions of step 9 and name the exception.

Try it before you open the model solution in [`solution/ExportFolder.java`](solution/ExportFolder.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 34](../34-byte-and-character-io/unit-34.md) opens files as streams of bytes and of characters, for data that does not fit into one `String`, and reads from the console.
