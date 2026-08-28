[Index](../README.md)

# Installing Oracle JDK 21

## Goal

These lessons use Java 21 language and library features, including records, pattern matching for `switch`, sequenced collections, and virtual threads. Install a Java **Development Kit** (JDK), not a JRE: only a JDK includes the `javac` compiler needed by the examples.

Use the official Oracle JDK 21 download page:

- <https://www.oracle.com/java/technologies/downloads/#java21>
- Oracle installation overview: <https://docs.oracle.com/en/java/javase/21/install/overview-jdk-installation.html>

Before installing or redistributing Oracle JDK 21, review the current license on Oracle's download page.

## First Mental Model

Treat the Java toolchain as a chain of responsibilities. The shell locates commands through `PATH`; `javac` checks and compiles source; `java` locates and executes bytecode on the JVM. Diagnose a failure at the first broken link instead of changing unrelated source code.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| JDK | Java Development Kit; it includes the tools needed to develop and run Java programs. |
| JVM | Java Virtual Machine; it executes Java bytecode. |
| `javac` | The Java compiler command. |
| `java` | The Java launcher command that starts a JVM. |
| bytecode | Platform-independent JVM instructions stored in a `.class` file. |
| `PATH` | Operating-system setting used by the shell to locate commands. |
| `JAVA_HOME` | Conventional environment variable containing a JDK installation directory. |
| classpath | Locations where Java tools search for compiled classes and JAR files. |
| `--release` | Compiler option selecting the Java language and standard API release to target. |
| architecture | Processor family, such as x64 or ARM64, for which a JDK package is built. |

## Run This Unit Independently

Open a new terminal in this directory. Verify the runtime and compiler, compile the smallest program in this unit, and run it:

```sh
java -version
javac -version
javac --release 21 ToolchainCheck.java
java ToolchainCheck first second
```

Both version commands should report Java 21. The program should report feature version `21` and two received arguments.

## Reading the Example

Trace the commands and program in order:

1. `java -version` asks the selected runtime to identify itself. It does not compile source.
2. `javac -version` asks the selected compiler to identify itself. It does not prove which runtime `java` selects.
3. `javac --release 21 ToolchainCheck.java` checks the source against Java 21 language and API rules, then writes `ToolchainCheck.class`.
4. `java ToolchainCheck first second` starts a JVM, finds `ToolchainCheck.class` on the default classpath, and invokes `main`.
5. `Runtime.version().feature()` reads the feature version of the JVM executing the class.
6. The launcher places `first` and `second` in the `arguments` array, so `arguments.length` is `2`.

This trace separates four facts: which runtime the shell selects, which compiler it selects, which release the compiler targets, and which runtime finally executes the bytecode.

## Toolchain Mechanics

A JDK contains a runtime plus development tools. The JVM executes bytecode, while the JDK supplies commands that compile, inspect, document, package, and launch Java programs. A runtime alone can execute compatible bytecode but cannot replace the compiler.

`javac --release 21` selects Java 21 source rules, generated class-file compatibility, and documented Java SE APIs. It does not select the `javac` executable. The shell chooses that executable through `PATH`. A newer compiler can target release 21, but an older compiler cannot target a release it does not understand.

`JAVA_HOME` records a JDK location for scripts and tools that consult it. Setting `JAVA_HOME` does not automatically change the command selected by the shell. Add the desired JDK's `bin` directory to `PATH`, then open a new terminal so it receives the updated environment.

## Choose the Correct Download

Select **JDK 21**, then select the operating-system tab and the architecture that matches the computer:

- **Windows:** choose `x64 Installer` for most Intel/AMD PCs or `ARM64 Installer` for Windows on ARM devices.
- **macOS:** choose `ARM64 DMG Installer` for Apple Silicon Macs and `x64 DMG Installer` for Intel Macs. In Terminal, `uname -m` prints `arm64` on Apple Silicon and `x86_64` on Intel hardware.
- **Ubuntu:** choose the Linux `x64 Debian Package` for most Ubuntu computers. Use the `ARM64 Debian Package` only on ARM64 Ubuntu hardware. In a terminal, `dpkg --print-architecture` normally reports `amd64` or `arm64`.

