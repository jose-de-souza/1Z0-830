# I/O and NIO.2

## Goal

I/O moves bytes or characters between Java and external resources.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac IoExample.java
java IoExample
```

## Paths and Files

NIO.2 represents a filesystem location with `Path`; `Files` supplies operations such as reading, writing, copying, moving, walking, and testing. `Path` is a description, not necessarily an existing file. `resolve` joins a base path to another path. For compatible paths, `relativize` computes the path needed to get from one to the other. `normalize` removes syntactic `.` and `..` segments without necessarily resolving symbolic links.

The example safely creates a temporary tree, writes, copies, moves, lists, finds, and reads files, then deletes the tree in `finally`. The temporary tree leaves no files behind after the program finishes. Most `Files` methods can throw checked `IOException`, so the example declares it from `main`.

`Files.list` lazily visits one directory level; `Files.walk` recursively traverses a tree; `Files.find` traverses while applying a predicate that also receives basic attributes. Each returns a Stream backed by an open directory resource and therefore belongs in try-with-resources. Traversal order is not a portable sorting guarantee.

`Files.walkFileTree` is the visitor alternative for recursive work. A `FileVisitor` receives callbacks before and after directories and for files or failures. Each callback returns a `FileVisitResult`: `CONTINUE`, `SKIP_SUBTREE`, `SKIP_SIBLINGS`, or `TERMINATE`. It is especially useful when cleanup or error handling differs by entry.

Callback order is lifecycle-oriented: `preVisitDirectory`, callbacks for descendants, then `postVisitDirectory`. The example records this order. A visitor can skip a subtree, continue after a failed entry, or delete files in `visitFile` and their now-empty directory in `postVisitDirectory`. This differs from the lazy Stream API, which is convenient when every visited path receives the same pipeline treatment.

`Files.readAttributes(path, BasicFileAttributes.class)` reads properties such as size, creation time, last-modified time, and whether the entry is a regular file, directory, or symbolic link. `LinkOption.NOFOLLOW_LINKS` inspects a link itself instead of its target. `FileVisitOption.FOLLOW_LINKS` asks recursive traversal to follow symbolic links and can introduce cycles. `toRealPath` requires an existing path and resolves links, while `toAbsolutePath` does not require existence and does not perform the same resolution.

Option families describe different operations. `StandardOpenOption` controls opening or creating content, including `CREATE`, `APPEND`, and `TRUNCATE_EXISTING`. `StandardCopyOption` controls copy or move behavior, including `REPLACE_EXISTING`, `COPY_ATTRIBUTES`, and `ATOMIC_MOVE` where supported. Options are operation-specific; an option from one family is not interchangeable with another.

## I/O Boundaries

Byte streams (`InputStream`/`OutputStream`) handle raw bytes. Character streams (`Reader`/`Writer`) decode or encode text using a charset. Buffered wrappers reduce system calls. Try-with-resources ensures all closeable streams close even when copying fails. Object serialization requires `Serializable`; transient fields are skipped and a compatible serial version governs evolution. Serialization should be treated carefully at trust boundaries because untrusted serialized objects can be dangerous.

## Reading the Example

The program resolves, copies, moves, lists, and finds paths, then reads attributes without following links. Its visitor output labels directory entry, files, and directory exit, making callback nesting observable. The `finally` block deletes children before their parent.

## First Mental Model

A Path names a filesystem location; Files performs work at that location. Separate the path value from whether a file currently exists there.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| Path | A representation of a filesystem location. |
| Files | Utility operations for files and directories. |
| byte stream | An input or output sequence of raw bytes. |
| character stream | Text decoded or encoded through a charset. |

## Exam Traps

- `Files.exists` may return false when access is denied as well as when absent.
- Copying or moving to an existing target fails unless an applicable option such as `REPLACE_EXISTING` is supplied.
- A directory is not a regular file.
- Streams returned by `list`, `walk`, and `find` hold filesystem resources and must be closed.
- `relativize` does not access the filesystem, while `toRealPath` does.
- `postVisitDirectory` occurs after descendants and is therefore the visitor callback used for recursive directory deletion.

## Quiz

1. Which type represents a filesystem location? 

   - [ ] A. `Files` 
   - [ ] B. `Path` 
   - [ ] C. `IOException` 
   - [ ] D. `Reader`

<details>
<summary>Show answer</summary>

B.

</details>

<br>

2. Choose three. Which statements about NIO.2 traversal and options are true?

   - [ ] A. A Stream from `Files.find` should be closed.
   - [ ] B. `FileVisitResult.SKIP_SUBTREE` can prevent visiting a directory's descendants.
   - [ ] C. `StandardCopyOption.REPLACE_EXISTING` is an open option.
   - [ ] D. `LinkOption.NOFOLLOW_LINKS` can inspect a symbolic link itself.

<details>
<summary>Show answer</summary>


A, B, and D. `REPLACE_EXISTING` belongs to `StandardCopyOption`, not `StandardOpenOption`.

</details>

<br>

3. What closes first in nested TWR declarations? 

   - [ ] A. earliest resource 
   - [ ] B. latest resource 
   - [ ] C. random resource 
   - [ ] D. nothing

<details>
<summary>Show answer</summary>

B.

</details>

## Debugging

For a filesystem failure, print the absolute normalized source and target paths, inspect existence and permissions, and check whether the selected copy, open, or link option applies to that operation. Keep the original `IOException`; close traversal Streams, and use `walkFileTree` when per-entry failures need distinct handling.

## Practice Lab

**Challenge:** Create a temporary tree with two files. Copy one with `COPY_ATTRIBUTES`, move the other with `REPLACE_EXISTING`, then use `walkFileTree` to print each regular file's relative path and size from `BasicFileAttributes`. Delete files in `visitFile` and directories in `postVisitDirectory`.

**Verify:** explain why `postVisitDirectory` is the correct deletion point, which operations follow links, and how `resolve` and `relativize` produced the printed paths.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
