[Index](../README.md)

# Paths, Files, Attributes, and Traversal

## Goal

Represent filesystem locations with `Path`, perform file and directory operations through `Files`, inspect attributes and links deliberately, and traverse temporary order-export trees without leaking resources or leaving artifacts behind.

## Run This Unit Independently

Open this directory and compile all source files with Java 21:

```sh
javac --release 21 -Xlint:all -Werror *.java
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

The application creates a unique temporary directory and deletes it in `finally`. Printed paths are relative and use `/`, so the output remains stable across operating systems.

## Vocabulary and Purpose

A `Path` is a value that describes a filesystem location. It does not guarantee that the location exists. `Files` is a utility class whose static methods inspect or change filesystem state.

A path can be **absolute** or **relative**. An absolute path has a filesystem root; a relative path is interpreted against another location, often the process working directory.

A **path element** is one name between separators. In `archive/O-401.csv`, `archive` and `O-401.csv` are elements. The root, parent, and file name are separate path concepts.

**Normalization** removes redundant `.` elements and collapses syntactic `name/..` pairs. It does not access the filesystem and does not resolve symbolic links.

**Attributes** describe an existing entry, such as size, modification time, and whether it is a regular file, directory, or symbolic link.

A **symbolic link** is a filesystem entry referring to another location. APIs may follow the link to its target or inspect the link itself. Link behavior must be chosen explicitly when security or correctness depends on it.

## Minimal Runnable Example

Construct paths without touching the filesystem:

```java
Path root = Path.of("exports");
Path file = root.resolve("pending").resolve("O-400.csv");
Path relative = root.relativize(file);
```

`file` represents `exports/pending/O-400.csv`. `relative` represents `pending/O-400.csv`. None of these statements creates a directory or file.

Create an actual file with `Files`:

```java
Files.writeString(
        file,
        "O-400,READY\n",
        StandardOpenOption.CREATE,
        StandardOpenOption.TRUNCATE_EXISTING);
```

The parent directory must already exist. `CREATE` creates the file if absent; `TRUNCATE_EXISTING` empties an existing regular file before writing.

## Reading the Example

`ExportWorkspace` groups the root, pending, archive, and ignored paths for one temporary export run. The record contains locations, not open resources.

`OrderExportFileService` owns filesystem operations:

- `createWorkspace` creates a temporary root and child directories.
- `writePending` writes deterministic UTF-8 text with explicit open options.
- `copyToArchive` copies data and requests attribute copying.
- `moveToArchive` relocates one pending file.
- `listRoot` closes the stream returned by `Files.list`.
- `findCsvFiles` closes the recursive search stream and returns sorted relative names.
- `attributes` reads basic attributes without following a final symbolic link.
- `summarizeWithoutIgnored` uses a visitor and skips the ignored subtree.
- `deleteTree` deletes files during `visitFile` and directories after their children.

`OrderExportFileApplication` creates representative files, prints path operations and attributes, and performs cleanup in `finally`. Even if reporting fails, cleanup still runs.

The search result includes `ignored/secret.csv` because `Files.find` traverses that directory. The visitor result excludes that file because `preVisitDirectory` returns `SKIP_SUBTREE` for `ignored`.

## Step-by-Step Execution Trace

Trace the normalized path:

```java
workspace.root()
        .resolve("pending")
        .resolve("..")
        .resolve("archive")
        .normalize();
