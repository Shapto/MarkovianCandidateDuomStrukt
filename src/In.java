import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** "Read the files using the In.java library that we provide." - me when i lie **/
public class In {
    private final Path filePath;

    public In(String fileName) {
        filePath = Path.of(fileName);
    }

    public String readAll() {
        try {
            return Files.readString(filePath, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not read " + filePath, exception);
        }
    }
}