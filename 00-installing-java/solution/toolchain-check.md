# Unit 00 lab: the commands and what they do

Each step shows the command and the result you should see. Version numbers after `21` differ from one installation to the next.

| Step | Command | Result |
| ---: | --- | --- |
| 1 | `java -version` and `javac -version` | Both report a version that starts with 21. |
| 2 | `javac --release 21 -Xlint:all -Werror -d out ToolchainCheck.java` | No output. The folder `out` now contains `ToolchainCheck.class`. |
| 3 | `java -cp out ToolchainCheck` | `Java feature version: 21` and `Arguments received: 0` |
| 3 | `java -cp out ToolchainCheck red green blue` | `Arguments received: 3` |
| 4 | `java -cp out ToolchainCheck "red green" blue` | `Arguments received: 2`. The quotation marks make one argument of two words. |
| 5 | `java ToolchainCheck` | `Error: Could not find or load main class ToolchainCheck`. The launcher complains: the class file is in `out`, and the classpath is the current folder. |
| 6 | `java -cp out toolchaincheck` | `Error: Could not find or load main class toolchaincheck`. The launcher again: class names are case-sensitive. |
| 7 | `java ToolchainCheck.java red` | `Arguments received: 1`. No class file appears next to the source. |
| 8 | `javac --release 21 -Xlint:all -Werror ToolchainCheck.java` with a semicolon removed | The compiler complains: `ToolchainCheck.java:` followed by the line number and `error: ';' expected`. After the repair it prints nothing and writes `ToolchainCheck.class` into the current folder. |
| 9 | Delete `out` in your file manager, or `rm -r out` on macOS and Linux, or `Remove-Item -Recurse out` in PowerShell | The folder is gone. The class file from step 8 can be deleted as well. |