```

| Step | Conceptual suffix |
| --- | --- |
| root | temporary root |
| resolve `pending` | `pending` |
| resolve `..` | `pending/..` |
| resolve `archive` | `pending/../archive` |
| normalize | `archive` |

No filesystem entry is consulted during normalization.

Trace the move:

1. `O-401.csv` initially exists under `pending`.
2. `Files.move` targets `archive/O-401.csv`.
3. `REPLACE_EXISTING` permits replacement if that target already exists.
4. The returned `Path` names the archive entry.
5. `Files.exists(second, NOFOLLOW_LINKS)` is `false` because the original directory entry no longer exists.

Trace visitor cleanup:

1. `preVisitDirectory` is called before descendants.
2. `visitFile` deletes each file.
3. After descendants are gone, `postVisitDirectory` deletes the now-empty directory.
4. The root is visited last by `postVisitDirectory` and is removed.

## Language and API Mechanics

### Constructing and Inspecting Paths

Use `Path.of` or `FileSystem.getPath`:

```java
Path relative = Path.of("exports", "pending", "order.csv");
Path absolute = Path.of("C:\\exports\\order.csv");
```

Portable code should not assume one separator or root syntax. Useful methods include:

```java
path.isAbsolute();
path.getRoot();
path.getParent();
path.getFileName();
path.getNameCount();
path.getName(index);
path.subpath(beginInclusive, endExclusive);
```

`getName` and `subpath` operate on name elements, not the root. Invalid indexes throw `IllegalArgumentException`.

### Resolve, Relativize, Normalize, and Real Paths

`base.resolve(other)` returns `other` unchanged when `other` is absolute. Otherwise it joins `other` to `base`.

`resolveSibling` resolves against the parent:

```java
Path backup = file.resolveSibling("order.bak");
```

`first.relativize(second)` computes a path that navigates from `first` to `second`. Both paths must be compatible: generally both absolute or both relative, and on the same provider/root where applicable.

`normalize()` is syntactic. `toAbsolutePath()` makes a path absolute without requiring existence. `toRealPath()` requires an existing entry, resolves redundant elements and symbolic links by default, and can throw `IOException`.

### Creating, Reading, and Writing

Common convenience methods include:

```java
Files.createDirectory(path);
Files.createDirectories(path);
Files.createFile(path);
Files.createTempDirectory(prefix);
Files.writeString(path, text, options);
Files.readString(path);
Files.write(path, byteArray, options);
Files.readAllBytes(path);
```

`createDirectory` requires the parent to exist and fails if the target exists. `createDirectories` creates missing parents and does not fail merely because the final directory already exists.

The text convenience methods use UTF-8 unless another charset is supplied. They perform complete convenience operations; stream and reader mechanics are separate concerns.

### Open Options

`StandardOpenOption` controls opening and content behavior:

| Option | Meaning |
| --- | --- |
| `CREATE` | Create when absent; open when present. |
| `CREATE_NEW` | Create only when absent; fail when present. |
| `APPEND` | Write at the end. |
| `TRUNCATE_EXISTING` | Empty an existing file when opened for writing. |
| `READ` / `WRITE` | Open for the stated access. |
| `DELETE_ON_CLOSE` | Request deletion when the opened resource closes. |

Options must form a valid combination for the operation and filesystem provider.

### Copy, Move, and Delete

```java
Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
Files.delete(path);
Files.deleteIfExists(path);
```

`COPY_ATTRIBUTES` asks `copy` to preserve attributes. `ATOMIC_MOVE` requests an indivisible move where supported and can throw `AtomicMoveNotSupportedException`.

Copying a directory creates a target directory entry but does not recursively copy its contents. Moving a non-empty directory can depend on provider and filesystem boundaries.

`delete` throws when the target is absent. `deleteIfExists` returns `false` when there was nothing to delete. Deleting a non-empty directory fails.

### Testing and Attributes

Tests include:

```java
Files.exists(path, LinkOption.NOFOLLOW_LINKS);
Files.notExists(path, LinkOption.NOFOLLOW_LINKS);
Files.isRegularFile(path);
Files.isDirectory(path);
Files.isSymbolicLink(path);
Files.isReadable(path);
Files.isSameFile(first, second);
```

`exists` and `notExists` are not logical opposites in every situation. If Java cannot determine status, both may be false.

Read a typed attribute view in one operation:

```java
BasicFileAttributes attributes = Files.readAttributes(
        path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
```

Basic attributes include size, timestamps, file key, and type predicates. Other views include POSIX, DOS, owner, and access-control attributes when supported by the provider.

### Listing and Searching

`Files.list(directory)` visits one level. `Files.walk(root, depth)` recursively produces paths. `Files.find(root, depth, matcher)` also supplies `BasicFileAttributes` to its predicate.

All three return lazy `Stream<Path>` objects backed by open directory resources. Close them with try-with-resources:

```java
try (var paths = Files.list(directory)) {
    return paths.sorted().toList();
}
```

Traversal order is not guaranteed to be sorted. Sort when deterministic order is part of the result.

`Files.lines(path)` also returns a resource-backed stream and must be closed.

### Walking with a Visitor

`Files.walkFileTree` invokes a `FileVisitor`:

| Callback | Timing |
| --- | --- |
| `preVisitDirectory` | before a directory's entries |
| `visitFile` | for a visited file |
| `visitFileFailed` | when an entry cannot be visited |
| `postVisitDirectory` | after descendants or when iteration ends with failure |

Each callback returns a `FileVisitResult`:

| Result | Effect |
| --- | --- |
| `CONTINUE` | continue traversal |
| `SKIP_SUBTREE` | do not enter current directory's descendants |
| `SKIP_SIBLINGS` | skip remaining entries at this level |
| `TERMINATE` | stop traversal |

`SimpleFileVisitor` supplies default implementations so code overrides only needed callbacks.

## Comparison Tables

### Stream Traversal Versus Visitor Traversal

| Need | Stream API | File visitor |
| --- | --- | --- |
| Filter/map uniform entries | concise | more ceremony |
| Per-entry failure handling | limited by pipeline | dedicated callback |
| Skip subtree dynamically | not direct | `SKIP_SUBTREE` |
| Lifecycle before/after directory | no callbacks | pre/post callbacks |
| Recursive deletion | possible after reverse sorting | natural in post-order visitor |
| Must close returned object | yes | no returned stream |

### Path Operations and Filesystem Access

| Operation | Requires entry to exist? | Accesses filesystem? |
| --- | --- | --- |
| `resolve` | no | no |
| `relativize` | no | no |
| `normalize` | no | no |
| `toAbsolutePath` | no | generally no existence check |
| `toRealPath` | yes | yes |
| `Files.isSameFile` | normally yes | yes |
| `Files.readAttributes` | yes | yes |

### Option Families

| Family | Used for |
| --- | --- |
| `StandardOpenOption` | opening, creating, appending, truncating |
| `StandardCopyOption` | copying and moving |
| `LinkOption` | whether selected operations follow links |
| `FileVisitOption` | traversal behavior such as following links |

Options from one family are not interchangeable with another operation.

## Boundary and Failure Cases

A `Path` can name a missing file. Constructing or normalizing it does not validate existence.

Relative paths depend on the working directory when converted to absolute paths or used for I/O. Prefer an explicit application root at external boundaries.

Copying or moving to an existing target fails unless an applicable replacement option is supplied. `CREATE_NEW` deliberately fails if a file already exists.

`Files.exists` may return false because an entry is absent, access is denied, or status cannot be determined. Avoid security decisions based only on a check-then-act sequence; filesystem state can change between calls.

`Files.size` reports bytes, not character count. Text encoded as UTF-8 can use more than one byte per character.

Directory traversal streams hold resources. Returning a lazy stream from a method can transfer closure responsibility in a way callers overlook. Materializing a bounded result inside try-with-resources is often safer for application services.

Following symbolic links during recursive traversal can create cycles. `Files.walk` can throw `FileSystemLoopException`. Do not follow links unless the traversal policy requires it.

Deleting a directory before its children fails with `DirectoryNotEmptyException`. Use post-order traversal or reverse-depth ordering.

## Exam-Level Combinations

Predict resolution behavior:

```java
Path base = Path.of("a", "b");
System.out.println(base.resolve(Path.of("c", "d")));
System.out.println(base.resolve(Path.of("C:\\c")));
```

The relative path is appended. On Windows, the absolute second path replaces the base. Exact root syntax is provider-specific.

Trace normalization without assuming existence:

```java
Path path = Path.of("a", ".", "b", "..", "c").normalize();
```

The result is `a/c`. No lookup occurs.

Distinguish existence states:

```java
boolean exists = Files.exists(path);
boolean absent = Files.notExists(path);
```

Both can be false when status is unknown.

Recognize resource ownership:

```java
Stream<Path> paths = Files.walk(root);
List<Path> result = paths.filter(Files::isRegularFile).toList();
```

The pipeline completes, but the stream still should be closed. Use try-with-resources around `Files.walk`.

Visitor return values affect control flow. Returning `SKIP_SUBTREE` from `preVisitDirectory` skips descendants but still records that the directory itself was reached. Returning `TERMINATE` stops the entire walk.

`Files.move(source, target, ATOMIC_MOVE, REPLACE_EXISTING)` may behave differently by provider regarding replacement, and atomic moves may not be supported. Code must handle the documented exception rather than assuming portability.

## Practical Design Tradeoffs

Keep filesystem paths at infrastructure boundaries. Domain objects can retain order IDs and export states without knowing directory layouts.

Accept a root `Path` as a dependency when services should operate in a controlled location. This makes tests use temporary directories and prevents accidental reliance on the working directory.

Use convenience methods such as `readString` and `writeString` for bounded files. Use streaming APIs when data size requires incremental processing, with explicit ownership and closure.

Choose `walkFileTree` when traversal needs subtree control, lifecycle callbacks, recursive deletion, or differentiated failures. Choose `list`, `walk`, or `find` for uniform pipeline transformations.

Avoid check-then-act races when correctness or security matters. Prefer operations such as `CREATE_NEW` whose filesystem action enforces the condition atomically.

Treat symbolic links as a policy decision. Archival, cleanup, and upload code should state whether links are followed and should constrain resolved paths to an allowed root.

## Quiz

1. What does a `Path` object guarantee?

   - [ ] A. The represented file exists.
   - [ ] B. The represented location is readable.
   - [ ] C. It describes a filesystem location.
   - [ ] D. It opens the represented file.

<details>
<summary>Show answer</summary>

C. Path is a location value and does not imply existence or access.

[Read more](#vocabulary-and-purpose)

</details>

<br>

2. Which operation is purely syntactic and removes redundant path elements?

   - [ ] A. `toRealPath`
   - [ ] B. `normalize`
   - [ ] C. `readAttributes`
   - [ ] D. `isSameFile`

<details>
<summary>Show answer</summary>

B. normalize does not require filesystem access or resolve symbolic links.

[Read more](#resolve-relativize-normalize-and-real-paths)

</details>

<br>

3. What does `base.resolve(other)` return when `other` is absolute?

   - [ ] A. `base`
   - [ ] B. `other`
   - [ ] C. A relative path
   - [ ] D. It always throws.

<details>
<summary>Show answer</summary>

B. An absolute argument is already complete and replaces the base in resolution.

[Read more](#resolve-relativize-normalize-and-real-paths)

</details>

<br>

4. Which method creates missing parent directories as needed?

   - [ ] A. `createFile`
   - [ ] B. `createDirectory`
   - [ ] C. `createDirectories`
   - [ ] D. `createTempFile`

<details>
<summary>Show answer</summary>

C. createDirectories creates missing directories throughout the requested path.

[Read more](#creating-reading-and-writing)

</details>

<br>

5. Choose two. Which APIs return resource-backed streams that should be closed?

   - [ ] A. `Files.list`
   - [ ] B. `Files.walk`
   - [ ] C. `Path.normalize`
   - [ ] D. `Files.exists`

<details>
<summary>Show answer</summary>

A and B. Directory traversal streams hold open resources and belong in try-with-resources.

[Read more](#listing-and-searching)

</details>

<br>

6. What can be true when both `Files.exists(path)` and `Files.notExists(path)` return false?

   - [ ] A. The Path is null.
   - [ ] B. Java cannot determine the entry's status.
   - [ ] C. The entry is both a file and directory.
   - [ ] D. The filesystem is always read-only.

<details>
<summary>Show answer</summary>

B. Unknown status means neither existence nor confirmed absence is established.

[Read more](#testing-and-attributes)

</details>

<br>

7. Which option belongs to copy and move operations?

   - [ ] A. `StandardOpenOption.APPEND`
   - [ ] B. `StandardCopyOption.REPLACE_EXISTING`
   - [ ] C. `LinkOption.NOFOLLOW_LINKS` as an open option
   - [ ] D. `FileVisitResult.CONTINUE`

<details>
<summary>Show answer</summary>

B. REPLACE_EXISTING belongs to StandardCopyOption.

[Read more](#copy-move-and-delete)

</details>

<br>

8. What does `SKIP_SUBTREE` returned from `preVisitDirectory` do?

   - [ ] A. Stops the entire traversal.
   - [ ] B. Deletes the directory.
   - [ ] C. Skips that directory's descendants.
   - [ ] D. Skips only its file name.

<details>
<summary>Show answer</summary>

C. The directory is reached, but its contents are not visited.

[Read more](#walking-with-a-visitor)

</details>

<br>

9. Why is `postVisitDirectory` suitable for recursive directory deletion?

   - [ ] A. It runs before files are visited.
   - [ ] B. It runs after descendants can be deleted.
   - [ ] C. It follows every symbolic link automatically.
   - [ ] D. It converts relative paths to real paths.

<details>
<summary>Show answer</summary>

B. The directory can be empty by the time its post-visit callback executes.

[Read more](#walking-with-a-visitor)

</details>

<br>

10. What does `Files.size(path)` report?

   - [ ] A. Unicode character count
   - [ ] B. Number of lines
   - [ ] C. File size in bytes
   - [ ] D. Number of path elements

<details>
<summary>Show answer</summary>

C. File size is measured in bytes, not decoded characters.

[Read more](#testing-and-attributes)

</details>

## Debugging

For a path error, print the original path, normalized path, absolute path, parent, root, and existence state. Use `toRealPath` only when the entry should exist and link resolution is relevant.

For copy, move, or create failures, inspect source and target existence, parent existence, option family, permissions, and whether the operation crosses providers or filesystems. Preserve the original `IOException` and its path details.

For missing traversal results, print maximum depth and every reached relative path. Check whether a visitor returned `SKIP_SUBTREE`, `SKIP_SIBLINGS`, or `TERMINATE` earlier than intended.

For cleanup failure, record callback order and delete children before parents. Close streams from `list`, `walk`, `find`, and `lines` before attempting to delete their directories, especially on Windows.

## Practice Lab

Extend the order-export workspace with validation and archival policies.

1. Accept an explicit root `Path` and create required directories with `createDirectories`.
2. Build pending and archive locations with `resolve`, then print relative and normalized paths.
3. Write one file with `CREATE_NEW`, deliberately repeat the operation, and label the failure.
4. Copy a file with attributes and move another with a documented replacement policy.
5. Compare byte size with character count using ASCII and multibyte UTF-8 content.
6. List one level, walk to a bounded depth, and find files with an attribute-aware predicate; close every returned stream.
7. Read basic attributes with and without following a symbolic link when the platform permits link creation.
8. Use a visitor to skip one subtree and terminate after a chosen condition.
9. Delete the entire temporary tree through child-before-parent visitor callbacks, even when an earlier operation fails.
10. Test missing paths, existing targets, non-empty directories, incompatible relativization, and unsupported atomic moves.

Keep domain identifiers separate from path layout and place filesystem behavior in a dedicated service. Compile with `javac --release 21 -Xlint:all -Werror *.java`, use a temporary root, write exact expected output first, and verify that cleanup leaves no files behind.