Do not select an archive merely because it looks portable when an installer or Debian package is available. The platform package registers the JDK with the operating system and makes maintenance less error-prone.

## Windows

1. Download the JDK 21 `.msi` installer from Oracle's Windows tab.
2. Run the installer. Keep the default installation path unless your organization requires another location. It is commonly under `C:\Program Files\Java\jdk-21...`.
3. Close every PowerShell, Command Prompt, and IDE window that was open before installation, then open a new PowerShell window.
4. Verify the runtime and compiler:

```powershell
java -version
javac -version
```

Both commands should report version 21. If `java` works but `javac` does not, a JRE or an older Java installation is taking precedence on `PATH`.

### Configure `JAVA_HOME` and `PATH` When Needed

The Oracle installer normally configures Java correctly. If it does not, open **System Properties**, choose **Advanced** then **Environment Variables**, and create or update a user or system variable named `JAVA_HOME` whose value is the JDK directory, for example:

```text
C:\Program Files\Java\jdk-21.0.12.1
```

Add `%JAVA_HOME%\bin` to the `Path` variable. Open a new PowerShell window and confirm:

```powershell
$env:JAVA_HOME
Get-Command java
Get-Command javac
java -version
javac -version
```

`Get-Command` reveals the exact executable that Windows will run. Remove or reorder obsolete Java `bin` entries if they appear before `%JAVA_HOME%\bin`.

## macOS

1. Download the JDK 21 `.dmg` installer matching the Mac's architecture.
2. Open the downloaded disk image and run the `.pkg` installer. macOS may request an administrator password.
3. Open a new Terminal window and verify:

```sh
java -version
javac -version
/usr/libexec/java_home -V
```

Oracle's macOS installer registers its JDK with the system. The final command lists detected JDKs and their paths.

### Configure Shell Tools When Needed

For `zsh`, the default macOS shell, add the following to `~/.zshrc` only if Java 21 is not already selected or another JDK should not be the default:

```sh
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
export PATH="$JAVA_HOME/bin:$PATH"
```

Reload the configuration with `source ~/.zshrc`, then run `java -version` and `javac -version` again. Use `~/.bashrc` instead when Bash is the active shell. Do not hard-code an architecture-specific JDK path when `java_home` can resolve the installed JDK.

## Ubuntu

1. Download the matching JDK 21 `.deb` package from Oracle's Linux tab.
2. In the directory containing the download, install it with `apt`. Substitute the actual downloaded filename:

```sh
sudo apt install ./jdk-21_linux-x64_bin.deb
```

For ARM64 hardware, use the ARM64 package filename instead. `apt` resolves package dependencies and registers the installation.

3. Verify Java in a new terminal:

```sh
java -version
javac -version
update-alternatives --display java
update-alternatives --display javac
```

If Ubuntu has several Java versions, select JDK 21 explicitly:

```sh
sudo update-alternatives --config java
sudo update-alternatives --config javac
```

Choose matching Java 21 entries. Do not point `java` at one JDK and `javac` at another.

### Configure `JAVA_HOME` When Needed

Find the active compiler location with:

```sh
readlink -f "$(command -v javac)"
```

Its parent `bin` directory belongs to the JDK. For an interactive shell, place an appropriate JDK directory in `~/.profile`, for example:

```sh
export JAVA_HOME=/usr/lib/jvm/jdk-21-oracle-x64
export PATH="$JAVA_HOME/bin:$PATH"
```

The exact directory name depends on the downloaded release and architecture. Log out and back in, or run `source ~/.profile`, before verifying again.

## Apply the Mechanics

From the Unit 00 directory, keep generated bytecode in an `out` directory and launch it from that classpath:

```sh
javac --release 21 -d out ToolchainCheck.java
java -cp out ToolchainCheck first second
```

Successful output includes `Arguments received: 2`. This proves that the shell found the compiler and launcher, the compiler produced bytecode, the launcher found the class, and the JVM executed `main`.

