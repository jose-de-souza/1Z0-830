[Index](../README.md) | Previous: [39 JPMS Services and Runtime Reflection](../39-jpms-services-and-reflection/unit-39.md) | Next: [41 Annotations and Java Logging](../41-annotations-and-logging/unit-41.md)

# JARs, Dependency Analysis, and Runtime Images

<!-- verify: commands build on each other -->

| | |
| --- | --- |
| Exam objective | Packaging and Deploying Java Code: compile Java code, produce modular and non-modular JARs and runtime images, and implement migration to modules using unnamed and automatic modules. JMOD files, `jpackage`, multi-release JARs and signing are not exam topics; one section at the end names them. |
| Prerequisites | [Unit 38](../38-modules-and-packages/unit-38.md) (module descriptors, the module path) and [Unit 12](../12-access-control-and-encapsulation/unit-12.md) (packages, `javac -d` and `java -cp`). |
| Study time | About 5 hours: 2 hours of reading, 1.5 hours for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can pack compiled classes into a JAR file and start a program from it, with and without a module descriptor. For any JAR and any way of starting it, you can say which kind of module its code ends up in: the unnamed module, an automatic module or a named module, and what each of the three may use of the others. You can derive the name of an automatic module from a file name. You can describe the two orders in which a program is moved to modules. You can read the short forms of `jdeps` output, and you can build a runtime image with `jlink` and say what it contains.

## First Mental Model

A JAR file is a ZIP archive of compiled classes with one extra folder, `META-INF`, that holds notes about the content. It is the form in which Java code is handed on.

There are two lists of places where `java` and `javac` look for code. The class path, given with `-cp`, is the old one: folders of class files and JAR files, searched in order. The module path, given with `--module-path`, is the one of Unit 38.

What the code in a JAR may do is not decided by the JAR. It is decided by where you put it when you start the program:

| The JAR has | and is put on | Its code is in |
| --- | --- | --- |
| no `module-info.class` | the class path | the unnamed module |
| no `module-info.class` | the module path | an automatic module, named after the file |
| a `module-info.class` | the module path | the named module that the descriptor declares |
| a `module-info.class` | the class path | the unnamed module; the descriptor is ignored |

The three kinds of module differ in how strict they are. A named module says what it requires and exports, and nothing else is possible. The unnamed module is the world before modules: it may use everything, and it hides nothing. An automatic module is in between, and exists so that old libraries can be used by new modules.

This table is half the unit. The rest is the tools: `jar` to pack, `jdeps` to find out what code depends on, and `jlink` to build a Java runtime that contains only the modules a program needs.

## Vocabulary

| Term | Meaning |
| --- | --- |
| JAR | Java archive: a ZIP file with classes and a `META-INF` folder. |
| manifest | The file `META-INF/MANIFEST.MF` in a JAR: lines of `Name: value`. |
| executable JAR | A JAR whose manifest names a main class, so that `java -jar` can start it. |
| modular JAR | A JAR with a `module-info.class` in its root. |
| named module, explicit module | A module with a descriptor, on the module path. |
| automatic module | A JAR without a descriptor on the module path. |
| unnamed module | Everything on the class path, taken together. |
| migration | Moving an existing program from the class path to modules, step by step. |
| runtime image | A folder with a JVM and a chosen set of modules, built by `jlink`; runs without an installed JDK. |

## Run This Unit

Open a terminal in this folder. The main example has three modules under `src`: `order.api`, `shipping.rules`, which requires it transitively, and `deploy.app`. The commands compile them, pack each into a modular JAR in the folder `mlib`, and start the application from the JARs.

The commands of this unit build on each other: later sections use the folders and JARs that earlier ones made. Run them in order. On Windows, write `;` where a path list has `:`.

```sh
javac --release 21 -Xlint:all -Werror -d out/main --module-source-path src -m deploy.app
mkdir mlib
jar --create --file mlib/order.api.jar --module-version 41.0 -C out/main/order.api .
jar --create --file mlib/shipping.rules.jar --module-version 41.0 -C out/main/shipping.rules .
jar --create --file mlib/deploy.app.jar --module-version 41.0 --main-class deploy.app.Main -C out/main/deploy.app . -C resources/deploy.app .
java --module-path mlib --module deploy.app
```

Expected output:

```text
release=41.0 channel=training module=deploy.app
orders=2 subtotal=14500 shipping=1700 total=16200
O-4101 zone=LOCAL shipping=500 total=9400
O-4102 zone=NATIONAL shipping=1200 total=6800
```

