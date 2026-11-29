// objective: Using Java I/O API
// key: D
// expect: output
// > 3 exists full false true
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class Q35 {
    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("exam");
        Path first = folder.resolve("a.txt");
        Path second = folder.resolve("b.txt");
        Files.writeString(first, "x\ny\n");
        Files.write(first, List.of("z"), StandardOpenOption.APPEND);
        String text = "" + Files.readAllLines(first).size();
        Files.copy(first, second);
        try {
            Files.copy(first, second);
        } catch (FileAlreadyExistsException e) {
            text += " exists";
        }
        try {
            Files.delete(folder);
        } catch (DirectoryNotEmptyException e) {
            text += " full";
        }
        Files.delete(first);
        Files.delete(second);
        System.out.println(text + " " + Files.deleteIfExists(first) + " " + Files.deleteIfExists(folder));
    }
}