## Compare the Tools and Settings

Begin with two roles. The `javac` command reads Java source, checks language rules, and writes bytecode in `.class` files. The `java` command starts a JVM and runs compiled bytecode. A successful `java -version` therefore proves that a runtime is available, while a successful `javac -version` proves that a compiler is available.

The JDK includes additional tools that become useful as programs grow:

| Tool | Purpose | First use |
| --- | --- | --- |
| `javac` | Compile source and report language errors. | `javac ToolchainCheck.java` |
| `java` | Launch a class, JAR, module, or source file. | `java ToolchainCheck` |
| `jar` | Create and inspect JAR archives. | `jar --list --file app.jar` |
| `javadoc` | Generate HTML API documentation from source comments. | `javadoc ToolchainCheck.java` |
| `javap` | Inspect the declarations or bytecode in a class file. | `javap -c ToolchainCheck` |
| `jshell` | Evaluate Java declarations and expressions interactively. | `jshell` |

Do not infer that one tool succeeded because another succeeded. A computer can have several JDKs, and the shell can find `java` from one installation and `javac` from another. Compare both version outputs and inspect the selected executable whenever they disagree.

| Item | Responsibility | Does not do |
| --- | --- | --- |
| JDK | Supplies the runtime and development tools. | Select itself in every terminal. |
| JVM | Executes compatible Java bytecode. | Compile `.java` source with `javac`. |
| `PATH` | Selects commands by directory search order. | Declare a compiler target release. |
| `JAVA_HOME` | Names one JDK directory for cooperating tools. | Override `PATH` automatically. |
| classpath | Locates application classes and JARs. | Locate operating-system commands. |
| `--release 21` | Targets Java 21 language, bytecode, and standard APIs. | Install or activate JDK 21. |

## Control the Compiler and Launcher

By default, `javac ToolchainCheck.java` writes `ToolchainCheck.class` beside the source file. The `-d` option chooses a destination directory:

```sh
javac -d out ToolchainCheck.java
java -cp out ToolchainCheck
```

The classpath tells Java where to search for classes and JAR files. `-cp` is the short form of `--class-path`. On Windows, separate multiple entries with a semicolon; on macOS and Linux, use a colon. The classpath is not a source-code search path: the launcher needs the compiled class in a directory structure that matches its package.

Use `--release 21` when you need the compiler to reject language features and standard-library APIs newer than Java 21:

```sh
javac --release 21 -d out ToolchainCheck.java
```

The active compiler may be newer than the target release. `--release 21` controls the target Java platform; it does not change which `javac` executable the shell runs.

## Boundary and Failure Cases

Identify the phase before changing code:

1. **Shell lookup:** “command not found” means the operating system did not locate the tool.
2. **Compilation:** syntax, type, access, or source-level errors come from `javac`.
3. **Launch:** “Could not find or load main class” usually means the class name, package name, or classpath is wrong.
4. **Execution:** an exception after `main` begins is a runtime program failure.
5. **Version compatibility:** `UnsupportedClassVersionError` means the runtime is older than the bytecode it is trying to execute.

This phase model scales from a one-file program to packaged applications and modules.

| Symptom | Phase | Likely cause | First action |
| --- | --- | --- | --- |
| `javac` is not recognized or not found | Shell lookup | JDK missing or wrong `PATH`. | Locate the JDK and inspect `PATH`. |
| `error: release version 21 not supported` | Compilation setup | Selected compiler is older than 21. | Inspect `javac -version`. |
| Source syntax or type diagnostic | Compilation | Source violates a Java rule. | Read the first compiler diagnostic. |
| `Could not find or load main class` | Launch | Wrong class name or classpath. | Inspect `-cp`, package, and output path. |
| `UnsupportedClassVersionError` | Compatibility | Runtime is older than the class-file version. | Compare target and runtime versions. |
| Exception after output begins | Execution | Program state or operation failed. | Read the exception and first relevant stack frame. |

## Practical Design Tradeoffs

