package deploy.app;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

public record ReleaseMetadata(String version, String channel) {
    public static ReleaseMetadata load() {
        Properties properties = new Properties();
        try (InputStream input = ReleaseMetadata.class.getResourceAsStream(
                "release.properties")) {
            if (input == null) {
                throw new IllegalStateException("Missing release.properties");
            }
            properties.load(input);
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not read release metadata", exception);
        }
        return new ReleaseMetadata(
                required(properties, "release.version"),
                required(properties, "release.channel"));
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing release property: " + key);
        }
        return value;
    }
}