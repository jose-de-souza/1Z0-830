# Installing Oracle JDK 21

## Goal

These lessons use Java 21 language and library features, including records, pattern matching for `switch`, sequenced collections, and virtual threads. Install a Java **Development Kit** (JDK), not a JRE: only a JDK includes the `javac` compiler needed by the examples.

Use the official Oracle JDK 21 download page:

- <https://www.oracle.com/java/technologies/downloads/#java21>
- Oracle installation overview: <https://docs.oracle.com/en/java/javase/21/install/overview-jdk-installation.html>

Before installing or redistributing Oracle JDK 21, review the current license on Oracle's download page.

## Run This Unit Independently

Prepare your computer for the Java examples. Follow the instructions for your operating system, open a new terminal, and verify both tools:

```sh
java -version
javac -version
```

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

## Final Verification

From the `beginner-java` directory, enter the first lesson and compile it:

```sh
cd 01-java-source-and-main
javac JavaProgramExample.java
java JavaProgramExample first second
```

Successful output includes `Arguments received: 2`. Recompiling overwrites the generated class file, so no cleanup command is required. This proves the compiler, launcher, classpath, and Java 21 installation are ready.

## Reading the Example

Read the example from its entry point and follow each value through assignments, method calls, branches, and output. For Installing Oracle JDK 21, name the rule demonstrated by each important statement before changing the code.

## First Mental Model

Treat installation as a toolchain check: the terminal must find a matching Java runtime and compiler before source code can be compiled and run.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| JDK | Java Development Kit; it includes the compiler and runtime tools needed to build and run Java programs. |
| `javac` | The Java compiler command. |
| `java` | The Java launcher command that starts the JVM. |
| `PATH` | Operating-system setting used to find command-line programs. |
| `JAVA_HOME` | Conventional environment variable pointing to a JDK installation directory. |

## Exam Traps

- java and javac can resolve to different installations when PATH is inconsistent.
- A terminal opened before installation may not see updated environment variables.
- Installing a JRE alone does not provide the javac compiler.

## Quiz

1. Why is a JDK required rather than a JRE for these lessons?

<details>
<summary>Show answer</summary>


A JDK includes `javac`, the Java compiler; a JRE alone cannot compile the examples.

</details>

<br>

2. Choose two. Which commands verify a usable Java 21 toolchain? 

   - [ ] A. `java -version` 
   - [ ] B. `javac -version` 
   - [ ] C. `java --install` 
   - [ ] D. `jar --compile`

<details>
<summary>Show answer</summary>


A and B.

</details>

<br>

3. If `java -version` reports 17 but `javac -version` reports 21, what should be corrected?

<details>
<summary>Show answer</summary>


the shell's Java selection, usually `PATH`, `JAVA_HOME`, or Ubuntu alternatives, so both commands select JDK 21.

</details>

## Debugging

- **`javac` is not recognized / command not found:** install a JDK, then open a new terminal and correct `PATH`.
- **An older version appears:** inspect the executable with `Get-Command javac` on Windows or `command -v javac` on macOS/Ubuntu; correct `PATH`, `JAVA_HOME`, or Ubuntu alternatives.
- **`UnsupportedClassVersionError`:** source was compiled with a newer JDK than the runtime. Use the same Java 21 JDK for both commands.
- **IDE reports a different version:** configure the IDE's project SDK/JDK to the same installed JDK 21 path; an IDE setting can differ from the terminal's `PATH`.
- **Package installation fails on Ubuntu:** confirm that the downloaded package architecture matches `dpkg --print-architecture` and install the local file with `sudo apt install ./filename.deb`.

- If `javac` is not recognized or command not found, install a JDK rather than a JRE, open a new terminal, and correct `PATH`.
- If `java -version` and `javac -version` report different versions, inspect the selected executable and correct `PATH`, `JAVA_HOME`, or Ubuntu alternatives.
- If the IDE reports a different version from the terminal, configure the project SDK to the same JDK 21 installation.
- If Ubuntu package installation fails, confirm the download architecture matches `dpkg --print-architecture` and install the local Debian package with `sudo apt install ./filename.deb`.

## Practice Lab

**Challenge:** Verify Java 21 in a new terminal, then compile and run Unit 01. **Verify:** both version commands report 21 and Unit 01 runs.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