- Prefer an operating-system installer or package manager for one stable machine-wide JDK. It integrates command registration and updates but may require administrator access.
- Use an archive or JDK version manager when projects require isolated versions. This improves reproducibility but makes version selection an explicit responsibility.
- Use `--release 21` in repeatable build commands. Relying only on the installed compiler version can accidentally admit newer APIs.
- Use `-d out` instead of mixing generated class files with source. Separate output is easier to delete, package, inspect, and place on the classpath.
- Prefer explicit classpaths in scripts and builds. Depending on the current directory can make the same launch behave differently from another location.
- Keep `java` and `javac` from the same JDK unless you are deliberately testing compatibility between releases.

## Exam Traps

- java and javac can resolve to different installations when PATH is inconsistent.
- A terminal opened before installation may not see updated environment variables.
- Installing a JRE alone does not provide the javac compiler.
- `JAVA_HOME` does not select a command by itself; the shell normally selects commands through `PATH`.
- A successful compilation does not prove that the launcher is using the same JDK.
- `javac --release 21` targets Java 21 but does not install Java 21.

## Quiz

1. Which component executes Java bytecode?

   - [ ] A. `PATH`
   - [ ] B. JVM
   - [ ] C. `javac`
   - [ ] D. classpath

<details>
<summary>Show answer</summary>

B. The JVM executes bytecode. `javac` creates bytecode, while `PATH` and the classpath locate different kinds of resources.

