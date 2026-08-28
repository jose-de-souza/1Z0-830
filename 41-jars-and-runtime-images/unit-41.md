# JARs, Module Paths, and Runtime Images

## Goal

Compile packaged and modular code, create executable modular and non-modular JARs, inspect their descriptors, and build a custom runtime image with `jlink`.

## Run This Unit Independently

Open a terminal in this unit's directory. Compile, package, and run the module with commands that work in PowerShell, Command Prompt, bash, and zsh:

```text
javac --module-source-path src -d mods -m deploy.app
jar --create --file deploy.app.jar --main-class deploy.app.Main -C mods/deploy.app .
java --module-path deploy.app.jar -m deploy.app
jar --describe-module --file deploy.app.jar
jdeps --module-path deploy.app.jar --print-module-deps --module deploy.app
```

`jlink` requires its output directory not to exist. Remove an earlier `image` directory, then use the commands for your shell.

**PowerShell:**

```powershell
Remove-Item -Recurse -Force image -ErrorAction SilentlyContinue
jlink --module-path "$env:JAVA_HOME\jmods;deploy.app.jar" --add-modules deploy.app --launcher deploy=deploy.app/deploy.app.Main --output image
.\image\bin\deploy.bat learner
```

**Command Prompt:**

```bat
if exist image rmdir /s /q image
jlink --module-path "%JAVA_HOME%\jmods;deploy.app.jar" --add-modules deploy.app --launcher deploy=deploy.app/deploy.app.Main --output image
image\bin\deploy.bat learner
```

**bash or zsh on macOS/Linux:**

```sh
rm -rf image
jlink --module-path "$JAVA_HOME/jmods:deploy.app.jar" --add-modules deploy.app --launcher deploy=deploy.app/deploy.app.Main --output image
./image/bin/deploy learner
```

## Compilation Layouts

Classpath compilation places packages in matching directory trees and uses `javac -d output source-files`. The launcher names the fully qualified class and searches the classpath. Module compilation uses a module source path whose immediate children are module names, compiles descriptors with their packages, and launches with a module path plus `-m module/main.Class`.

The classpath and module path are different resolution systems. A named module reads explicit dependencies; classpath code belongs to the unnamed module. `--add-reads`, `--add-exports`, and `--add-opens` can adjust boundaries for migration or tools, but they should not replace a correct descriptor design.

## Creating and Inspecting JARs

A JAR is a ZIP-format archive with an optional manifest. `jar --create --file app.jar -C classes .` creates a non-modular archive from class files. `--main-class` records a launcher entry point. `java -jar app.jar` uses the manifest main class and treats the archive through classpath-style launch semantics.

A modular JAR contains `module-info.class`. It can be launched with `java -p app.jar -m module` and inspected with `jar --describe-module --file app.jar`. A modular JAR can also carry a main class. `jdeps` analyzes class and module dependencies and can help identify JDK modules needed during migration.

Use each tool for its own boundary: `jar` packages and inspects archives, `jdeps` analyzes dependency edges, and `jlink` assembles a runtime image. `jmod` packages module content in a format used when building runtime images and is not an application launcher. `jpackage` creates platform-specific application packages or installers and may consume a runtime image; it does not replace compilation, JAR packaging, or module resolution.

## Runtime Images with jlink

`jlink` assembles a runtime image from resolved modules. It needs the JDK's `jmods` plus application and library modules on its module path. `--add-modules` names root modules; dependencies are included through resolution. `--launcher name=module/main.Class` creates a platform launcher in the image.

A runtime image is platform-specific and is not a JDK for compiling source. Options can strip debug information, manual pages, and header files or compress resources. Test the produced image rather than assuming that a successful build proves every runtime path works.

## Migration Strategy

Before modularizing, remove split packages, replace JDK-internal API use, and understand dependencies with `jdeps`. A non-modular JAR on the module path uses `Automatic-Module-Name` when its manifest supplies one; otherwise its name is derived from the filename and can change when renamed. Stabilize names before explicit descriptors and remove circular requires relationships.

## Reading the Example

Follow one source type through four representations: source file, class file under a module output directory, modular JAR, and linked runtime image. At each stage, identify which command supplies the module name, main class, and dependency search path.

## First Mental Model

Compilation creates class files, JAR packaging moves class files as an archive, module resolution builds a readable graph, and jlink freezes that graph with a Java runtime into a deployable image.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| JAR | An archive containing classes, resources, and optional metadata. |
| manifest | JAR metadata under `META-INF/MANIFEST.MF`. |
| module path | Locations searched for observable modules. |
| runtime image | A platform-specific Java runtime assembled from selected modules. |

## Exam Traps

- `java -jar` ignores an ordinary `-cp` argument for locating the main archive's dependencies.
- A JAR is modular only when it has a module descriptor or is treated as automatic on the module path.
- `jlink` consumes modules, not arbitrary source files.
- A runtime image runs applications but does not provide `javac` unless compiler modules are deliberately included.
- Package directory structure must match package declarations in compiled output.

## Quiz

1. Which pairing is correct?

   - [ ] A. `jdeps` analyzes dependencies; `jlink` creates a runtime image.
   - [ ] B. `jlink` compiles source; `javac` creates installers.
   - [ ] C. `jar` resolves services; `java` creates source.
   - [ ] D. `jpackage` replaces all module tools.

<details>
<summary>Show answer</summary>

A. Dependency analysis and runtime-image construction are separate operations.

</details>

<br>

2. What distinguishes an explicit modular JAR?

   - [ ] A. It contains `module-info.class`.
   - [ ] B. Its filename ends in `.module`.
   - [ ] C. It contains only one class.
   - [ ] D. It cannot have a main class.

<details>
<summary>Show answer</summary>

A. The compiled module descriptor gives the archive an explicit module declaration.

</details>

<br>

3. What does `jlink` produce?

   - [ ] A. A custom runtime image
   - [ ] B. Java source code
   - [ ] C. A database transaction
   - [ ] D. A compiler warning

<details>
<summary>Show answer</summary>

A. It links selected modules and their dependencies into a platform runtime image.

</details>

## Debugging

Inspect each boundary independently: compiled package paths, JAR entries and manifest, module descriptor, module resolution, then image launchers. Use `jar --list`, `jar --describe-module`, `jdeps`, and `java --show-module-resolution` before changing source code.

## Practice Lab

Build both a non-modular executable JAR and modular JAR. Compare launch modes, inspect descriptors, and use `jdeps`. Rename an automatic-module JAR and explain its derived-name risk. Build a compressed runtime image and verify its launcher without the system `java` command.

**Deliverable:** Both JARs, one runtime image, exact reproducible commands, and a table comparing classpath, automatic-module, and explicit-module behavior.