The [Worked Trace](#worked-trace) goes through the commands. The smaller examples are under `rules`.

## JAR Files

**Rule: `jar --create --file name.jar -C folder .` packs the content of a folder; with `--main-class` the JAR becomes executable, and `java -jar name.jar` starts it.**

The example `rules/plain` is a program without modules: two classes in two packages.

```sh
javac --release 21 -Xlint:all -Werror -d out/plain rules/plain/tools/text/Words.java rules/plain/tools/report/Main.java
mkdir lib
jar --create --file lib/report.jar --main-class tools.report.Main -C out/plain .
java -jar lib/report.jar
java -cp lib/report.jar tools.report.Main
```

Expected output, from each of the two launches:

```text
words: 3
module: named=false name=null
```

The parts of the `jar` command:

| Option | Short | Meaning |
| --- | --- | --- |
| `--create` | `-c` | make a new archive |
| `--file lib/report.jar` | `-f` | the archive to write or read |
| `--main-class tools.report.Main` | `-e` | write `Main-Class` into the manifest |
| `--manifest file` | `-m` | take manifest lines from a file |
| `-C out/plain .` | | change to that folder and take everything in it |
| `--list` | `-t` | print the table of contents |
| `--extract` | `-x` | unpack |
| `--update` | `-u` | add or replace files in an existing archive |
| `--describe-module` | `-d` | print the module descriptor |
| `--verbose` | `-v` | say what is being done |

The short forms can be written together, with the values in the order of the letters: `jar -cfe lib/report.jar tools.report.Main -C out/plain .` is the command above.

`-C out/plain .` matters. The paths inside a JAR must be the package paths: `tools/report/Main.class`. Without `-C`, naming the folder `out/plain` would put `out/plain/tools/report/Main.class` into the archive, and no class would be found.

What `jar --list --file lib/report.jar` prints:

```text
META-INF/
META-INF/MANIFEST.MF
tools/
tools/report/
tools/report/Main.class
tools/text/
tools/text/Words.class
```

And the manifest, written by the tool, with the version of your JDK:

```text
Manifest-Version: 1.0
Created-By: 21.0.2 (Oracle Corporation)
Main-Class: tools.report.Main
```

Three manifest entries matter here:

| Entry | Effect |
| --- | --- |
| `Main-Class: tools.report.Main` | the class that `java -jar` starts |
| `Class-Path: lib/text.jar other.jar` | more JARs for the class path, relative to this JAR, separated by spaces |
| `Automatic-Module-Name: acme.text` | the module name if the JAR is used as an automatic module |

The two ways to start a program from a JAR are different:

| Command | Class path | Main class |
| --- | --- | --- |
| `java -cp lib/report.jar tools.report.Main` | what `-cp` says | named on the command line |
| `java -jar lib/report.jar` | the JAR and its `Class-Path` entry; `-cp` is ignored | from the manifest |

The second line of the output shows where the code is: in the unnamed module. A JAR on the class path is never a named module.

## Modular JARs

**Rule: a modular JAR is a JAR with `module-info.class` in its root; it is made with the same `jar` command from the compiled folder of one module, and it is a named module only on the module path.**

Run This Unit made three of them. One module goes into one JAR: `-C out/main/order.api .` takes the folder that `javac` created for that module, with the descriptor at the top.

Two options are of use for modules only:

| Option | Meaning |
| --- | --- |
| `--module-version 41.0` | records a version in the descriptor; it is shown by the tools and not used to choose between modules |
| `--main-class deploy.app.Main` | records the module's main class, so that `--module deploy.app` is enough to start it |

Without a recorded main class, the launch needs the long form, `--module deploy.app/deploy.app.Main`.

`jar --describe-module --file mlib/shipping.rules.jar` prints the descriptor from the JAR:

```text
shipping.rules@41.0 jar:file:///.../mlib/shipping.rules.jar!/module-info.class
exports release.shipping
requires java.base mandated
requires java.logging
requires order.api transitive
```

`java --module-path mlib --describe-module shipping.rules` prints the same. A folder on the module path stands for all modular JARs in it. That is different from the class path, where a folder stands for the class files in it and every JAR must be listed, or matched with `lib/*`.

## The Unnamed Module

**Rule: all code on the class path forms the unnamed module; it reads every other module and exports all its packages, but no named module can require it; a module descriptor in a JAR on the class path is ignored.**

The example `rules/classpath` has a module `stock.core` that exports `stock.api` and hides `stock.internal`. It is packed into a modular JAR. Then a class without a module is compiled and run with that JAR on the class path:

```java
import stock.internal.Counter;

public class Peek {
    public static void main(String[] args) {
        System.out.println("internal class reached: " + Counter.count("KB-21"));
```

```sh
javac --release 21 -Xlint:all -Werror -d out/classpath --module-source-path rules/classpath/src -m stock.core
jar --create --file lib/stock.core.jar -C out/classpath/stock.core .
javac --release 21 -Xlint:all -Werror -cp lib/stock.core.jar -d out/audit rules/classpath/audit/Peek.java
java -cp out/audit:lib/stock.core.jar audit.Peek
```

Expected output:

```text
internal class reached: 35
its module: named=false
same module as Peek: true
```

The import of the hidden package compiles and runs. On the class path, `stock.core` is no module at all: its classes are in the unnamed module together with `Peek`, and inside one module every public class is usable. A library's author cannot count on `exports` to protect anything from users who stay on the class path.

The unnamed module:

- has no name, so no `requires` can point at it; code in a named module cannot use classes from the class path;
- reads every named module, including those of the JDK;
- exports and opens all its packages, which matters to automatic modules and to reflection;
- is what all the programs of Units 01 to 37 ran in.

## Automatic Modules

**Rule: a JAR without a descriptor on the module path is an automatic module; its name comes from the manifest entry `Automatic-Module-Name` or else from the file name; it exports all its packages and reads all other modules and the class path.**

A named module can only require modules. A library that has no descriptor yet must therefore become a module of some kind before a named module can use it. Putting its JAR on the module path does that.

The example `rules/automatic` packs the class `tools.text.Words` into a plain JAR named `text-tools-2.1.jar`, and a named module requires it:

```java
module report.app {
    requires text.tools;
}
```

```sh
javac --release 21 -Xlint:all -Werror -d out/text rules/automatic/text/tools/text/Words.java
mkdir auto
jar --create --file auto/text-tools-2.1.jar -C out/text .
javac --release 21 -Xlint:all,-requires-automatic -Werror --module-path auto -d out/automatic --module-source-path rules/automatic/src -m report.app
java --module-path auto:out/automatic --module report.app/report.app.Main
```

Expected output:

```text
words: 3
module: text.tools automatic=true
exports tools.text: true
reads report.app: true
```

The compiler has a warning for a `requires` that names an automatic module, because such a name is not a promise of the library's author. With `-Xlint:all -Werror` that warning would stop the build, so the command switches this one warning off.

How the name is found:

1. If the manifest has `Automatic-Module-Name`, that is the name.
2. Otherwise it is derived from the file name:
   - remove the ending `.jar`;
   - cut off the version: everything from the first hyphen that is followed by a digit;
   - replace every character that is not a letter or a digit with a dot;
   - merge dots that follow each other, and remove a dot at the start or the end.

| File name | Module name |
| --- | --- |
| `text-tools-2.1.jar` | `text.tools` |
| `order_utils-3.2.1.jar` | `order.utils` |
| `commons-lang3-3.14.0.jar` | `commons.lang3` |
| `report.jar` | `report` |
| `my--data-1.0-beta.jar` | `my.data` |

The main example has a library with the manifest way. The file `legacy-manifest.mf` contains `Main-Class: legacy.report.Main` and `Automatic-Module-Name: legacy.report`. The same JAR is then started as a class-path program and as an automatic module:

```sh
javac --release 21 -Xlint:all -Werror -d out/legacy legacy-src/legacy/report/Main.java
jar --create --file legacy-report.jar --manifest legacy-manifest.mf -C out/legacy .
java -jar legacy-report.jar
java --module-path legacy-report.jar --module legacy.report/legacy.report.Main
```

Expected output, from each of the two launches:

```text
legacy-report orders=2
```

What an automatic module is allowed:

- All its packages are exported and opened.
- It reads every other module, named or automatic, and the unnamed module too. So an old library on the module path can go on using other old libraries that are still on the class path.
- Named modules can require it by its name.

The three kinds side by side:

| | Named module | Automatic module | Unnamed module |
| --- | --- | --- | --- |
| Where | module path, with descriptor | module path, without descriptor | class path |
| Name | from the descriptor | from the manifest or the file name | none |
| Exports | what the descriptor says | all packages | all packages |
| Reads | what the descriptor requires | all modules and the unnamed module | all modules |
| Can be required by a named module | yes | yes | no |
| Can read the unnamed module | no | yes | it is the unnamed module |

## Migration to Modules

**Rule: bottom-up migration gives descriptors to the libraries first and leaves the code that uses them on the class path; top-down migration moves everything to the module path at once, gives the application its descriptor first and lets the libraries be automatic modules until they get their own.**

Take an application `app` that uses a library `lib`, which uses a library `base`.

**Bottom-up.** Start where nothing else is needed: `base`.

| Step | `base` | `lib` | `app` |
| --- | --- | --- | --- |
| 0 | class path | class path | class path |
| 1 | named module, module path | class path | class path |
| 2 | named module | named module, requires `base` | class path |
| 3 | named module | named module | named module, requires `lib` |

At every step the code that is still on the class path keeps working, because the unnamed module reads all named modules. For that, the launcher must be told to resolve them: `--add-modules base`, since nothing on the class path can require anything. This order is the one for the owner of all the code, or of the libraries.

**Top-down.** Start with the application, and move all the JARs to the module path.

| Step | `app` | `lib` | `base` |
| --- | --- | --- | --- |
| 0 | class path | class path | class path |
| 1 | named module, requires `lib` by its automatic name | automatic module | automatic module |
| 2 | named module | named module, requires `base` | automatic module |
| 3 | named module | named module | named module |

This is the order for an application whose libraries belong to others: there is no need to wait for them. The price is that the application's descriptor depends on automatic names, which change if a library's author later chooses another name.

What stands in the way of either:

- **Split packages.** The same package in two JARs works on the class path, where the first one found wins, and is forbidden between modules. The package must be merged into one JAR first.
- **Cycles.** Two JARs that use each other cannot become two named modules.
- **Use of JDK internals.** Code that calls classes such as `sun.misc.Unsafe` depends on packages that the JDK's modules do not export.

## Dependency Analysis with jdeps

**Rule: `jdeps` reads class files and reports what they depend on; `-summary` gives one line per dependency between JARs or modules, `--print-module-deps` gives the comma-separated list of modules for `jlink`, and `--jdk-internals` finds uses of internal JDK classes.**

`jdeps` does not run the code. It is the tool for the questions that come before a migration: which modules does this JAR need, and does it touch anything it should not?

```sh
jdeps -summary lib/report.jar
jdeps --print-module-deps lib/report.jar
jdeps --module-path mlib -summary --module deploy.app
jdeps --module-path mlib --print-module-deps --module deploy.app
```

Expected output:

```text
report.jar -> java.base
java.base
deploy.app -> java.base
deploy.app -> order.api
deploy.app -> shipping.rules
java.base,shipping.rules
```

The last line is shorter than the summary above it: `order.api` is left out, because `shipping.rules` requires it transitively. The list holds what must be named for the rest to follow.

| Option | Prints |
| --- | --- |
| none | every package, with the package and module it depends on |
| `-summary`, `-s` | one line per pair of archives or modules |
| `--list-deps` | the modules needed, one per line; for JDK internals, also the package |
| `--print-module-deps` | the same as one line, separated by commas |
| `--jdk-internals`, `-jdkinternals` | uses of internal JDK classes, with a suggested replacement where there is one |
| `--module-path`, `-cp` | where to find what the code depends on |
| `--generate-module-info dir` | writes a first `module-info.java` for a JAR |

Without options, the report on `lib/report.jar` goes down to packages:

```text
report.jar -> java.base
   tools.report      -> java.io            java.base
   tools.report      -> java.lang          java.base
   tools.report      -> java.lang.invoke   java.base
   tools.report      -> tools.text         report.jar
   tools.text        -> java.lang          java.base
```

## Runtime Images with jlink

**Rule: `jlink --module-path ... --add-modules ... --output folder` builds a folder with a JVM and exactly the named modules and those they require; every module in it must be a named module.**

A program packed as JARs needs a Java installation where it runs. A runtime image brings its own, cut down to the modules in use.

```sh
jlink --module-path mlib --add-modules deploy.app --output image
image/bin/java --module deploy.app
```

Expected output:

```text
release=41.0 channel=training module=deploy.app
orders=2 subtotal=14500 shipping=1700 total=16200
O-4101 zone=LOCAL shipping=500 total=9400
O-4102 zone=NATIONAL shipping=1200 total=6800
```

The second command runs the `java` of the image, not the one of the JDK, and it needs no `--module-path`: the application's modules are part of the image. `image/bin/java --list-modules` shows all there is, with your JDK's version numbers:

```text
deploy.app@41.0
java.base@21.0.2
java.logging@21.0.2
order.api@41.0
shipping.rules@41.0
```

Five modules, of the roughly seventy of a JDK. `java.logging` is there because `shipping.rules` requires it.

| Option | Meaning |
| --- | --- |
| `--module-path`, `-p` | where the application's modules are; the JDK's own modules are found without it |
| `--add-modules` | the root modules; what they require is added |
| `--output` | the folder to create; it must not exist yet |
| `--launcher name=module/class` | also create a start script `bin/name`; the class may be left out if the module records one |
| `--strip-debug`, `--no-header-files`, `--no-man-pages`, `--compress` | make the image smaller |

What to know about images:

- An image is built for one operating system and processor. One built on Linux does not run on Windows.
- `jlink` accepts named modules only. An automatic module is refused: "automatic module cannot be used with jlink". An application with one library that is not yet modular cannot be linked.
- The image has no `javac` unless `jdk.compiler` is added. It is a runtime.
- `java --list-modules` on any `java` shows what that runtime contains.

## Beyond the Exam

Four more things belong to packaging and are not asked:

- **JMOD files** are a second archive format for modules, made by the `jmod` tool. They can hold native libraries and configuration files next to classes. The JDK's own modules are delivered as JMOD files. They can be linked by `jlink` and cannot be put on a module path to run.
- **`jpackage`** wraps a runtime image into an installer of the platform: `.msi`, `.pkg`, `.deb`.
- **Multi-release JARs** hold, under `META-INF/versions/21/`, variants of classes for newer Java versions next to the baseline in the root.
- **Signing** with `jarsigner` adds signatures to `META-INF`, by which a receiver can tell who packed the JAR and that it was not changed.

## Exam Traps

Each trap is a folder in [`traps/`](traps) with source files and a `Case.txt`. Its lines that start with `// $` are the commands, to be run in that folder; the expectation is about the last of them. The corrected version is next to it, as `Trap01Fixed`.

**Trap 1: `java -jar` on a JAR without a main class.**

```text
$ jar --create --file report.jar -C out .
$ java -jar report.jar
no main manifest attribute, in report.jar
```

Fix: add `--main-class tools.report.Main` when packing, or start with `java -cp report.jar tools.report.Main`.

**Trap 2: `--module` with a module name alone.**

```text
$ jar --create --file mlib/report.app.jar -C out/report.app .
$ java --module-path mlib --module report.app
module report.app does not have a ModuleMainClass attribute, use -m <module>/<main-class>
```

Fix: `--module report.app/report.app.Main`, or pack with `--main-class`.

**Trap 3: requiring an automatic module by its package name.**

The JAR is `text-tools-2.1.jar`, and its one package is `tools.text`.

```java
module report.app {
    requires tools.text;
}
```

```text
error: module not found: tools.text
```

Fix: the name comes from the file, `requires text.tools;`.

**Trap 4: a named module and a library on the class path.**

```text
$ javac -cp auto/text-tools-2.1.jar -d out/app --module-source-path src -m report.app
error: package tools.text does not exist
```

The code of `report.app` is in a named module, and a named module does not read the unnamed module, whatever is on the class path. Fix: put the JAR on the module path and require it.

**Trap 5: a modular JAR on the class path, started as a module.**

```text
$ java -cp mlib/report.app.jar --module report.app/report.app.Main
java.lang.module.FindException: Module report.app not found
```

On the class path the JAR is not a module. Fix: `--module-path mlib`.

**Trap 6: linking an automatic module.**

```text
$ jlink --module-path auto --add-modules report.app --output image
Error: automatic module cannot be used with jlink: text.tools
```

Fix: give the library a descriptor. The corrected version does that and runs the image.

**Trap 7: packing the folder in place of its content.**

```text
$ jar --create --file report.jar --main-class tools.report.Main out
$ java -jar report.jar
Error: Could not find or load main class tools.report.Main
```

The archive contains `out/tools/report/Main.class`. Fix: `-C out .`.

**Trap 8: `-cp` together with `-jar`.**

```text
$ java -cp text.jar -jar report.jar
Exception in thread "main" java.lang.NoClassDefFoundError: tools/text/Words
```

With `-jar`, the class path is the JAR and what its manifest lists; `-cp` is ignored without a word. Fix: `java -cp report.jar:text.jar tools.report.Main`, or a `Class-Path` entry in the manifest.

**Trap 9: deriving the name from the file when the manifest gives one.**

The JAR is `text-tools-2.1.jar`, and its manifest has `Automatic-Module-Name: acme.text`.

```java
module report.app {
    requires text.tools;
}
```

```text
error: module not found: text.tools
```

Fix: the manifest entry wins, `requires acme.text;`.

## Worked Trace

The six commands of Run This Unit:

| Command | What it does |
| --- | --- |
| `javac ... -d out/main --module-source-path src -m deploy.app` | Compiles `deploy.app` and, because it requires them, `shipping.rules` and `order.api`. Three folders appear under `out/main`, one per module, each with a `module-info.class`. |
| `mkdir mlib` | The folder for the JARs. `jar` does not create it. |
| `jar --create --file mlib/order.api.jar --module-version 41.0 -C out/main/order.api .` | One module into one JAR. The version goes into the descriptor inside the JAR. |
| the same for `shipping.rules` | |
| `jar ... --main-class deploy.app.Main -C out/main/deploy.app . -C resources/deploy.app .` | Two `-C` parts: the classes, and a properties file from another folder, which lands in the package `deploy/app` next to the class that reads it. The main class is recorded in the descriptor. |
| `java --module-path mlib --module deploy.app` | The folder `mlib` stands for its three modular JARs. The module name is enough, since the main class is recorded. |

And the output:

| Line | Why |
| --- | --- |
| `release=41.0 channel=training module=deploy.app` | Version and channel are read from `release.properties`, which the class finds as a resource in its own package inside the JAR. The class is in the named module `deploy.app`. |
| `orders=2 subtotal=14500 shipping=1700 total=16200` | `deploy.app` uses `ShippingPlanner` from `shipping.rules` and `OrderSnapshot` from `order.api`. It requires only the first; the second comes through `requires transitive`. |
| `O-4101 ...`, `O-4102 ...` | One line for each order. |

Later sections reuse the result: `jdeps` reads `mlib`, and `jlink` links from it.

## Quiz

Every question but the fifth has a folder in [`quiz/`](quiz). Its `Case.txt` lists the commands and states what the last one does. In the commands, `tools/text/Words.java` is a class `tools.text.Words` without a module that counts the words of a text.

1. A JAR without a module descriptor is named `order-utils-3.2.1.jar` and is on the module path. Its manifest has no `Automatic-Module-Name`. Which line completes the descriptor, and what does the program print? (Objective: Packaging and Deploying Java Code)

```java
module report.app {
    // here
}
```

`src/report.app/report/app/Main.java`:

```java
package report.app;

import tools.text.Words;

public class Main {
    public static void main(String[] args) {
        Module library = Words.class.getModule();
        System.out.println(library.getName() + " " + library.getDescriptor().isAutomatic() + " "
                + library.isExported("tools.text") + " " + Main.class.getModule().getDescriptor().isAutomatic());
    }
}
```

- [ ] A. `requires order.utils;` and `order.utils true true false`
- [ ] B. `requires order.utils;` and `order.utils true false false`
- [ ] C. `requires order-utils;` and `order-utils true true false`
- [ ] D. `requires order.utils.3.2.1;` and `order.utils.3.2.1 true true false`
- [ ] E. `requires tools.text;` and `tools.text true true false`

<details><summary>Show answer</summary>

A. The version is cut off at the first hyphen followed by a digit, and the remaining hyphen becomes a dot: `order.utils`. The module is automatic and exports all its packages. `report.app` has a descriptor and is not automatic. B denies the export. C keeps the hyphen, which is not even legal in a module name. D keeps the version. E takes the package name for the module name.

[Read more](#automatic-modules)
</details>

<br>

2. The program is started with `java -cp report.jar tools.report.Main`. What does it print? (Objective: Packaging and Deploying Java Code)

`tools/report/Main.java`:

```java
package tools.report;

public class Main {
    public static void main(String[] args) {
        Module module = Main.class.getModule();
        System.out.println(module.isNamed() + " " + module.getName() + " " + (module.getDescriptor() == null) + " "
                + module.canRead(String.class.getModule()) + " " + module.isExported("tools.report"));
    }
}
```

- [ ] A. `false null true true true`
- [ ] B. `false null true false true`
- [ ] C. `true report false true false`
- [ ] D. `false unnamed true true true`
- [ ] E. `false null true true false`

<details><summary>Show answer</summary>

A. Code on the class path is in the unnamed module: not named, the name is `null`, and there is no descriptor. It reads every module, `java.base` among them, and exports all its packages. B denies that it reads `java.base`. C treats the JAR as an automatic module, which it would be on the module path. D invents a name. E denies the export.

[Read more](#the-unnamed-module)
</details>

<br>

3. `extra.Upper` is packed into `lib/extra.jar`. `tools.text.Words`, which calls `Upper`, is packed into `auto/text-tools.jar`. Neither JAR has a descriptor. `report.app` is a named module. What is the result of the last command? (Objective: Packaging and Deploying Java Code)

`text/tools/text/Words.java`:

```java
package tools.text;

import extra.Upper;

public class Words {
    private Words() {
    }

    public static String first(String text) {
        return Upper.of(text.strip().split(" ")[0]);
    }
}
```

`src/report.app/module-info.java`:

```java
module report.app {
    requires text.tools;
}
```

`src/report.app/report/app/Main.java`:

```java
package report.app;

import tools.text.Words;

public class Main {
    public static void main(String[] args) {
        System.out.println(Words.first("ship it today") + " " + Words.class.getModule().getName());
    }
}
```

```text
$ javac --module-path auto -d out/app --module-source-path src -m report.app
$ java --class-path lib/extra.jar --module-path auto:out/app --module report.app/report.app.Main
```

- [ ] A. `SHIP text.tools`
- [ ] B. `SHIP null`
- [ ] C. A `NoClassDefFoundError` for `extra/Upper`
- [ ] D. The `javac` command fails: `text.tools` uses a class that is not on the module path.
- [ ] E. The `java` command fails: `--class-path` and `--module-path` cannot be combined.

<details><summary>Show answer</summary>

A. `text-tools.jar` on the module path is the automatic module `text.tools`. An automatic module reads the unnamed module, so `Words` finds `Upper` on the class path. B puts `Words` into the unnamed module. C would be right if `Words` were in a named module. D is wrong: the compiler checks `report.app`, which names only `Words`. E is wrong: the two paths are used together all through a migration.

[Read more](#automatic-modules)
</details>

<br>

4. The compiled classes are in the folder `out`, in the packages `tools.text` and `tools.report`. After which command does `java -jar report.jar` print `words: 3`? (Objective: Packaging and Deploying Java Code)

`tools/report/Main.java`:

```java
package tools.report;

import tools.text.Words;

public class Main {
    public static void main(String[] args) {
        System.out.println("words: " + Words.count("ship it today"));
    }
}
```

- [ ] A. `jar --create --file report.jar --main-class tools.report.Main -C out .`
- [ ] B. `jar --create --file report.jar --main-class tools.report.Main out`
- [ ] C. `jar --create --file report.jar -C out .`
- [ ] D. `jar --create --file report.jar --module tools.report.Main -C out .`
- [ ] E. `jar --create --main-class tools.report.Main -C out . report.jar`

<details><summary>Show answer</summary>

A. `-C out .` packs the content of `out`, so that the entries are package paths, and `--main-class` writes the manifest entry that `-jar` needs. B packs the folder itself: the entries start with `out/`, and the class is not found. C records no main class. D uses an option that `jar` does not have. E names no archive with `--file`.

[Read more](#jar-files)
</details>

<br>

5. An application consists of `app.jar`, which uses `lib.jar`, which uses `base.jar`. All three are on the class path. You own `app.jar` only; the other two come from other companies and have no descriptors. Which first step of a migration works? This question has no folder. (Objective: Packaging and Deploying Java Code)

- [ ] A. Add a descriptor to `app.jar` with `requires lib;`, and put all three JARs on the module path.
- [ ] B. Add a descriptor to `app.jar` with `requires lib;`, put `app.jar` on the module path and leave the other two on the class path.
- [ ] C. Add a descriptor to `app.jar` without any `requires`, and leave the other two on the class path.
- [ ] D. Put `lib.jar` and `base.jar` on the module path and leave `app.jar`, unchanged, on the class path; this is the top-down order.
- [ ] E. Wait: a module cannot be written before all the JARs it uses are named modules.

<details><summary>Show answer</summary>

A. That is top-down migration: the application becomes a named module, and the libraries on the module path become automatic modules that it can require by the names derived from their files. B fails: `lib` on the class path is in the unnamed module, and a `requires` cannot find it. C fails for the same reason; a named module cannot use the class path at all. D changes nothing that helps, and top-down starts with the application. E is what automatic modules were made to avoid.

[Read more](#migration-to-modules)
</details>

<br>

6. What does the last command print? (Objective: Packaging and Deploying Java Code)

`src/report.app/module-info.java`:

```java
module report.app {
    requires java.logging;
}
```

`src/report.app/report/app/Main.java`:

```java
package report.app;

import java.util.logging.Logger;

public class Main {
    public static void main(String[] args) {
        Logger logger = Logger.getLogger("report");
        System.out.println(ModuleLayer.boot().modules().stream().map(Module::getName).sorted().toList() + " "
                + logger.getName());
    }
}
```

```text
$ jar --create --file mlib/report.app.jar --main-class report.app.Main -C out/report.app .
$ jlink --module-path mlib --add-modules report.app --output image
$ image/bin/java --module report.app
```

- [ ] A. `[java.base, java.logging, report.app] report`
- [ ] B. `[report.app] report`
- [ ] C. `[java.logging, report.app] report`
- [ ] D. A list of all the modules of the JDK, then `report`
- [ ] E. Nothing: the last command fails, because it has no `--module-path`.

<details><summary>Show answer</summary>

A. The image holds the root module and everything it requires: `java.logging`, and `java.base`, which every module requires. B forgets both. C forgets the implicit one. D is what the full JDK would have; the point of `jlink` is to leave the rest out. E is wrong: the application module is part of the image, and its main class is recorded in the JAR.

[Read more](#runtime-images-with-jlink)
</details>

<br>

7. The class is packed into `report.jar`. What does `jdeps --print-module-deps report.jar` print? (Objective: Packaging and Deploying Java Code)

`tools/report/Main.java`:

```java
package tools.report;

import java.net.http.HttpClient;
import java.util.List;
import java.util.logging.Logger;

public class Main {
    public static void main(String[] args) {
        Logger logger = Logger.getLogger("report");
        HttpClient client = HttpClient.newHttpClient();
        System.out.println(List.of(logger.getName(), client.version()));
    }
}
```

- [ ] A. `java.base,java.logging,java.net.http`
- [ ] B. `java.logging,java.net.http`
- [ ] C. `java.util,java.util.logging,java.net.http`
- [ ] D. `report.jar -> java.base`, `report.jar -> java.logging`, `report.jar -> java.net.http`, on three lines
- [ ] E. `java.base`

<details><summary>Show answer</summary>

A. The option prints module names in one line, separated by commas, ready for `jlink --add-modules`. `Logger` is in `java.logging`, `HttpClient` in `java.net.http`, `List` in `java.base`. B leaves out `java.base`, which the tool lists. C gives package names. D is the form of `-summary`. E sees only the `java.util` import.

[Read more](#dependency-analysis-with-jdeps)
</details>

<br>

8. `Words` is packed into `lib/text-tools.jar`, a JAR without a descriptor. What is the result of the last command? (Objective: Packaging and Deploying Java Code)

`src/report.app/module-info.java`:

```java
module report.app {
}
```

`src/report.app/report/app/Main.java`:

```java
package report.app;

import tools.text.Words;

public class Main {
    public static void main(String[] args) {
        System.out.println("words: " + Words.count("ship it today"));
    }
}
```

```text
$ javac --class-path lib/text-tools.jar -d out/app --module-source-path src -m report.app
```

- [ ] A. It compiles.
- [ ] B. It compiles, with a warning about an automatic module.
- [ ] C. It fails: package `tools.text` does not exist.
- [ ] D. It fails: module not found: `text.tools`.
- [ ] E. It fails: `--class-path` is not allowed together with `--module-source-path`.

<details><summary>Show answer</summary>

C. `Main` is in the named module `report.app`. The JAR is on the class path, so `Words` is in the unnamed module, and a named module cannot read that. For the compiler the package is simply not there. A and B treat the class path as if it were visible. D would need a `requires text.tools;`, which the descriptor does not have. E invents a restriction.

[Read more](#the-unnamed-module)
</details>

<br>

9. `stock.core` is packed into `lib/stock.core.jar`. What is the result? (Objective: Packaging and Deploying Java Code)

`src/stock.core/module-info.java`:

```java
module stock.core {
    exports stock.api;
}
```

`audit/Peek.java`:

```java
package audit;

import stock.api.Stock;
import stock.internal.Counter;

public class Peek {
    public static void main(String[] args) {
        System.out.println(Counter.count("KB-21") + " " + Stock.class.getModule().isNamed() + " "
                + (Stock.class.getModule() == Peek.class.getModule()));
    }
}
```

```text
$ javac --class-path lib/stock.core.jar -d out/audit audit/Peek.java
$ java --class-path out/audit:lib/stock.core.jar audit.Peek
```

- [ ] A. `35 false true`
- [ ] B. `35 true false`
- [ ] C. The `javac` command fails: package `stock.internal` is not visible.
- [ ] D. The `java` command throws `IllegalAccessError`.
- [ ] E. The `javac` command fails: a modular JAR cannot be on the class path.

<details><summary>Show answer</summary>

A. On the class path the descriptor is ignored. `Stock`, `Counter` and `Peek` are all in the unnamed module, where every public class can be used: the hidden package is reached, the module is not named, and it is the same module as that of `Peek`. B takes the JAR for a named module. C and D apply the module's rules, which hold only on the module path. E invents a restriction.

[Read more](#the-unnamed-module)
</details>

<br>

10. `auto/text-tools-2.1.jar` has no descriptor. `report.app` requires `text.tools`, compiles, and is packed into `auto/report.app.jar` with a main class. What is the result of the last command? (Objective: Packaging and Deploying Java Code)

```text
$ jlink --module-path auto --add-modules report.app --output image
```

- [ ] A. An image with the modules `java.base`, `report.app` and `text.tools`
- [ ] B. An image with `java.base` and `report.app`; `text.tools` must be put on the class path when the image is run
- [ ] C. It fails: automatic module cannot be used with jlink.
- [ ] D. It fails: module not found: `text.tools`.
- [ ] E. An image with all the modules of the JDK, because an automatic module reads them all

<details><summary>Show answer</summary>

C. `jlink` links named modules only. An automatic module has no descriptor from which the tool could tell what it needs. A is what happens once the library has a descriptor. B invents a mixed form. D is wrong: the module is found, and that is the trouble. E turns the reading rule into a linking rule.

[Read more](#runtime-images-with-jlink)
</details>

## Practice Lab

Ship a small program twice: first with a library that is not a module, then as a runtime image. Work in a folder of your own.

1. Write a library class `geo.distance.Distance` with `static int km(int x1, int y1, int x2, int y2)`: the straight distance between two points on a flat map, rounded to whole kilometres. Put its source in a folder `geo`, outside any module. `Math.hypot` helps.
2. Compile it and pack it into `auto/geo-distance-1.0.jar`, without a descriptor.
3. Write a module `route.app` under `src`, with a class `Main`. Decide what its descriptor requires. Write the name down before you compile.
4. `Main` holds the stops (0, 0), (30, 40), (30, 100) and back to (0, 0). It prints one line for each leg, such as `leg 1: 50 km`, and the sum as `route: ... km`.
5. On a last line, `Main` prints the name of the library's module, `automatic=` and whether it is automatic, and `modules=` with the sorted names of the modules in `ModuleLayer.boot()` whose names do not start with `j`.
6. Compile the module with the library on the module path and run it. This is stage 1.
7. Try `jlink --module-path auto:out/app --add-modules route.app --output image`, and read the message.
8. Stage 2: make the library a named module. Move its source under `src/geo.distance` and write its descriptor. Does `route.app` have to change?
9. Compile, and pack both modules into `mlib`, with version 1.0, and with a main class for the application.
10. Run `jdeps --module-path mlib --print-module-deps --module route.app`. Then link an image and start the program with the image's own `java`. Which line of the output differs from stage 1?

Try it before you open the model solutions in [`solution/Stage1Automatic`](solution/Stage1Automatic) and [`solution/Stage2Image`](solution/Stage2Image). Each has its commands and the expected output in `Case.txt`.

## What Next

[Unit 41](../41-annotations-and-logging/unit-41.md) leaves packaging: annotations, and the logging API of the JDK.