[Read more](#toolchain-mechanics)

</details>

<br>

2. Choose two. Which commands directly report the selected runtime and compiler versions?

   - [ ] A. `java -version`
   - [ ] B. `javac -version`
   - [ ] C. `java --release`
   - [ ] D. `jar --compile`

<details>
<summary>Show answer</summary>

A and B. Check both because the shell can select them from different installations.

[Read more](#compare-the-tools-and-settings)

</details>

<br>

3. What does `javac --release 21 ToolchainCheck.java` guarantee?

   - [ ] A. JDK 21 becomes installed.
   - [ ] B. `JAVA_HOME` changes to JDK 21.
   - [ ] C. Compilation targets Java 21 language, class-file, and standard API rules.
   - [ ] D. The program must run on every older JVM.

<details>
<summary>Show answer</summary>

C. `--release` selects the target platform rules. It neither installs nor activates a JDK, and Java 21 bytecode is not guaranteed to run on older JVMs.

[Read more](#control-the-compiler-and-launcher)

</details>

<br>

4. A terminal reports `java` 17 and `javac` 21. Which conclusion is best?

   - [ ] A. Java automatically uses version 21 for both commands.
   - [ ] B. The shell is selecting tools from different installations.
   - [ ] C. The classpath must contain Java 17.
   - [ ] D. `--release 21` caused the mismatch.

<details>
<summary>Show answer</summary>

B. Inspect the executable paths and correct `PATH`, `JAVA_HOME`, or the operating system's Java selection.

[Read more](#compare-the-tools-and-settings)

</details>

<br>

5. Which command compiles the example into a separate `out` directory?

   - [ ] A. `java -d out ToolchainCheck`
   - [ ] B. `javac -cp out ToolchainCheck.java`
   - [ ] C. `javac -d out ToolchainCheck.java`
   - [ ] D. `jar -d out ToolchainCheck.java`

<details>
<summary>Show answer</summary>

C. The compiler's `-d` option selects the class-file destination. `-cp` selects search locations, not output.

[Read more](#control-the-compiler-and-launcher)

</details>

<br>

6. After question 5 succeeds, which command launches the class from `out`?

   - [ ] A. `java -cp out ToolchainCheck`
   - [ ] B. `java -d out ToolchainCheck.class`
   - [ ] C. `javac -cp out ToolchainCheck`
   - [ ] D. `java out/ToolchainCheck.java`

<details>
<summary>Show answer</summary>

A. The launcher searches `out` for the compiled class and receives the class name without `.class`.

[Read more](#control-the-compiler-and-launcher)

</details>

<br>

7. `javac` is not recognized by the shell. Which setting should you inspect first?

   - [ ] A. The application classpath
   - [ ] B. The source package declaration
   - [ ] C. The shell's `PATH`
   - [ ] D. The program's argument array

<details>
<summary>Show answer</summary>

C. The shell uses `PATH` to locate commands. The classpath is used by Java tools after those commands have been found.

[Read more](#boundary-and-failure-cases)

</details>

<br>

8. Compilation succeeds, but launching reports `Could not find or load main class ToolchainCheck`. Choose two likely causes.

   - [ ] A. The classpath does not include the output directory.
   - [ ] B. The launcher received the wrong package-qualified class name.
   - [ ] C. The source contains an arithmetic overflow.
   - [ ] D. `arguments.length` is zero.

<details>
<summary>Show answer</summary>

A and B. Both prevent class lookup during launch. The other choices concern execution after the class is found.

[Read more](#boundary-and-failure-cases)

</details>

<br>

9. A class compiled by Java 21 is launched by Java 17 and produces `UnsupportedClassVersionError`. At which boundary did the failure occur?

   - [ ] A. Shell command lookup
   - [ ] B. Java source parsing
   - [ ] C. Class loading and version compatibility
   - [ ] D. Application argument processing

<details>
<summary>Show answer</summary>

C. The launcher found a class file, but the older runtime could not load its newer class-file version.

[Read more](#boundary-and-failure-cases)

</details>

<br>

10. A script sets `JAVA_HOME` to JDK 21, but `java -version` still reports 17. What explains this result?

   - [ ] A. `JAVA_HOME` never contains a filesystem path.
   - [ ] B. The shell still finds a Java 17 `bin` directory first on `PATH`.
   - [ ] C. The classpath forces the runtime to version 17.
   - [ ] D. `javac --release 21` changes the runtime to 17.

<details>
<summary>Show answer</summary>

B. `JAVA_HOME` is a convention used by cooperating tools; the shell normally resolves `java` through `PATH`.

[Read more](#toolchain-mechanics)

</details>

## Debugging

- **`javac` is not recognized / command not found:** install a JDK, then open a new terminal and correct `PATH`.
- **An older version appears:** inspect both executables with `Get-Command java, javac` on Windows or `command -v java javac` on macOS/Ubuntu; correct `PATH`, `JAVA_HOME`, or Ubuntu alternatives.
- **`UnsupportedClassVersionError`:** source was compiled with a newer JDK than the runtime. Use the same Java 21 JDK for both commands.
- **IDE reports a different version:** configure the IDE's project SDK/JDK to the same installed JDK 21 path; an IDE setting can differ from the terminal's `PATH`.
- **Package installation fails on Ubuntu:** confirm that the downloaded package architecture matches `dpkg --print-architecture` and install the local file with `sudo apt install ./filename.deb`.
- **The class compiles but cannot be launched from `out`:** run `java -cp out ToolchainCheck`, using the class name without `.class`.
- **`error: release version 21 not supported`:** the selected compiler predates Java 21; inspect `javac -version` and its executable path.

For every failure, record the command, complete message, phase, first relevant fact, and smallest repair. Change one condition at a time so the next result tests your diagnosis.

## Practice Lab

**Challenge:** Build a repeatable toolchain check for a new computer.

1. Record `java -version`, `javac -version`, and the paths of both executables.
2. Predict the result of compiling `ToolchainCheck.java` into `out` with `--release 21`.
3. Compile it, then run it from `out` with zero and three arguments.
4. Inspect the class with `javap -classpath out -c ToolchainCheck`.
5. Create a JAR with `jar --create --file toolchain-check.jar -C out .` and list its entries.
6. Deliberately omit `-cp out`, classify the launch failure, and repair the command.
7. Run the class from a different working directory by supplying an absolute classpath.

**Verify:** explain the separate responsibilities of `PATH`, `JAVA_HOME`, classpath, `--release`, compiler, launcher, and JVM. Predict each command's output or failure phase before running it.

**Deliverable:** The recorded commands and results, the JAR entry listing, and a failure-classification table.

**Transfer exercise:** Explain why changing the working directory requires a different classpath while leaving the selected JDK unchanged.
