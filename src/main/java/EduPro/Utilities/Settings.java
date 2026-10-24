package EduPro.Utilities;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Properties;

public record Settings(String baseUrl, String apiUrl, String username, String password,
                       String branch, String browser, boolean headless, Duration timeout) {
    public static Settings load() {
        Properties values = new Properties();
        Path local = Path.of("config/application.local.properties");
        if (Files.exists(local)) {
            try (Reader reader = Files.newBufferedReader(local, StandardCharsets.UTF_8)) {
                values.load(reader);
            } catch (IOException e) { throw new IllegalStateException("Cannot read local settings", e); }
        }
        return new Settings(value(values,"baseUrl","https://demo.eduprosys.net"),
                value(values,"apiUrl","https://api.eduprosys.net/api/"),
                value(values,"username",""), value(values,"password",""),
                value(values,"branch","الفنطاس"), value(values,"browser","edge"),
                Boolean.parseBoolean(value(values,"headless","true")),
                Duration.ofSeconds(Long.parseLong(value(values,"timeoutSeconds","25"))));
    }
    private static String value(Properties local, String name, String fallback) {
        String environment = System.getenv("EDUPRO_" + name.toUpperCase());
        if (environment != null && !environment.isBlank()) return environment;
        return System.getProperty("edupro." + name, local.getProperty(name, fallback));
    }
    public void requireCredentials() {
        if (username.isBlank() || password.isBlank())
            throw new IllegalStateException("Set credentials in config/application.local.properties or EDUPRO_USERNAME / EDUPRO_PASSWORD");
    }
    @Override public String toString() { return "Settings[baseUrl=" + baseUrl + ", branch=" + branch + "]"; }
}
